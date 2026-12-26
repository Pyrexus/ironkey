package com.ironkey.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ironkey.app.R
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
private fun shieldTint(): Color = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
    colorResource(android.R.color.white)
} else {
    MaterialTheme.colorScheme.onSurface
}

@Composable
fun IronKeyLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    tint: Color = shieldTint(),
) {
    Icon(
        painter = painterResource(R.drawable.ic_ironkey_mark),
        contentDescription = null,
        tint = tint,
        modifier = modifier.size(size),
    )
}

@Composable
fun SplashLogoTransitionOverlay(
    targetBoundsInRoot: Rect?,
    reduceMotion: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(reduceMotion, targetBoundsInRoot != null) {
        if (!reduceMotion) {
            if (targetBoundsInRoot == null) return@LaunchedEffect
            progress.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
        }
        onFinished()
    }
    if (reduceMotion) return

    BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // The system splash uses the same 112 dp drawable centered in its 288 dp icon slot.
        val startSize = 112.dp
        val startSizePx = with(LocalDensity.current) { startSize.toPx() }
        val start = Offset(constraints.maxWidth / 2f, constraints.maxHeight / 2f)
        val end = targetBoundsInRoot?.center ?: start
        val endScale = (targetBoundsInRoot?.width ?: startSizePx) / startSizePx
        val t = progress.value
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(R.color.splash_background).copy(alpha = 1f - t)),
        )
        IronKeyLogoMark(
            size = startSize,
            tint = lerp(colorResource(R.color.splash_foreground), shieldTint(), t),
            modifier = Modifier.graphicsLayer {
                translationX = (end.x - start.x) * t
                translationY = (end.y - start.y) * t
                scaleX = 1f + (endScale - 1f) * t
                scaleY = scaleX
            },
        )
    }
}

private data class NavTab(val selectedIcon: Int, val icon: Int, val labelRes: Int)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GlidingNavPill(
    pagerState: PagerState,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = remember {
        listOf(
            NavTab(R.drawable.ic_shield, R.drawable.ic_shield_outline, R.string.nav_accounts),
            NavTab(R.drawable.ic_settings, R.drawable.ic_settings_outline, R.string.nav_settings),
        )
    }
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier,
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
            toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        contentPadding = PaddingValues(6.dp),
    ) {
        Row(modifier = Modifier.width(288.dp).height(52.dp).selectableGroup()) {
            tabs.forEachIndexed { index, tab ->
                // Keep hit targets fixed while the indicator follows taps, swipes and reversals.
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .selectable(
                            selected = pagerState.currentPage == index,
                            role = Role.Tab,
                            onClick = { onSelectTab(index) },
                        ),
                ) {
                    TabPill(tab) {
                        (1f - abs(pagerState.getOffsetDistanceInPages(index))).coerceIn(0f, 1f)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TabPill(tab: NavTab, progress: () -> Float) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(tab.labelRes)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxHeight()
            .clip(CircleShape)
            .drawBehind { drawRect(colors.primary, alpha = progress()) }
            .padding(horizontal = 12.dp),
    ) {
        Box(Modifier.size(22.dp)) {
            Icon(
                painter = painterResource(tab.icon),
                contentDescription = label,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 1f - progress() },
            )
            Icon(
                painter = painterResource(tab.selectedIcon),
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = progress() },
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLargeEmphasized,
            color = colors.onPrimary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .clearAndSetSemantics {}
                .layout { measurable, constraints ->
                    // Measure the whole label once. Grow the space before fading in the letters.
                    val text = measurable.measure(constraints)
                    val fraction = progress()
                    val expansion = fraction * (2f - fraction)
                    val start = if (layoutDirection == LayoutDirection.Ltr) 0f else 1f
                    layout((text.width * expansion).roundToInt(), text.height) {
                        text.placeRelativeWithLayer(0, 0) {
                            transformOrigin = TransformOrigin(start, 0.5f)
                            scaleX = expansion
                            alpha = (2f * fraction - 1f).coerceAtLeast(0f)
                        }
                    }
                }
                .padding(start = 5.dp),
        )
    }
}
