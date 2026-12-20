package com.ironkey.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Scrim
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ironkey.app.R
import com.ironkey.app.ui.AccountUiItem
import com.ironkey.app.ui.MainUiState
import com.ironkey.app.ui.components.AccountCard
import com.ironkey.app.ui.components.IronKeyLogoMark

@OptIn(
    ExperimentalLayoutApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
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
    onRefresh: () -> Unit,
    isActive: Boolean = true,
    hideLogoForSplash: Boolean = false,
    onLogoPositioned: (Rect) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val refreshState = rememberPullToRefreshState()
    val scrimAlpha by animateFloatAsState(
        targetValue = if (fabMenuExpanded) 0.32f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "fabMenuScrimAlpha",
    )

    LaunchedEffect(isActive) {
        if (!isActive) fabMenuExpanded = false
    }

    BackHandler(enabled = isActive && fabMenuExpanded) {
        fabMenuExpanded = false
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                modifier = Modifier.padding(start = 12.dp, top = 4.dp, end = 12.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.accounts_header_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    navigationIcon = {
                        IronKeyLogoMark(
                            size = 40.dp,
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .onGloballyPositioned { coords ->
                                    onLogoPositioned(coords.boundsInRoot())
                                }
                                .alpha(if (hideLogoForSplash) 0f else 1f),
                        )
                    },
                    actions = {
                        if (state.accounts.isNotEmpty()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.padding(end = 16.dp),
                            ) {
                                Text(
                                    text = state.accounts.size.toString(),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                )
                            }
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                    ),
                )
            }
        },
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
                                if (fabMenuExpanded) R.drawable.ic_close else R.drawable.ic_add,
                            ),
                            contentDescription = stringResource(
                                if (fabMenuExpanded) R.string.close_menu else R.string.add_account,
                            ),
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
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
                    .background(MaterialTheme.colorScheme.background),
            ) {
                AccountsSearchField(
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
                            FilterChip(
                                selected = state.selectedGroup.isEmpty(),
                                onClick = { onGroupSelect("") },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                label = { Text(stringResource(R.string.all_groups)) },
                            )
                        }
                        items(
                            items = state.groups,
                            key = { it },
                            contentType = { "group_chip" },
                        ) { group ->
                            FilterChip(
                                selected = state.selectedGroup == group,
                                onClick = {
                                    onGroupSelect(if (state.selectedGroup == group) "" else group)
                                },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                label = { Text(group) },
                            )
                        }
                    }
                }

                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = onRefresh,
                    state = refreshState,
                    modifier = Modifier.weight(1f),
                    indicator = {
                        PullToRefreshDefaults.LoadingIndicator(
                            state = refreshState,
                            isRefreshing = state.isRefreshing,
                            modifier = Modifier.align(Alignment.TopCenter),
                        )
                    },
                ) {
                    when {
                        state.isLoading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .navigationBarsPadding(),
                                contentAlignment = Alignment.Center,
                            ) {
                                LoadingIndicator()
                            }
                        }
                        state.accounts.isEmpty() -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .navigationBarsPadding(),
                                contentPadding = PaddingValues(
                                    start = 24.dp,
                                    end = 24.dp,
                                    top = 16.dp,
                                    bottom = 128.dp,
                                ),
                                verticalArrangement = Arrangement.Center,
                            ) {
                                item(key = "empty-vault", contentType = "empty-vault") {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        IronKeyLogoMark(size = 68.dp)
                                        Spacer(modifier = Modifier.height(18.dp))
                                        Text(
                                            text = stringResource(R.string.accounts_empty_title),
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(R.string.accounts_empty_body),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(modifier = Modifier.height(20.dp))
                                        Surface(
                                            shape = MaterialTheme.shapes.extraLarge,
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            FlowRow(
                                                modifier = Modifier.padding(16.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                AssistChip(
                                                    onClick = onScanQr,
                                                    modifier = Modifier.heightIn(min = 48.dp),
                                                    label = { Text(stringResource(R.string.scan_qr)) },
                                                    leadingIcon = {
                                                        Icon(
                                                            painter = painterResource(
                                                                R.drawable.ic_qr_code_scanner,
                                                            ),
                                                            contentDescription = null,
                                                        )
                                                    },
                                                )
                                                AssistChip(
                                                    onClick = onPickImage,
                                                    modifier = Modifier.heightIn(min = 48.dp),
                                                    label = { Text(stringResource(R.string.scan_from_image)) },
                                                    leadingIcon = {
                                                        Icon(
                                                            painter = painterResource(R.drawable.ic_photo_library),
                                                            contentDescription = null,
                                                        )
                                                    },
                                                )
                                                AssistChip(
                                                    onClick = onPasteUri,
                                                    modifier = Modifier.heightIn(min = 48.dp),
                                                    label = { Text(stringResource(R.string.paste_uri)) },
                                                    leadingIcon = {
                                                        Icon(
                                                            painter = painterResource(R.drawable.ic_link),
                                                            contentDescription = null,
                                                        )
                                                    },
                                                )
                                                AssistChip(
                                                    onClick = onManualEntry,
                                                    modifier = Modifier.heightIn(min = 48.dp),
                                                    label = { Text(stringResource(R.string.manual_entry)) },
                                                    leadingIcon = {
                                                        Icon(
                                                            painter = painterResource(R.drawable.ic_keyboard),
                                                            contentDescription = null,
                                                        )
                                                    },
                                                )
                                                AssistChip(
                                                    onClick = onImportAccounts,
                                                    modifier = Modifier.heightIn(min = 48.dp),
                                                    label = { Text(stringResource(R.string.import_accounts)) },
                                                    leadingIcon = {
                                                        Icon(
                                                            painter = painterResource(R.drawable.ic_download),
                                                            contentDescription = null,
                                                        )
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        else -> {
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
                                    AccountCard(
                                        item = item,
                                        onTap = { onTapAccount(item) },
                                        onLongPress = { onLongPressAccount(item) },
                                        onIncrementHotp = { onIncrementHotp(item.account.id) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (fabMenuExpanded || scrimAlpha > 0f) {
                Scrim(
                    contentDescription = stringResource(R.string.close_menu),
                    modifier = Modifier.fillMaxSize(),
                    onClick = { fabMenuExpanded = false },
                    alpha = { scrimAlpha },
                    color = MaterialTheme.colorScheme.scrim,
                )
            }
        }
    }
}

@Composable
private fun AccountsSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = MaterialTheme.shapes.extraLarge,
        placeholder = {
            Text(
                text = stringResource(R.string.search_accounts_hint),
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.clear_search),
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}
