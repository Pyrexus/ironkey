package com.ironkey.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.ironkey.app.ui.theme.seededColorScheme
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class ThemeContrastTest {

    private val seeds = listOf(
        "blue",
        "indigo",
        "violet",
        "plum",
        "rose",
        "coral",
        "amber",
        "olive",
        "jade",
        "teal",
        "cyan",
        "slate",
    )

    @Test
    fun allThemeSeedsMeetWcagAaContrastInLightDarkAndAmoled() {
        for (seed in seeds) {
            val light = seededColorScheme(dark = false, seed = seed)
            val dark = seededColorScheme(dark = true, seed = seed)
            val amoled = dark.copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF0B0C10),
                surfaceContainer = Color(0xFF121318),
                surfaceContainerHigh = Color(0xFF1A1B21),
                surfaceContainerHighest = Color(0xFF23252C),
            )

            listOf("light" to light, "dark" to dark, "amoled" to amoled).forEach { (mode, scheme) ->
                assertAa("$seed/$mode primary on surface", scheme.primary, scheme.surface)
                assertAa("$seed/$mode primary on card", scheme.primary, scheme.surfaceContainerLow)
                assertAa("$seed/$mode onPrimary on primary", scheme.onPrimary, scheme.primary)
                assertAa(
                    "$seed/$mode onPrimaryContainer on primaryContainer",
                    scheme.onPrimaryContainer,
                    scheme.primaryContainer,
                )
                assertAa("$seed/$mode onSurface on surface", scheme.onSurface, scheme.surface)
                assertAa("$seed/$mode onSurface on card", scheme.onSurface, scheme.surfaceContainerLow)
                assertAa(
                    "$seed/$mode onSurfaceVariant on card",
                    scheme.onSurfaceVariant,
                    scheme.surfaceContainerLow,
                )
            }
        }
    }

    private fun assertAa(label: String, fg: Color, bg: Color) {
        val ratio = contrastRatio(fg, bg)
        assertTrue("$label contrast $ratio < 4.5", ratio >= 4.5)
    }

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = fg.luminance().toDouble()
        val l2 = bg.luminance().toDouble()
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }
}
