package com.ironkey.app.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ironkey.app.data.prefs.ThemeMode
import com.ironkey.app.R

private val GoogleSansFlex = FontFamily(
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(
            FontWeight.Normal,
            FontStyle.Normal,
            FontVariation.opticalSizing(14.sp),
        ),
    ),
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontWeight.Medium,
            FontStyle.Normal,
            FontVariation.opticalSizing(14.sp),
        ),
    ),
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(
            FontWeight.SemiBold,
            FontStyle.Normal,
            FontVariation.opticalSizing(14.sp),
        ),
    ),
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontWeight.Bold,
            FontStyle.Normal,
            FontVariation.opticalSizing(14.sp),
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

val IronKeyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

val IronKeyTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
).let { typography ->
    typography.copy(
        displayLarge = typography.displayLarge.copy(fontFamily = GoogleSansFlex),
        displayMedium = typography.displayMedium.copy(fontFamily = GoogleSansFlex),
        displaySmall = typography.displaySmall.copy(fontFamily = GoogleSansFlex),
        headlineLarge = typography.headlineLarge.copy(fontFamily = GoogleSansFlex),
        headlineMedium = typography.headlineMedium.copy(fontFamily = GoogleSansFlex),
        headlineSmall = typography.headlineSmall.copy(fontFamily = GoogleSansFlex),
        titleLarge = typography.titleLarge.copy(fontFamily = GoogleSansFlex),
        titleMedium = typography.titleMedium.copy(fontFamily = GoogleSansFlex),
        titleSmall = typography.titleSmall.copy(fontFamily = GoogleSansFlex),
        bodyLarge = typography.bodyLarge.copy(fontFamily = GoogleSansFlex),
        bodyMedium = typography.bodyMedium.copy(fontFamily = GoogleSansFlex),
        bodySmall = typography.bodySmall.copy(fontFamily = GoogleSansFlex),
        labelLarge = typography.labelLarge.copy(fontFamily = GoogleSansFlex),
        labelMedium = typography.labelMedium.copy(fontFamily = GoogleSansFlex),
        labelSmall = typography.labelSmall.copy(fontFamily = GoogleSansFlex),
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

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = IronKeyShapes,
        typography = IronKeyTypography,
        content = content,
    )
}

@Composable
private fun ColorScheme.animated(): ColorScheme {
    val spec = tween<Color>(durationMillis = 320)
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

internal fun seededColorScheme(dark: Boolean, seed: String): ColorScheme {
    val colors = when (seed) {
        "violet" -> PaletteColors(
            lightPrimary = Color(0xFF6750A4),
            lightOnPrimary = Color(0xFFFFFFFF),
            lightContainer = Color(0xFFEADDFF),
            lightOnContainer = Color(0xFF21005D),
            darkPrimary = Color(0xFFD0BCFF),
            darkOnPrimary = Color(0xFF381E72),
            darkContainer = Color(0xFF563E82),
            darkOnContainer = Color(0xFFF3EDFF),
        )
        "jade" -> PaletteColors(
            lightPrimary = Color(0xFF006B56),
            lightOnPrimary = Color(0xFFFFFFFF),
            lightContainer = Color(0xFFC1F0DF),
            lightOnContainer = Color(0xFF002117),
            darkPrimary = Color(0xFF75DDBE),
            darkOnPrimary = Color(0xFF00382B),
            darkContainer = Color(0xFF00513F),
            darkOnContainer = Color(0xFFB2F0D7),
        )
        "amber" -> PaletteColors(
            lightPrimary = Color(0xFF725B00),
            lightOnPrimary = Color(0xFFFFFFFF),
            lightContainer = Color(0xFFF4E1A1),
            lightOnContainer = Color(0xFF251A00),
            darkPrimary = Color(0xFFE9C64A),
            darkOnPrimary = Color(0xFF3D2F00),
            darkContainer = Color(0xFF5B4700),
            darkOnContainer = Color(0xFFF4D66C),
        )
        "rose" -> PaletteColors(
            lightPrimary = Color(0xFF9B4054),
            lightOnPrimary = Color(0xFFFFFFFF),
            lightContainer = Color(0xFFFFD9DF),
            lightOnContainer = Color(0xFF400014),
            darkPrimary = Color(0xFFFFB2BF),
            darkOnPrimary = Color(0xFF5C162A),
            darkContainer = Color(0xFF7D2B40),
            darkOnContainer = Color(0xFFFFD9DF),
        )
        "teal" -> PaletteColors(
            lightPrimary = Color(0xFF006874),
            lightOnPrimary = Color(0xFFFFFFFF),
            lightContainer = Color(0xFF9EEFFD),
            lightOnContainer = Color(0xFF001F24),
            darkPrimary = Color(0xFF4DD8E7),
            darkOnPrimary = Color(0xFF00363C),
            darkContainer = Color(0xFF00515B),
            darkOnContainer = Color(0xFFA8EFF5),
        )
        else -> PaletteColors(
            lightPrimary = Color(0xFF1A56DB),
            lightOnPrimary = Color(0xFFFFFFFF),
            lightContainer = Color(0xFFDCE5FF),
            lightOnContainer = Color(0xFF001947),
            darkPrimary = Color(0xFFB4C5FF),
            darkOnPrimary = Color(0xFF002D6F),
            darkContainer = Color(0xFF00429C),
            darkOnContainer = Color(0xFFDCE5FF),
        )
    }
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
