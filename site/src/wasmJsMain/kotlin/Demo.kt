@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package ironkey

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ironkey.resources.Res
import ironkey.resources.ic_add
import ironkey.resources.ic_battery_full
import ironkey.resources.ic_check
import ironkey.resources.ic_close
import ironkey.resources.ic_content_copy
import ironkey.resources.ic_fingerprint
import ironkey.resources.ic_ironkey_mark
import ironkey.resources.ic_lock
import ironkey.resources.ic_push_pin
import ironkey.resources.ic_qr_code_scanner
import ironkey.resources.ic_search
import ironkey.resources.ic_settings
import ironkey.resources.ic_settings_outline
import ironkey.resources.ic_shield
import ironkey.resources.ic_shield_outline
import ironkey.resources.ic_signal_cellular_alt
import ironkey.resources.ic_visibility
import ironkey.resources.ic_visibility_off
import kotlin.math.abs
import kotlin.time.Clock
import kotlinx.coroutines.delay

class Demo {
    val query = TextFieldState()
    var settings by mutableStateOf(false)
    var extra by mutableStateOf(false)
    var selectedGroup by mutableStateOf("All")
    var hideCodes by mutableStateOf(false)
    var showNextCode by mutableStateOf(true)
    var revealed by mutableStateOf(setOf<String>())
    var copied by mutableStateOf("")
}

private data class SampleEntry(
    val name: String,
    val account: String,
    val group: String,
    val pinned: Boolean = false,
)

private val BaseSamples = listOf(
    SampleEntry("GitHub", "octocat@github.com", "Dev", pinned = true),
    SampleEntry("Google", "hello@quantalab.dev", "Personal"),
    SampleEntry("Discord", "@pyrexus", "Personal"),
)

private val ExtraSample = SampleEntry("Quanta Lab", "admin@quantalab.dev", "Dev", pinned = true)

@Composable
fun Stage(demo: Demo, width: Dp) {
    val art = minOf(width, 560.dp)
    val shift = minOf(art * 0.42f, 224.dp)
    val tilt = if (reduceMotion) null else rememberInfiniteTransition().animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(9000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    )
    val drift = if (reduceMotion) null else rememberInfiniteTransition().animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(5200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    )
    val spin = if (reduceMotion) null else rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(26000, easing = LinearEasing), RepeatMode.Restart),
    )

    Box(
        modifier = Modifier.width(width).height(668.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Primary scalloped backdrop shape
        Box(
            Modifier
                .size(art * 0.96f)
                .graphicsLayer { rotationZ = tilt?.value ?: 0f }
                .background(colors.primaryContainer.copy(alpha = 0.72f), MaterialShapes.Cookie12Sided.toShape()),
        )

        if (width >= 390.dp) {
            // SoftBurst lock badge (top-left)
            Box(
                modifier = Modifier
                    .offset(-shift + 10.dp, (-188).dp + (drift?.value ?: 0f).dp)
                    .rotate(-14f)
                    .size(art * 0.165f)
                    .shadow(10.dp, MaterialShapes.SoftBurst.toShape(), spotColor = colors.secondaryContainer)
                    .background(colors.tertiaryContainer, MaterialShapes.SoftBurst.toShape()),
                contentAlignment = Alignment.Center,
            ) {
                Symbol(Res.drawable.ic_lock, 30, tint = colors.onTertiaryContainer)
            }

            // Clover fingerprint badge (bottom-right)
            Box(
                modifier = Modifier
                    .offset(shift - 8.dp, 186.dp - (drift?.value ?: 0f).dp)
                    .rotate(14f)
                    .size(art * 0.175f)
                    .shadow(10.dp, MaterialShapes.Clover4Leaf.toShape(), spotColor = colors.primaryContainer)
                    .background(colors.secondaryContainer, MaterialShapes.Clover4Leaf.toShape()),
                contentAlignment = Alignment.Center,
            ) {
                Symbol(Res.drawable.ic_fingerprint, 36, tint = colors.onSecondaryContainer)
            }

            // Small rotating flower accent (top-right)
            Box(
                Modifier
                    .offset(shift - 22.dp, (-238).dp)
                    .graphicsLayer { rotationZ = spin?.value ?: 0f }
                    .size(44.dp)
                    .background(colors.primary, MaterialShapes.Flower.toShape()),
                contentAlignment = Alignment.Center,
            ) {
                Symbol(Res.drawable.ic_qr_code_scanner, 20, tint = colors.onPrimary)
            }

            // Small geometric accent dot (bottom-left)
            Box(
                Modifier
                    .offset(-shift + 24.dp, 232.dp)
                    .size(28.dp)
                    .background(colors.tertiary, MaterialShapes.Cookie6Sided.toShape()),
            )
        }

        Phone(demo)
    }
}

@Composable
private fun Phone(demo: Demo) {
    val frame = RoundedCornerShape(46.dp)
    val screen = RoundedCornerShape(38.dp)
    Box(
        modifier = Modifier
            .width(316.dp)
            .height(642.dp)
            .shadow(
                elevation = 12.dp,
                shape = frame,
                ambientColor = colors.primary.copy(alpha = 0.2f),
                spotColor = colors.primary.copy(alpha = 0.22f),
            )
            .background(Color(0xFF14161D), frame)
            .border(BorderStroke(2.dp, Color(0xFF434857)), frame)
            .padding(8.dp)
            .clip(screen)
            .background(colors.background),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Status bar
            Box(
                modifier = Modifier.fillMaxWidth().height(34.dp).padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "9:41",
                    modifier = Modifier.align(Alignment.CenterStart),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurface,
                )
                Box(Modifier.size(11.dp).background(Color.Black, CircleShape))
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Symbol(Res.drawable.ic_signal_cellular_alt, 14, tint = colors.onSurface)
                    Symbol(Res.drawable.ic_battery_full, 14, tint = colors.onSurface)
                }
            }

            // Expressive compact header card (matches Android app)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = colors.surfaceContainer,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ShapedBadge(
                        shape = MaterialShapes.Cookie9Sided.toShape(),
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                        size = 32.dp,
                    ) {
                        Symbol(Res.drawable.ic_ironkey_mark, 18, tint = colors.onPrimary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (demo.settings) "Settings" else "IronKey",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            letterSpacing = (-0.5).sp,
                            color = colors.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = if (demo.settings) "Interactive preview" else "Offline demo vault",
                            fontSize = 10.sp,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    if (!demo.settings) {
                        val total = if (demo.extra) BaseSamples.size + 1 else BaseSamples.size
                        Surface(shape = CircleShape, color = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer) {
                            Text(
                                text = total.toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        IconButton(
                            onClick = {
                                demo.extra = !demo.extra
                                demo.query.clearText()
                                demo.selectedGroup = "All"
                            },
                            modifier = Modifier.size(34.dp),
                        ) {
                            if (demo.extra) {
                                Symbol(Res.drawable.ic_close, 18, "Remove sample account", tint = colors.onSurface)
                            } else {
                                Symbol(Res.drawable.ic_add, 19, "Add sample account", tint = colors.onSurface)
                            }
                        }
                    }
                }
            }

            Crossfade(
                targetState = demo.settings,
                modifier = Modifier.fillMaxWidth().weight(1f),
                animationSpec = if (reduceMotion) snap() else tween(220),
            ) { settings ->
                if (settings) DemoSettings(demo) else DemoAccounts(demo)
            }

            Spacer(Modifier.height(64.dp))
        }

        // Copied snackbar toast inside phone
        AnimatedVisibility(
            visible = demo.copied.isNotEmpty(),
            enter = fadeIn(tween(180)) + slideInVertically { it / 2 },
            exit = fadeOut(tween(180)) + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 84.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = colors.onSurface,
                contentColor = colors.surface,
                shadowElevation = 6.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Symbol(Res.drawable.ic_check, 15, tint = colors.surface)
                    Text("Copied ${demo.copied} code", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        // Gliding Expressive floating bottom nav toolbar
        HorizontalFloatingToolbar(
            expanded = true,
            colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                toolbarContainerColor = colors.surfaceContainerHigh,
            ),
            contentPadding = PaddingValues(4.dp),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp),
        ) {
            Row(
                modifier = Modifier.width(236.dp).height(44.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (isSettings in listOf(false, true)) {
                    val active = demo.settings == isSettings
                    val label = if (isSettings) "Settings" else "Accounts"
                    val bg by animateColorAsState(
                        if (active) colors.primary else Color.Transparent,
                        if (reduceMotion) snap() else tween(240),
                    )
                    val fg by animateColorAsState(
                        if (active) colors.onPrimary else colors.onSurfaceVariant,
                        if (reduceMotion) snap() else tween(240),
                    )
                    Row(
                        modifier = Modifier
                            .weight(if (active) 1.24f else 0.86f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(bg)
                            .clickable(role = Role.Tab) { demo.settings = isSettings }
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Symbol(
                            resource = when {
                                isSettings && active -> Res.drawable.ic_settings
                                isSettings -> Res.drawable.ic_settings_outline
                                active -> Res.drawable.ic_shield
                                else -> Res.drawable.ic_shield_outline
                            },
                            size = 19,
                            description = if (active) null else label,
                            tint = fg,
                        )
                        if (active) {
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = label,
                                color = fg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }

        // Home gesture pill
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 7.dp)
                .width(76.dp)
                .height(4.dp)
                .background(colors.onSurface.copy(alpha = 0.72f), CircleShape),
        )
    }
}

@Composable
private fun DemoSettings(demo: Demo) {
    val prefs = appearance.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Appearance",
            style = MaterialTheme.typography.labelLarge,
            color = colors.primary,
            modifier = Modifier.padding(start = 4.dp, top = 2.dp),
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colors.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Theme mode", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = colors.onSurface)
                ModeSegmentedToggle(compact = true)
            }
        }
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colors.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Palette", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = colors.onSurface)
                    PillTag(prefs.palette.name, containerColor = colors.primaryContainer, contentColor = colors.onPrimaryContainer)
                }
                Swatches(compact = true)
            }
        }

        Text(
            text = "Vault preview",
            style = MaterialTheme.typography.labelLarge,
            color = colors.primary,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp),
        )
        DemoSwitchRow(
            title = "Hide codes",
            subtitle = "Tap card to reveal",
            icon = if (demo.hideCodes) Res.drawable.ic_visibility_off else Res.drawable.ic_visibility,
            checked = demo.hideCodes,
            onCheckedChange = {
                demo.hideCodes = it
                demo.revealed = emptySet()
            },
        )
        DemoSwitchRow(
            title = "Next code preview",
            subtitle = "Show upcoming TOTP",
            icon = Res.drawable.ic_shield,
            checked = demo.showNextCode,
            onCheckedChange = { demo.showNextCode = it },
        )
        Text(
            text = "Theme controls update the entire website live. All sample codes are fictional.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun DemoSwitchRow(
    title: String,
    subtitle: String,
    icon: org.jetbrains.compose.resources.DrawableResource,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainer,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { onCheckedChange(!checked) },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ShapedIcon(icon, size = 32.dp, iconSize = 16, containerColor = colors.secondaryContainer, contentColor = colors.onSecondaryContainer)
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                Text(subtitle, fontSize = 11.sp, color = colors.onSurfaceVariant)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                thumbContent = {
                    Symbol(
                        if (checked) Res.drawable.ic_check else Res.drawable.ic_close,
                        size = 12,
                        tint = if (checked) colors.primary else colors.onSurfaceVariant,
                    )
                },
                colors = SwitchDefaults.colors(),
            )
        }
    }
}

@Composable
private fun DemoAccounts(demo: Demo) {
    var nowMillis by remember { mutableLongStateOf(Clock.System.now().toEpochMilliseconds()) }
    var progress by remember { mutableFloatStateOf(1f - ((nowMillis % 30_000L) / 30_000f)) }

    // Smooth monotonic frame-rate countdown matching the Android app
    LaunchedEffect(Unit) {
        var anchorMillis = 0L
        var anchorNanos = Long.MIN_VALUE
        while (true) {
            withFrameNanos { frameNanos ->
                val actual = Clock.System.now().toEpochMilliseconds()
                val effective = if (anchorNanos == Long.MIN_VALUE) {
                    anchorMillis = actual
                    anchorNanos = frameNanos
                    actual
                } else {
                    val expected = anchorMillis + (frameNanos - anchorNanos) / 1_000_000L
                    if (abs(actual - expected) > 80L) {
                        anchorMillis = actual
                        anchorNanos = frameNanos
                        actual
                    } else {
                        expected
                    }
                }
                if (effective / 1000L != nowMillis / 1000L) {
                    nowMillis = effective
                }
                progress = 1f - ((effective.mod(30_000L)).toFloat() / 30_000f)
            }
        }
    }

    LaunchedEffect(demo.copied) {
        if (demo.copied.isNotEmpty()) {
            delay(1700)
            demo.copied = ""
        }
    }

    val entries = remember(demo.extra) {
        if (demo.extra) listOf(ExtraSample) + BaseSamples else BaseSamples
    }
    val groups = listOf("All", "Dev", "Personal")
    val q = demo.query.text.trim().toString()
    val visible = entries.filter { entry ->
        (demo.selectedGroup == "All" || entry.group == demo.selectedGroup) &&
            (q.isEmpty() || entry.name.contains(q, ignoreCase = true) || entry.account.contains(q, ignoreCase = true))
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        // Search pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(colors.surfaceContainerHigh, CircleShape)
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Symbol(Res.drawable.ic_search, 17, tint = colors.onSurfaceVariant)
            Spacer(Modifier.width(7.dp))
            BasicTextField(
                state = demo.query,
                modifier = Modifier.weight(1f).semantics { contentDescription = "Search demo accounts" },
                inputTransformation = InputTransformation.maxLengthTrim(36),
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface, fontSize = 13.sp),
                cursorBrush = SolidColor(colors.primary),
                decorator = { input ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (demo.query.text.isEmpty()) {
                            Text("Search accounts", fontSize = 13.sp, color = colors.onSurfaceVariant)
                        }
                        input()
                    }
                },
            )
            if (demo.query.text.isNotEmpty()) {
                IconButton(onClick = { demo.query.clearText() }, modifier = Modifier.size(30.dp)) {
                    Symbol(Res.drawable.ic_close, 16, "Clear search", tint = colors.onSurfaceVariant)
                }
            }
        }

        // Group filter chips
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (group in groups) {
                val selected = demo.selectedGroup == group
                FilterChip(
                    selected = selected,
                    onClick = { demo.selectedGroup = group },
                    label = { Text(group, fontSize = 11.sp, maxLines = 1) },
                    shapes = FilterChipDefaults.shapes(),
                    leadingIcon = if (selected) {
                        { Symbol(Res.drawable.ic_check, 14) }
                    } else null,
                    modifier = Modifier.height(28.dp),
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (visible.isEmpty()) {
                Text(
                    text = "No matching accounts",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
            for (entry in visible) {
                key(entry.name) {
                    SampleAccountCard(
                        entry = entry,
                        epochSeconds = nowMillis / 1000L,
                        progressProvider = { progress },
                        demo = demo,
                    )
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun SampleAccountCard(
    entry: SampleEntry,
    epochSeconds: Long,
    progressProvider: () -> Float,
    demo: Demo,
) {
    val clipboard = LocalClipboardManager.current
    val step = epochSeconds / 30L
    // Fictional preview digits only; never stores or computes real secrets.
    val raw = ((step * 7919L + entry.name.hashCode() * 31L).mod(1_000_000L)).toString().padStart(6, '0')
    val nextRaw = (((step + 1L) * 7919L + entry.name.hashCode() * 31L).mod(1_000_000L)).toString().padStart(6, '0')
    val formatted = raw.take(3) + " " + raw.takeLast(3)
    val nextFormatted = nextRaw.take(3) + " " + nextRaw.takeLast(3)
    val remaining = 30 - (epochSeconds % 30L).toInt()
    val isRevealed = !demo.hideCodes || entry.name in demo.revealed
    val displayCode = if (isRevealed) formatted else "••• •••"
    val urgency = when {
        remaining >= 10 -> 0f
        remaining <= 5 -> 1f
        else -> (10 - remaining) / 5f
    }
    val codeColor by animateColorAsState(
        targetValue = if (isRevealed) lerp(colors.primary, colors.error, urgency) else colors.onSurfaceVariant,
        animationSpec = if (reduceMotion) snap() else tween(200),
    )

    val avatarShape = when (entry.name) {
        "GitHub" -> MaterialShapes.Cookie9Sided.toShape()
        "Google" -> MaterialShapes.Clover4Leaf.toShape()
        "Quanta Lab" -> MaterialShapes.SoftBurst.toShape()
        else -> MaterialShapes.Cookie6Sided.toShape()
    }
    val (avatarBg, avatarFg) = when (entry.name) {
        "GitHub" -> colors.primaryContainer to colors.onPrimaryContainer
        "Google" -> colors.tertiaryContainer to colors.onTertiaryContainer
        "Quanta Lab" -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> colors.primary.copy(alpha = 0.16f) to colors.primary
    }

    val shape = RoundedCornerShape(22.dp)
    Surface(
        shape = shape,
        color = colors.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                role = Role.Button,
                onClickLabel = if (isRevealed) "Copy ${entry.name} demo code" else "Reveal ${entry.name} demo code",
            ) {
                if (!isRevealed) {
                    demo.revealed = demo.revealed + entry.name
                } else {
                    clipboard.setText(AnnotatedString(raw))
                    demo.copied = entry.name
                }
            },
    ) {
        Column(Modifier.padding(horizontal = 13.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ShapedBadge(avatarShape, avatarBg, avatarFg, size = 30.dp) {
                    Text(entry.name.take(1), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(entry.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (entry.pinned) Symbol(Res.drawable.ic_push_pin, 11, tint = colors.tertiary)
                    }
                    Text(entry.account, fontSize = 10.sp, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Surface(shape = CircleShape, color = colors.secondaryContainer, contentColor = colors.onSecondaryContainer) {
                    Text(entry.group, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Row {
                        displayCode.forEachIndexed { idx, ch ->
                            key(idx) {
                                AnimatedContent(
                                    targetState = ch,
                                    transitionSpec = {
                                        if (reduceMotion) {
                                            fadeIn(snap()) togetherWith fadeOut(snap())
                                        } else {
                                            (slideInVertically(tween(240)) { it / 2 } + fadeIn(tween(180)))
                                                .togetherWith(slideOutVertically(tween(240)) { -it / 2 } + fadeOut(tween(160)))
                                                .using(SizeTransform(clip = false))
                                        }
                                    },
                                ) { v ->
                                    Text(
                                        text = v.toString(),
                                        color = codeColor,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 23.sp,
                                        letterSpacing = 0.5.sp,
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = if (!isRevealed) "Tap to reveal" else if (demo.showNextCode) "Next: $nextFormatted" else "Tap to copy",
                        fontSize = 10.sp,
                        color = colors.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = lerp(colors.primaryContainer, colors.errorContainer, urgency),
                    contentColor = lerp(colors.onPrimaryContainer, colors.onErrorContainer, urgency),
                ) {
                    Text(
                        text = "${remaining}s",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            LinearWavyProgressIndicator(
                progress = progressProvider,
                modifier = Modifier.fillMaxWidth().height(10.dp),
                color = codeColor,
                trackColor = colors.surfaceContainerHighest,
                waveSpeed = if (reduceMotion) 0.dp else 24.dp,
            )
        }
    }
}
