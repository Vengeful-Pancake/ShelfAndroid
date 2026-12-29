package com.shelf.reader.ui.reader

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.shelf.reader.data.ReaderSettings
import org.json.JSONObject

// The in-page appearance picker takes precedence over the library defaults.
// Resolve this before loading the HTML so even the first frame matches the book.
internal fun ReaderSettings.withPageColors(saved: JSONObject): ReaderSettings {
    val defaultPage = background == ReaderSettings().background
    return copy(
        background = saved.optString("background", if (defaultPage) "#1b1b1b" else background),
        foreground = saved.optString("foreground", if (defaultPage) "#d4d4d4" else foreground),
    )
}

internal class ReaderPalette(val page: Color, text: Color) {
    constructor(settings: ReaderSettings) : this(
        Color(android.graphics.Color.parseColor(settings.background)),
        Color(android.graphics.Color.parseColor(settings.foreground)),
    )

    private val light = page.luminance() > .179f
    private val contrast = if (light) Color.Black else Color.White

    // Keep the reader's text colour when legible. Custom pairs can have almost
    // no contrast, so controls must remain usable even then.
    private fun contrastRatio(background: Color, candidate: Color): Float {
        val a = background.luminance()
        val b = candidate.luminance()
        return (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
    }

    private fun readable(candidate: Color, fallback: Color) =
        if (contrastRatio(page, candidate) >= 4.5f) candidate else fallback

    private val ink = readable(text, contrast)
    private val muted = readable(ink.copy(alpha = .78f).compositeOver(page), ink)
    private val accent = readable(if (light) Color(0xFF92345B) else Color(0xFFE9A6C1), ink)
    private val outline = ink.copy(alpha = .24f).compositeOver(page)
    private val raised = contrast.copy(alpha = .09f).compositeOver(page).takeIf { background ->
        listOf(ink, muted, accent).all { contrastRatio(background, it) >= 4.5f }
    } ?: page

    fun colorScheme(): ColorScheme {
        val base = if (light) lightColorScheme() else darkColorScheme()
        return base.copy(
            background = page, onBackground = ink,
            surface = page, onSurface = ink, surfaceTint = Color.Transparent,
            surfaceVariant = raised, onSurfaceVariant = muted,
            surfaceContainer = page, surfaceContainerHigh = raised, surfaceContainerHighest = raised,
            primary = accent, onPrimary = page,
            outline = outline, outlineVariant = outline,
        )
    }

    // Keep the WebView controls on the same palette as Compose.
    fun webControls(): JSONObject = JSONObject()
        .put("ink", ink.hex()).put("muted", muted.hex()).put("raised", raised.hex())
        .put("line", outline.hex()).put("accent", accent.hex())
        .put("scheme", if (light) "light" else "dark")

    private fun Color.hex() = "#" + (toArgb() and 0xffffff).toString(16).padStart(6, '0')
}
