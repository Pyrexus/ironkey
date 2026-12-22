package com.ironkey.app.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Container/content colour pairs used to rotate accents through a group of items. */
enum class Accent { PRIMARY, SECONDARY, TERTIARY }

@Composable
fun Accent.container(): Color = when (this) {
    Accent.PRIMARY -> MaterialTheme.colorScheme.primaryContainer
    Accent.SECONDARY -> MaterialTheme.colorScheme.secondaryContainer
    Accent.TERTIARY -> MaterialTheme.colorScheme.tertiaryContainer
}

@Composable
fun Accent.onContainer(): Color = when (this) {
    Accent.PRIMARY -> MaterialTheme.colorScheme.onPrimaryContainer
    Accent.SECONDARY -> MaterialTheme.colorScheme.onSecondaryContainer
    Accent.TERTIARY -> MaterialTheme.colorScheme.onTertiaryContainer
}
