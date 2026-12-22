package com.ironkey.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.ironkey.app.R
import com.ironkey.core.encoding.Base32
import com.ironkey.core.model.OtpAccount
import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ManualEntryDialog(
    onDismiss: () -> Unit,
    onConfirm: (OtpAccount) -> Unit,
) {
    var issuer by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }
    var secret by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(OtpType.TOTP) }
    var algorithm by remember { mutableStateOf(OtpAlgorithm.SHA1) }
    var digits by remember { mutableIntStateOf(6) }
    var secretError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { ShapedIcon(iconRes = R.drawable.ic_key, size = 52.dp) },
        title = { Text(stringResource(R.string.manual_entry)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ExpressiveTextField(
                    value = issuer,
                    onValueChange = { issuer = it },
                    label = stringResource(R.string.issuer_label),
                    iconRes = R.drawable.ic_shield,
                )
                ExpressiveTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = stringResource(R.string.account_label),
                    iconRes = R.drawable.ic_person,
                )
                ExpressiveTextField(
                    value = secret,
                    onValueChange = {
                        secret = it
                        secretError = null
                    },
                    label = stringResource(R.string.secret_label),
                    iconRes = R.drawable.ic_key,
                    error = secretError,
                )
                ExpressiveTextField(
                    value = group,
                    onValueChange = { group = it },
                    label = stringResource(R.string.group_label),
                    iconRes = R.drawable.ic_label,
                )

                Text(stringResource(R.string.type_label), style = MaterialTheme.typography.labelLargeEmphasized)
                ConnectedChoiceGroup(
                    options = OtpType.entries,
                    selected = type,
                    onSelect = { type = it },
                    label = { it.name },
                    fillWidth = true,
                )
                Text(stringResource(R.string.algorithm_label), style = MaterialTheme.typography.labelLargeEmphasized)
                ConnectedChoiceGroup(
                    options = OtpAlgorithm.entries,
                    selected = algorithm,
                    onSelect = { algorithm = it },
                    label = { it.name },
                    fillWidth = true,
                )
                Text(stringResource(R.string.digits_label), style = MaterialTheme.typography.labelLargeEmphasized)
                ConnectedChoiceGroup(
                    options = listOf(6, 7, 8),
                    selected = digits,
                    onSelect = { digits = it },
                    label = { it.toString() },
                    fillWidth = true,
                )
            }
        },
        confirmButton = {
            MorphButton(
                text = stringResource(R.string.add),
                onClick = {
                    val normalized = Base32.normalize(secret)
                    val decoded = runCatching { Base32.decode(normalized) }.getOrNull()
                    if (decoded == null || decoded.isEmpty()) {
                        secretError = "Enter a valid Base32 secret"
                    } else {
                        onConfirm(
                            OtpAccount(
                                issuer = issuer.trim(),
                                label = label.trim().ifEmpty { issuer.trim().ifEmpty { "Account" } },
                                secretBase32 = normalized,
                                type = type,
                                algorithm = algorithm,
                                digits = digits,
                                group = group.trim(),
                            ),
                        )
                    }
                },
            )
        },
        dismissButton = {
            MorphTextButton(text = stringResource(R.string.cancel), onClick = onDismiss)
        },
    )
}

@Composable
fun PasteUriDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var uri by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { ShapedIcon(iconRes = R.drawable.ic_link, size = 52.dp) },
        title = { Text(stringResource(R.string.paste_uri)) },
        text = {
            ExpressiveTextField(
                value = uri,
                onValueChange = { uri = it },
                label = stringResource(R.string.paste_uri_hint),
                iconRes = R.drawable.ic_link,
                singleLine = false,
                minLines = 3,
            )
        },
        confirmButton = {
            MorphButton(
                text = stringResource(R.string.add),
                enabled = uri.isNotBlank(),
                onClick = { onConfirm(uri.trim()) },
            )
        },
        dismissButton = {
            MorphTextButton(text = stringResource(R.string.cancel), onClick = onDismiss)
        },
    )
}

@Composable
fun EditAccountDialog(
    account: OtpAccount,
    onDismiss: () -> Unit,
    onConfirm: (OtpAccount) -> Unit,
) {
    var issuer by remember { mutableStateOf(account.issuer) }
    var label by remember { mutableStateOf(account.label) }
    var group by remember { mutableStateOf(account.group) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { ShapedIcon(iconRes = R.drawable.ic_edit, size = 52.dp) },
        title = { Text(stringResource(R.string.edit_account)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExpressiveTextField(
                    value = issuer,
                    onValueChange = { issuer = it },
                    label = stringResource(R.string.issuer_label),
                    iconRes = R.drawable.ic_shield,
                )
                ExpressiveTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = stringResource(R.string.account_label),
                    iconRes = R.drawable.ic_person,
                )
                ExpressiveTextField(
                    value = group,
                    onValueChange = { group = it },
                    label = stringResource(R.string.group_label),
                    iconRes = R.drawable.ic_label,
                )
            }
        },
        confirmButton = {
            MorphButton(
                text = stringResource(R.string.save),
                onClick = {
                    onConfirm(
                        account.copy(
                            issuer = issuer.trim(),
                            label = label.trim().ifEmpty { account.label },
                            group = group.trim(),
                        ),
                    )
                },
            )
        },
        dismissButton = {
            MorphTextButton(text = stringResource(R.string.cancel), onClick = onDismiss)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AccountActionsSheet(
    account: OtpAccount,
    onDismiss: () -> Unit,
    onTogglePin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    val title = account.issuer.ifBlank { account.label }

    // Let the sheet finish sliding away before the follow-up dialog appears.
    fun hideThen(action: () -> Unit) {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            onDismiss()
            action()
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(horizontal = 8.dp),
            ) {
                AccountAvatar(title = title, size = 52.dp)
                Column {
                    Text(text = title, style = MaterialTheme.typography.titleLargeEmphasized)
                    if (account.issuer.isNotBlank() && account.label.isNotBlank()) {
                        Text(
                            text = account.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            SegmentedColumn {
                val itemColors = segmentColors(MaterialTheme.colorScheme.surfaceContainerHigh)
                SegmentedActionItem(
                    index = 0,
                    count = 3,
                    title = stringResource(if (account.pinned) R.string.unpin_account else R.string.pin_account),
                    iconRes = R.drawable.ic_push_pin,
                    accent = Accent.TERTIARY,
                    colors = itemColors,
                    onClick = { hideThen(onTogglePin) },
                )
                SegmentedActionItem(
                    index = 1,
                    count = 3,
                    title = stringResource(R.string.edit_account),
                    iconRes = R.drawable.ic_edit,
                    colors = itemColors,
                    onClick = { hideThen(onEdit) },
                )
                SegmentedListItem(
                    onClick = { hideThen(onDelete) },
                    shapes = ListItemDefaults.segmentedShapes(index = 2, count = 3),
                    colors = segmentColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    leadingContent = {
                        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_delete),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.delete_account),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

@Composable
fun DeleteConfirmDialog(
    account: OtpAccount,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                painter = painterResource(R.drawable.ic_delete),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
        },
        title = { Text(stringResource(R.string.delete_confirm_title, account.issuer.ifBlank { account.label })) },
        text = { Text(stringResource(R.string.delete_confirm_body)) },
        confirmButton = {
            MorphButton(
                text = stringResource(R.string.delete),
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            )
        },
        dismissButton = {
            MorphTextButton(text = stringResource(R.string.cancel), onClick = onDismiss)
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BackupPasswordDialog(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (CharArray) -> Unit,
) {
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { ShapedIcon(iconRes = R.drawable.ic_backup, size = 52.dp) },
        title = { Text(title) },
        text = {
            ExpressiveTextField(
                value = password,
                onValueChange = { password = it },
                label = stringResource(R.string.backup_password_hint),
                iconRes = R.drawable.ic_password,
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { visible = !visible }, shapes = IconButtonDefaults.shapes()) {
                        Icon(
                            painter = painterResource(
                                if (visible) R.drawable.ic_visibility_off else R.drawable.ic_visibility,
                            ),
                            contentDescription = stringResource(
                                if (visible) R.string.hide_password else R.string.show_password,
                            ),
                        )
                    }
                },
            )
        },
        confirmButton = {
            MorphButton(
                text = stringResource(R.string.confirm),
                enabled = password.length >= 4,
                onClick = {
                    val chars = password.toCharArray()
                    password = ""
                    onConfirm(chars)
                },
            )
        },
        dismissButton = {
            MorphTextButton(text = stringResource(R.string.cancel), onClick = onDismiss)
        },
    )
}
