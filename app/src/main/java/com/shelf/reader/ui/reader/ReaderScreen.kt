package com.shelf.reader.ui.reader

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebSettings
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shelf.reader.R
import com.shelf.reader.BuildConfig
import com.shelf.reader.ShelfApp
import com.shelf.reader.translation.NameStore
import java.io.ByteArrayInputStream
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

@Composable
fun ReaderScreen(
    bookId: String,
    onBack: () -> Unit,
    viewModel: ReaderViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val names = remember(context) { NameStore.get(context) }
    val revision by names.revision.collectAsStateWithLifecycle()
    val settings = remember(state.settings, revision) { state.settings.withPageColors(names.appearance()) }
    val colors = remember(settings.background, settings.foreground) { ReaderPalette(settings).colorScheme() }
    MaterialTheme(colorScheme = colors) {
        ReaderContent(bookId, onBack, viewModel, state.copy(settings = settings))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun ReaderContent(
    bookId: String,
    onBack: () -> Unit,
    viewModel: ReaderViewModel,
    state: ReaderUiState,
) {
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val annotations by viewModel.annotations.collectAsStateWithLifecycle()
    val event by viewModel.events.collectAsStateWithLifecycle()
    val snackbars = remember { SnackbarHostState() }

    var sheet by remember { mutableStateOf<ReaderSheet?>(null) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var webViewReady by remember { mutableStateOf(false) }
    val benchmark = BuildConfig.APPLICATION_ID.endsWith(".benchmark")
    var readyRevision by remember(bookId) { mutableStateOf(-1L) }
    var pendingQuote by remember { mutableStateOf<String?>(null) }
    var pendingSwipeDirection by remember { mutableStateOf<Int?>(null) }
    val exportNotes = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri -> if (uri != null) viewModel.exportAnnotations(uri) }

    val view = LocalView.current
    val insets = WindowInsets.systemBarsIgnoringVisibility.asPaddingValues()
    // The page pads itself clear of the bars, so text is never hidden behind them.
    val topPadDp = (insets.calculateTopPadding() + ReaderHeaderHeight + 8.dp).value.toInt()
    val bottomPadDp = (insets.calculateBottomPadding() + ReaderFooterHeight + 8.dp).value.toInt()

    LaunchedEffect(bookId) {
        viewModel.load(bookId)
        (view.context.applicationContext as ShelfApp).readerWebViewStartup.await()
        webViewReady = true
    }

    LaunchedEffect(event) {
        when (val e = event) {
            is ReaderEvent.Toast -> {
                snackbars.showSnackbar(e.message)
                viewModel.consumeEvent()
            }
            is ReaderEvent.TtsHighlight -> {
                if (e.text != null) {
                    webView?.evaluateJavascript("window.shelfHighlight('${e.text.escapeJs()}')", null)
                } else {
                    val pairs = highlightPairs(annotations, state.loadedSections, viewModel::sectionStart)
                    webView?.evaluateJavascript("window.shelfHighlights($pairs)", null)
                }
                viewModel.consumeEvent()
            }
            null -> Unit
        }
    }

    // Reading with the screen going dark every thirty seconds is no use to anyone.
    DisposableEffect(state.settings.keepScreenOn) {
        view.keepScreenOn = state.settings.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    // Hide the system bars along with our own, so the page gets the whole screen.
    val window = (view.context as? android.app.Activity)?.window
    val pageColor = MaterialTheme.colorScheme.surface
    val darkSystemIcons = pageColor.luminance() > .179f
    DisposableEffect(state.barsVisible, state.settings.fullscreen, darkSystemIcons, window) {
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.isAppearanceLightStatusBars = darkSystemIcons
        controller?.isAppearanceLightNavigationBars = darkSystemIcons
        if (state.settings.fullscreen && !state.barsVisible) {
            controller?.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            controller?.isAppearanceLightStatusBars = false
            controller?.isAppearanceLightNavigationBars = false
        }
    }

    // Move only floating tools when the bars slide away. Page padding stays
    // fixed so toggling controls never changes the reading position.
    val safeBottom = insets.calculateBottomPadding().value.toInt()
    LaunchedEffect(webView, state.barsVisible, safeBottom) {
        webView?.evaluateJavascript(
            "document.documentElement.style.setProperty('--panel-safe-bottom','${safeBottom}px');" +
                "document.documentElement.classList.toggle('shelf-bars-hidden', ${!state.barsVisible});",
            null,
        )
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.saveProgressNow()
                    viewModel.setReadingActive(false)
                    webView?.onPause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.setReadingActive(true)
                    webView?.onResume()
                }
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            viewModel.setReadingActive(true)
        }
        onDispose {
            lifecycle.removeObserver(observer)
            viewModel.setReadingActive(false)
        }
    }

    BackHandler(enabled = sheet != null) { sheet = null }

    val textColor = MaterialTheme.colorScheme.onSurface
    val localController = remember(bookId) { LocalReaderController(view.context, bookId, state.bookTitle) }
    LaunchedEffect(state.bookTitle) { localController.updateTitle(state.bookTitle) }
    DisposableEffect(localController) { onDispose { localController.close() } }
    // Saved highlights are re-marked when they change. Section changes during
    // continuous scrolling do not re-run this, so the page never jumps.
    LaunchedEffect(annotations, state.revision, state.loading) {
        if (!state.loading && state.html.isNotEmpty()) {
            val pairs = highlightPairs(annotations, state.loadedSections, viewModel::sectionStart)
            if (pairs.length() > 0) {
                webView?.evaluateJavascript("window.shelfHighlights($pairs)", null)
            }
        }
    }

    // Continuous scrolling: sections the view model fetched go under the page.
    val latestAnnotations by rememberUpdatedState(annotations)
    LaunchedEffect(webView, bookId) {
        val web = webView ?: return@LaunchedEffect
        viewModel.appends.collect { section ->
            if (web.getTag(R.id.shelf_chapter_revision) != (bookId to section.revision)) return@collect
            web.evaluateJavascript("window.shelfAppend(${section.index}, ${JSONObject.quote(section.html)})") {
                val pairs = highlightPairs(latestAnnotations, listOf(section.index), viewModel::sectionStart)
                if (pairs.length() > 0) {
                    web.evaluateJavascript("window.shelfAddHighlights($pairs)", null)
                }
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(pageColor)
            .then(if (benchmark && readyRevision == state.revision) Modifier.testTag("shelf-chapter-ready") else Modifier)
    ) {
        // ------------------------------------------------------------ the page

        val currentState by rememberUpdatedState(state)
        val currentAnnotations by rememberUpdatedState(annotations)

        if (webViewReady) AndroidView(
            modifier = Modifier
                .fillMaxSize()
                // Do not leave the previous book visible behind the loading/error UI.
                .alpha(if (state.html.isEmpty()) 0f else 1f),
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    setBackgroundColor(AndroidColor.TRANSPARENT)
                    isVerticalScrollBarEnabled = false
                    overScrollMode = WebView.OVER_SCROLL_NEVER

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = false
                        allowFileAccess = false
                        allowContentAccess = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        safeBrowsingEnabled = true
                        blockNetworkLoads = false
                        loadsImagesAutomatically = true
                        defaultTextEncodingName = "utf-8"
                        // Zoom is driven by the text size control, not pinch.
                        setSupportZoom(false)
                        builtInZoomControls = false
                    }

                    addJavascriptInterface(
                        ReaderBridge(
                            scrolled = viewModel::onScroll,
                            directionChanged = viewModel::onScrollDirection,
                            tapped = { zone ->
                                post {
                                    when {
                                        zone == 0 -> viewModel.toggleBars()
                                        !currentState.settings.tapToTurn -> viewModel.toggleBars()
                                        zone > 0 -> pageForward(this, viewModel)
                                        else -> pageBack(this, viewModel)
                                    }
                                }
                            },
                            swiped = { direction ->
                                post {
                                    val canChangeChapter = if (direction > 0) {
                                        currentState.canGoForward
                                    } else {
                                        currentState.canGoBack
                                    }
                                    if (canChangeChapter) pendingSwipeDirection = direction
                                }
                            },
                            linkFollowed = { index, fragment ->
                                post { viewModel.openChapter(index, 0f, fragment) }
                            },
                            sectionChanged = viewModel::onSection,
                            needNext = viewModel::requestSection,
                            ready = {
                                post {
                                    val target = currentState
                                    if (target.restoreFragment.isNotBlank()) {
                                        evaluateJavascript(
                                            "window.shelfScrollToId('${target.restoreFragment.escapeJs()}')",
                                            null,
                                        )
                                    } else if (target.restoreOffset > 0f) {
                                        evaluateJavascript(
                                            "window.shelfScrollTo(${target.restoreOffset})",
                                            null,
                                        )
                                    }
                                    val pairs = highlightPairs(
                                        currentAnnotations,
                                        listOf(target.pageIndex),
                                        viewModel::sectionStart,
                                    )
                                    val focus = target.restoreHighlight
                                    if (focus.isNotBlank()) pairs.put(JSONArray().put(target.pageIndex).put(focus))
                                    if (pairs.length() > 0) {
                                        val focusJs = if (focus.isBlank()) "null" else JSONObject.quote(focus)
                                        evaluateJavascript(
                                            "window.shelfHighlights($pairs, $focusJs)",
                                            null,
                                        )
                                    }
                                    target.restoreSearchHit?.let { hit ->
                                        evaluateJavascript("window.shelfJumpToMatch(${hit.chapter}, ${hit.offset}, ${hit.query.length})", null)
                                    }
                                    if (benchmark) postVisualStateCallback(target.revision, object : WebView.VisualStateCallback() {
                                        override fun onComplete(requestId: Long) { readyRevision = requestId }
                                    })
                                }
                            },
                        ),
                        "Shelf",
                    )
                    localController.attach(this)

                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView, url: String) { localController.install() }
                        override fun shouldInterceptRequest(
                            view: WebView,
                            request: WebResourceRequest,
                        ): WebResourceResponse? {
                            // Nothing leaves the device: anything that is not a file
                            // from inside this book is answered with an empty response.
                            if (request.isForMainFrame) return blank()
                            val requested = ReaderHtml.resourceRequest(request.url) ?: return blank()
                            val resource = viewModel.resourceFor(
                                requested.bookId,
                                requested.version,
                                requested.path,
                            )
                                ?: return blank()
                            val (bytes, mime) = resource
                            if (!mime.startsWith("image/")) return blank()
                            return WebResourceResponse(
                                mime.substringBefore(';'),
                                null,
                                200,
                                "OK",
                                mapOf(
                                    // The URL contains both the book id and file stamp,
                                    // so cached bytes cannot leak into another/updated book.
                                    "Cache-Control" to "private, max-age=86400",
                                    "X-Content-Type-Options" to "nosniff",
                                    "Content-Security-Policy" to "sandbox; default-src 'none'; style-src 'unsafe-inline'",
                                ),
                                ByteArrayInputStream(bytes),
                            )
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest,
                        ): Boolean {
                            // External links open in the browser; internal ones already
                            // came through the JavaScript bridge.
                            val scheme = request.url.scheme
                            if ((scheme == "http" || scheme == "https") && request.isForMainFrame && request.hasGesture()) {
                                if (request.url.host == "shelf.localhost") return true
                                runCatching {
                                    view.context.startActivity(
                                        android.content.Intent(
                                            android.content.Intent.ACTION_VIEW,
                                            request.url,
                                        )
                                    )
                                }
                                return true
                            }
                            return true
                        }
                    }
                    webView = this
                }
            },
            update = { web ->
                // The revision counter makes a repeat of the same chapter still reload.
                val chapterKey = bookId to state.revision
                val settingsKey = Triple(state.settings, topPadDp, bottomPadDp)
                if (web.getTag(R.id.shelf_chapter_revision) != chapterKey && state.html.isNotEmpty()) {
                    web.setTag(R.id.shelf_chapter_revision, chapterKey)
                    web.setTag(R.id.shelf_settings_key, settingsKey)
                    web.loadDataWithBaseURL(
                        ReaderHtml.ORIGIN + "/",
                        ReaderHtml.page(
                            sectionHtml = state.html,
                            settings = state.settings,
                            topInsetPx = topPadDp,
                            bottomInsetPx = bottomPadDp,
                        ),
                        "text/html",
                        "utf-8",
                        null,
                    )
                } else if (web.getTag(R.id.shelf_settings_key) != settingsKey) {
                    // Typography changed. Restyling in place keeps the reader's place
                    // on the page, which a reload would throw away.
                    web.setTag(R.id.shelf_settings_key, settingsKey)
                    web.evaluateJavascript(
                        ReaderHtml.applySettingsScript(state.settings, topPadDp, bottomPadDp),
                        null,
                    )
                }
            },
            onRelease = { it.destroy() },
        )

        if (state.loading || (!webViewReady && state.error == null)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = textColor.copy(alpha = 0.6f))
            }
        }

        state.error?.let { message ->
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(
                    message,
                    color = textColor,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }

        // ---------------------------------------------------------------- bars

        AnimatedVisibility(
            visible = state.barsVisible,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            ReaderTopBar(
                title = state.bookTitle,
                subtitle = if (state.chapterCount > 0)
                    "${state.chapterTitle} · ${state.chapterIndex + 1} of ${state.chapterCount}"
                else "",
                onSearch = { sheet = ReaderSheet.SEARCH },
                onContents = { sheet = ReaderSheet.CONTENTS },
                onBookmarks = { sheet = ReaderSheet.BOOKMARKS },
                onPreferences = { sheet = ReaderSheet.SETTINGS },
                onBack = {
                    viewModel.saveProgressNow()
                    onBack()
                },
                onBookmark = viewModel::addBookmark,
                onHighlight = {
                    webView?.evaluateJavascript("window.shelfSelection()") { result ->
                        val quote = runCatching { JSONTokener(result).nextValue() as? String }
                            .getOrNull().orEmpty().trim()
                        if (quote.isEmpty()) viewModel.addAnnotation("")
                        else pendingQuote = quote
                    }
                },
            )
        }

        AnimatedVisibility(
            visible = state.barsVisible,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            ReaderBottomBar(
                progress = state.scrollFraction,
                canGoBack = state.canGoBack,
                canGoForward = state.canGoForward,
                onPrevious = viewModel::previous,
                onNext = viewModel::next,
                onSpeak = { webView?.evaluateJavascript("if(window.stvToggleSpeech)window.stvToggleSpeech()", null) },
                onNotes = { sheet = ReaderSheet.NOTES },
                onSettings = { webView?.evaluateJavascript("if(window.stvToggleTools)window.stvToggleTools()", null) },
                onProgressChange = { fraction ->
                    webView?.evaluateJavascript("window.shelfScrollTo($fraction)", null)
                    viewModel.onScroll(fraction)
                },
                onProgressChangeFinished = viewModel::saveProgressNow,
            )
        }

        SnackbarHost(
            snackbars,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = ReaderFooterHeight),
        )
    }

    when (sheet) {
        ReaderSheet.CONTENTS -> ContentsSheet(
            toc = state.toc,
            currentChapter = state.chapterIndex,
            onDismiss = { sheet = null },
            onSelect = { entry ->
                sheet = null
                viewModel.openChapter(entry.spineIndex, 0f, entry.fragment)
            },
        )
        ReaderSheet.BOOKMARKS -> BookmarksSheet(
            bookmarks = bookmarks,
            onDismiss = { sheet = null },
            onOpen = { mark ->
                sheet = null
                viewModel.openBookmark(mark)
            },
            onDelete = viewModel::deleteBookmark,
        )
        ReaderSheet.SEARCH -> SearchSheet(
            query = state.searchQuery,
            results = state.searchResults,
            searching = state.searchingBook,
            onQueryChange = viewModel::searchBook,
            onDismiss = { sheet = null },
            onOpen = {
                sheet = null
                viewModel.openSearchResult(it)
            },
        )
        ReaderSheet.NOTES -> AnnotationsSheet(
            annotations = annotations,
            onDismiss = { sheet = null },
            onOpen = {
                sheet = null
                viewModel.openAnnotation(it)
            },
            onDelete = viewModel::deleteAnnotation,
            onExport = {
                exportNotes.launch("${state.bookTitle.ifBlank { "book" }} notes.md")
            },
        )
        ReaderSheet.SETTINGS -> ReaderSettingsSheet(
            settings = state.settings,
            onDismiss = { sheet = null },
            onChange = viewModel::updateSettings,
            onPageColors = viewModel::updatePageColors,
        )
        null -> Unit
    }

    pendingQuote?.let { quote ->
        AddAnnotationDialog(
            quote = quote,
            onDismiss = { pendingQuote = null },
            onSave = { note ->
                pendingQuote = null
                viewModel.addAnnotation(quote, note)
            },
        )
    }

    pendingSwipeDirection?.let { direction ->
        val movingForward = direction > 0
        AlertDialog(
            onDismissRequest = { pendingSwipeDirection = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    if (movingForward) "Go to the next section?" else "Go to the previous section?",
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            text = {
                Text(
                    "Confirm this swipe to avoid changing sections by accident.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingSwipeDirection = null
                    if (movingForward) viewModel.next() else viewModel.previous()
                }) {
                    Text(if (movingForward) "Next section" else "Previous section", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingSwipeDirection = null }) {
                    Text("Stay here", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
    }
}

enum class ReaderSheet { CONTENTS, BOOKMARKS, SEARCH, NOTES, SETTINGS }

// ------------------------------------------------------------------ page turn

private fun pageForward(web: WebView, viewModel: ReaderViewModel) {
    web.evaluateJavascript("window.shelfAtEnd()") { result ->
        if (result == "true") viewModel.next() else web.evaluateJavascript("window.shelfPage(1)", null)
    }
}

private fun pageBack(web: WebView, viewModel: ReaderViewModel) {
    web.evaluateJavascript("window.shelfAtStart()") { result ->
        if (result == "true") viewModel.previous() else web.evaluateJavascript("window.shelfPage(-1)", null)
    }
}

private fun String.escapeJs(): String =
    replace("\\", "\\\\")
        .replace("'", "\\'")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\u2028", "\\u2028")
        .replace("\u2029", "\\u2029")

private fun blank(): WebResourceResponse =
    WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))

/** The page talks back through this. Method names are referenced from JavaScript. */
class ReaderBridge(
    private val scrolled: (Float) -> Unit,
    private val directionChanged: (Boolean) -> Unit,
    private val tapped: (Int) -> Unit,
    private val swiped: (Int) -> Unit,
    private val linkFollowed: (Int, String) -> Unit,
    private val ready: () -> Unit,
    private val sectionChanged: (Int) -> Unit,
    private val needNext: (Int) -> Unit,
) {
    @JavascriptInterface
    fun onScroll(fraction: Double) = scrolled(fraction.toFloat())

    @JavascriptInterface
    fun onScrollDirection(scrollingDown: Boolean) = directionChanged(scrollingDown)

    @JavascriptInterface
    fun onTap(zone: Int) = tapped(zone)

    @JavascriptInterface
    fun onSwipe(direction: Int) = swiped(direction)

    @JavascriptInterface
    fun onInternalLink(index: Int, fragment: String) = linkFollowed(index, fragment)

    @JavascriptInterface
    fun onReady() = ready()

    @JavascriptInterface
    fun onSection(index: Int) = sectionChanged(index)

    @JavascriptInterface
    fun onNeedNext(index: Int) = needNext(index)
}

/** Saved highlights for the sections on the page, as `[[section, quote], …]` for the script. */
private fun highlightPairs(
    annotations: List<com.shelf.reader.data.AnnotationEntity>,
    sections: List<Int>,
    sectionStart: (Int) -> Int,
): JSONArray {
    val out = JSONArray()
    annotations.forEach { mark ->
        val section = sectionStart(mark.chapter)
        if (section in sections) out.put(JSONArray().put(section).put(mark.quote))
    }
    return out
}
