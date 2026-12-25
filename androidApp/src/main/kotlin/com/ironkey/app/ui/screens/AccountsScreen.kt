package com.ironkey.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ironkey.app.R
import com.ironkey.app.ui.AccountUiItem
import com.ironkey.app.ui.MainUiState
import com.ironkey.app.ui.components.Accent
import com.ironkey.app.ui.components.AccountCard
import com.ironkey.app.ui.components.IronKeyLogoMark
import com.ironkey.app.ui.components.ShapedIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AccountsScreen(
    state: MainUiState,
    onSearchChange: (String) -> Unit,
    onGroupSelect: (String) -> Unit,
    onTapAccount: (AccountUiItem) -> Unit,
    onLongPressAccount: (AccountUiItem) -> Unit,
    onIncrementHotp: (Long) -> Unit,
    onScanQr: () -> Unit,
    onPickImage: () -> Unit,
    onPasteUri: () -> Unit,
    onManualEntry: () -> Unit,
    onImportAccounts: () -> Unit,
    hideLogoForSplash: Boolean = false,
    onLogoPositioned: (Rect) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }
    val motion = MaterialTheme.motionScheme

    BackHandler(enabled = fabMenuExpanded) { fabMenuExpanded = false }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButtonMenu(
                expanded = fabMenuExpanded,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 78.dp),
                button = {
                    ToggleFloatingActionButton(
                        checked = fabMenuExpanded,
                        onCheckedChange = { fabMenuExpanded = it },
                    ) {
                        Icon(
                            painter = painterResource(
                                if (checkedProgress > 0.5f) R.drawable.ic_close else R.drawable.ic_add,
                            ),
                            contentDescription = stringResource(
                                if (fabMenuExpanded) R.string.close_menu else R.string.add_account,
                            ),
                            modifier = Modifier.animateIcon({ checkedProgress }),
                        )
                    }
                },
            ) {
                FloatingActionButtonMenuItem(
                    onClick = {
                        fabMenuExpanded = false
                        onScanQr()
                    },
                    text = { Text(stringResource(R.string.scan_qr)) },
                    icon = { Icon(painterResource(R.drawable.ic_qr_code_scanner), contentDescription = null) },
                )
                FloatingActionButtonMenuItem(
                    onClick = {
                        fabMenuExpanded = false
                        onPickImage()
                    },
                    text = { Text(stringResource(R.string.scan_from_image)) },
                    icon = { Icon(painterResource(R.drawable.ic_photo_library), contentDescription = null) },
                )
                FloatingActionButtonMenuItem(
                    onClick = {
                        fabMenuExpanded = false
                        onPasteUri()
                    },
                    text = { Text(stringResource(R.string.paste_uri)) },
                    icon = { Icon(painterResource(R.drawable.ic_link), contentDescription = null) },
                )
                FloatingActionButtonMenuItem(
                    onClick = {
                        fabMenuExpanded = false
                        onManualEntry()
                    },
                    text = { Text(stringResource(R.string.manual_entry)) },
                    icon = { Icon(painterResource(R.drawable.ic_keyboard), contentDescription = null) },
                )
                FloatingActionButtonMenuItem(
                    onClick = {
                        fabMenuExpanded = false
                        onImportAccounts()
                    },
                    text = { Text(stringResource(R.string.import_accounts)) },
                    icon = { Icon(painterResource(R.drawable.ic_download), contentDescription = null) },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IronKeyLogoMark(
                        size = 40.dp,
                        modifier = Modifier
                            .onGloballyPositioned { coords ->
                                onLogoPositioned(coords.boundsInRoot())
                            }
                            .alpha(if (hideLogoForSplash) 0f else 1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (state.accounts.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ) {
                            Text(
                                text = state.accounts.size.toString(),
                                style = MaterialTheme.typography.labelLargeEmphasized.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            AccountSearchField(
                query = state.searchQuery,
                onQueryChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            )

            if (state.groups.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "__all__", contentType = "group_chip") {
                        GroupChip(
                            text = stringResource(R.string.all_groups),
                            selected = state.selectedGroup.isEmpty(),
                            onClick = { onGroupSelect("") },
                        )
                    }
                    items(
                        items = state.groups,
                        key = { it },
                        contentType = { "group_chip" },
                    ) { group ->
                        GroupChip(
                            text = group,
                            selected = state.selectedGroup == group,
                            onClick = {
                                onGroupSelect(if (state.selectedGroup == group) "" else group)
                            },
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = when {
                    state.isLoading -> AccountsContent.LOADING
                    state.accounts.isNotEmpty() -> AccountsContent.LIST
                    state.searchQuery.isNotBlank() || state.selectedGroup.isNotEmpty() -> AccountsContent.NO_MATCH
                    else -> AccountsContent.EMPTY
                },
                transitionSpec = {
                    (fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), initialScale = 0.94f))
                        .togetherWith(fadeOut(motion.fastEffectsSpec()))
                },
                label = "accountsContent",
            ) { content ->
                when (content) {
                    AccountsContent.LOADING -> CenteredContent { ContainedLoadingIndicator() }
                    AccountsContent.EMPTY -> CenteredContent {
                        EmptyMessage(
                            title = stringResource(R.string.accounts_empty_title),
                            body = stringResource(R.string.accounts_empty_body),
                        ) {
                            IronKeyLogoMark(size = 88.dp)
                        }
                    }
                    AccountsContent.NO_MATCH -> CenteredContent {
                        EmptyMessage(
                            title = stringResource(R.string.accounts_no_match_title),
                            body = stringResource(R.string.accounts_no_match_body),
                        ) {
                            ShapedIcon(iconRes = R.drawable.ic_search, size = 88.dp, accent = Accent.TERTIARY)
                        }
                    }
                    AccountsContent.LIST -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 360.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 6.dp,
                                bottom = 164.dp,
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(
                                items = state.accounts,
                                key = { it.account.id },
                                contentType = { "otp_account" },
                            ) { item ->
                                val onTap = remember(item.account.id, item.rawCode, item.isRevealed) {
                                    { onTapAccount(item) }
                                }
                                val onLongPress = remember(item.account) {
                                    { onLongPressAccount(item) }
                                }
                                val onIncrement = remember(item.account.id) {
                                    { onIncrementHotp(item.account.id) }
                                }
                                AccountCard(
                                    item = item,
                                    onTap = onTap,
                                    onLongPress = onLongPress,
                                    onIncrementHotp = onIncrement,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = motion.defaultEffectsSpec(),
                                        placementSpec = motion.defaultSpatialSpec(),
                                        fadeOutSpec = motion.fastEffectsSpec(),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class AccountsContent { LOADING, EMPTY, NO_MATCH, LIST }

@Composable
private fun CenteredContent(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(start = 32.dp, end = 32.dp, bottom = 96.dp),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EmptyMessage(title: String, body: String, graphic: @Composable () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        graphic()
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmallEmphasized,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun GroupChip(text: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text) },
        shapes = FilterChipDefaults.shapes(),
        leadingIcon = if (selected) {
            {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            }
        } else {
            null
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AccountSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fieldState = rememberTextFieldState(query)
    val currentOnQueryChange by rememberUpdatedState(onQueryChange)
    var active by remember { mutableStateOf(false) }
    val motion = MaterialTheme.motionScheme

    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }
            .drop(1)
            .collect { currentOnQueryChange(it) }
    }

    val hintResources = remember {
        listOf(
            R.string.search_hint_issuer,
            R.string.search_hint_account,
            R.string.search_hint_group,
        )
    }
    var hintIndex by remember { mutableIntStateOf(0) }
    val isEmpty = fieldState.text.isEmpty()

    LaunchedEffect(isEmpty) {
        while (isEmpty) {
            delay(2400L)
            hintIndex = (hintIndex + 1) % hintResources.size
        }
    }

    val containerColor by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = motion.defaultEffectsSpec(),
        label = "searchContainer",
    )

    BackHandler(enabled = active) { active = false }

    val lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
    val fieldHeight = with(LocalDensity.current) { maxOf(48.dp, lineHeight.toDp() + 24.dp) }
    Surface(modifier = modifier, shape = CircleShape, color = containerColor) {
        SearchBarDefaults.InputField(
            state = fieldState,
            onSearch = { active = false },
            expanded = active,
            onExpandedChange = { active = it },
            modifier = Modifier.fillMaxWidth().height(fieldHeight),
            placeholder = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.search_hint_prefix))
                    AnimatedContent(
                        targetState = hintIndex,
                        transitionSpec = {
                            (slideInVertically(motion.defaultSpatialSpec()) { it / 2 } +
                                fadeIn(motion.defaultEffectsSpec())) togetherWith
                                (slideOutVertically(motion.defaultSpatialSpec()) { -it / 2 } +
                                    fadeOut(motion.fastEffectsSpec()))
                        },
                        label = "searchHintCycle",
                    ) { idx ->
                        Text(
                            text = stringResource(hintResources[idx]),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = null,
                    tint = if (active) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            },
            trailingIcon = {
                AnimatedVisibility(
                    visible = !isEmpty,
                    enter = fadeIn(motion.fastEffectsSpec()) +
                        scaleIn(motion.fastSpatialSpec(), initialScale = 0.6f),
                    exit = fadeOut(motion.fastEffectsSpec()) +
                        scaleOut(motion.fastSpatialSpec(), targetScale = 0.6f),
                ) {
                    IconButton(onClick = { fieldState.clearText() }, shapes = IconButtonDefaults.shapes()) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.clear_search),
                        )
                    }
                }
            },
        )
    }
}
