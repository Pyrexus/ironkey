package com.ironkey.app.update

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ironkey.app.BuildConfig
import com.ironkey.app.R
import com.ironkey.app.ui.components.SegmentedActionItem
import com.ironkey.app.ui.components.SegmentedColumn
import com.ironkey.app.ui.components.SegmentedSwitchItem

internal fun LazyListScope.updateSettings() {
    item(key = "updates", contentType = "updates") {
        val updates = viewModel<UpdateViewModel>()
        SegmentedColumn {
            SegmentedActionItem(
                index = 0,
                count = 2,
                title = stringResource(R.string.update_check),
                subtitle = when (val status = updates.status) {
                    CheckStatus.Idle -> stringResource(R.string.update_check_hint)
                    CheckStatus.Checking -> stringResource(R.string.update_checking)
                    CheckStatus.Current -> stringResource(R.string.update_current, BuildConfig.VERSION_NAME)
                    CheckStatus.Failed -> stringResource(R.string.update_check_failed)
                    is CheckStatus.Available -> stringResource(R.string.update_title, status.tag)
                },
                iconRes = R.drawable.ic_refresh,
                onClick = { updates.checkForUpdates(manual = true) },
            )
            SegmentedSwitchItem(
                index = 1,
                count = 2,
                title = stringResource(R.string.update_automatic),
                subtitle = stringResource(R.string.update_schedule),
                iconRes = R.drawable.ic_update,
                checked = updates.automatic,
                onCheckedChange = updates::changeAutomatic,
            )
        }
    }
}

@Composable
internal fun UpdateHost() {
    val updates = viewModel<UpdateViewModel>()
    LifecycleResumeEffect(Unit) {
        updates.checkForUpdates()
        onPauseOrDispose {}
    }
    val prompt = updates.prompt ?: return
    val context = LocalContext.current
    val step = prompt.step
    var launchFailed by remember(step) { mutableStateOf(false) }

    fun launch(intent: Intent, installing: Boolean) {
        runCatching { context.startActivity(intent) }
            .onSuccess { if (installing) updates.dismiss() }
            .onFailure { launchFailed = true }
    }

    fun install(uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        launch(intent, installing = true)
    }

    // Also runs on return from Android's per-app install permission screen. A denial leaves
    // the prompt available for retry without reopening Settings or downloading a second time.
    if (step is UpdateStep.Ready) {
        LifecycleResumeEffect(step.uri) {
            if (context.packageManager.canRequestPackageInstalls()) install(step.uri)
            onPauseOrDispose {}
        }
    }

    AlertDialog(
        onDismissRequest = updates::dismiss,
        icon = { Icon(painterResource(R.drawable.ic_update), contentDescription = null) },
        title = { Text(stringResource(R.string.update_title, prompt.release.tag)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (step) {
                    UpdateStep.Offer -> Unit
                    UpdateStep.Downloading -> {
                        Text(stringResource(R.string.update_downloading))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    UpdateStep.Failed -> Text(
                        stringResource(R.string.update_download_failed),
                        color = MaterialTheme.colorScheme.error,
                    )
                    is UpdateStep.Ready -> Text(stringResource(R.string.update_permission))
                }
                if (launchFailed) {
                    Text(stringResource(R.string.update_launch_failed), color = MaterialTheme.colorScheme.error)
                }
                Text(stringResource(R.string.update_notes), style = MaterialTheme.typography.titleMedium)
                Text(prompt.release.notes.ifBlank { stringResource(R.string.update_no_notes) })
            }
        },
        confirmButton = {
            when (step) {
                UpdateStep.Downloading -> Unit
                is UpdateStep.Ready -> Button(onClick = {
                    if (context.packageManager.canRequestPackageInstalls()) {
                        install(step.uri)
                    } else {
                        val uri = Uri.fromParts("package", context.packageName, null)
                        launch(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, uri), installing = false)
                    }
                }) {
                    Text(stringResource(if (launchFailed) R.string.update_retry else R.string.update_allow))
                }
                else -> Button(onClick = updates::downloadUpdate) {
                    Text(stringResource(if (step == UpdateStep.Failed) R.string.update_retry else R.string.update_now))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = updates::dismiss) {
                Text(stringResource(if (step == UpdateStep.Downloading) R.string.cancel else R.string.update_later))
            }
        },
    )
}
