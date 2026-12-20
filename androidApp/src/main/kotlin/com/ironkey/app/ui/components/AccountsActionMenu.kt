package com.ironkey.app.ui.components

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.ironkey.app.R

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AccountsActionMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onScanQr: () -> Unit,
    onPickImage: () -> Unit,
    onPasteUri: () -> Unit,
    onManualEntry: () -> Unit,
    onImportAccounts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FloatingActionButtonMenu(
        expanded = expanded,
        modifier = modifier,
        button = {
            ToggleFloatingActionButton(
                checked = expanded,
                onCheckedChange = onExpandedChange,
            ) {
                Icon(
                    painter = painterResource(if (expanded) R.drawable.ic_close else R.drawable.ic_add),
                    contentDescription = stringResource(if (expanded) R.string.close_menu else R.string.add_account),
                )
            }
        },
    ) {
        FloatingActionButtonMenuItem(
            onClick = {
                onExpandedChange(false)
                onScanQr()
            },
            text = { Text(stringResource(R.string.scan_qr)) },
            icon = { Icon(painterResource(R.drawable.ic_qr_code_scanner), contentDescription = null) },
        )
        FloatingActionButtonMenuItem(
            onClick = {
                onExpandedChange(false)
                onPickImage()
            },
            text = { Text(stringResource(R.string.scan_from_image)) },
            icon = { Icon(painterResource(R.drawable.ic_photo_library), contentDescription = null) },
        )
        FloatingActionButtonMenuItem(
            onClick = {
                onExpandedChange(false)
                onPasteUri()
            },
            text = { Text(stringResource(R.string.paste_uri)) },
            icon = { Icon(painterResource(R.drawable.ic_link), contentDescription = null) },
        )
        FloatingActionButtonMenuItem(
            onClick = {
                onExpandedChange(false)
                onManualEntry()
            },
            text = { Text(stringResource(R.string.manual_entry)) },
            icon = { Icon(painterResource(R.drawable.ic_keyboard), contentDescription = null) },
        )
        FloatingActionButtonMenuItem(
            onClick = {
                onExpandedChange(false)
                onImportAccounts()
            },
            text = { Text(stringResource(R.string.import_accounts)) },
            icon = { Icon(painterResource(R.drawable.ic_download), contentDescription = null) },
        )
    }
}
