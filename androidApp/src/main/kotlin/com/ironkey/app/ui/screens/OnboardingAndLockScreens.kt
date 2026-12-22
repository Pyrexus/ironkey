package com.ironkey.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ironkey.app.R
import com.ironkey.app.ui.components.Accent
import com.ironkey.app.ui.components.MorphButton
import com.ironkey.app.ui.components.ShapedIcon

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by remember { mutableIntStateOf(0) }
    val motion = MaterialTheme.motionScheme

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = MaterialTheme.shapes.extraLargeIncreased,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    AnimatedContent(
                        targetState = step,
                        transitionSpec = {
                            (slideInHorizontally(motion.defaultSpatialSpec()) { it / 3 } +
                                fadeIn(motion.defaultEffectsSpec())) togetherWith
                                (slideOutHorizontally(motion.defaultSpatialSpec()) { -it / 3 } +
                                    fadeOut(motion.fastEffectsSpec()))
                        },
                        label = "onboardingStep",
                    ) { page ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            ShapedIcon(
                                iconRes = if (page == 0) R.drawable.ic_wifi_off else R.drawable.ic_qr_code_scanner,
                                size = 112.dp,
                                accent = if (page == 0) Accent.PRIMARY else Accent.TERTIARY,
                            )
                            Text(
                                text = stringResource(
                                    if (page == 0) R.string.onboarding_title_1 else R.string.onboarding_title_2,
                                ),
                                style = MaterialTheme.typography.headlineMediumEmphasized,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = stringResource(
                                    if (page == 0) R.string.onboarding_body_1 else R.string.onboarding_body_2,
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    MorphButton(
                        text = stringResource(if (step == 0) R.string.next else R.string.get_started),
                        onClick = {
                            if (step == 0) step = 1 else onFinish()
                        },
                        height = ButtonDefaults.MediumContainerHeight,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LockScreen(
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                ShapedIcon(iconRes = R.drawable.ic_lock, size = 136.dp)
                Text(
                    text = stringResource(R.string.unlock_title),
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                    textAlign = TextAlign.Center,
                )
                MorphButton(
                    text = stringResource(R.string.unlock_button),
                    onClick = onUnlockClick,
                    iconRes = R.drawable.ic_fingerprint,
                    height = ButtonDefaults.MediumContainerHeight,
                )
            }
        }
    }
}
