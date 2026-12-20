package com.ironkey.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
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
            val duplicate = key in duplicateKeys || !seen.add(key)
            duplicate
        }.toSet()
    }
    val selected = remember(accounts, duplicateKeys) {
        mutableStateListOf<Int>().apply {
            accounts.indices.filterNot { it in duplicateIndices }.forEach(::add)
        }
    }
    val selectedAccounts = accounts.filterIndexed { index, _ -> index in selected }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.import_preview_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(
                        R.string.import_preview_summary,
                        accounts.size,
                        duplicateIndices.size,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                accounts.forEachIndexed { index, account ->
                    val duplicate = index in duplicateIndices
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (!duplicate) {
                                    if (index in selected) selected.remove(index) else selected.add(index)
                                }
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = index in selected,
                            enabled = !duplicate,
                            onCheckedChange = { checked ->
                                if (checked && index !in selected) selected.add(index)
                                if (!checked) selected.remove(index)
                            },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = account.issuer.ifBlank { account.label },
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (account.issuer.isBlank()) account.type.name else account.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (duplicate) {
                            Text(
                                text = stringResource(R.string.import_duplicate),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
                Spacer(Modifier.padding(bottom = 2.dp))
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
