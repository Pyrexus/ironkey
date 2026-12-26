@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package ironkey

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ironkey.resources.Res
import ironkey.resources.google_sans_flex
import ironkey.resources.ic_check
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.preloadFont

val root get() = document.documentElement!!
val reduceMotion get() = root.getAttribute("data-motion") == "reduce"

enum class ThemeMode(val key: String, val label: String) {
    Light("light", "Light"),
    Dark("dark", "Dark"),
    Amoled("amoled", "AMOLED"),
    ;

    val isDark: Boolean get() = this != Light

    companion object {
        fun fromKey(value: String?): ThemeMode =
            entries.find { it.key == value } ?: Light
    }
}

private data class PaletteTokens(
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val lightSecondary: Color,
    val lightSecondaryContainer: Color,
    val lightOnSecondaryContainer: Color,
    val lightTertiary: Color,
    val lightTertiaryContainer: Color,
    val lightOnTertiaryContainer: Color,
    val lightSurface: Color,
    val lightSurfaceLow: Color,
    val lightSurfaceContainer: Color,
    val lightSurfaceHigh: Color,
    val lightSurfaceHighest: Color,
    val lightOnSurface: Color,
    val lightOnSurfaceVariant: Color,
    val lightOutline: Color,
    val lightOutlineVariant: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
    val darkSecondary: Color,
    val darkSecondaryContainer: Color,
    val darkOnSecondaryContainer: Color,
    val darkTertiary: Color,
    val darkTertiaryContainer: Color,
    val darkOnTertiaryContainer: Color,
    val darkSurface: Color,
    val darkSurfaceLowest: Color,
    val darkSurfaceLow: Color,
    val darkSurfaceContainer: Color,
    val darkSurfaceHigh: Color,
    val darkSurfaceHighest: Color,
    val darkOnSurface: Color,
    val darkOnSurfaceVariant: Color,
    val darkOutline: Color,
    val darkOutlineVariant: Color,
)

enum class Palette(val swatch: Color, private val tokens: PaletteTokens) {
    Ocean(
        swatch = Color(0xFF1A56DB),
        tokens = PaletteTokens(
            lightPrimary = Color(0xFF1A56DB), lightOnPrimary = Color(0xFFFFFFFF),
            lightPrimaryContainer = Color(0xFFDCE5FF), lightOnPrimaryContainer = Color(0xFF001947),
            lightSecondary = Color(0xFF475C85), lightSecondaryContainer = Color(0xFFD6E2FF),
            lightOnSecondaryContainer = Color(0xFF0E2144),
            lightTertiary = Color(0xFF006A6A), lightTertiaryContainer = Color(0xFFA8EFEA),
            lightOnTertiaryContainer = Color(0xFF002020),
            lightSurface = Color(0xFFF7F9FF), lightSurfaceLow = Color(0xFFF0F4FC),
            lightSurfaceContainer = Color(0xFFE9EEF9), lightSurfaceHigh = Color(0xFFE2E8F5),
            lightSurfaceHighest = Color(0xFFDADFF0),
            lightOnSurface = Color(0xFF121A2E), lightOnSurfaceVariant = Color(0xFF424B62),
            lightOutline = Color(0xFF727B94), lightOutlineVariant = Color(0xFFC2CAE0),
            darkPrimary = Color(0xFFB4C5FF), darkOnPrimary = Color(0xFF002D6F),
            darkPrimaryContainer = Color(0xFF1344A3), darkOnPrimaryContainer = Color(0xFFDCE5FF),
            darkSecondary = Color(0xFFB9C6E6), darkSecondaryContainer = Color(0xFF2E3D5E),
            darkOnSecondaryContainer = Color(0xFFDCE4FA),
            darkTertiary = Color(0xFF7CDAD3), darkTertiaryContainer = Color(0xFF004F4F),
            darkOnTertiaryContainer = Color(0xFFB3F2ED),
            darkSurface = Color(0xFF10131A), darkSurfaceLowest = Color(0xFF0B0E14),
            darkSurfaceLow = Color(0xFF171B24), darkSurfaceContainer = Color(0xFF1C202B),
            darkSurfaceHigh = Color(0xFF252A37), darkSurfaceHighest = Color(0xFF2F3544),
            darkOnSurface = Color(0xFFE4E8F4), darkOnSurfaceVariant = Color(0xFFC0C7DA),
            darkOutline = Color(0xFF8B93A8), darkOutlineVariant = Color(0xFF3E4559),
        ),
    ),
    Indigo(
        swatch = Color(0xFF3B49C6),
        tokens = PaletteTokens(
            lightPrimary = Color(0xFF3B49C6), lightOnPrimary = Color(0xFFFFFFFF),
            lightPrimaryContainer = Color(0xFFDFE1FF), lightOnPrimaryContainer = Color(0xFF081166),
            lightSecondary = Color(0xFF565A85), lightSecondaryContainer = Color(0xFFE0E1F9),
            lightOnSecondaryContainer = Color(0xFF161A42),
            lightTertiary = Color(0xFF8B3B7B), lightTertiaryContainer = Color(0xFFFFD7F2),
            lightOnTertiaryContainer = Color(0xFF36002E),
            lightSurface = Color(0xFFF8F8FF), lightSurfaceLow = Color(0xFFF2F2FD),
            lightSurfaceContainer = Color(0xFFECECF9), lightSurfaceHigh = Color(0xFFE5E5F4),
            lightSurfaceHighest = Color(0xFFDEDEF0),
            lightOnSurface = Color(0xFF16182C), lightOnSurfaceVariant = Color(0xFF454860),
            lightOutline = Color(0xFF757892), lightOutlineVariant = Color(0xFFC6C8DE),
            darkPrimary = Color(0xFFBCC2FF), darkOnPrimary = Color(0xFF16238F),
            darkPrimaryContainer = Color(0xFF2734A5), darkOnPrimaryContainer = Color(0xFFE8EAFF),
            darkSecondary = Color(0xFFC1C3E6), darkSecondaryContainer = Color(0xFF383B5E),
            darkOnSecondaryContainer = Color(0xFFE0E1FA),
            darkTertiary = Color(0xFFF3B2E4), darkTertiaryContainer = Color(0xFF6B245E),
            darkOnTertiaryContainer = Color(0xFFFFD7F2),
            darkSurface = Color(0xFF11121B), darkSurfaceLowest = Color(0xFF0B0C14),
            darkSurfaceLow = Color(0xFF181A25), darkSurfaceContainer = Color(0xFF1D202C),
            darkSurfaceHigh = Color(0xFF272A38), darkSurfaceHighest = Color(0xFF323545),
            darkOnSurface = Color(0xFFE6E6F4), darkOnSurfaceVariant = Color(0xFFC3C4DA),
            darkOutline = Color(0xFF8D8FA7), darkOutlineVariant = Color(0xFF414358),
        ),
    ),
    Violet(
        swatch = Color(0xFF6750A4),
        tokens = PaletteTokens(
            lightPrimary = Color(0xFF6750A4), lightOnPrimary = Color(0xFFFFFFFF),
            lightPrimaryContainer = Color(0xFFEADDFF), lightOnPrimaryContainer = Color(0xFF21005D),
            lightSecondary = Color(0xFF625B71), lightSecondaryContainer = Color(0xFFE8DEF8),
            lightOnSecondaryContainer = Color(0xFF1D192B),
            lightTertiary = Color(0xFF933D61), lightTertiaryContainer = Color(0xFFFFD8E5),
            lightOnTertiaryContainer = Color(0xFF3B001D),
            lightSurface = Color(0xFFFAF8FF), lightSurfaceLow = Color(0xFFF4F1FC),
            lightSurfaceContainer = Color(0xFFEEEAF7), lightSurfaceHigh = Color(0xFFE7E2F2),
            lightSurfaceHighest = Color(0xFFE0DBEC),
            lightOnSurface = Color(0xFF1C1826), lightOnSurfaceVariant = Color(0xFF494456),
            lightOutline = Color(0xFF7A7488), lightOutlineVariant = Color(0xFFCBC4D8),
            darkPrimary = Color(0xFFD0BCFF), darkOnPrimary = Color(0xFF381E72),
            darkPrimaryContainer = Color(0xFF4F378B), darkOnPrimaryContainer = Color(0xFFEADDFF),
            darkSecondary = Color(0xFFCCC2DC), darkSecondaryContainer = Color(0xFF443C54),
            darkOnSecondaryContainer = Color(0xFFE8DEF8),
            darkTertiary = Color(0xFFFFB1CE), darkTertiaryContainer = Color(0xFF722549),
            darkOnTertiaryContainer = Color(0xFFFFD8E5),
            darkSurface = Color(0xFF131119), darkSurfaceLowest = Color(0xFF0D0B12),
            darkSurfaceLow = Color(0xFF1B1822), darkSurfaceContainer = Color(0xFF201D29),
            darkSurfaceHigh = Color(0xFF2A2635), darkSurfaceHighest = Color(0xFF353142),
            darkOnSurface = Color(0xFFE8E2F1), darkOnSurfaceVariant = Color(0xFFC8C0D4),
            darkOutline = Color(0xFF928BA0), darkOutlineVariant = Color(0xFF474154),
        ),
    ),
    Rose(
        swatch = Color(0xFF9B4054),
        tokens = PaletteTokens(
            lightPrimary = Color(0xFF9B4054), lightOnPrimary = Color(0xFFFFFFFF),
            lightPrimaryContainer = Color(0xFFFFD9DF), lightOnPrimaryContainer = Color(0xFF400014),
            lightSecondary = Color(0xFF76565C), lightSecondaryContainer = Color(0xFFFFD9DF),
            lightOnSecondaryContainer = Color(0xFF2C1519),
            lightTertiary = Color(0xFF7B5700), lightTertiaryContainer = Color(0xFFFFDFA0),
            lightOnTertiaryContainer = Color(0xFF271900),
            lightSurface = Color(0xFFFFF8F8), lightSurfaceLow = Color(0xFFFDF1F3),
            lightSurfaceContainer = Color(0xFFF7EAED), lightSurfaceHigh = Color(0xFFF0E3E6),
            lightSurfaceHighest = Color(0xFFE9DBDF),
            lightOnSurface = Color(0xFF24181B), lightOnSurfaceVariant = Color(0xFF534246),
            lightOutline = Color(0xFF857276), lightOutlineVariant = Color(0xFFD7C2C6),
            darkPrimary = Color(0xFFFFB2BF), darkOnPrimary = Color(0xFF5C162A),
            darkPrimaryContainer = Color(0xFF7D2B40), darkOnPrimaryContainer = Color(0xFFFFD9DF),
            darkSecondary = Color(0xFFE4BDC3), darkSecondaryContainer = Color(0xFF53393E),
            darkOnSecondaryContainer = Color(0xFFFFD9DF),
            darkTertiary = Color(0xFFF2C263), darkTertiaryContainer = Color(0xFF5E4100),
            darkOnTertiaryContainer = Color(0xFFFFDFA0),
            darkSurface = Color(0xFF171113), darkSurfaceLowest = Color(0xFF110C0E),
            darkSurfaceLow = Color(0xFF20181A), darkSurfaceContainer = Color(0xFF251D20),
            darkSurfaceHigh = Color(0xFF302629), darkSurfaceHighest = Color(0xFF3B3034),
            darkOnSurface = Color(0xFFF1E1E4), darkOnSurfaceVariant = Color(0xFFD4C0C4),
            darkOutline = Color(0xFF9C898D), darkOutlineVariant = Color(0xFF504044),
        ),
    ),
    Jade(
        swatch = Color(0xFF006B56),
        tokens = PaletteTokens(
            lightPrimary = Color(0xFF006B56), lightOnPrimary = Color(0xFFFFFFFF),
            lightPrimaryContainer = Color(0xFFC1F0DF), lightOnPrimaryContainer = Color(0xFF002117),
            lightSecondary = Color(0xFF47645B), lightSecondaryContainer = Color(0xFFCEEAE0),
            lightOnSecondaryContainer = Color(0xFF082019),
            lightTertiary = Color(0xFF2D6089), lightTertiaryContainer = Color(0xFFCCE5FF),
            lightOnTertiaryContainer = Color(0xFF001E32),
            lightSurface = Color(0xFFF5FBF8), lightSurfaceLow = Color(0xFFEEF6F2),
            lightSurfaceContainer = Color(0xFFE7F0EC), lightSurfaceHigh = Color(0xFFDFEAE5),
            lightSurfaceHighest = Color(0xFFD7E3DD),
            lightOnSurface = Color(0xFF141E1A), lightOnSurfaceVariant = Color(0xFF3F4B46),
            lightOutline = Color(0xFF6F7C76), lightOutlineVariant = Color(0xFFBECBC5),
            darkPrimary = Color(0xFF75DDBE), darkOnPrimary = Color(0xFF00382B),
            darkPrimaryContainer = Color(0xFF00513F), darkOnPrimaryContainer = Color(0xFFB2F0D7),
            darkSecondary = Color(0xFFB0CCC2), darkSecondaryContainer = Color(0xFF2C443D),
            darkOnSecondaryContainer = Color(0xFFCEEAE0),
            darkTertiary = Color(0xFF9BCCF6), darkTertiaryContainer = Color(0xFF14476D),
            darkOnTertiaryContainer = Color(0xFFCCE5FF),
            darkSurface = Color(0xFF0F1513), darkSurfaceLowest = Color(0xFF090F0D),
            darkSurfaceLow = Color(0xFF161D1A), darkSurfaceContainer = Color(0xFF1B2320),
            darkSurfaceHigh = Color(0xFF242D29), darkSurfaceHighest = Color(0xFF2E3834),
            darkOnSurface = Color(0xFFDFE8E4), darkOnSurfaceVariant = Color(0xFFBDCAC4),
            darkOutline = Color(0xFF87948F), darkOutlineVariant = Color(0xFF3D4944),
        ),
    ),
    Teal(
        swatch = Color(0xFF006874),
        tokens = PaletteTokens(
            lightPrimary = Color(0xFF006874), lightOnPrimary = Color(0xFFFFFFFF),
            lightPrimaryContainer = Color(0xFF9EEFFD), lightOnPrimaryContainer = Color(0xFF001F24),
            lightSecondary = Color(0xFF476268), lightSecondaryContainer = Color(0xFFCDE7ED),
            lightOnSecondaryContainer = Color(0xFF061F24),
            lightTertiary = Color(0xFF53599A), lightTertiaryContainer = Color(0xFFE0E0FF),
            lightOnTertiaryContainer = Color(0xFF10154B),
            lightSurface = Color(0xFFF5FAFC), lightSurfaceLow = Color(0xFFEDF5F7),
            lightSurfaceContainer = Color(0xFFE6EFF2), lightSurfaceHigh = Color(0xFFDEE9EC),
            lightSurfaceHighest = Color(0xFFD6E2E6),
            lightOnSurface = Color(0xFF131D20), lightOnSurfaceVariant = Color(0xFF3E4A4E),
            lightOutline = Color(0xFF6E7B7F), lightOutlineVariant = Color(0xFFBCC9CD),
            darkPrimary = Color(0xFF4DD8E7), darkOnPrimary = Color(0xFF00363C),
            darkPrimaryContainer = Color(0xFF00515B), darkOnPrimaryContainer = Color(0xFFA8EFF5),
            darkSecondary = Color(0xFFB0CBD1), darkSecondaryContainer = Color(0xFF2D454B),
            darkOnSecondaryContainer = Color(0xFFCDE7ED),
            darkTertiary = Color(0xFFBCC2FF), darkTertiaryContainer = Color(0xFF3A417D),
            darkOnTertiaryContainer = Color(0xFFE0E0FF),
            darkSurface = Color(0xFF0E1416), darkSurfaceLowest = Color(0xFF090F10),
            darkSurfaceLow = Color(0xFF151C1E), darkSurfaceContainer = Color(0xFF1A2225),
            darkSurfaceHigh = Color(0xFF232C2F), darkSurfaceHighest = Color(0xFF2D373B),
            darkOnSurface = Color(0xFFDEE7EA), darkOnSurfaceVariant = Color(0xFFBCC9CD),
            darkOutline = Color(0xFF879498), darkOutlineVariant = Color(0xFF3C494D),
        ),
    ),
    Amber(
        swatch = Color(0xFF8C5A00),
        tokens = PaletteTokens(
            lightPrimary = Color(0xFF8C5A00), lightOnPrimary = Color(0xFFFFFFFF),
            lightPrimaryContainer = Color(0xFFFFDFAA), lightOnPrimaryContainer = Color(0xFF2C1900),
            lightSecondary = Color(0xFF6F5B3D), lightSecondaryContainer = Color(0xFFFCE0B9),
            lightOnSecondaryContainer = Color(0xFF261904),
            lightTertiary = Color(0xFF3F6644), lightTertiaryContainer = Color(0xFFC2ECC3),
            lightOnTertiaryContainer = Color(0xFF002109),
            lightSurface = Color(0xFFFFF9F2), lightSurfaceLow = Color(0xFFFCF3E8),
            lightSurfaceContainer = Color(0xFFF6ECDF), lightSurfaceHigh = Color(0xFFEFE4D6),
            lightSurfaceHighest = Color(0xFFE8DCcd),
            lightOnSurface = Color(0xFF221B11), lightOnSurfaceVariant = Color(0xFF514536),
            lightOutline = Color(0xFF827563), lightOutlineVariant = Color(0xFFD5C5B0),
            darkPrimary = Color(0xFFFFBE55), darkOnPrimary = Color(0xFF492C00),
            darkPrimaryContainer = Color(0xFF6A4300), darkOnPrimaryContainer = Color(0xFFFFDFAA),
            darkSecondary = Color(0xFFDFC49E), darkSecondaryContainer = Color(0xFF513F25),
            darkOnSecondaryContainer = Color(0xFFFCE0B9),
            darkTertiary = Color(0xFFA7D0A8), darkTertiaryContainer = Color(0xFF274E2E),
            darkOnTertiaryContainer = Color(0xFFC2ECC3),
            darkSurface = Color(0xFF17130D), darkSurfaceLowest = Color(0xFF110D08),
            darkSurfaceLow = Color(0xFF1F1A13), darkSurfaceContainer = Color(0xFF251F17),
            darkSurfaceHigh = Color(0xFF302920), darkSurfaceHighest = Color(0xFF3B3328),
            darkOnSurface = Color(0xFFEEE3D5), darkOnSurfaceVariant = Color(0xFFD2C4B1),
            darkOutline = Color(0xFF9B8E7C), darkOutlineVariant = Color(0xFF4E4335),
        ),
    ),
    ;

    fun scheme(mode: ThemeMode): ColorScheme {
        val t = tokens
        val base = if (mode.isDark) {
            darkColorScheme(
                primary = t.darkPrimary,
                onPrimary = t.darkOnPrimary,
                primaryContainer = t.darkPrimaryContainer,
                onPrimaryContainer = t.darkOnPrimaryContainer,
                secondary = t.darkSecondary,
                onSecondary = t.darkSurfaceLowest,
                secondaryContainer = t.darkSecondaryContainer,
                onSecondaryContainer = t.darkOnSecondaryContainer,
                tertiary = t.darkTertiary,
                onTertiary = t.darkSurfaceLowest,
                tertiaryContainer = t.darkTertiaryContainer,
                onTertiaryContainer = t.darkOnTertiaryContainer,
                background = t.darkSurface,
                onBackground = t.darkOnSurface,
                surface = t.darkSurface,
                onSurface = t.darkOnSurface,
                surfaceVariant = t.darkSurfaceHighest,
                onSurfaceVariant = t.darkOnSurfaceVariant,
                surfaceContainerLowest = t.darkSurfaceLowest,
                surfaceContainerLow = t.darkSurfaceLow,
                surfaceContainer = t.darkSurfaceContainer,
                surfaceContainerHigh = t.darkSurfaceHigh,
                surfaceContainerHighest = t.darkSurfaceHighest,
                outline = t.darkOutline,
                outlineVariant = t.darkOutlineVariant,
                error = Color(0xFFFFB4AB),
                onError = Color(0xFF690005),
                errorContainer = Color(0xFF93000A),
                onErrorContainer = Color(0xFFFFDAD6),
            )
        } else {
            expressiveLightColorScheme().copy(
                primary = t.lightPrimary,
                onPrimary = t.lightOnPrimary,
                primaryContainer = t.lightPrimaryContainer,
                onPrimaryContainer = t.lightOnPrimaryContainer,
                secondary = t.lightSecondary,
                onSecondary = Color.White,
                secondaryContainer = t.lightSecondaryContainer,
                onSecondaryContainer = t.lightOnSecondaryContainer,
                tertiary = t.lightTertiary,
                onTertiary = Color.White,
                tertiaryContainer = t.lightTertiaryContainer,
                onTertiaryContainer = t.lightOnTertiaryContainer,
                background = t.lightSurface,
                onBackground = t.lightOnSurface,
                surface = t.lightSurface,
                onSurface = t.lightOnSurface,
                surfaceVariant = t.lightSurfaceHighest,
                onSurfaceVariant = t.lightOnSurfaceVariant,
                surfaceContainerLowest = Color.White,
                surfaceContainerLow = t.lightSurfaceLow,
                surfaceContainer = t.lightSurfaceContainer,
                surfaceContainerHigh = t.lightSurfaceHigh,
                surfaceContainerHighest = t.lightSurfaceHighest,
                outline = t.lightOutline,
                outlineVariant = t.lightOutlineVariant,
                error = Color(0xFFBA1A1A),
                onError = Color.White,
                errorContainer = Color(0xFFFFDAD6),
                onErrorContainer = Color(0xFF410002),
            )
        }
        return if (mode == ThemeMode.Amoled) {
            base.copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF0A0B10),
                surfaceContainer = Color(0xFF121319),
                surfaceContainerHigh = Color(0xFF1A1C23),
                surfaceContainerHighest = Color(0xFF23262E),
                outlineVariant = Color(0xFF2C2F39),
            )
        } else {
            base
        }
    }
}

class Appearance {
    var palette by mutableStateOf(
        Palette.entries.find { it.name == root.getAttribute("data-palette") } ?: Palette.Ocean,
    )
    var mode by mutableStateOf(ThemeMode.fromKey(root.getAttribute("data-mode")))
    val dark: Boolean get() = mode.isDark
    fun toggleDark() {
        mode = if (mode.isDark) ThemeMode.Light else ThemeMode.Dark
    }
}

val appearance = staticCompositionLocalOf { Appearance() }
val colors: ColorScheme @Composable get() = MaterialTheme.colorScheme

val IronShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    largeIncreased = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
    extraLargeIncreased = RoundedCornerShape(36.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

@Composable
private fun ColorScheme.animated(): ColorScheme {
    val spec = remember { if (reduceMotion) snap() else tween<Color>(380) }

    @Composable
    fun Color.fade(): Color = animateColorAsState(this, spec).value

    return copy(
        primary = primary.fade(),
        onPrimary = onPrimary.fade(),
        primaryContainer = primaryContainer.fade(),
        onPrimaryContainer = onPrimaryContainer.fade(),
        secondary = secondary.fade(),
        onSecondary = onSecondary.fade(),
        secondaryContainer = secondaryContainer.fade(),
        onSecondaryContainer = onSecondaryContainer.fade(),
        tertiary = tertiary.fade(),
        onTertiary = onTertiary.fade(),
        tertiaryContainer = tertiaryContainer.fade(),
        onTertiaryContainer = onTertiaryContainer.fade(),
        background = background.fade(),
        onBackground = onBackground.fade(),
        surface = surface.fade(),
        onSurface = onSurface.fade(),
        surfaceVariant = surfaceVariant.fade(),
        onSurfaceVariant = onSurfaceVariant.fade(),
        surfaceContainerLowest = surfaceContainerLowest.fade(),
        surfaceContainerLow = surfaceContainerLow.fade(),
        surfaceContainer = surfaceContainer.fade(),
        surfaceContainerHigh = surfaceContainerHigh.fade(),
        surfaceContainerHighest = surfaceContainerHighest.fade(),
        outline = outline.fade(),
        outlineVariant = outlineVariant.fade(),
        error = error.fade(),
        errorContainer = errorContainer.fade(),
        onErrorContainer = onErrorContainer.fade(),
    )
}

@Composable
fun IronTheme(content: @Composable () -> Unit) {
    val regular by preloadFont(Res.font.google_sans_flex)
    val medium by preloadFont(Res.font.google_sans_flex, FontWeight.Medium)
    val semibold by preloadFont(Res.font.google_sans_flex, FontWeight.SemiBold)
    val bold by preloadFont(Res.font.google_sans_flex, FontWeight.Bold)
    val heavy by preloadFont(Res.font.google_sans_flex, FontWeight.ExtraBold)
    val fonts = remember(regular, medium, semibold, bold, heavy) {
        listOfNotNull(regular, medium, semibold, bold, heavy).takeIf { it.size == 5 }?.let { FontFamily(it) }
    } ?: return

    val typography = remember(fonts) {
        fun t(size: Int, weight: FontWeight, lineHeight: Int = size + 6, letterSpacing: Float = 0f) = TextStyle(
            fontFamily = fonts,
            fontSize = size.sp,
            lineHeight = lineHeight.sp,
            fontWeight = weight,
            letterSpacing = letterSpacing.sp,
        )
        Typography(
            displayLarge = t(56, FontWeight.ExtraBold, 60, -2.4f),
            displayMedium = t(44, FontWeight.ExtraBold, 48, -1.8f),
            displaySmall = t(36, FontWeight.Bold, 40, -1.2f),
            headlineLarge = t(32, FontWeight.ExtraBold, 36, -1.0f),
            headlineMedium = t(26, FontWeight.Bold, 32, -0.6f),
            headlineSmall = t(22, FontWeight.Bold, 28, -0.4f),
            titleLarge = t(21, FontWeight.Bold, 27, -0.3f),
            titleMedium = t(17, FontWeight.SemiBold, 23, -0.1f),
            titleSmall = t(15, FontWeight.SemiBold, 20),
            bodyLarge = t(16, FontWeight.Normal, 25),
            bodyMedium = t(14, FontWeight.Normal, 21),
            bodySmall = t(12, FontWeight.Normal, 17),
            labelLarge = t(14, FontWeight.SemiBold, 18, 0.1f),
            labelMedium = t(12, FontWeight.SemiBold, 16, 0.2f),
            labelSmall = t(11, FontWeight.Medium, 14, 0.2f),
        )
    }

    val prefs = remember { Appearance() }
    LaunchedEffect(prefs.palette, prefs.mode) {
        root.setAttribute("data-mode", prefs.mode.key)
        root.setAttribute("data-palette", prefs.palette.name)
        runCatching {
            window.localStorage.setItem("ironkey-color-scheme", prefs.mode.key)
            window.localStorage.setItem("ironkey-palette", prefs.palette.name)
        }
    }

    val animatedScheme = remember(prefs.palette, prefs.mode) {
        prefs.palette.scheme(prefs.mode)
    }.animated()

    CompositionLocalProvider(appearance provides prefs) {
        MaterialExpressiveTheme(
            colorScheme = animatedScheme,
            typography = typography,
            shapes = IronShapes,
            motionScheme = MotionScheme.expressive(),
        ) {
            CompositionLocalProvider(LocalContentColor provides animatedScheme.onSurface, content = content)
        }
    }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        root.classList.add("ready")
    }
}

@Composable
fun Symbol(
    resource: DrawableResource,
    size: Int = 22,
    description: String? = null,
    tint: Color = LocalContentColor.current,
    modifier: Modifier = Modifier,
) {
    Icon(
        painter = painterResource(resource),
        contentDescription = description,
        tint = tint,
        modifier = modifier.size(size.dp),
    )
}

@Composable
fun ShapedBadge(
    shape: Shape = MaterialShapes.Cookie9Sided.toShape(),
    containerColor: Color = colors.primaryContainer,
    contentColor: Color = colors.onPrimaryContainer,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.size(size),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
fun ShapedIcon(
    resource: DrawableResource,
    shape: Shape = MaterialShapes.Cookie9Sided.toShape(),
    containerColor: Color = colors.primaryContainer,
    contentColor: Color = colors.onPrimaryContainer,
    size: Dp = 48.dp,
    iconSize: Int = (size.value * 0.48f).toInt(),
    modifier: Modifier = Modifier,
) {
    ShapedBadge(shape, containerColor, contentColor, size, modifier) {
        Symbol(resource, iconSize, tint = contentColor)
    }
}

@Composable
fun Swatches(compact: Boolean = false, showBorder: Boolean = false) {
    val prefs = appearance.current
    val cookie = MaterialShapes.Cookie9Sided.toShape()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 0.dp else 2.dp),
    ) {
        for (palette in Palette.entries) {
            val selected = palette == prefs.palette
            IconToggleButton(
                checked = selected,
                onCheckedChange = { prefs.palette = palette },
                modifier = Modifier.size(if (compact) 38.dp else 44.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(if (selected) (if (compact) 32.dp else 36.dp) else (if (compact) 22.dp else 26.dp))
                        .background(palette.swatch, if (selected) cookie else CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Symbol(Res.drawable.ic_check, if (compact) 16 else 18, palette.name, tint = Color.White)
                    } else if (showBorder) {
                        Box(
                            Modifier.size(0.dp),
                        )
                    } else {
                        Icon(
                            painterResource(Res.drawable.ic_check),
                            contentDescription = palette.name,
                            tint = Color.Transparent,
                            modifier = Modifier.size(1.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModeSegmentedToggle(compact: Boolean = false, modifier: Modifier = Modifier) {
    val prefs = appearance.current
    val modes = ThemeMode.entries
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        modes.forEachIndexed { index, mode ->
            val selected = prefs.mode == mode
            ToggleButton(
                checked = selected,
                onCheckedChange = { prefs.mode = mode },
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    modes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.colors(
                    containerColor = colors.surfaceContainerHighest,
                    contentColor = colors.onSurface,
                    checkedContainerColor = colors.primary,
                    checkedContentColor = colors.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = if (compact) 10.dp else 16.dp, vertical = 0.dp),
                modifier = Modifier.height(if (compact) 36.dp else 42.dp).weight(1f),
            ) {
                Text(
                    text = mode.label,
                    maxLines = 1,
                    softWrap = false,
                    style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
fun Action(
    label: String,
    icon: DrawableResource? = null,
    tonal: Boolean = false,
    outlined: Boolean = false,
    height: Dp = 54.dp,
    modifier: Modifier = Modifier,
    click: () -> Unit,
) {
    val content: @Composable RowScope.() -> Unit = {
        if (icon != null) {
            Symbol(icon, 21)
            Spacer(Modifier.width(8.dp))
        }
        Text(label, maxLines = 1, softWrap = false, style = MaterialTheme.typography.labelLarge)
    }
    val mod = modifier.height(height)
    val padding = PaddingValues(horizontal = 22.dp)
    when {
        outlined -> OutlinedButton(
            onClick = click,
            shapes = ButtonDefaults.shapes(),
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = mod,
            contentPadding = padding,
            content = content,
        )
        tonal -> FilledTonalButton(
            onClick = click,
            shapes = ButtonDefaults.shapes(),
            modifier = mod,
            contentPadding = padding,
            content = content,
        )
        else -> Button(
            onClick = click,
            shapes = ButtonDefaults.shapes(),
            modifier = mod,
            contentPadding = padding,
            content = content,
        )
    }
}

@Composable
fun PillTag(
    label: String,
    icon: DrawableResource? = null,
    containerColor: Color = colors.secondaryContainer,
    contentColor: Color = colors.onSecondaryContainer,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (icon != null) Symbol(icon, 16, tint = contentColor)
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
        }
    }
}
