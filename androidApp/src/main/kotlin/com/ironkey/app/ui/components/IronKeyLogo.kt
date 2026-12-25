package com.ironkey.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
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
    val pageProgress = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
    val tabs = listOf(
        NavTab(R.drawable.ic_shield, R.drawable.ic_shield_outline, R.string.nav_accounts),
        NavTab(R.drawable.ic_settings, R.drawable.ic_settings_outline, R.string.nav_settings),
    )
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier,
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
            toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        contentPadding = PaddingValues(6.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .width(272.dp)
                .height(52.dp)
                .selectableGroup(),
        ) {
            val tabWidth = maxWidth / tabs.size
            val density = LocalDensity.current
            val tabWidthPx = with(density) { tabWidth.toPx() }

            Box(
                modifier = Modifier
                    .width(tabWidth)
                    .fillMaxHeight()
                    .offset { IntOffset((tabWidthPx * pageProgress).roundToInt(), 0) }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )

            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEachIndexed { index, tab ->
                    val activeWeight = (1f - abs(pageProgress - index)).coerceIn(0f, 1f)
                    val contentColor = lerp(
                        MaterialTheme.colorScheme.onSurfaceVariant,
                        MaterialTheme.colorScheme.onPrimary,
                        activeWeight,
                    )
                    val iconScale = 1f + 0.08f * activeWeight
                    val isSelected = activeWeight > 0.5f

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                onClick = { onSelectTab(index) },
                            ),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(if (isSelected) tab.selectedIcon else tab.icon),
                            contentDescription = stringResource(tab.labelRes),
                            tint = contentColor,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                },
                        )
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = expandHorizontally(
                                expandFrom = Alignment.Start,
                                animationSpec = spatial,
                            ) + fadeIn(effects),
                            exit = shrinkHorizontally(
                                shrinkTowards = Alignment.Start,
                                animationSpec = spatial,
                            ) + fadeOut(effects),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(tab.labelRes),
                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                    color = contentColor,
                                    maxLines = 1,
                                    modifier = Modifier.clearAndSetSemantics {},
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
