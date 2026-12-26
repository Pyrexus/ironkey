package com.ironkey.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ironkey.app.R
import com.ironkey.app.ui.AccountUiItem
import com.ironkey.core.model.OtpType
import com.ironkey.core.otp.OtpGenerator
import kotlin.math.abs
import kotlinx.coroutines.launch

/**
 * Returns 0f at >= 10s, gradually interpolates 0f..1f across 10s -> 5s, and 1f at <= 5s.
 */
internal fun timerUrgencyFraction(remainingSeconds: Float): Float =
    when {
        remainingSeconds >= 10f -> 0f
        remainingSeconds <= 5f -> 1f
        else -> ((10f - remainingSeconds) / 5f).coerceIn(0f, 1f)
    }

/**
 * Advances TOTP progress every display frame using monotonic frame timestamps anchored to wall
 * clock time so [LinearWavyProgressIndicator]'s leading tip moves smoothly instead of stepping at
 * the ViewModel ticker interval.
 */
@Composable
private fun rememberSmoothTotpProgress(
    periodSeconds: Int,
    initialProgress: Float,
): () -> Float {
    val progress = remember(periodSeconds) {
        mutableFloatStateOf(initialProgress.coerceIn(0f, 1f))
    }
    LaunchedEffect(periodSeconds) {
        var anchorEpochMillis = 0L
        var anchorFrameNanos = Long.MIN_VALUE
        while (true) {
            withFrameNanos { frameNanos ->
                val actualEpochMillis = System.currentTimeMillis()
                val effectiveEpochMillis = if (anchorFrameNanos == Long.MIN_VALUE) {
                    anchorEpochMillis = actualEpochMillis
                    anchorFrameNanos = frameNanos
                    actualEpochMillis
                } else {
                    val expectedEpochMillis = anchorEpochMillis + (frameNanos - anchorFrameNanos) / 1_000_000L
                    if (abs(actualEpochMillis - expectedEpochMillis) > 50L) {
                        anchorEpochMillis = actualEpochMillis
                        anchorFrameNanos = frameNanos
                        actualEpochMillis
                    } else {
                        expectedEpochMillis
                    }
                }
                progress.floatValue = OtpGenerator.progressFraction(effectiveEpochMillis, periodSeconds)
                    .coerceIn(0f, 1f)
            }
        }
    }
    return remember(progress) { { progress.floatValue } }
}

/** Account monogram in a Material shape; shape and accent are stable for a given title. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AccountAvatar(title: String, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    val hash = title.hashCode()
    val shapes = listOf(
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Cookie4Sided,
        MaterialShapes.Clover4Leaf,
        MaterialShapes.Cookie6Sided,
    )
    ShapedBadge(
        modifier = modifier,
        size = size,
        shape = shapes[hash.floorDiv(Accent.entries.size).mod(shapes.size)].toShape(),
        accent = Accent.entries[hash.mod(Accent.entries.size)],
    ) {
        Text(
            text = title.firstOrNull()?.uppercaseChar()?.toString() ?: "I",
            style = MaterialTheme.typography.titleMediumEmphasized,
        )
    }
}

/** Rolls only the characters that changed whenever the code refreshes, is revealed, or is hidden. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RollingCode(code: String, description: String, style: TextStyle, color: Color) {
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    Row(modifier = Modifier.clearAndSetSemantics { contentDescription = description }) {
        code.forEachIndexed { index, char ->
            key(index) {
                AnimatedContent(
                    targetState = char,
                    transitionSpec = {
                        (slideInVertically(spatial) { it / 2 } + fadeIn(effects))
                            .togetherWith(slideOutVertically(spatial) { -it / 2 } + fadeOut(effects))
                            .using(SizeTransform(clip = false))
                    },
                    label = "codeCharacter",
                ) { value ->
                    Text(text = value.toString(), style = style, color = color)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NextHotpButton(onClick: () -> Unit) {
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val spec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    FilledTonalIconButton(
        onClick = {
            onClick()
            scope.launch {
                rotation.snapTo(0f)
                rotation.animateTo(360f, spec)
            }
        },
        shapes = IconButtonDefaults.shapes(),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_refresh),
            contentDescription = stringResource(R.string.increment_hotp),
            modifier = Modifier.graphicsLayer { rotationZ = rotation.value },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AccountCard(
    item: AccountUiItem,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onIncrementHotp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val colors = MaterialTheme.colorScheme
    val account = item.account
    val isTotp = account.type == OtpType.TOTP

    val continuousRemaining = if (isTotp) {
        item.progress.coerceIn(0f, 1f) * account.periodSeconds.toFloat()
    } else {
        Float.MAX_VALUE
    }
    val urgency = timerUrgencyFraction(continuousRemaining)
    val isCritical = continuousRemaining < 5f

    val codeColor by animateColorAsState(
        targetValue = lerp(colors.primary, colors.error, urgency),
        animationSpec = tween(durationMillis = 120),
        label = "codeColor",
    )

    val shakeOffsetDp = remember { Animatable(0f) }
    LaunchedEffect(isCritical, item.remainingSeconds) {
        if (isCritical) {
            val steps = listOf(-2.6f, 2.6f, -1.8f, 1.8f, -0.8f, 0f)
            for (target in steps) {
                shakeOffsetDp.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = 42),
                )
            }
        } else {
            shakeOffsetDp.snapTo(0f)
        }
    }
    val shakePx = with(density) { shakeOffsetDp.value.dp.toPx() }

    val displayTitle = account.issuer.ifBlank { account.label }

    ListItem(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onTap()
        },
        onLongClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongPress()
        },
        onLongClickLabel = stringResource(R.string.account_actions),
        modifier = modifier.fillMaxWidth(),
        shapes = ListItemDefaults.shapes(
            shape = MaterialTheme.shapes.largeIncreased,
            pressedShape = MaterialTheme.shapes.extraExtraLarge,
        ),
        colors = ListItemDefaults.colors(containerColor = colors.surfaceContainer),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AccountAvatar(title = displayTitle)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (account.pinned) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                painter = painterResource(R.drawable.ic_push_pin),
                                contentDescription = stringResource(R.string.pinned_section),
                                tint = colors.tertiary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    if (account.issuer.isNotBlank() && account.label.isNotBlank()) {
                        Text(
                            text = account.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }

                if (account.group.isNotBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                    ) {
                        Text(
                            text = account.group,
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.graphicsLayer {
                        translationX = shakePx * 0.55f
                    },
                ) {
                    RollingCode(
                        code = if (item.isRevealed) {
                            item.formattedCode
                        } else {
                            item.formattedCode.map { if (it.isDigit()) '•' else it }.joinToString("")
                        },
                        description = if (item.isRevealed) {
                            item.formattedCode
                        } else {
                            stringResource(R.string.code_hidden)
                        },
                        style = MaterialTheme.typography.displaySmallEmphasized.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = if (item.isRevealed) codeColor else colors.onSurfaceVariant,
                    )
                    if (!item.isRevealed) {
                        Text(
                            text = stringResource(R.string.tap_to_reveal),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                    } else if (item.nextFormattedCode != null) {
                        Text(
                            text = stringResource(R.string.next_code_prefix, item.nextFormattedCode),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.onSurfaceVariant,
                        )
                    }
                }

                if (isTotp) {
                    Surface(
                        shape = CircleShape,
                        color = lerp(colors.primaryContainer, colors.errorContainer, urgency),
                        contentColor = lerp(colors.onPrimaryContainer, colors.onErrorContainer, urgency),
                        modifier = Modifier.graphicsLayer {
                            translationX = shakePx
                        },
                    ) {
                        Text(
                            text = "${item.remainingSeconds}s",
                            style = MaterialTheme.typography.labelLargeEmphasized.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                } else {
                    NextHotpButton(onClick = onIncrementHotp)
                }
            }

            if (isTotp) {
                val smoothProgress = rememberSmoothTotpProgress(
                    periodSeconds = account.periodSeconds,
                    initialProgress = item.progress,
                )
                Spacer(modifier = Modifier.height(12.dp))
                LinearWavyProgressIndicator(
                    progress = smoothProgress,
                    modifier = Modifier.fillMaxWidth(),
                    color = codeColor,
                    trackColor = colors.surfaceContainerHighest,
                )
            }
        }
    }
}
