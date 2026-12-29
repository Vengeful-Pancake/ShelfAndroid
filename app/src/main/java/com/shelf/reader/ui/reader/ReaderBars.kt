package com.shelf.reader.ui.reader

import android.widget.TextClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Toc
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.BorderColor
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlin.math.roundToInt

internal val ReaderHeaderHeight = 72.dp
internal val ReaderFooterHeight = 80.dp

@Composable
internal fun ReaderTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onContents: () -> Unit,
    onBookmarks: () -> Unit,
    onBookmark: () -> Unit,
    onHighlight: () -> Unit,
    onPreferences: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surface, contentColor = colors.onSurface, shadowElevation = 4.dp) {
        Column(
            Modifier.fillMaxWidth().statusBarsPadding()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .heightIn(min = ReaderHeaderHeight)
                .padding(horizontal = 4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Back to the library", Modifier.size(30.dp))
                }
                Box(
                    Modifier.weight(1f).heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = onSearch)
                        .semantics { contentDescription = "Search this book" },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        Modifier.fillMaxWidth().background(colors.surfaceVariant, CircleShape)
                            .heightIn(min = 34.dp).padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Outlined.Search, null, Modifier.size(18.dp), tint = colors.onSurfaceVariant)
                        Text(
                            title.ifBlank { "Search this book" },
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Box {
                    var expanded by remember { mutableStateOf(false) }
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Filled.MoreVert, "Reader menu")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        containerColor = colors.surface,
                    ) {
                        @Composable
                        fun Action(icon: ImageVector, label: String, action: () -> Unit) {
                            DropdownMenuItem(
                                text = { Text(label, color = colors.onSurface) },
                                leadingIcon = { Icon(icon, null, tint = colors.onSurfaceVariant) },
                                onClick = { expanded = false; action() },
                            )
                        }
                        Action(Icons.AutoMirrored.Outlined.Toc, "Contents", onContents)
                        Action(Icons.Outlined.BookmarkAdd, "Save my place here", onBookmark)
                        Action(Icons.Outlined.Bookmarks, "Bookmarks", onBookmarks)
                        Action(Icons.Outlined.BorderColor, "Highlight selected text", onHighlight)
                        HorizontalDivider(color = colors.onSurface.copy(alpha = .12f))
                        Action(Icons.Outlined.Tune, "Reader preferences", onPreferences)
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    subtitle, modifier = Modifier.weight(1f), color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                AndroidView(
                    factory = { context -> TextClock(context).apply { textSize = 12f } },
                    update = { it.setTextColor(colors.onSurfaceVariant.toArgb()) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReaderBottomBar(
    progress: Float,
    canGoBack: Boolean,
    canGoForward: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onNotes: () -> Unit,
    onSpeak: () -> Unit,
    onSettings: () -> Unit,
    onProgressChange: (Float) -> Unit,
    onProgressChangeFinished: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surface, contentColor = colors.onSurface, shadowElevation = 4.dp) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .height(ReaderFooterHeight),
        ) {
            Row(
                Modifier.fillMaxWidth().height(32.dp).padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Slider(
                    value = progress.coerceIn(0f, 1f),
                    onValueChange = onProgressChange,
                    onValueChangeFinished = onProgressChangeFinished,
                    modifier = Modifier.weight(1f).semantics { contentDescription = "Section progress" },
                    thumb = { Box(Modifier.size(14.dp).background(colors.onSurface, CircleShape)) },
                    track = { slider ->
                        Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(colors.onSurface.copy(alpha = .2f))) {
                            Box(Modifier.fillMaxHeight().fillMaxWidth(slider.value).background(colors.onSurface))
                        }
                    },
                )
                Text(
                    "${(progress * 100).roundToInt()}%", color = colors.onSurfaceVariant,
                    modifier = Modifier.widthIn(min = 36.dp), textAlign = TextAlign.End,
                    style = MaterialTheme.typography.labelMedium, maxLines = 1,
                )
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                @Composable
                fun ReaderAction(icon: ImageVector, label: String, action: () -> Unit, enabled: Boolean = true, size: Int = 22) {
                    Box(
                        Modifier.weight(1f).fillMaxHeight()
                            .clickable(enabled = enabled, role = Role.Button, onClick = action),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            icon, label,
                            Modifier.size(size.dp),
                            tint = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = .3f),
                        )
                    }
                }
                ReaderAction(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous section", onPrevious, canGoBack, 30)
                ReaderAction(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next section", onNext, canGoForward, 30)
                ReaderAction(Icons.Filled.ChatBubble, "Highlights and notes", onNotes)
                ReaderAction(Icons.Filled.Headphones, "Read aloud", onSpeak)
                ReaderAction(Icons.Filled.Settings, "Reading settings", onSettings)
            }
        }
    }
}
