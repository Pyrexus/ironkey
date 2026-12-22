package com.ironkey.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.ironkey.app.R
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun IronKeyLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    val cornerRadius = size * 0.30f
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_ironkey_mark),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.72f),
            )
        }
    }
}

@Composable
fun SplashLogoTransitionOverlay(
    targetBoundsInRoot: Rect?,
    reduceMotion: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val pulse = remember { Animatable(if (reduceMotion) 1f else 0.88f) }

    LaunchedEffect(reduceMotion, targetBoundsInRoot != null) {
        if (reduceMotion) {
            onFinished()
            return@LaunchedEffect
        }
        if (targetBoundsInRoot == null) return@LaunchedEffect

        pulse.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
        delay(90L)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 440,
                easing = FastOutSlowInEasing,
            ),
        )
        onFinished()
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val rootWidthPx = with(density) { maxWidth.toPx() }
        val rootHeightPx = with(density) { maxHeight.toPx() }
        val startSizeDp = 92.dp
        val startSizePx = with(density) { startSizeDp.toPx() }
        val startCenter = Offset(rootWidthPx / 2f, rootHeightPx / 2f)

        val endCenter = targetBoundsInRoot?.center ?: Offset(
            with(density) { 40.dp.toPx() },
            with(density) { 64.dp.toPx() },
        )
        val endSizePx = targetBoundsInRoot?.width?.takeIf { it > 0f }
            ?: with(density) { 38.dp.toPx() }

        val t = progress.value
        val bgAlpha = (1f - (t * 1.25f)).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = bgAlpha)),
        )

        val currentCenterX = startCenter.x + (endCenter.x - startCenter.x) * t
        val currentCenterY = startCenter.y + (endCenter.y - startCenter.y) * t
        val targetScale = endSizePx / startSizePx
        val currentScale = (1f + (targetScale - 1f) * t) * pulse.value

        IronKeyLogoMark(
            size = startSizeDp,
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (currentCenterX - startSizePx / 2f).roundToInt(),
                        y = (currentCenterY - startSizePx / 2f).roundToInt(),
                    )
                }
                .graphicsLayer {
                    scaleX = currentScale
                    scaleY = currentScale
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
