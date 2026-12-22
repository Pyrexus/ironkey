package com.ironkey.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ironkey.app.R
import com.ironkey.core.model.OtpAccount

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ImportAccountsDialog(
    accounts: List<OtpAccount>,
    duplicateKeys: Set<String>,
    onDismiss: () -> Unit,
    onImport: (List<OtpAccount>) -> Unit,
) {
    val duplicateIndices = remember(accounts, duplicateKeys) {
        val seen = mutableSetOf<String>()
        accounts.indices.filter { index ->
            val key = accounts[index].identityKey()
            key in duplicateKeys || !seen.add(key)
        }.toSet()
    }
    val selectableIndices = remember(accounts, duplicateIndices) {
        accounts.indices.filterNot { it in duplicateIndices }
    }
    val selected = remember(accounts, duplicateKeys) {
        mutableStateListOf<Int>().apply {
            selectableIndices.forEach(::add)
        }
    }
    val selectedAccounts = accounts.filterIndexed { index, _ -> index in selected }
    val allSelectableChecked = selectableIndices.isNotEmpty() && selected.size == selectableIndices.size

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        icon = { ShapedIcon(iconRes = R.drawable.ic_download, size = 52.dp) },
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.import_preview_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = stringResource(
                        R.string.import_preview_summary,
                        accounts.size,
                        duplicateIndices.size,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (selectableIndices.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        MorphTextButton(
                            text = stringResource(
                                if (allSelectableChecked) R.string.import_deselect_all else R.string.import_select_all,
                            ),
                            onClick = {
                                selected.clear()
                                if (!allSelectableChecked) {
                                    selected.addAll(selectableIndices)
                                }
                            },
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                ) {
                    accounts.forEachIndexed { index, account ->
                        val duplicate = index in duplicateIndices
                        val isChecked = index in selected
                        val title = account.issuer.ifBlank { account.label }

                        SegmentedListItem(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                if (checked && index !in selected) selected.add(index)
                                if (!checked) selected.remove(index)
                            },
                            enabled = !duplicate,
                            shapes = ListItemDefaults.segmentedShapes(index, accounts.size),
                            leadingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = isChecked, enabled = !duplicate, onCheckedChange = null)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    AccountAvatar(title = title, size = 36.dp)
                                }
                            },
                            supportingContent = {
                                Text(
                                    text = if (account.issuer.isBlank()) {
                                        "${account.type.name} · ${account.digits} digits"
                                    } else {
                                        account.label
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            trailingContent = {
                                ImportTag(
                                    text = if (duplicate) {
                                        stringResource(R.string.import_duplicate)
                                    } else {
                                        account.type.name
                                    },
                                    duplicate = duplicate,
                                )
                            },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.import_secrets_hidden),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            MorphButton(
                text = stringResource(R.string.import_selected, selectedAccounts.size),
                onClick = { onImport(selectedAccounts) },
                enabled = selectedAccounts.isNotEmpty(),
            )
        },
        dismissButton = {
            MorphTextButton(text = stringResource(R.string.cancel), onClick = onDismiss)
        },
    )
}

@Composable
private fun ImportTag(text: String, duplicate: Boolean) {
    Surface(
        shape = CircleShape,
        color = if (duplicate) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.tertiaryContainer
        },
        contentColor = if (duplicate) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onTertiaryContainer
        },
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

private fun OtpAccount.identityKey(): String =
    issuer.trim().lowercase() + "|" + label.trim().lowercase() + "|" + secretBase32.uppercase()
