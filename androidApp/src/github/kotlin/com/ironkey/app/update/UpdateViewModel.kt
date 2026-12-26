package com.ironkey.app.update

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

internal sealed interface CheckStatus {
    data object Idle : CheckStatus
    data object Checking : CheckStatus
    data object Current : CheckStatus
    data object Failed : CheckStatus
    data class Available(val tag: String) : CheckStatus
}

internal sealed interface UpdateStep {
    data object Offer : UpdateStep
    data object Downloading : UpdateStep
    data object Failed : UpdateStep
    data class Ready(val uri: Uri) : UpdateStep
}

internal data class UpdatePrompt(val release: AppRelease, val step: UpdateStep = UpdateStep.Offer)

internal class UpdateViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = application.getSharedPreferences("github_updates", Context.MODE_PRIVATE)
    private var download: Job? = null
    private var lastAttempt = 0L

    var automatic by mutableStateOf(preferences.getBoolean("automatic", true))
        private set
    var status by mutableStateOf<CheckStatus>(CheckStatus.Idle)
        private set
    var prompt by mutableStateOf<UpdatePrompt?>(null)
        private set

    fun changeAutomatic(enabled: Boolean) {
        automatic = enabled
        preferences.edit { putBoolean("automatic", enabled) }
        if (enabled) checkForUpdates()
    }

    fun checkForUpdates(manual: Boolean = false) {
        if (status == CheckStatus.Checking || prompt != null) return
        val now = System.currentTimeMillis()
        if (!manual) {
            val lastCheck = preferences.getLong("last_check", 0L)
            if (!automatic || now - lastCheck in 0 until TimeUnit.DAYS.toMillis(1)) return
            if (now - lastAttempt in 0 until TimeUnit.MINUTES.toMillis(15)) return
        }
        lastAttempt = now
        status = CheckStatus.Checking
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { checkGitHub() } }
            result.onSuccess { release ->
                preferences.edit { putLong("last_check", now) }
                status = if (release == null) CheckStatus.Current else CheckStatus.Available(release.tag)
                if (release != null && (automatic || manual)) prompt = UpdatePrompt(release)
            }.onFailure { status = CheckStatus.Failed }
        }
    }

    fun downloadUpdate() {
        val offer = prompt ?: return
        if (offer.step == UpdateStep.Downloading) return
        prompt = offer.copy(step = UpdateStep.Downloading)
        download = viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { verifiedApk(getApplication(), offer.release) { ensureActive() } }
            }
            prompt = offer.copy(step = result.fold({ UpdateStep.Ready(it) }, { UpdateStep.Failed }))
        }
    }

    fun dismiss() {
        download?.cancel()
        prompt = null
    }
}
