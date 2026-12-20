package com.ironkey.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ironkey.app.R
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun IronKeyLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    Surface(
        modifier = modifier.size(size),
        shape = MaterialTheme.shapes.large,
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SplashLogoTransitionOverlay(
    targetBoundsInRoot: Rect?,
    reduceMotion: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val pulse = remember { Animatable(if (reduceMotion) 1f else 0.88f) }
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()

    LaunchedEffect(reduceMotion, targetBoundsInRoot != null) {
        if (reduceMotion) {
            onFinished()
            return@LaunchedEffect
        }
        if (targetBoundsInRoot == null) return@LaunchedEffect

        pulse.animateTo(
            targetValue = 1f,
            animationSpec = spatialSpec,
        )
        delay(90L)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spatialSpec,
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GlidingNavPill(
    selectedPage: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = listOf(
        R.drawable.ic_shield to R.string.nav_accounts,
        R.drawable.ic_settings to R.string.nav_settings,
    )

    ShortNavigationBar(
        modifier = modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth(0.9f)
            .clip(MaterialTheme.shapes.extraLarge),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        tabs.forEachIndexed { index, (iconRes, labelRes) ->
            val selected = selectedPage == index
            ShortNavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(index) },
                iconPosition = NavigationItemIconPosition.Start,
                colors = ShortNavigationBarItemDefaults.colors(
                    selectedIndicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColorStartIconPosition = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                icon = {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = if (selected) null else stringResource(labelRes),
                    )
                },
                label = {
                    AnimatedVisibility(
                        visible = selected,
                        enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                            expandHorizontally(MaterialTheme.motionScheme.defaultSpatialSpec()),
                        exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                            shrinkHorizontally(MaterialTheme.motionScheme.defaultSpatialSpec()),
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
            )
        }
    }
}
