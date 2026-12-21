package com.ironkey.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ironkey.app.R
import com.ironkey.app.ui.AccountUiItem
import com.ironkey.core.model.OtpType
import kotlin.math.abs

/**
 * Returns 0f at >= 10s, gradually interpolates 0f..1f across 10s -> 5s, and 1f at <= 5s.
 */
internal fun timerUrgencyFraction(remainingSeconds: Float): Float =
    when {
        remainingSeconds >= 10f -> 0f
        remainingSeconds <= 5f -> 1f
        else -> ((10f - remainingSeconds) / 5f).coerceIn(0f, 1f)
    }

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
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
    val account = item.account

    val continuousRemaining = if (account.type == OtpType.TOTP) {
        item.progress.coerceIn(0f, 1f) * account.periodSeconds.toFloat()
    } else {
        Float.MAX_VALUE
    }
    val urgency = if (account.type == OtpType.TOTP) {
        timerUrgencyFraction(continuousRemaining)
    } else {
        0f
    }
    val isCritical = account.type == OtpType.TOTP && continuousRemaining < 5f

    val blendedColor = lerp(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.error,
        urgency,
    )
    val codeColor by animateColorAsState(
        targetValue = blendedColor,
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

    val cardBorderColor by animateColorAsState(
        targetValue = if (isCritical) {
            MaterialTheme.colorScheme.error.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
        },
        animationSpec = tween(durationMillis = 200),
        label = "cardBorderColor",
    )

    val displayTitle = account.issuer.ifBlank { account.label }
    val avatarInitial = displayTitle.firstOrNull()?.uppercaseChar()?.toString() ?: "I"
    val avatarBg = when (abs(displayTitle.hashCode()) % 3) {
        0 -> MaterialTheme.colorScheme.primaryContainer
        1 -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val avatarFg = when (abs(displayTitle.hashCode()) % 3) {
        0 -> MaterialTheme.colorScheme.onPrimaryContainer
        1 -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onTertiaryContainer
    }

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .combinedClickable(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTap()
                },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                },
            ),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, cardBorderColor),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(avatarBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = avatarInitial,
                            style = MaterialTheme.typography.titleMedium,
                            color = avatarFg,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = displayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (account.pinned) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    painter = painterResource(R.drawable.ic_push_pin),
                                    contentDescription = stringResource(R.string.pinned_section),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                        if (account.issuer.isNotBlank() && account.label.isNotBlank()) {
                            Text(
                                text = account.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (account.group.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                        ) {
                            Text(
                                text = account.group,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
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
                        Text(
                            text = if (item.isRevealed) {
                                item.formattedCode
                            } else {
                                "••• •••"
                            },
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = if (item.isRevealed) {
                                codeColor
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                        if (!item.isRevealed) {
                            Text(
                                text = stringResource(R.string.tap_to_reveal),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else if (item.nextFormattedCode != null) {
                            Text(
                                text = stringResource(R.string.next_code_prefix, item.nextFormattedCode),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (account.type == OtpType.TOTP) {
                        Surface(
                            shape = CircleShape,
                            color = codeColor.copy(alpha = 0.13f),
                            modifier = Modifier.graphicsLayer {
                                translationX = shakePx
                            },
                        ) {
                            Text(
                                text = "${item.remainingSeconds}s",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = codeColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    } else {
                        FilledTonalIconButton(
                            onClick = onIncrementHotp,
                            modifier = Modifier.size(44.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_refresh),
                                contentDescription = stringResource(R.string.increment_hotp),
                            )
                        }
                    }
                }

                if (account.type == OtpType.TOTP) {
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearWavyProgressIndicator(
                        progress = { item.progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = codeColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                }
            }
        }
    }
}
