package com.ironkey.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.core.view.WindowCompat
import com.ironkey.app.R
import com.ironkey.app.data.prefs.ThemeMode

private val MaterialTypographyTokens = Typography()

private val GoogleSansFlex = FontFamily(
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(
            FontWeight.Normal,
            FontStyle.Normal,
            FontVariation.opticalSizing(MaterialTypographyTokens.bodyMedium.fontSize),
        ),
    ),
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontWeight.Medium,
            FontStyle.Normal,
            FontVariation.opticalSizing(MaterialTypographyTokens.bodyMedium.fontSize),
        ),
    ),
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(
            FontWeight.SemiBold,
            FontStyle.Normal,
            FontVariation.opticalSizing(MaterialTypographyTokens.bodyMedium.fontSize),
        ),
    ),
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontWeight.Bold,
            FontStyle.Normal,
            FontVariation.opticalSizing(MaterialTypographyTokens.bodyMedium.fontSize),
        ),
    ),
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1A56DB),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE5FF),
    onPrimaryContainer = Color(0xFF001947),
    secondary = Color(0xFF555E72),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD9E2FA),
    onSecondaryContainer = Color(0xFF121C2C),
    tertiary = Color(0xFF6F5675),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF9D8FE),
    onTertiaryContainer = Color(0xFF28132F),
    background = Color(0xFFFAF9FD),
    onBackground = Color(0xFF1A1B1F),
    surface = Color(0xFFFAF9FD),
    onSurface = Color(0xFF1A1B1F),
    surfaceVariant = Color(0xFFE1E2EC),
    onSurfaceVariant = Color(0xFF44474F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F3F8),
    surfaceContainer = Color(0xFFEEEDF3),
    surfaceContainerHigh = Color(0xFFE8E7ED),
    surfaceContainerHighest = Color(0xFFE2E2E8),
    outline = Color(0xFF74777F),
    outlineVariant = Color(0xFFC4C6D0),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB4C5FF),
    onPrimary = Color(0xFF002D6F),
    primaryContainer = Color(0xFF00429C),
    onPrimaryContainer = Color(0xFFDCE5FF),
    secondary = Color(0xFFBDC6DD),
    onSecondary = Color(0xFF273042),
    secondaryContainer = Color(0xFF3D4759),
    onSecondaryContainer = Color(0xFFD9E2FA),
    tertiary = Color(0xFFDDBCE1),
    onTertiary = Color(0xFF3F2845),
    tertiaryContainer = Color(0xFF563E5D),
    onTertiaryContainer = Color(0xFFF9D8FE),
    background = Color(0xFF121318),
    onBackground = Color(0xFFE3E2E6),
    surface = Color(0xFF121318),
    onSurface = Color(0xFFE3E2E6),
    surfaceVariant = Color(0xFF44474F),
    onSurfaceVariant = Color(0xFFC4C6D0),
    surfaceContainerLowest = Color(0xFF0D0E13),
    surfaceContainerLow = Color(0xFF1A1B20),
    surfaceContainer = Color(0xFF1E1F25),
    surfaceContainerHigh = Color(0xFF282A2F),
    surfaceContainerHighest = Color(0xFF33353A),
    outline = Color(0xFF8E9099),
    outlineVariant = Color(0xFF44474F),
)

private fun ColorScheme.toAmoled(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0B0C10),
    surfaceContainer = Color(0xFF121318),
    surfaceContainerHigh = Color(0xFF1A1B21),
    surfaceContainerHighest = Color(0xFF23252C),
)

val IronKeyShapes = Shapes()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val IronKeyTypography = MaterialTypographyTokens.let { typography ->
    typography.copy(
        displayLarge = typography.displayLarge.copy(fontFamily = GoogleSansFlex),
        displayMedium = typography.displayMedium.copy(fontFamily = GoogleSansFlex),
        displaySmall = typography.displaySmallEmphasized.copy(fontFamily = GoogleSansFlex),
        headlineLarge = typography.headlineLargeEmphasized.copy(fontFamily = GoogleSansFlex),
        headlineMedium = typography.headlineMediumEmphasized.copy(fontFamily = GoogleSansFlex),
        headlineSmall = typography.headlineSmallEmphasized.copy(fontFamily = GoogleSansFlex),
        titleLarge = typography.titleLargeEmphasized.copy(fontFamily = GoogleSansFlex),
        titleMedium = typography.titleMediumEmphasized.copy(fontFamily = GoogleSansFlex),
        titleSmall = typography.titleSmallEmphasized.copy(fontFamily = GoogleSansFlex),
        bodyLarge = typography.bodyLarge.copy(fontFamily = GoogleSansFlex),
        bodyMedium = typography.bodyMedium.copy(fontFamily = GoogleSansFlex),
        bodySmall = typography.bodySmall.copy(fontFamily = GoogleSansFlex),
        labelLarge = typography.labelLarge.copy(fontFamily = GoogleSansFlex),
        labelMedium = typography.labelMedium.copy(fontFamily = GoogleSansFlex),
        labelSmall = typography.labelSmall.copy(fontFamily = GoogleSansFlex),
        displayLargeEmphasized = typography.displayLargeEmphasized.copy(fontFamily = GoogleSansFlex),
        displayMediumEmphasized = typography.displayMediumEmphasized.copy(fontFamily = GoogleSansFlex),
        displaySmallEmphasized = typography.displaySmallEmphasized.copy(fontFamily = GoogleSansFlex),
        headlineLargeEmphasized = typography.headlineLargeEmphasized.copy(fontFamily = GoogleSansFlex),
        headlineMediumEmphasized = typography.headlineMediumEmphasized.copy(fontFamily = GoogleSansFlex),
        headlineSmallEmphasized = typography.headlineSmallEmphasized.copy(fontFamily = GoogleSansFlex),
        titleLargeEmphasized = typography.titleLargeEmphasized.copy(fontFamily = GoogleSansFlex),
        titleMediumEmphasized = typography.titleMediumEmphasized.copy(fontFamily = GoogleSansFlex),
        titleSmallEmphasized = typography.titleSmallEmphasized.copy(fontFamily = GoogleSansFlex),
        bodyLargeEmphasized = typography.bodyLargeEmphasized.copy(fontFamily = GoogleSansFlex),
        bodyMediumEmphasized = typography.bodyMediumEmphasized.copy(fontFamily = GoogleSansFlex),
        bodySmallEmphasized = typography.bodySmallEmphasized.copy(fontFamily = GoogleSansFlex),
        labelLargeEmphasized = typography.labelLargeEmphasized.copy(fontFamily = GoogleSansFlex),
        labelMediumEmphasized = typography.labelMediumEmphasized.copy(fontFamily = GoogleSansFlex),
        labelSmallEmphasized = typography.labelSmallEmphasized.copy(fontFamily = GoogleSansFlex),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IronKeyTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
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
    val baseScheme = when {
        themeSeed == "dynamic" && dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> seededColorScheme(useDark, themeSeed)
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColorScheme.animated(): ColorScheme {
    val spec = MotionScheme.expressive().defaultEffectsSpec<Color>()
    return copy(
        primary = animateColorAsState(primary, spec, label = "primary").value,
        onPrimary = animateColorAsState(onPrimary, spec, label = "onPrimary").value,
        primaryContainer = animateColorAsState(primaryContainer, spec, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(onPrimaryContainer, spec, label = "onPrimaryContainer").value,
        secondary = animateColorAsState(secondary, spec, label = "secondary").value,
        onSecondary = animateColorAsState(onSecondary, spec, label = "onSecondary").value,
        secondaryContainer = animateColorAsState(secondaryContainer, spec, label = "secondaryContainer").value,
        onSecondaryContainer = animateColorAsState(onSecondaryContainer, spec, label = "onSecondaryContainer").value,
        tertiary = animateColorAsState(tertiary, spec, label = "tertiary").value,
        onTertiary = animateColorAsState(onTertiary, spec, label = "onTertiary").value,
        tertiaryContainer = animateColorAsState(tertiaryContainer, spec, label = "tertiaryContainer").value,
        onTertiaryContainer = animateColorAsState(onTertiaryContainer, spec, label = "onTertiaryContainer").value,
        background = animateColorAsState(background, spec, label = "background").value,
        onBackground = animateColorAsState(onBackground, spec, label = "onBackground").value,
        surface = animateColorAsState(surface, spec, label = "surface").value,
        onSurface = animateColorAsState(onSurface, spec, label = "onSurface").value,
        surfaceVariant = animateColorAsState(surfaceVariant, spec, label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(onSurfaceVariant, spec, label = "onSurfaceVariant").value,
        surfaceContainerLowest = animateColorAsState(
            surfaceContainerLowest,
            spec,
            label = "surfaceContainerLowest",
        ).value,
        surfaceContainerLow = animateColorAsState(
            surfaceContainerLow,
            spec,
            label = "surfaceContainerLow",
        ).value,
        surfaceContainer = animateColorAsState(surfaceContainer, spec, label = "surfaceContainer").value,
        surfaceContainerHigh = animateColorAsState(
            surfaceContainerHigh,
            spec,
            label = "surfaceContainerHigh",
        ).value,
        surfaceContainerHighest = animateColorAsState(
            surfaceContainerHighest,
            spec,
            label = "surfaceContainerHighest",
        ).value,
    )
}

data class ThemePaletteOption(
    val seed: String,
    val labelRes: Int,
    val swatchPrimary: Color,
    val swatchContainer: Color,
)

val ThemePaletteOptions: List<ThemePaletteOption> = listOf(
    ThemePaletteOption("blue", R.string.theme_blue, Color(0xFF1A56DB), Color(0xFFDCE5FF)),
    ThemePaletteOption("indigo", R.string.theme_indigo, Color(0xFF3B49C6), Color(0xFFDFE1FF)),
    ThemePaletteOption("violet", R.string.theme_violet, Color(0xFF6750A4), Color(0xFFEADDFF)),
    ThemePaletteOption("plum", R.string.theme_plum, Color(0xFF8A377D), Color(0xFFFFD7F2)),
    ThemePaletteOption("rose", R.string.theme_rose, Color(0xFF9B4054), Color(0xFFFFD9DF)),
    ThemePaletteOption("coral", R.string.theme_coral, Color(0xFFA93728), Color(0xFFFFDAD4)),
    ThemePaletteOption("amber", R.string.theme_amber, Color(0xFF725B00), Color(0xFFF4E1A1)),
    ThemePaletteOption("olive", R.string.theme_olive, Color(0xFF43651C), Color(0xFFC4EF94)),
    ThemePaletteOption("jade", R.string.theme_jade, Color(0xFF006B56), Color(0xFFC1F0DF)),
    ThemePaletteOption("teal", R.string.theme_teal, Color(0xFF006874), Color(0xFF9EEFFD)),
    ThemePaletteOption("cyan", R.string.theme_cyan, Color(0xFF00628C), Color(0xFFC7E7FF)),
    ThemePaletteOption("slate", R.string.theme_slate, Color(0xFF425B6B), Color(0xFFC9E6F7)),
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

internal fun seededColorScheme(dark: Boolean, seed: String): ColorScheme {
    val colors = SeedPalettes[seed] ?: DefaultPalette
    return if (dark) {
        DarkColorScheme.copy(
            primary = colors.darkPrimary,
            onPrimary = colors.darkOnPrimary,
            primaryContainer = colors.darkContainer,
            onPrimaryContainer = Color(0xFFFFFFFF),
            secondary = colors.darkPrimary,
            onSecondary = colors.darkOnPrimary,
            secondaryContainer = colors.darkContainer,
            onSecondaryContainer = Color(0xFFFFFFFF),
            tertiary = colors.darkPrimary,
            onTertiary = colors.darkOnPrimary,
            tertiaryContainer = colors.darkContainer,
            onTertiaryContainer = Color(0xFFFFFFFF),
        )
    } else {
        LightColorScheme.copy(
            primary = colors.lightPrimary,
            onPrimary = colors.lightOnPrimary,
            primaryContainer = colors.lightContainer,
            onPrimaryContainer = colors.lightOnContainer,
            secondary = colors.lightPrimary,
            onSecondary = colors.lightOnPrimary,
            secondaryContainer = colors.lightContainer,
            onSecondaryContainer = colors.lightOnContainer,
            tertiary = colors.lightPrimary,
            onTertiary = colors.lightOnPrimary,
            tertiaryContainer = colors.lightContainer,
            onTertiaryContainer = colors.lightOnContainer,
        )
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
