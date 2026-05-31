package com.rudra.lawandlawyers.presentation.ui.screens.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rudra.lawandlawyers.BackupManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class SettingsState(
    val isDarkTheme: Boolean = false,
    val reminderTimeMinutes: Int = 60,
    val isBackingUp: Boolean = false,
    val isRestoring: Boolean = false,
    val lastBackupTime: String? = null,
    val backupCount: Int = 0,
    val backupSize: String = "",
    val backupMessage: String? = null,
    val backupError: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    fun refreshBackupInfo(context: Context) {
        val manager = BackupManager(context)
        val latest = manager.getLatestBackupFile()
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)
        _state.value = _state.value.copy(
            lastBackupTime = latest?.let { dateFormat.format(Date(it.lastModified())) },
            backupCount = manager.getBackupCount(),
            backupSize = formatFileSize(manager.getBackupDirSize())
        )
    }

    fun toggleDarkTheme() {
        _state.value = _state.value.copy(isDarkTheme = !_state.value.isDarkTheme)
    }

    fun setReminderTime(minutes: Int) {
        _state.value = _state.value.copy(reminderTimeMinutes = minutes)
    }

    fun performManualBackup(context: Context) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isBackingUp = true, backupMessage = null, backupError = null)
            try {
                val manager = BackupManager(context)
                manager.performBackup()
                _state.value = _state.value.copy(
                    isBackingUp = false,
                    backupMessage = "Backup completed successfully",
                    lastBackupTime = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)
                        .format(Date())
                )
                refreshBackupInfo(context)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isBackingUp = false,
                    backupError = "Backup failed: ${e.message}"
                )
            }
        }
    }

    fun restoreFromBackup(context: Context, uri: Uri) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isRestoring = true, backupMessage = null, backupError = null)
            try {
                val manager = BackupManager(context)
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream == null) {
                    _state.value = _state.value.copy(
                        isRestoring = false,
                        backupError = "Could not open backup file"
                    )
                    return@launch
                }
                val result = manager.restoreFromBackup(inputStream)
                inputStream.close()
                result.onSuccess { count ->
                    _state.value = _state.value.copy(
                        isRestoring = false,
                        backupMessage = "Restored $count records successfully"
                    )
                }.onFailure { e ->
                    _state.value = _state.value.copy(
                        isRestoring = false,
                        backupError = "Restore failed: ${e.message}"
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isRestoring = false,
                    backupError = "Restore failed: ${e.message}"
                )
            }
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(backupMessage = null, backupError = null)
    }

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            else -> "%.1f MB".format(bytes.toDouble() / (1024 * 1024))
        }
    }
}
