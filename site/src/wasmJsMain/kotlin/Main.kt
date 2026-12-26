@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package ironkey

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.ComposeViewport
import ironkey.resources.*
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event

private const val repo = "https://github.com/Pyrexus/ironkey"
private const val archive = "v0.2.0-alpha01"

fun main() {
    ComposeViewport("compose", configure = { fontFallbackUrl = null }) {
        IronTheme { LandingPage() }
    }
}

private fun link(id: String) = document.getElementById(id) as HTMLElement
private fun download(id: String) {
    val file = link(id)
    if (file.hidden) window.location.href = "$repo/releases" else file.click()
}

private fun film() { document.dispatchEvent(Event("play-film")) }

private enum class Section { Home, Film, Features, Downloads, Credits }

@Composable
private fun LandingPage() {
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    fun go(section: Section) {
        scope.launch {
            if (reduceMotion) list.scrollToItem(section.ordinal) else list.animateScrollToItem(section.ordinal)
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.surface)) {
        val compact = maxWidth < 900.dp
        val tiny = maxWidth < 510.dp
        val gutter = if (tiny) 18.dp else 36.dp
        val width = minOf(maxWidth - gutter * 2, 1200.dp)
        val phone = remember { Demo() }
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.width(width).height(if (tiny) 72.dp else 88.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.clip(MaterialTheme.shapes.medium).clickable { go(Section.Home) }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Box(Modifier.size(40.dp).background(colors.primary, RoundedCornerShape(13.dp)), Alignment.Center) {
                        CompositionLocalProvider(LocalContentColor provides colors.onPrimary) { Symbol(Res.drawable.ic_ironkey_mark, 28) }
                    }
                    Text("IronKey", fontWeight = FontWeight.ExtraBold, fontSize = 25.sp, letterSpacing = (-1).sp)
                }
                Spacer(Modifier.weight(1f))
                if (!compact) {
                    TextButton({ go(Section.Film) }) { Text("Film", color = colors.onSurface) }
                    TextButton({ go(Section.Features) }) { Text("Features", color = colors.onSurface) }
                    TextButton({ window.open(repo, "_blank", "noopener") }) {
                        Text("GitHub", color = colors.onSurface)
                        Spacer(Modifier.width(5.dp))
                        Symbol(Res.drawable.ic_open_in_new, 16)
                    }
                    Spacer(Modifier.weight(1f))
                }
                ModeSwitch()
                if (!tiny) Spacer(Modifier.width(12.dp))
                if (tiny) {
                    FilledIconButton({ go(Section.Downloads) }) { Symbol(Res.drawable.ic_download, description = "Downloads") }
                } else {
                    Button({ go(Section.Downloads) }, ButtonDefaults.shapes(), Modifier.height(46.dp)) { Text("Downloads") }
                }
            }
            Box(Modifier.fillMaxSize()) {
                LazyColumn(Modifier.fillMaxSize(), state = list, horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (tiny) 56.dp else 88.dp)) {
                    item(key = "home", contentType = "home") {
                        if (compact) {
                            Column(Modifier.width(width).padding(top = 28.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(32.dp)) {
                                Intro(width.value.toInt(), true)
                                Stage(phone, minOf(width, 540.dp))
                            }
                        } else {
                            Row(Modifier.width(width).padding(top = 22.dp), verticalAlignment = Alignment.CenterVertically) {
                                Intro((width * 0.52f).value.toInt(), false)
                                Stage(phone, width * 0.48f)
                            }
                        }
                    }
                    item(key = "film", contentType = "film") { FilmFrame(Modifier.width(width), tiny) }
                    item(key = "features", contentType = "features") { Features(Modifier.width(width), compact, tiny) }
                    item(key = "downloads", contentType = "downloads") { Downloads(Modifier.width(width), compact, tiny) }
                    item(key = "credits", contentType = "credits") { Credits(Modifier.width(width)) }
                }
                if (!compact) VerticalScrollbar(rememberScrollbarAdapter(list), Modifier.align(Alignment.CenterEnd).fillMaxHeight())
            }
        }
    }
}

@Composable
fun ModeSwitch() {
    val prefs = appearance.current
    IconButton(onClick = { prefs.dark = !prefs.dark }) {
        if (prefs.dark) Symbol(Res.drawable.ic_light_mode, 24, "Light mode")
        else Symbol(Res.drawable.ic_dark_mode, 24, "Dark mode")
    }
}

@Composable
private fun Intro(width: Int, compact: Boolean) {
    val size = (width * 0.153f).coerceAtMost(94f)
    Column(Modifier.width(width.dp), horizontalAlignment = if (compact) Alignment.CenterHorizontally else Alignment.Start) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompositionLocalProvider(LocalContentColor provides colors.primary) {
                Symbol(Res.drawable.ic_wifi_off, 19)
                Text("Offline authenticator", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }
        Spacer(Modifier.height(19.dp))
        for ((i, line) in listOf("Your codes.", "Your device.").withIndex()) {
            Text(line, Modifier.semantics { heading() }, color = if (i == 0) colors.onSurface else colors.primary,
                fontSize = size.sp, lineHeight = (size * 1.06f).sp, letterSpacing = (-size * 0.043f).sp,
                fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
        Spacer(Modifier.height(21.dp))
        Text("Generate two-factor codes offline on Android or in your browser. Free, open source and private.",
            Modifier.widthIn(max = 475.dp), color = colors.onSurfaceVariant,
            fontSize = if (width < 420) 17.sp else 20.sp, lineHeight = if (width < 420) 25.sp else 30.sp,
            textAlign = if (compact) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Start)
        Spacer(Modifier.height(28.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, if (compact) Alignment.CenterHorizontally else Alignment.Start),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Action("Android APK", Res.drawable.ic_android) { download("apk") }
            Action("Extension", Res.drawable.ic_extension, true) { download("extension") }
            TextButton({ film() }, Modifier.height(56.dp)) {
                Symbol(Res.drawable.ic_play_arrow, 23)
                Text("Watch film")
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Swatches(compact = width < 370)
            if (width >= 335) {
                Spacer(Modifier.width(10.dp))
                Text(appearance.current.palette.name, color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun FilmFrame(modifier: Modifier, tiny: Boolean) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(22.dp)) {
        Title("IronKey in 24 seconds", tiny)
        Box(Modifier.fillMaxWidth().aspectRatio(16 / 9f).clip(RoundedCornerShape(if (tiny) 22.dp else 42.dp))
            .background(colors.surfaceContainer).clickable(onClickLabel = "Play film") { film() }) {
            Image(painterResource(Res.drawable.film), "IronKey product film", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            Row(Modifier.align(Alignment.BottomEnd).padding(if (tiny) 12.dp else 30.dp)
                .background(Color.White, MaterialTheme.shapes.extraLarge).padding(horizontal = 18.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically) {
                CompositionLocalProvider(LocalContentColor provides Color(0xFF132142)) {
                    Symbol(Res.drawable.ic_play_arrow, 24)
                    Text(" Play in 4K", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun Title(title: String, tiny: Boolean) {
    Text(title, Modifier.semantics { heading() }, fontWeight = FontWeight.Bold,
        fontSize = if (tiny) 34.sp else 52.sp, letterSpacing = if (tiny) (-1.5).sp else (-2.5).sp)
}

@Composable
private fun Features(modifier: Modifier, compact: Boolean, tiny: Boolean) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Title("Inside the app", tiny)
            FilledTonalButton({ document.dispatchEvent(Event("show-overview")) }) {
                Text("View overview")
                Spacer(Modifier.width(8.dp))
                Symbol(Res.drawable.ic_open_in_new, 18)
            }
        }
        val titles = listOf("Find a code fast", "Keep your vault private", "Bring your accounts")
        val descriptions = listOf(
            "Search by name, pin favorites and tap to copy. IronKey supports both time-based and counter-based codes.",
            "Lock the app with a fingerprint or device credential. Your secrets stay encrypted on your device with AES-256-GCM.",
            "Scan QR codes or import from Google Authenticator, Aegis or 2FAS. Save a password-protected .ik backup for your next phone.",
        )
        val images = listOf(Res.drawable.accounts_expressive, Res.drawable.settings_expressive, Res.drawable.import_export_expressive)
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            for (i in titles.indices) {
                val tint = listOf(colors.primaryContainer, colors.tertiaryContainer, Color(0xFFFFE3AC))[i]
                Column((if (compact) Modifier.fillMaxWidth() else Modifier.weight(1f)).background(tint, RoundedCornerShape(32.dp))
                    .padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Column(Modifier.fillMaxWidth().heightIn(min = if (compact) 0.dp else 185.dp)) {
                        Text(titles[i], color = if (i == 0) colors.onSurface else Color(0xFF122038), style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(10.dp))
                        Text(descriptions[i], color = if (i == 0) colors.onSurface else Color(0xFF233449), lineHeight = 24.sp)
                    }
                    Spacer(Modifier.height(20.dp))
                    Image(painterResource(images[i]), titles[i] + " on Android",
                        Modifier.widthIn(max = 238.dp).fillMaxWidth().aspectRatio(459f / 1024f).clip(RoundedCornerShape(25.dp)))
                }
            }
        }
    }
}

@Composable
private fun Downloads(modifier: Modifier, compact: Boolean, tiny: Boolean) {
    var revision by remember { mutableIntStateOf(0) }
    DisposableEffect(Unit) {
        val refresh: (Event) -> Unit = { revision++ }
        document.addEventListener("releases-ready", refresh)
        onDispose { document.removeEventListener("releases-ready", refresh) }
    }
    Column(modifier.background(colors.surfaceContainer, RoundedCornerShape(36.dp)).padding(if (tiny) 22.dp else 44.dp),
        verticalArrangement = Arrangement.spacedBy(25.dp)) {
        Title("Get IronKey", tiny)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
            for (id in listOf("apk", "extension")) {
                val android = id == "apk"
                val version = remember(revision, id) { link(id).getAttribute("data-version") ?: "Archived preview · $archive" }
                Column(if (compact) Modifier.fillMaxWidth() else Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (android) "Android" else "Browser extension", style = MaterialTheme.typography.titleLarge)
                    Text(if (android) "Universal APK" else "Chrome, Edge and Firefox · MV3 ZIP", color = colors.onSurfaceVariant)
                    if (!link(id).hidden) Text(version, style = MaterialTheme.typography.bodyMedium)
                    Action(if (link(id).hidden) "View releases" else if (android) "Download APK" else "Download ZIP",
                        if (android) Res.drawable.ic_android else Res.drawable.ic_extension, !android) { download(id) }
                }
            }
        }
        if (link("apk").getAttribute("href")?.endsWith("-release.apk") == true) {
            Text("This Android preview uses an older signing key. Make and verify an encrypted backup before uninstalling to switch builds.",
                color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        FlowRow {
            if (!link("checksum").hidden) TextButton({ download("checksum") }) { Text("APK checksums") }
            TextButton({ window.location.href = "$repo/releases" }) { Text("Release notes") }
        }
    }
}

@Composable
private fun Credits(modifier: Modifier) {
    FlowRow(modifier.padding(bottom = 36.dp), horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("A project by Quanta Lab", Modifier.padding(vertical = 14.dp), fontWeight = FontWeight.Bold)
        for ((text, url) in listOf("Telegram @pyrexus" to "https://t.me/pyrexus", "GitHub" to repo,
            "Web design by Ayush K" to "https://github.com/Pyrexus")) {
            TextButton({ window.location.href = url }) { Text(text, fontSize = 14.sp) }
        }
    }
}
