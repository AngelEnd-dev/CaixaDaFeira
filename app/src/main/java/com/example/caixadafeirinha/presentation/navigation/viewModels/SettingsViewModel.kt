package com.example.caixadafeirinha.presentation.navigation.viewModels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.data.backup.BackupException
import com.example.caixadafeirinha.data.backup.BackupManager
import com.example.caixadafeirinha.data.backup.BackupSummary
import com.example.caixadafeirinha.domain.enumClass.ThemeMode
import com.example.caixadafeirinha.domain.model.AppSettings
import com.example.caixadafeirinha.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface BackupStatus {
    data object Idle : BackupStatus
    data object Working : BackupStatus
    data class Exported(val summary: BackupSummary) : BackupStatus
    data class ReadyToRestore(val summary: BackupSummary) : BackupStatus
    data class Failed(val message: String) : BackupStatus
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val backupManager: BackupManager
) : ViewModel() {

    val state: StateFlow<AppSettings> = settings.appSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    private val _backup = MutableStateFlow<BackupStatus>(BackupStatus.Idle)
    val backup: StateFlow<BackupStatus> = _backup.asStateFlow()

    fun onThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settings.setThemeMode(mode) }
    }

    fun onFontScale(scale: Float) {
        viewModelScope.launch { settings.setFontScale(scale) }
    }

    fun onPrivacyMode(enabled: Boolean) {
        viewModelScope.launch { settings.setPrivacyMode(enabled) }
    }

    fun onExport(uri: Uri) {
        if (_backup.value == BackupStatus.Working) return
        _backup.value = BackupStatus.Working
        viewModelScope.launch {
            _backup.value = backupManager.exportTo(uri).fold(
                onSuccess = { BackupStatus.Exported(it) },
                onFailure = { BackupStatus.Failed(it.toMessage("Não foi possível salvar o backup.")) }
            )
        }
    }

    fun onImport(uri: Uri) {
        if (_backup.value == BackupStatus.Working) return
        _backup.value = BackupStatus.Working
        viewModelScope.launch {
            _backup.value = backupManager.stageRestore(uri).fold(
                onSuccess = { BackupStatus.ReadyToRestore(it) },
                onFailure = { BackupStatus.Failed(it.toMessage("Não foi possível ler o arquivo de backup.")) }
            )
        }
    }

    fun onRestartNow() = backupManager.restartApp()

    fun onCancelRestore() {
        backupManager.cancelPendingRestore()
        _backup.value = BackupStatus.Idle
    }

    fun onDismissBackupMessage() {
        _backup.value = BackupStatus.Idle
    }

    private fun Throwable.toMessage(default: String) =
        if (this is BackupException) message ?: default else default
}