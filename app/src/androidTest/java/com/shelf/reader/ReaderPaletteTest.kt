package com.shelf.reader

import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.shelf.reader.data.ReaderSettings
import com.shelf.reader.ui.reader.ReaderPalette
import com.shelf.reader.ui.reader.withPageColors
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReaderPaletteTest {
    @Test fun savedPageOverridesLibraryColorsAndEmptyAppearanceUsesReaderDefaults() {
        val defaults = ReaderSettings().withPageColors(JSONObject())
        assertEquals("#1b1b1b", defaults.background)
        assertEquals("#d4d4d4", defaults.foreground)
        val library = ReaderSettings(background = "#F6EFDC", foreground = "#1F1F1F")
        assertEquals(library, library.withPageColors(JSONObject()))
        val saved = JSONObject().put("background", "#002B36").put("foreground", "#D8D4CC")
        val palette = ReaderPalette(library.withPageColors(saved))
        val scheme = palette.colorScheme()
        assertEquals(Color(0xFF002B36), scheme.surface)
        assertEquals(Color(0xFFD8D4CC), scheme.onSurface)
        assertEquals("#d8d4cc", palette.webControls().getString("ink"))
        assertEquals("dark", palette.webControls().getString("scheme"))
    }

    @Test fun controlsStayReadableEvenWhenPageAndTextHaveTheSameColor() {
        for (hex in ReaderSettings.PAGE_COLORS + listOf("#000000", "#757575", "#767676", "#777777", "#d8ccb4")) {
            val page = Color(AndroidColor.parseColor(hex))
            val palette = ReaderPalette(page, page)
            val scheme = palette.colorScheme()
            assertEquals(page, scheme.surface)
            val web = palette.webControls()
            assertEquals(scheme.onSurface, Color(AndroidColor.parseColor(web.getString("ink"))))
            assertEquals(scheme.surfaceVariant, Color(AndroidColor.parseColor(web.getString("raised"))))
            for (bg in listOf(page, scheme.surfaceVariant)) {
                for (fg in listOf(scheme.onSurface, scheme.onSurfaceVariant, scheme.primary)) {
                    val a = bg.luminance()
                    val b = fg.luminance()
                    assertTrue(hex, (maxOf(a, b) + .05f) / (minOf(a, b) + .05f) >= 4.5f)
                }
            }
        }
    }
}
