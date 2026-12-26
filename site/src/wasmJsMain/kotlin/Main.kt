@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package ironkey

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.ComposeViewport
import ironkey.resources.Res
import ironkey.resources.accounts_expressive
import ironkey.resources.film
import ironkey.resources.hero_banner
import ironkey.resources.ic_android
import ironkey.resources.ic_backup
import ironkey.resources.ic_check
import ironkey.resources.ic_dark_mode
import ironkey.resources.ic_download
import ironkey.resources.ic_extension
import ironkey.resources.ic_fingerprint
import ironkey.resources.ic_import_export
import ironkey.resources.ic_ironkey_mark
import ironkey.resources.ic_key
import ironkey.resources.ic_license
import ironkey.resources.ic_light_mode
import ironkey.resources.ic_lock
import ironkey.resources.ic_no_photography
import ironkey.resources.ic_open_in_new
import ironkey.resources.ic_palette
import ironkey.resources.ic_play_arrow
import ironkey.resources.ic_qr_code_scanner
import ironkey.resources.ic_search
import ironkey.resources.ic_shield
import ironkey.resources.ic_support_agent
import ironkey.resources.ic_timer
import ironkey.resources.ic_update
import ironkey.resources.ic_wifi_off
import ironkey.resources.import_export_expressive
import ironkey.resources.settings_expressive
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event

private const val REPO_URL = "https://github.com/Pyrexus/ironkey"
private const val TELEGRAM_URL = "https://t.me/pyrexus"
private const val AUTHOR_URL = "https://github.com/Pyrexus"
private const val ARCHIVE_TAG = "v0.2.0-alpha01"

fun main() {
    ComposeViewport("compose", configure = { fontFallbackUrl = null }) {
        IronTheme { LandingPage() }
    }
}

private fun link(id: String) = document.getElementById(id) as HTMLElement

private fun download(id: String) {
    val file = link(id)
    if (file.hidden) window.location.href = "$REPO_URL/releases" else file.click()
}

private fun openUrl(url: String) {
    window.open(url, "_blank", "noopener")
}

private fun playFilm() {
    document.dispatchEvent(Event("play-film"))
}

private fun showOverview() {
    document.dispatchEvent(Event("show-overview"))
}

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
@JsFun(
    """(visible, left, top, width, height, clipTop, radius, shouldPlay) => {
        document.dispatchEvent(new CustomEvent('sync-inline-film', {
            detail: { visible, left, top, width, height, clipTop, radius, shouldPlay }
        }));
    }""",
)
private external fun syncInlineFilm(
    visible: Boolean,
    left: Double,
    top: Double,
    width: Double,
    height: Double,
    clipTop: Double,
    radius: Double,
    shouldPlay: Boolean,
)

private enum class Section(val index: Int) {
    Home(0),
    Film(1),
    Features(2),
    Gallery(3),
    Theme(4),
    Downloads(5),
    Credits(6),
}

@Composable
private fun LandingPage() {
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    fun go(section: Section) {
        scope.launch {
            if (reduceMotion) list.scrollToItem(section.index) else list.animateScrollToItem(section.index)
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background)) {
        val compact = maxWidth < 940.dp
        val tiny = maxWidth < 520.dp
        val gutter = if (tiny) 16.dp else 32.dp
        val width = minOf(maxWidth - gutter * 2, 1220.dp)
        val phone = remember { Demo() }
        var navBottomPx by remember { mutableFloatStateOf(86f) }

        Column(Modifier.fillMaxSize().background(colors.background), horizontalAlignment = Alignment.CenterHorizontally) {
            // Floating Expressive Navigation Pill
            FloatingTopNav(
                width = width,
                compact = compact,
                tiny = tiny,
                currentIndex = list.firstVisibleItemIndex,
                onNavigate = ::go,
                modifier = Modifier
                    .padding(top = if (tiny) 10.dp else 14.dp, bottom = if (tiny) 6.dp else 8.dp)
                    .onGloballyPositioned { coords ->
                        navBottomPx = coords.boundsInRoot().bottom
                    },
            )

            Box(Modifier.fillMaxWidth().weight(1f)) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = list,
                    contentPadding = PaddingValues(top = if (tiny) 10.dp else 16.dp, bottom = 44.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (tiny) 58.dp else 92.dp),
                ) {
                    item(key = "home", contentType = "home") {
                        HeroSection(Modifier.width(width), phone, compact, tiny)
                    }
                    item(key = "film", contentType = "film") {
                        FilmSection(Modifier.width(width), tiny, navBottomPx)
                    }
                    item(key = "features", contentType = "features") {
                        FeatureBentoSection(Modifier.width(width), compact, tiny)
                    }
                    item(key = "gallery", contentType = "gallery") {
                        GallerySection(Modifier.width(width), compact, tiny)
                    }
                    item(key = "theme", contentType = "theme") {
                        ThemeStudioSection(Modifier.width(width), compact, tiny)
                    }
                    item(key = "downloads", contentType = "downloads") {
                        DownloadsSection(Modifier.width(width), compact, tiny)
                    }
                    item(key = "credits", contentType = "credits") {
                        FooterSection(Modifier.width(width), compact, tiny)
                    }
                }

                if (!compact) {
                    VerticalScrollbar(
                        adapter = rememberScrollbarAdapter(list),
                        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingTopNav(
    width: androidx.compose.ui.unit.Dp,
    compact: Boolean,
    tiny: Boolean,
    currentIndex: Int,
    onNavigate: (Section) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.width(width),
        shape = CircleShape,
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.65f)),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (tiny) 58.dp else 64.dp)
                .padding(horizontal = if (tiny) 10.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onNavigate(Section.Home) }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                ShapedBadge(
                    shape = MaterialShapes.Cookie9Sided.toShape(),
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    size = 36.dp,
                ) {
                    Symbol(Res.drawable.ic_ironkey_mark, 20, tint = colors.onPrimary)
                }
                Text(
                    text = "IronKey",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    letterSpacing = (-0.6).sp,
                    color = colors.onSurface,
                )
            }

            Spacer(Modifier.weight(1f))

            if (!compact) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val items = listOf(
                        Section.Film to "Film",
                        Section.Features to "Features",
                        Section.Gallery to "Gallery",
                        Section.Theme to "Theme",
                    )
                    for ((section, label) in items) {
                        val active = currentIndex == section.index
                        val pillBg by animateColorAsState(
                            if (active) colors.primaryContainer else Color.Transparent,
                            if (reduceMotion) snap() else tween(200),
                        )
                        Surface(
                            shape = CircleShape,
                            color = pillBg,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onNavigate(section) },
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
                            )
                        }
                    }
                    TextButton(onClick = { openUrl(REPO_URL) }, shapes = ButtonDefaults.shapes()) {
                        Text("GitHub", color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.width(4.dp))
                        Symbol(Res.drawable.ic_open_in_new, 15, tint = colors.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.weight(1f))
            }

            ModeSwitch()
            Spacer(Modifier.width(if (tiny) 4.dp else 8.dp))
            if (tiny) {
                FilledIconButton(
                    onClick = { onNavigate(Section.Downloads) },
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Symbol(Res.drawable.ic_download, 20, "Downloads", tint = colors.onPrimary)
                }
            } else {
                Button(
                    onClick = { onNavigate(Section.Downloads) },
                    shapes = ButtonDefaults.shapes(),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    modifier = Modifier.height(44.dp),
                ) {
                    Symbol(Res.drawable.ic_download, 18)
                    Spacer(Modifier.width(7.dp))
                    Text("Downloads", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun ModeSwitch() {
    val prefs = appearance.current
    IconButton(
        onClick = { prefs.toggleDark() },
        shapes = IconButtonDefaults.shapes(),
    ) {
        if (prefs.dark) {
            Symbol(Res.drawable.ic_light_mode, 22, "Light mode", tint = colors.onSurface)
        } else {
            Symbol(Res.drawable.ic_dark_mode, 22, "Dark mode", tint = colors.onSurface)
        }
    }
}

@Composable
private fun HeroSection(
    modifier: Modifier,
    phone: Demo,
    compact: Boolean,
    tiny: Boolean,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(28.dp)) {
        if (compact) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                HeroCopy(Modifier.fillMaxWidth(), compact = true, tiny = tiny)
                Stage(phone, minOf(520.dp, if (tiny) 360.dp else 520.dp))
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                HeroCopy(Modifier.weight(1.06f), compact = false, tiny = false)
                Stage(phone, 540.dp)
            }
        }

        // Clean Expressive Highlights Strip
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, if (compact) Alignment.CenterHorizontally else Alignment.Start),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PillTag("Android & Browser Extension", Res.drawable.ic_shield, colors.primaryContainer, colors.onPrimaryContainer)
            PillTag("AES-256-GCM Encryption", Res.drawable.ic_lock, colors.secondaryContainer, colors.onSecondaryContainer)
            PillTag("Zero Tracking · Offline", Res.drawable.ic_wifi_off, colors.tertiaryContainer, colors.onTertiaryContainer)
            PillTag("Google Sans Flex · M3E", Res.drawable.ic_palette, colors.surfaceContainerHigh, colors.onSurface)
            PillTag("GPL-3.0 Open Source", Res.drawable.ic_license, colors.surfaceContainerHigh, colors.onSurface)
        }
    }
}

@Composable
private fun HeroCopy(modifier: Modifier, compact: Boolean, tiny: Boolean) {
    val prefs = appearance.current
    val headlineSize = if (tiny) 48.sp else if (compact) 62.sp else 78.sp
    Column(
        modifier = modifier,
        horizontalAlignment = if (compact) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        PillTag(
            label = "Offline-first · Open source",
            icon = Res.drawable.ic_wifi_off,
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        )
        Spacer(Modifier.height(22.dp))
        Text(
            text = "Your codes.",
            modifier = Modifier.semantics { heading() },
            color = colors.onSurface,
            fontSize = headlineSize,
            lineHeight = (headlineSize.value * 1.02f).sp,
            letterSpacing = (-headlineSize.value * 0.045f).sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = if (compact) TextAlign.Center else TextAlign.Start,
        )
        Text(
            text = "Your device.",
            modifier = Modifier.semantics { heading() },
            color = colors.primary,
            fontSize = headlineSize,
            lineHeight = (headlineSize.value * 1.02f).sp,
            letterSpacing = (-headlineSize.value * 0.045f).sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = if (compact) TextAlign.Center else TextAlign.Start,
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = "A fast, private, open-source two-factor authenticator crafted in pure Jetpack Compose and Material You Expressive. Available for Android and as a browser extension — no account, no cloud, no tracking.",
            modifier = Modifier.widthIn(max = 520.dp),
            color = colors.onSurfaceVariant,
            fontSize = if (tiny) 16.sp else 18.sp,
            lineHeight = if (tiny) 24.sp else 28.sp,
            textAlign = if (compact) TextAlign.Center else TextAlign.Start,
        )
        Spacer(Modifier.height(28.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, if (compact) Alignment.CenterHorizontally else Alignment.Start),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Action("Android APK", Res.drawable.ic_android) { download("apk") }
            Action("Extension", Res.drawable.ic_extension, tonal = true) { download("extension") }
            Action("Watch film", Res.drawable.ic_play_arrow, outlined = true) { playFilm() }
        }
        Spacer(Modifier.height(24.dp))
        Surface(
            shape = CircleShape,
            color = colors.surfaceContainer,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Swatches(compact = tiny)
                if (!tiny) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = prefs.palette.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    tiny: Boolean,
    center: Boolean = false,
) {
    Column(
        horizontalAlignment = if (center) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PillTag(
            label = eyebrow,
            containerColor = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
        )
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            color = colors.onSurface,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (tiny) 32.sp else 46.sp,
            lineHeight = if (tiny) 36.sp else 50.sp,
            letterSpacing = if (tiny) (-1.2).sp else (-2.0).sp,
            textAlign = if (center) TextAlign.Center else TextAlign.Start,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.widthIn(max = 620.dp),
                textAlign = if (center) TextAlign.Center else TextAlign.Start,
            )
        }
    }
}

@Composable
private fun FilmSection(modifier: Modifier, tiny: Boolean, navBottomPx: Float) {
    val density = LocalDensity.current.density
    val cornerRadiusDp = if (tiny) 24f else 34f

    DisposableEffect(Unit) {
        onDispose {
            syncInlineFilm(false, 0.0, 0.0, 0.0, 0.0, 0.0, cornerRadiusDp.toDouble(), false)
        }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        SectionHeading(
            eyebrow = "PRODUCT FILM",
            title = "See IronKey in motion",
            subtitle = "Scalloped Material shapes, smooth wavy countdowns, rolling digits and fluid expressive transitions — captured straight from the app.",
            tiny = tiny,
        )

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (!tiny) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 18.dp, y = (-20).dp)
                        .size(96.dp)
                        .background(colors.tertiaryContainer.copy(alpha = 0.78f), MaterialShapes.SoftBurst.toShape()),
                )
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-18).dp, y = 18.dp)
                        .size(84.dp)
                        .background(colors.primaryContainer.copy(alpha = 0.85f), MaterialShapes.Clover4Leaf.toShape()),
                )
            }

            Surface(
                shape = RoundedCornerShape(cornerRadiusDp.dp),
                color = colors.surfaceContainer,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.65f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(cornerRadiusDp.dp))
                    .clickable(role = Role.Button, onClickLabel = "Play film") { playFilm() },
            ) {
                Column(Modifier.fillMaxWidth()) {
                    // 16:9 frame — inline muted HTML5 video auto-plays here when scrolled into view
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(Color(0xFF0A0D16))
                            .onGloballyPositioned { coords ->
                                val rect = coords.boundsInRoot()
                                val leftCss = (rect.left / density).toDouble()
                                val topCss = (rect.top / density).toDouble()
                                val widthCss = (rect.width / density).toDouble()
                                val heightCss = (rect.height / density).toDouble()
                                val navCss = (navBottomPx / density).toDouble()
                                val viewportH = window.innerHeight.toDouble()
                                val visibleTop = maxOf(topCss, navCss)
                                val visibleBottom = minOf(topCss + heightCss, viewportH)
                                val visibleHeight = (visibleBottom - visibleTop).coerceAtLeast(0.0)
                                val isVisible = widthCss > 0.0 && heightCss > 0.0 && visibleHeight > 0.0
                                val shouldPlay = isVisible && (visibleHeight / heightCss) >= 0.35
                                val clipTop = (navCss - topCss).coerceAtLeast(0.0)
                                syncInlineFilm(
                                    visible = isVisible,
                                    left = leftCss,
                                    top = topCss,
                                    width = widthCss,
                                    height = heightCss,
                                    clipTop = clipTop,
                                    radius = cornerRadiusDp.toDouble(),
                                    shouldPlay = shouldPlay,
                                )
                            },
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.film),
                            contentDescription = "IronKey Product Tour video",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (tiny) 18.dp else 26.dp, vertical = if (tiny) 14.dp else 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "IronKey Product Tour",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private data class BentoFeature(
    val title: String,
    val body: String,
    val icon: DrawableResource,
    val shape: @Composable () -> Shape,
    val accent: Int, // 0=primary, 1=secondary, 2=tertiary, 3=surface
)

@Composable
private fun FeatureBentoSection(modifier: Modifier, compact: Boolean, tiny: Boolean) {
    val features = remember {
        listOf(
            BentoFeature(
                "Offline & Encrypted",
                "Zero cloud, zero telemetry, zero tracking. Every secret is encrypted at rest with AES-256-GCM using hardware-backed keys where available.",
                Res.drawable.ic_wifi_off,
                { MaterialShapes.Cookie9Sided.toShape() },
                0,
            ),
            BentoFeature(
                "QR & Batch Migration",
                "Scan QR codes, decode gallery images, paste otpauth:// links, or migrate from Google Authenticator multi-QR, Aegis, 2FAS and andOTP with duplicate detection.",
                Res.drawable.ic_qr_code_scanner,
                { MaterialShapes.Clover4Leaf.toShape() },
                1,
            ),
            BentoFeature(
                "Fast & Standards-Based",
                "Instant search, pinned favorites, groups, and smooth performance across thousands of accounts. RFC 6238/4226 TOTP & HOTP with SHA-1/256/512 and 6–8 digits.",
                Res.drawable.ic_search,
                { MaterialShapes.SoftBurst.toShape() },
                2,
            ),
            BentoFeature(
                "Material 3 Expressive",
                "Google Sans Flex variable typography, floating pill navigation, silky wavy progress indicators, rolling digit animations, Light/Dark/AMOLED and dynamic color.",
                Res.drawable.ic_palette,
                { MaterialShapes.Flower.toShape() },
                3,
            ),
            BentoFeature(
                "Biometric & Screen Guard",
                "Lock your vault with fingerprint, face or device credential. Block screenshots and recents previews, hide codes until tapped, and auto-clear the clipboard.",
                Res.drawable.ic_fingerprint,
                { MaterialShapes.Cookie6Sided.toShape() },
                3,
            ),
            BentoFeature(
                "Encrypted .ik Backups",
                "Export password-protected AES-256-GCM vault backups anytime and restore them cleanly on your next phone — completely under your control.",
                Res.drawable.ic_backup,
                { MaterialShapes.Cookie12Sided.toShape() },
                3,
            ),
            BentoFeature(
                "Android + Web Extension",
                "Run IronKey as a universal Android APK with optional verified GitHub in-app updates, or load the Manifest V3 browser extension in Chrome, Edge & Firefox.",
                Res.drawable.ic_extension,
                { MaterialShapes.Cookie9Sided.toShape() },
                0,
            ),
            BentoFeature(
                "No Screenshots. No Leaks.",
                "Tap-to-reveal keeps codes hidden in public, FLAG_SECURE blocks captures, and copied codes automatically expire from your clipboard.",
                Res.drawable.ic_no_photography,
                { MaterialShapes.SoftBurst.toShape() },
                2,
            ),
            BentoFeature(
                "100% Open Source",
                "Released under GNU GPL-3.0 by Quanta Lab with reproducible SHA-256 checksums on every release — verify everything yourself.",
                Res.drawable.ic_license,
                { MaterialShapes.Clover4Leaf.toShape() },
                1,
            ),
        )
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(26.dp)) {
        SectionHeading(
            eyebrow = "CLEAN UI & FEATURES",
            title = "Crafted for speed, engineered for privacy",
            subtitle = "Every detail uses authentic Material 3 Expressive components, shapes, motion physics and tonal palettes — with zero bloat.",
            tiny = tiny,
        )

        val columns = if (tiny) 1 else if (compact) 2 else 3
        val rows = features.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            for (row in rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    for (feature in row) {
                        val (container, onContainer, badgeBg, badgeFg) = when (feature.accent) {
                            0 -> listOf(colors.primaryContainer, colors.onPrimaryContainer, colors.primary, colors.onPrimary)
                            1 -> listOf(colors.secondaryContainer, colors.onSecondaryContainer, colors.secondary, colors.onSecondary)
                            2 -> listOf(colors.tertiaryContainer, colors.onTertiaryContainer, colors.tertiary, colors.onTertiary)
                            else -> listOf(colors.surfaceContainer, colors.onSurface, colors.primaryContainer, colors.onPrimaryContainer)
                        }
                        val secondaryText = if (feature.accent == 3) colors.onSurfaceVariant else onContainer.copy(alpha = 0.86f)
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = container,
                            border = if (feature.accent == 3) BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)) else null,
                            modifier = Modifier.weight(1f).heightIn(min = if (tiny) 0.dp else 210.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                ShapedIcon(
                                    resource = feature.icon,
                                    shape = feature.shape(),
                                    containerColor = badgeBg,
                                    contentColor = badgeFg,
                                    size = 52.dp,
                                    iconSize = 24,
                                )
                                Text(
                                    text = feature.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = onContainer,
                                )
                                Text(
                                    text = feature.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = secondaryText,
                                    lineHeight = 22.sp,
                                )
                            }
                        }
                    }
                    repeat(columns - row.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun GallerySection(modifier: Modifier, compact: Boolean, tiny: Boolean) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SectionHeading(
                eyebrow = "APP SCREENSHOTS",
                title = "Inside the app",
                subtitle = "Real captures from IronKey for Android showcasing the expressive vault, Rose dark settings, and import tools.",
                tiny = tiny,
            )
            FilledTonalButton(
                onClick = ::showOverview,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.height(48.dp).align(Alignment.Bottom),
            ) {
                Text("View overview", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(7.dp))
                Symbol(Res.drawable.ic_open_in_new, 17)
            }
        }

        // README Hero Banner Showcase
        Surface(
            shape = RoundedCornerShape(if (tiny) 22.dp else 34.dp),
            color = colors.surfaceContainer,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(if (tiny) 22.dp else 34.dp))
                .clickable(role = Role.Button, onClickLabel = "Enlarge IronKey overview") { showOverview() },
        ) {
            Image(
                painter = painterResource(Res.drawable.hero_banner),
                contentDescription = "IronKey Material 3 Expressive overview banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(1200f / 640f),
            )
        }

        // 3 Real Android Screenshots (fully theme-aware containers!)
        val items = listOf(
            Triple(
                "Accounts · Expressive",
                "Search instantly, pin favorites, watch the smooth wavy timer and tap any card to copy.",
                Res.drawable.accounts_expressive to Res.drawable.ic_shield,
            ),
            Triple(
                "Settings · Dark Rose",
                "Segmented cards, Dynamic Color, curated Material You palettes, biometric lock & privacy controls.",
                Res.drawable.settings_expressive to Res.drawable.ic_palette,
            ),
            Triple(
                "Import / Export",
                "Scan QR codes, decode gallery images, migrate from Google Authenticator, Aegis or 2FAS, and export .ik backups.",
                Res.drawable.import_export_expressive to Res.drawable.ic_import_export,
            ),
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items.forEachIndexed { idx, (title, body, media) ->
                val (container, onContainer, badgeBg, badgeFg) = when (idx) {
                    0 -> listOf(colors.primaryContainer, colors.onPrimaryContainer, colors.primary, colors.onPrimary)
                    1 -> listOf(colors.secondaryContainer, colors.onSecondaryContainer, colors.secondary, colors.onSecondary)
                    else -> listOf(colors.tertiaryContainer, colors.onTertiaryContainer, colors.tertiary, colors.onTertiary)
                }
                val shape = when (idx) {
                    0 -> MaterialShapes.Cookie9Sided.toShape()
                    1 -> MaterialShapes.Clover4Leaf.toShape()
                    else -> MaterialShapes.Cookie6Sided.toShape()
                }
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = container,
                    modifier = if (compact) Modifier.fillMaxWidth() else Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().heightIn(min = if (compact) 0.dp else 138.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ShapedIcon(media.second, shape, badgeBg, badgeFg, size = 44.dp, iconSize = 21)
                            Text(title, style = MaterialTheme.typography.titleLarge, color = onContainer)
                            Text(body, style = MaterialTheme.typography.bodyMedium, color = onContainer.copy(alpha = 0.86f))
                        }
                        Box(
                            modifier = Modifier
                                .widthIn(max = 248.dp)
                                .fillMaxWidth()
                                .shadow(4.dp, RoundedCornerShape(28.dp))
                                .background(Color(0xFF14161D), RoundedCornerShape(28.dp))
                                .border(1.5.dp, Color(0xFF3E4454), RoundedCornerShape(28.dp))
                                .padding(5.dp),
                        ) {
                            Image(
                                painter = painterResource(media.first),
                                contentDescription = "$title screenshot on Android",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(459f / 1024f)
                                    .clip(RoundedCornerShape(23.dp)),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeStudioSection(modifier: Modifier, compact: Boolean, tiny: Boolean) {
    val prefs = appearance.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(if (tiny) 28.dp else 38.dp),
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.padding(if (tiny) 22.dp else 40.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            SectionHeading(
                eyebrow = "LIVE THEME STUDIO",
                title = "Make it yours",
                subtitle = "Test IronKey's Material You palettes and Light, Dark & AMOLED modes right now. Every surface, icon and control across the site responds smoothly.",
                tiny = tiny,
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surfaceContainerHigh,
                    modifier = if (compact) Modifier.fillMaxWidth() else Modifier.weight(1f),
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Surface mode", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                        ModeSegmentedToggle(modifier = Modifier.fillMaxWidth())
                    }
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surfaceContainerHigh,
                    modifier = if (compact) Modifier.fillMaxWidth() else Modifier.weight(1.25f),
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Accent palette", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                            PillTag(prefs.palette.name, containerColor = colors.primary, contentColor = colors.onPrimary)
                        }
                        Swatches(compact = tiny)
                    }
                }
            }

            // Live tonal role preview chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RoleChip("Primary", colors.primary, colors.onPrimary)
                RoleChip("Primary Container", colors.primaryContainer, colors.onPrimaryContainer)
                RoleChip("Secondary Container", colors.secondaryContainer, colors.onSecondaryContainer)
                RoleChip("Tertiary Container", colors.tertiaryContainer, colors.onTertiaryContainer)
            }
        }
    }
}

@Composable
private fun RoleChip(label: String, bg: Color, fg: Color) {
    Surface(shape = CircleShape, color = bg, contentColor = fg) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(Modifier.size(10.dp).background(fg, CircleShape))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun DownloadsSection(modifier: Modifier, compact: Boolean, tiny: Boolean) {
    var revision by remember { mutableIntStateOf(0) }
    DisposableEffect(Unit) {
        val refresh: (Event) -> Unit = { revision++ }
        document.addEventListener("releases-ready", refresh)
        onDispose { document.removeEventListener("releases-ready", refresh) }
    }

    val apkVersion = remember(revision) { link("apk").getAttribute("data-version") ?: "Archived preview · $ARCHIVE_TAG" }
    val extVersion = remember(revision) { link("extension").getAttribute("data-version") ?: "Archived preview · $ARCHIVE_TAG" }
    val apkHidden = remember(revision) { link("apk").hidden }
    val extHidden = remember(revision) { link("extension").hidden }
    val checksumHidden = remember(revision) { link("checksum").hidden }
    val legacyKey = remember(revision) { link("apk").getAttribute("href")?.endsWith("-release.apk") == true }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(if (tiny) 28.dp else 40.dp),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.padding(if (tiny) 22.dp else 44.dp),
            verticalArrangement = Arrangement.spacedBy(26.dp),
        ) {
            SectionHeading(
                eyebrow = "LATEST RELEASES",
                title = "Get IronKey",
                subtitle = "Download the latest verified GitHub release directly — universal APK for Android and Manifest V3 ZIP for desktop browsers.",
                tiny = tiny,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                @Composable
                fun androidCard(mod: Modifier) {
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = colors.primaryContainer,
                        modifier = mod,
                    ) {
                        Column(Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ShapedIcon(Res.drawable.ic_android, MaterialShapes.Cookie9Sided.toShape(), colors.primary, colors.onPrimary, size = 56.dp, iconSize = 28)
                                PillTag(apkVersion, containerColor = colors.surfaceContainerLowest, contentColor = colors.onSurface)
                            }
                            Text("Android", style = MaterialTheme.typography.headlineMedium, color = colors.onPrimaryContainer)
                            Text(
                                "Universal APK with verified in-app GitHub updates. Works offline with zero telemetry.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onPrimaryContainer.copy(alpha = 0.86f),
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Action(
                                    label = if (apkHidden) "View releases" else "Download APK",
                                    icon = Res.drawable.ic_download,
                                ) { download("apk") }
                                if (!checksumHidden) {
                                    Action("SHA-256", Res.drawable.ic_check, tonal = true) { download("checksum") }
                                }
                            }
                        }
                    }
                }

                @Composable
                fun extensionCard(mod: Modifier) {
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = colors.secondaryContainer,
                        modifier = mod,
                    ) {
                        Column(Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ShapedIcon(Res.drawable.ic_extension, MaterialShapes.Clover4Leaf.toShape(), colors.secondary, colors.onSecondary, size = 56.dp, iconSize = 28)
                                PillTag(extVersion, containerColor = colors.surfaceContainerLowest, contentColor = colors.onSurface)
                            }
                            Text("Browser extension", style = MaterialTheme.typography.headlineMedium, color = colors.onSecondaryContainer)
                            Text(
                                "Manifest V3 ZIP compatible with Chrome, Edge & Firefox. Keep your offline codes right beside your browser.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSecondaryContainer.copy(alpha = 0.86f),
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Action(
                                    label = if (extHidden) "View releases" else "Download ZIP",
                                    icon = Res.drawable.ic_download,
                                ) { download("extension") }
                            }
                        }
                    }
                }

                if (compact) {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        androidCard(Modifier.fillMaxWidth())
                        extensionCard(Modifier.fillMaxWidth())
                    }
                } else {
                    androidCard(Modifier.weight(1f))
                    extensionCard(Modifier.weight(1f))
                }
            }

            if (legacyKey) {
                Surface(shape = RoundedCornerShape(18.dp), color = colors.surfaceContainer) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Symbol(Res.drawable.ic_update, 20, tint = colors.primary)
                        Text(
                            "This Android preview uses an older signing key. Make and verify an encrypted backup before uninstalling to switch builds.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PillTag("Windows · macOS · Linux coming soon", Res.drawable.ic_key, colors.surfaceContainer, colors.onSurfaceVariant)
                PillTag("Verify: sha256sum -c SHA256SUMS.txt", Res.drawable.ic_lock, colors.surfaceContainer, colors.onSurfaceVariant)
                TextButton(onClick = { openUrl("$REPO_URL/releases") }, shapes = ButtonDefaults.shapes()) {
                    Text("Release notes")
                    Spacer(Modifier.width(4.dp))
                    Symbol(Res.drawable.ic_open_in_new, 15)
                }
                TextButton(onClick = { openUrl("$REPO_URL/blob/main/SECURITY.md") }, shapes = ButtonDefaults.shapes()) {
                    Text("Security policy")
                }
            }
        }
    }
}

@Composable
private fun FooterSection(modifier: Modifier, compact: Boolean, tiny: Boolean) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(if (tiny) 26.dp else 34.dp),
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(if (tiny) 22.dp else 36.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ShapedBadge(
                        shape = MaterialShapes.Cookie9Sided.toShape(),
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                        size = 44.dp,
                    ) {
                        Symbol(Res.drawable.ic_ironkey_mark, 24, tint = colors.onPrimary)
                    }
                    Column {
                        Text("IronKey", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = colors.onSurface)
                        Text("A project from Quanta Lab · GNU GPL-3.0", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = { openUrl(TELEGRAM_URL) },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Symbol(Res.drawable.ic_support_agent, 18)
                        Spacer(Modifier.width(7.dp))
                        Text("Telegram @pyrexus", style = MaterialTheme.typography.labelLarge)
                    }
                    TextButton(onClick = { openUrl(REPO_URL) }, shapes = ButtonDefaults.shapes()) {
                        Text("GitHub")
                        Spacer(Modifier.width(4.dp))
                        Symbol(Res.drawable.ic_open_in_new, 15)
                    }
                    TextButton(onClick = { openUrl("$REPO_URL/releases") }, shapes = ButtonDefaults.shapes()) {
                        Text("Releases")
                    }
                }
            }

            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (compact) Arrangement.Center else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!compact) {
                    Text(
                        text = "Built with Jetpack Compose Multiplatform & Material 3 Expressive",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { openUrl(AUTHOR_URL) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "Web design by",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = "Ayush K",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                    )
                }
            }
        }
    }
}
