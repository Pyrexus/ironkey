@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package ironkey

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ironkey.resources.*
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.preloadFont

val root get() = document.documentElement!!
val reduceMotion get() = root.getAttribute("data-motion") == "reduce"

enum class Palette(val ink: Color, val light: Color, val accent: Color) {
    Ocean(Color(0xFF1555DA), Color(0xFFABC8FF), Color(0xFFB1EADB)),
    Violet(Color(0xFF7041CC), Color(0xFFD4BBFF), Color(0xFFFFC4DD)),
    Rose(Color(0xFFAF285D), Color(0xFFFFB2CB), Color(0xFFFFD3A7)),
    Jade(Color(0xFF006C57), Color(0xFF79DAC3), Color(0xFFCCEA9E)),
    Amber(Color(0xFF934700), Color(0xFFFFBC74), Color(0xFFFFB1AD)),
}

class Appearance {
    var palette by mutableStateOf(Palette.entries.find { it.name == root.getAttribute("data-palette") } ?: Palette.Ocean)
    var dark by mutableStateOf(root.getAttribute("data-mode") == "dark")
}

val appearance = staticCompositionLocalOf { Appearance() }
val colors: ColorScheme @Composable get() = MaterialTheme.colorScheme

@Composable
fun IronTheme(content: @Composable () -> Unit) {
    val regular by preloadFont(Res.font.google_sans_flex)
    val medium by preloadFont(Res.font.google_sans_flex, FontWeight.Medium)
    val bold by preloadFont(Res.font.google_sans_flex, FontWeight.Bold)
    val heavy by preloadFont(Res.font.google_sans_flex, FontWeight.ExtraBold)
    val fonts = remember(regular, medium, bold, heavy) {
        listOfNotNull(regular, medium, bold, heavy).takeIf { it.size == 4 }?.let { FontFamily(it) }
    } ?: return
    val typography = remember(fonts) {
        fun type(size: Int, weight: FontWeight) = TextStyle(fontFamily = fonts, fontSize = size.sp, fontWeight = weight)
        Typography(
            bodyLarge = type(17, FontWeight.Normal), bodyMedium = type(15, FontWeight.Normal),
            bodySmall = type(13, FontWeight.Normal), labelLarge = type(16, FontWeight.Medium),
            labelMedium = type(14, FontWeight.Medium), labelSmall = type(12, FontWeight.Medium),
            titleLarge = type(25, FontWeight.Bold), titleMedium = type(19, FontWeight.Bold),
        )
    }
    val prefs = remember { Appearance() }
    val dark = prefs.dark
    val palette = prefs.palette
    LaunchedEffect(palette, dark) {
        val mode = if (dark) "dark" else "light"
        root.setAttribute("data-mode", mode)
        root.setAttribute("data-palette", palette.name)
        runCatching {
            window.localStorage.setItem("ironkey-color-scheme", mode)
            window.localStorage.setItem("ironkey-palette", palette.name)
        }
    }
    @Composable
    fun tone(target: Color) = animateColorAsState(target, if (reduceMotion) snap() else tween(350)).value
    val primary = tone(if (dark) palette.light else palette.ink)
    val ink = tone(if (dark) Color(0xFFF1F3FD) else Color(0xFF101A32))
    val page = tone(if (dark) Color(0xFF101218) else lerp(Color.White, palette.light, 0.1f))
    val soft = lerp(page, primary, if (dark) 0.23f else 0.14f)
    val scheme = (if (dark) darkColorScheme() else expressiveLightColorScheme()).copy(
        primary = primary, onPrimary = tone(if (dark) Color(0xFF0A182F) else Color.White),
        primaryContainer = soft, onPrimaryContainer = ink, secondaryContainer = soft, onSecondaryContainer = ink,
        secondary = primary, tertiaryContainer = tone(palette.accent), background = page, onBackground = ink,
        surface = page, onSurface = ink, onSurfaceVariant = lerp(ink, page, 0.29f),
        surfaceContainerLowest = tone(if (dark) Color(0xFF1D2028) else Color.White),
        surfaceContainerLow = lerp(page, primary, 0.06f), surfaceContainer = lerp(page, primary, 0.1f),
        surfaceContainerHigh = lerp(page, primary, 0.14f), outlineVariant = lerp(page, ink, 0.15f),
    )
    CompositionLocalProvider(appearance provides prefs) {
        MaterialExpressiveTheme(colorScheme = scheme, typography = typography, motionScheme = MotionScheme.expressive()) {
            CompositionLocalProvider(LocalContentColor provides scheme.onSurface, content = content)
        }
    }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        root.classList.add("ready")
    }
}

@Composable
fun Symbol(resource: DrawableResource, size: Int = 22, description: String? = null) {
    Icon(painterResource(resource), description, Modifier.size(size.dp))
}

@Composable
fun Swatches(compact: Boolean = false) {
    val prefs = appearance.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        for (palette in Palette.entries) {
            val selected = palette == prefs.palette
            IconToggleButton(
                checked = selected,
                onCheckedChange = { prefs.palette = palette },
                modifier = Modifier.size(if (compact) 44.dp else 48.dp),
            ) {
                Box(
                    Modifier.size(if (selected) 36.dp else 28.dp)
                        .background(palette.ink, if (selected) MaterialShapes.Cookie9Sided.toShape() else CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(Res.drawable.ic_check), palette.name,
                        Modifier.size(19.dp), tint = if (selected) Color.White else Color.Transparent)
                }
            }
        }
    }
}

@Composable
fun Action(label: String, icon: DrawableResource, tonal: Boolean = false, click: () -> Unit) {
    val content: @Composable RowScope.() -> Unit = {
        Symbol(icon, 23)
        Spacer(Modifier.width(9.dp))
        Text(label, maxLines = 1)
    }
    val modifier = Modifier.height(56.dp)
    val padding = PaddingValues(horizontal = 22.dp)
    if (tonal) {
        FilledTonalButton(click, ButtonDefaults.shapes(), modifier, contentPadding = padding, content = content)
    } else {
        Button(click, ButtonDefaults.shapes(), modifier, contentPadding = padding, content = content)
    }
}
