package com.ironkey.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.ironkey.app.R
import com.ironkey.app.data.prefs.ThemeMode
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val ROUNDED = 100f

/**
 * Google Sans Flex with the optical size matched to where the style is used. [roundness] drives the
 * font's ROND axis, which gives headings and codes their softer expressive terminals.
 */
@OptIn(ExperimentalTextApi::class)
private fun googleSansFlex(opticalSize: TextUnit, roundness: Float = 0f): FontFamily = FontFamily(
    listOf(
        FontWeight.Normal,
        FontWeight.Medium,
        FontWeight.SemiBold,
        FontWeight.Bold,
        FontWeight.ExtraBold,
    ).map { weight ->
        Font(
            R.font.google_sans_flex,
            weight = weight,
            variationSettings = FontVariation.Settings(
                weight,
                FontStyle.Normal,
                FontVariation.opticalSizing(opticalSize),
                FontVariation.Setting("ROND", roundness),
            ),
        )
    },
)

private val FlexText = googleSansFlex(opticalSize = 14.sp)
private val FlexTitle = googleSansFlex(opticalSize = 20.sp, roundness = ROUNDED)
private val FlexDisplay = googleSansFlex(opticalSize = 36.sp, roundness = ROUNDED)

internal fun ColorScheme.toAmoled(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0B0C10),
    surfaceContainer = Color(0xFF121318),
    surfaceContainerHigh = Color(0xFF1A1B21),
    surfaceContainerHighest = Color(0xFF23252C),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val IronKeyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    largeIncreased = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
    extraLargeIncreased = RoundedCornerShape(36.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

private fun TextStyle.flex(family: FontFamily, weight: FontWeight) = copy(fontFamily = family, fontWeight = weight)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val IronKeyTypography = Typography().run {
    copy(
        displayLarge = displayLarge.flex(FlexDisplay, FontWeight.SemiBold),
        displayMedium = displayMedium.flex(FlexDisplay, FontWeight.SemiBold),
        displaySmall = displaySmall.flex(FlexDisplay, FontWeight.SemiBold),
        headlineLarge = headlineLarge.flex(FlexDisplay, FontWeight.Bold),
        headlineMedium = headlineMedium.flex(FlexDisplay, FontWeight.Bold),
        headlineSmall = headlineSmall.flex(FlexDisplay, FontWeight.Bold),
        titleLarge = titleLarge.flex(FlexTitle, FontWeight.Bold),
        titleMedium = titleMedium.flex(FlexTitle, FontWeight.SemiBold),
        titleSmall = titleSmall.flex(FlexTitle, FontWeight.SemiBold),
        bodyLarge = bodyLarge.flex(FlexText, FontWeight.Normal),
        bodyMedium = bodyMedium.flex(FlexText, FontWeight.Normal),
        bodySmall = bodySmall.flex(FlexText, FontWeight.Normal),
        labelLarge = labelLarge.flex(FlexText, FontWeight.Medium),
        labelMedium = labelMedium.flex(FlexText, FontWeight.Medium),
        labelSmall = labelSmall.flex(FlexText, FontWeight.Medium),
        displayLargeEmphasized = displayLargeEmphasized.flex(FlexDisplay, FontWeight.Bold),
        displayMediumEmphasized = displayMediumEmphasized.flex(FlexDisplay, FontWeight.Bold),
        displaySmallEmphasized = displaySmallEmphasized.flex(FlexDisplay, FontWeight.Bold),
        headlineLargeEmphasized = headlineLargeEmphasized.flex(FlexDisplay, FontWeight.ExtraBold),
        headlineMediumEmphasized = headlineMediumEmphasized.flex(FlexDisplay, FontWeight.ExtraBold),
        headlineSmallEmphasized = headlineSmallEmphasized.flex(FlexDisplay, FontWeight.ExtraBold),
        titleLargeEmphasized = titleLargeEmphasized.flex(FlexTitle, FontWeight.ExtraBold),
        titleMediumEmphasized = titleMediumEmphasized.flex(FlexTitle, FontWeight.Bold),
        titleSmallEmphasized = titleSmallEmphasized.flex(FlexTitle, FontWeight.Bold),
        bodyLargeEmphasized = bodyLargeEmphasized.flex(FlexText, FontWeight.Medium),
        bodyMediumEmphasized = bodyMediumEmphasized.flex(FlexText, FontWeight.Medium),
        bodySmallEmphasized = bodySmallEmphasized.flex(FlexText, FontWeight.Medium),
        labelLargeEmphasized = labelLargeEmphasized.flex(FlexText, FontWeight.Bold),
        labelMediumEmphasized = labelMediumEmphasized.flex(FlexText, FontWeight.Bold),
        labelSmallEmphasized = labelSmallEmphasized.flex(FlexText, FontWeight.Bold),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IronKeyTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    themeSeed: String = if (dynamicColor) "dynamic" else "blue",
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }

    val context = LocalContext.current
    val baseScheme = if (
        themeSeed == "dynamic" && dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    ) {
        if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        remember(useDark, themeSeed) { seededColorScheme(useDark, themeSeed) }
    }

    val targetScheme = if (themeMode == ThemeMode.AMOLED) baseScheme.toAmoled() else baseScheme
    val colorScheme = targetScheme.animated()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !useDark
            controller.isAppearanceLightNavigationBars = !useDark
        }
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = IronKeyShapes,
        typography = IronKeyTypography,
        content = content,
    )
}

/** Cross-fades every themed role so switching palette or mode never flashes. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColorScheme.animated(): ColorScheme {
    val spec = remember { MotionScheme.expressive().slowEffectsSpec<Color>() }

    @Composable
    fun Color.fade(): Color = animateColorAsState(this, spec, label = "themeColor").value

    return copy(
        primary = primary.fade(),
        onPrimary = onPrimary.fade(),
        primaryContainer = primaryContainer.fade(),
        onPrimaryContainer = onPrimaryContainer.fade(),
        inversePrimary = inversePrimary.fade(),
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
        surfaceTint = surfaceTint.fade(),
        inverseSurface = inverseSurface.fade(),
        inverseOnSurface = inverseOnSurface.fade(),
        outline = outline.fade(),
        outlineVariant = outlineVariant.fade(),
        surfaceBright = surfaceBright.fade(),
        surfaceDim = surfaceDim.fade(),
        surfaceContainerLowest = surfaceContainerLowest.fade(),
        surfaceContainerLow = surfaceContainerLow.fade(),
        surfaceContainer = surfaceContainer.fade(),
        surfaceContainerHigh = surfaceContainerHigh.fade(),
        surfaceContainerHighest = surfaceContainerHighest.fade(),
    )
}

data class ThemePaletteOption(
    val seed: String,
    val labelRes: Int,
    val swatchPrimary: Color,
)

val ThemePaletteOptions: List<ThemePaletteOption> = listOf(
    ThemePaletteOption("blue", R.string.theme_blue, Color(0xFF1A56DB)),
    ThemePaletteOption("indigo", R.string.theme_indigo, Color(0xFF3B49C6)),
    ThemePaletteOption("violet", R.string.theme_violet, Color(0xFF6750A4)),
    ThemePaletteOption("plum", R.string.theme_plum, Color(0xFF8A377D)),
    ThemePaletteOption("rose", R.string.theme_rose, Color(0xFF9B4054)),
    ThemePaletteOption("coral", R.string.theme_coral, Color(0xFFA93728)),
    ThemePaletteOption("amber", R.string.theme_amber, Color(0xFF725B00)),
    ThemePaletteOption("olive", R.string.theme_olive, Color(0xFF43651C)),
    ThemePaletteOption("jade", R.string.theme_jade, Color(0xFF006B56)),
    ThemePaletteOption("teal", R.string.theme_teal, Color(0xFF006874)),
    ThemePaletteOption("cyan", R.string.theme_cyan, Color(0xFF00628C)),
    ThemePaletteOption("slate", R.string.theme_slate, Color(0xFF425B6B)),
)

private val SeedPalettes: Map<String, PaletteColors> = mapOf(
    "indigo" to PaletteColors(
        lightPrimary = Color(0xFF3B49C6),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFDFE1FF),
        lightOnContainer = Color(0xFF081166),
        darkPrimary = Color(0xFFBCC2FF),
        darkOnPrimary = Color(0xFF16238F),
        darkContainer = Color(0xFF2734A5),
        darkOnContainer = Color(0xFFE8EAFF),
    ),
    "violet" to PaletteColors(
        lightPrimary = Color(0xFF6750A4),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFEADDFF),
        lightOnContainer = Color(0xFF21005D),
        darkPrimary = Color(0xFFD0BCFF),
        darkOnPrimary = Color(0xFF381E72),
        darkContainer = Color(0xFF563E82),
        darkOnContainer = Color(0xFFF3EDFF),
    ),
    "plum" to PaletteColors(
        lightPrimary = Color(0xFF8A377D),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFFFD7F2),
        lightOnContainer = Color(0xFF380033),
        darkPrimary = Color(0xFFF7B0E6),
        darkOnPrimary = Color(0xFF550E4D),
        darkContainer = Color(0xFF6E2465),
        darkOnContainer = Color(0xFFFFD7F2),
    ),
    "rose" to PaletteColors(
        lightPrimary = Color(0xFF9B4054),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFFFD9DF),
        lightOnContainer = Color(0xFF400014),
        darkPrimary = Color(0xFFFFB2BF),
        darkOnPrimary = Color(0xFF5C162A),
        darkContainer = Color(0xFF7D2B40),
        darkOnContainer = Color(0xFFFFD9DF),
    ),
    "coral" to PaletteColors(
        lightPrimary = Color(0xFFA93728),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFFFDAD4),
        lightOnContainer = Color(0xFF410200),
        darkPrimary = Color(0xFFFFB4A8),
        darkOnPrimary = Color(0xFF650D05),
        darkContainer = Color(0xFF872216),
        darkOnContainer = Color(0xFFFFDAD4),
    ),
    "amber" to PaletteColors(
        lightPrimary = Color(0xFF725B00),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFF4E1A1),
        lightOnContainer = Color(0xFF251A00),
        darkPrimary = Color(0xFFE9C64A),
        darkOnPrimary = Color(0xFF3D2F00),
        darkContainer = Color(0xFF5B4700),
        darkOnContainer = Color(0xFFF4D66C),
    ),
    "olive" to PaletteColors(
        lightPrimary = Color(0xFF43651C),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFC4EF94),
        lightOnContainer = Color(0xFF102000),
        darkPrimary = Color(0xFFA9D37B),
        darkOnPrimary = Color(0xFF1E3700),
        darkContainer = Color(0xFF2F4E08),
        darkOnContainer = Color(0xFFC4EF94),
    ),
    "jade" to PaletteColors(
        lightPrimary = Color(0xFF006B56),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFC1F0DF),
        lightOnContainer = Color(0xFF002117),
        darkPrimary = Color(0xFF75DDBE),
        darkOnPrimary = Color(0xFF00382B),
        darkContainer = Color(0xFF00513F),
        darkOnContainer = Color(0xFFB2F0D7),
    ),
    "teal" to PaletteColors(
        lightPrimary = Color(0xFF006874),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFF9EEFFD),
        lightOnContainer = Color(0xFF001F24),
        darkPrimary = Color(0xFF4DD8E7),
        darkOnPrimary = Color(0xFF00363C),
        darkContainer = Color(0xFF00515B),
        darkOnContainer = Color(0xFFA8EFF5),
    ),
    "cyan" to PaletteColors(
        lightPrimary = Color(0xFF00628C),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFC7E7FF),
        lightOnContainer = Color(0xFF001E2E),
        darkPrimary = Color(0xFF83CFFF),
        darkOnPrimary = Color(0xFF00334B),
        darkContainer = Color(0xFF004B6C),
        darkOnContainer = Color(0xFFC7E7FF),
    ),
    "slate" to PaletteColors(
        lightPrimary = Color(0xFF425B6B),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFC9E6F7),
        lightOnContainer = Color(0xFF001E2B),
        darkPrimary = Color(0xFFADCBE0),
        darkOnPrimary = Color(0xFF13303E),
        darkContainer = Color(0xFF2C4756),
        darkOnContainer = Color(0xFFC9E6F7),
    ),
)

private val DefaultPalette = PaletteColors(
    lightPrimary = Color(0xFF1A56DB),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightContainer = Color(0xFFDCE5FF),
    lightOnContainer = Color(0xFF001947),
    darkPrimary = Color(0xFFB4C5FF),
    darkOnPrimary = Color(0xFF002D6F),
    darkContainer = Color(0xFF00429C),
    darkOnContainer = Color(0xFFDCE5FF),
)

/**
 * Builds a full expressive scheme around a curated primary. The primary roles stay hand-picked; the
 * secondary, tertiary and surface roles are derived from its hue so each palette gets real accent
 * contrast and tinted surfaces rather than one repeated colour.
 */
internal fun seededColorScheme(dark: Boolean, seed: String): ColorScheme {
    val colors = SeedPalettes[seed] ?: DefaultPalette
    val hue = colors.lightPrimary.labHue()
    val secondary = TonalRamp(hue, chroma = 20f)
    val tertiary = TonalRamp(hue + TERTIARY_HUE_SHIFT, chroma = 36f)
    val neutral = TonalRamp(hue, chroma = 4f)
    val variant = TonalRamp(hue, chroma = 8f)
    return if (dark) {
        darkColorScheme(
            primary = colors.darkPrimary,
            onPrimary = colors.darkOnPrimary,
            primaryContainer = colors.darkContainer,
            onPrimaryContainer = colors.darkOnContainer,
            inversePrimary = colors.lightPrimary,
            secondary = secondary[80],
            onSecondary = secondary[20],
            secondaryContainer = secondary[30],
            onSecondaryContainer = secondary[92],
            tertiary = tertiary[80],
            onTertiary = tertiary[20],
            tertiaryContainer = tertiary[30],
            onTertiaryContainer = tertiary[92],
            background = neutral[6],
            onBackground = neutral[90],
            surface = neutral[6],
            onSurface = neutral[90],
            surfaceVariant = variant[30],
            onSurfaceVariant = variant[80],
            surfaceTint = colors.darkPrimary,
            inverseSurface = neutral[90],
            inverseOnSurface = neutral[20],
            outline = variant[60],
            outlineVariant = variant[30],
            surfaceBright = neutral[24],
            surfaceDim = neutral[6],
            surfaceContainerLowest = neutral[4],
            surfaceContainerLow = neutral[10],
            surfaceContainer = neutral[12],
            surfaceContainerHigh = neutral[17],
            surfaceContainerHighest = neutral[22],
        )
    } else {
        lightColorScheme(
            primary = colors.lightPrimary,
            onPrimary = colors.lightOnPrimary,
            primaryContainer = colors.lightContainer,
            onPrimaryContainer = colors.lightOnContainer,
            inversePrimary = colors.darkPrimary,
            secondary = secondary[40],
            onSecondary = secondary[100],
            secondaryContainer = secondary[90],
            onSecondaryContainer = secondary[15],
            tertiary = tertiary[40],
            onTertiary = tertiary[100],
            tertiaryContainer = tertiary[90],
            onTertiaryContainer = tertiary[15],
            background = neutral[98],
            onBackground = neutral[10],
            surface = neutral[98],
            onSurface = neutral[10],
            surfaceVariant = variant[90],
            onSurfaceVariant = variant[30],
            surfaceTint = colors.lightPrimary,
            inverseSurface = neutral[20],
            inverseOnSurface = neutral[95],
            outline = variant[50],
            outlineVariant = variant[80],
            surfaceBright = neutral[98],
            surfaceDim = neutral[87],
            surfaceContainerLowest = neutral[100],
            surfaceContainerLow = neutral[96],
            surfaceContainer = neutral[94],
            surfaceContainerHigh = neutral[92],
            surfaceContainerHighest = neutral[90],
        )
    }
}

private const val TERTIARY_HUE_SHIFT = 60f

private fun Color.labHue(): Float {
    val lab = convert(ColorSpaces.CieLab)
    return Math.toDegrees(atan2(lab.blue, lab.green).toDouble()).toFloat()
}

/** Tones (0 = black, 100 = white) of one hue, reducing chroma only where sRGB cannot show it. */
private class TonalRamp(hueDegrees: Float, private val chroma: Float) {
    private val hue = Math.toRadians(hueDegrees.toDouble()).toFloat()

    operator fun get(tone: Int): Color {
        var c = chroma
        while (c > 0f) {
            val color = lab(tone, c).convert(ColorSpaces.ExtendedSrgb)
            if (listOf(color.red, color.green, color.blue).all { it in GAMUT }) break
            c -= 1f
        }
        return lab(tone, c.coerceAtLeast(0f)).convert(ColorSpaces.Srgb)
    }

    private fun lab(tone: Int, c: Float) =
        Color(tone.toFloat(), c * cos(hue), c * sin(hue), colorSpace = ColorSpaces.CieLab)

    private companion object {
        val GAMUT = -0.002f..1.002f
    }
}

private data class PaletteColors(
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightContainer: Color,
    val lightOnContainer: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkContainer: Color,
    val darkOnContainer: Color,
)
