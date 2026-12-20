package com.ironkey.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ironkey.app.R
import com.ironkey.core.model.OtpAccount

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
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.import_preview_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(
                        R.string.import_preview_summary,
                        accounts.size,
                        duplicateIndices.size,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        TextButton(
                            onClick = {
                                selected.clear()
                                if (!allSelectableChecked) {
                                    selected.addAll(selectableIndices)
                                }
                            },
                        ) {
                            Text(
                                text = stringResource(
                                    if (allSelectableChecked) {
                                        R.string.import_deselect_all
                                    } else {
                                        R.string.import_select_all
                                    },
                                ),
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    accounts.forEachIndexed { index, account ->
                        val duplicate = index in duplicateIndices
                        val isChecked = index in selected
                        val title = account.issuer.ifBlank { account.label }
                        val initial = title.firstOrNull()?.uppercaseChar()?.toString() ?: "A"

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (duplicate) {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .toggleable(
                                    value = isChecked,
                                    enabled = !duplicate,
                                    role = Role.Checkbox,
                                    onValueChange = { checked ->
                                        if (checked && index !in selected) selected.add(index)
                                        if (!checked) selected.remove(index)
                                    },
                                ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    enabled = !duplicate,
                                    onCheckedChange = null,
                                )
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = initial,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = if (account.issuer.isBlank()) {
                                            "${account.type.name} · ${account.digits} digits"
                                        } else {
                                            account.label
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    if (duplicate) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.errorContainer,
                                        ) {
                                            Text(
                                                text = stringResource(R.string.import_duplicate),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    } else {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                        ) {
                                            Text(
                                                text = account.type.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }
                            }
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
            Button(
                onClick = { onImport(selectedAccounts) },
                enabled = selectedAccounts.isNotEmpty(),
            ) {
                Text(stringResource(R.string.import_selected, selectedAccounts.size))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

private fun OtpAccount.identityKey(): String =
    issuer.trim().lowercase() + "|" + label.trim().lowercase() + "|" + secretBase32.uppercase()
