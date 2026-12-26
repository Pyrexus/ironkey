package com.ironkey.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.ironkey.app.data.prefs.AppSettings
import com.ironkey.app.ui.theme.seededColorScheme
import com.ironkey.app.ui.theme.toAmoled
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class ThemeContrastTest {

    @Test
    fun defaultsToOceanWithoutWallpaperColors() {
        val defaults = AppSettings()
        assertFalse(defaults.dynamicColor)
        assertEquals("blue", defaults.themeSeed)
    }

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
            val amoled = dark.toAmoled()

            listOf("light" to light, "dark" to dark, "amoled" to amoled).forEach { (mode, scheme) ->
                assertAa("$seed/$mode primary on surface", scheme.primary, scheme.surface)
                assertAa("$seed/$mode primary on card", scheme.primary, scheme.surfaceContainer)
                assertAa("$seed/$mode onPrimary on primary", scheme.onPrimary, scheme.primary)
                assertAa(
                    "$seed/$mode onPrimaryContainer on primaryContainer",
                    scheme.onPrimaryContainer,
                    scheme.primaryContainer,
                )
                assertAa("$seed/$mode onSecondary on secondary", scheme.onSecondary, scheme.secondary)
                assertAa(
                    "$seed/$mode onSecondaryContainer on secondaryContainer",
                    scheme.onSecondaryContainer,
                    scheme.secondaryContainer,
                )
                assertAa("$seed/$mode onTertiary on tertiary", scheme.onTertiary, scheme.tertiary)
                assertAa(
                    "$seed/$mode onTertiaryContainer on tertiaryContainer",
                    scheme.onTertiaryContainer,
                    scheme.tertiaryContainer,
                )
                assertAa("$seed/$mode onSurface on surface", scheme.onSurface, scheme.surface)
                assertAa("$seed/$mode onSurface on card", scheme.onSurface, scheme.surfaceContainer)
                assertAa(
                    "$seed/$mode onSurfaceVariant on card",
                    scheme.onSurfaceVariant,
                    scheme.surfaceContainer,
                )
            }
        }
    }

    @Test
    fun seededPalettesHaveDistinctAccentRoles() {
        for (seed in seeds) {
            for (dark in listOf(false, true)) {
                val scheme = seededColorScheme(dark = dark, seed = seed)
                val accents = setOf(scheme.primaryContainer, scheme.secondaryContainer, scheme.tertiaryContainer)
                assertEquals("$seed/dark=$dark accent containers", 3, accents.size)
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
