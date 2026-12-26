@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package ironkey

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ironkey.resources.*
import kotlinx.coroutines.delay
import kotlin.time.Clock

class Demo {
    val query = TextFieldState()
    var settings by mutableStateOf(false)
    var extra by mutableStateOf(false)
    var copied by mutableStateOf("")
}

@Composable
fun Stage(demo: Demo, width: Dp) {
    val art = minOf(width, 555.dp)
    val shift = minOf(art * 0.4f, 213.dp)
    val tilt = if (reduceMotion) null else rememberInfiniteTransition().animateFloat(
        -7f, 7f, infiniteRepeatable(tween(8500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    )
    Box(Modifier.width(width).height(625.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(art).graphicsLayer { rotationZ = tilt?.value ?: 0f }
            .background(colors.primaryContainer, MaterialShapes.Cookie12Sided.toShape()))
        if (width >= 382.dp) {
            Box(Modifier.offset(-shift, (-153).dp).rotate(-15f).size(art * .185f)
                .background(Color(0xFFFFDC88), MaterialShapes.SoftBurst.toShape()), Alignment.Center) {
                CompositionLocalProvider(LocalContentColor provides Color(0xFF4C3500)) { Symbol(Res.drawable.ic_lock, 36) }
            }
            Box(Modifier.offset(shift, 148.dp).rotate(16f).size(art * .19f)
                .background(colors.tertiaryContainer, MaterialShapes.Clover4Leaf.toShape()), Alignment.Center) {
                CompositionLocalProvider(LocalContentColor provides Color(0xFF123940)) { Symbol(Res.drawable.ic_fingerprint, 45) }
            }
            Box(Modifier.offset(shift - 18.dp, (-213).dp).size(32.dp)
                .background(colors.primary, MaterialShapes.Flower.toShape()))
            Box(Modifier.offset(-shift + 8.dp, 215.dp).size(23.dp).background(colors.primary, CircleShape))
        }
        Phone(demo)
    }
}

@Composable
private fun Phone(demo: Demo) {
    val frame = RoundedCornerShape(45.dp)
    Column(Modifier.width(300.dp).height(608.dp).shadow(22.dp, frame).background(Color(0xFF15171D), frame)
        .border(2.dp, Color(0xFF444753), frame).padding(8.dp).clip(RoundedCornerShape(37.dp))
        .background(colors.surfaceContainerLow).padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(33.dp).padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Text("9:41", Modifier.align(Alignment.CenterStart), style = MaterialTheme.typography.labelSmall)
            Box(Modifier.size(12.dp).background(Color.Black, CircleShape))
            Row(Modifier.align(Alignment.CenterEnd)) {
                Symbol(Res.drawable.ic_signal_cellular_alt, 14)
                Symbol(Res.drawable.ic_battery_full, 14)
            }
        }
        Row(Modifier.fillMaxWidth().height(55.dp).padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (demo.settings) "Settings" else "IronKey", Modifier.weight(1f), fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp)
            Text("Demo", Modifier.background(colors.primaryContainer, CircleShape).padding(horizontal = 11.dp, vertical = 5.dp),
                fontSize = 12.sp, fontWeight = FontWeight.Medium)
            if (!demo.settings) IconButton(onClick = { demo.extra = !demo.extra; demo.query.clearText() }) {
                if (demo.extra) Symbol(Res.drawable.ic_close, description = "Remove sample account")
                else Symbol(Res.drawable.ic_add, description = "Add sample account")
            }
        }
        Crossfade(demo.settings, Modifier.fillMaxWidth().weight(1f), animationSpec = if (reduceMotion) snap() else tween(220)) { settings ->
            if (settings) DemoSettings() else Accounts(demo)
        }
        Row(Modifier.padding(vertical = 7.dp).background(colors.surfaceContainerLowest, CircleShape).padding(4.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (settings in listOf(false, true)) {
                val active = demo.settings == settings
                val label = if (settings) "Settings" else "Accounts"
                Row(Modifier.clip(CircleShape).background(if (active) colors.primaryContainer else Color.Transparent)
                    .clickable { demo.settings = settings }.height(46.dp).padding(horizontal = 15.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Symbol(if (settings) Res.drawable.ic_settings else Res.drawable.ic_shield, 21, if (active) null else label)
                    AnimatedVisibility(active, enter = expandHorizontally(expandFrom = Alignment.Start) + fadeIn(),
                        exit = shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut()) {
                        Text(label, Modifier.padding(start = 7.dp), fontWeight = FontWeight.Medium, fontSize = 14.sp, maxLines = 1)
                    }
                }
            }
        }
        Box(Modifier.width(80.dp).height(4.dp).background(colors.onSurface, CircleShape))
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun DemoSettings() {
    Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Appearance", style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth().background(colors.surfaceContainerLowest, RoundedCornerShape(20.dp))
            .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Dark mode", Modifier.weight(1f))
            val prefs = appearance.current
            Switch(prefs.dark, onCheckedChange = { prefs.dark = it })
        }
        Column(Modifier.fillMaxWidth().background(colors.surfaceContainerLowest, RoundedCornerShape(20.dp)).padding(14.dp)) {
            Text("Theme · " + appearance.current.palette.name, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Swatches(compact = true)
        }
        Text("These controls change the colors of the preview and this page. All accounts are fictional.",
            Modifier.padding(6.dp), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, lineHeight = 21.sp)
    }
}

@Composable
private fun Accounts(demo: Demo) {
    var now by remember { mutableLongStateOf(Clock.System.now().epochSeconds) }
    LaunchedEffect(Unit) {
        while (true) {
            val time = Clock.System.now()
            now = time.epochSeconds
            delay(1000L - time.nanosecondsOfSecond / 1_000_000)
        }
    }
    LaunchedEffect(demo.copied) {
        if (demo.copied.isNotEmpty()) { delay(1600); demo.copied = "" }
    }
    val labels = if (demo.extra) listOf("Quanta Lab", "GitHub", "Google", "Discord") else listOf("GitHub", "Google", "Discord")
    val visible = labels.filter { it.contains(demo.query.text.trim(), ignoreCase = true) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().height(46.dp).background(colors.surfaceContainer, CircleShape).padding(start = 14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Symbol(Res.drawable.ic_search, 19)
            Spacer(Modifier.width(8.dp))
            BasicTextField(demo.query, Modifier.weight(1f).semantics { contentDescription = "Search demo accounts" },
                inputTransformation = InputTransformation.maxLengthTrim(36), lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
                cursorBrush = SolidColor(colors.primary), decorator = { input ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (demo.query.text.isEmpty()) Text("Search accounts", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        input()
                    }
                })
            if (demo.query.text.isNotEmpty()) IconButton({ demo.query.clearText() }) { Symbol(Res.drawable.ic_close, 18, "Clear search") }
        }
        if (visible.isEmpty()) Text("No matching accounts", Modifier.padding(18.dp), color = colors.onSurfaceVariant)
        for (label in visible) key(label) {
            SampleAccount(label, now, demo, Modifier.fillMaxWidth().height(if (demo.extra) 86.dp else 116.dp))
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun SampleAccount(name: String, now: Long, demo: Demo, modifier: Modifier) {
    val clipboard = LocalClipboardManager.current
    // Dummy digits only. This preview never collects secrets or generates usable credentials.
    val digits = ((now / 30 * 7919 + name.hashCode()).mod(1_000_000)).toString().padStart(6, '0')
    val remaining = 30 - (now % 30).toInt()
    val progress = animateFloatAsState(remaining / 30f, if (reduceMotion || remaining == 30) snap() else tween(900))
    val avatar = when (name) {
        "GitHub" -> MaterialShapes.Cookie9Sided.toShape()
        "Google" -> MaterialShapes.Clover4Leaf.toShape()
        else -> MaterialShapes.Gem.toShape()
    }
    Column(modifier.clip(RoundedCornerShape(21.dp)).background(colors.surfaceContainerLowest)
        .clickable(onClickLabel = "Copy $name demo code") {
            clipboard.setText(AnnotatedString(digits))
            demo.copied = name
        }.padding(horizontal = 15.dp, vertical = if (demo.extra) 6.dp else 12.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(25.dp).background(when (name) {
                "GitHub" -> Color(0xFFFFCDE4)
                "Google" -> Color(0xFFADDFDA)
                else -> Color(0xFFCBC5FF)
            }, avatar), Alignment.Center) {
                Text(name.take(1), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF192444))
            }
            Spacer(Modifier.width(8.dp))
            Text(name, Modifier.weight(1f), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            if (demo.copied == name) Text("Copied", color = colors.primary, fontSize = 13.sp)
            else Symbol(Res.drawable.ic_content_copy, 16)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(digits.take(3) + " " + digits.takeLast(3), Modifier.weight(1f), color = colors.primary,
                fontWeight = FontWeight.Bold, fontSize = if (demo.extra) 24.sp else 30.sp, letterSpacing = 1.sp)
            Text(remaining.toString() + "s", Modifier.background(colors.primaryContainer, CircleShape).padding(horizontal = 9.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall)
        }
        LinearWavyProgressIndicator({ progress.value }, Modifier.fillMaxWidth().height(10.dp), waveSpeed = if (reduceMotion) 0.dp else 22.dp)
    }
}
