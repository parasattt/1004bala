package com.example.a1004bala.ui.screens.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a1004bala.data.backup.BackupRepository
import com.example.a1004bala.data.backup.InvalidBackupException
import com.example.a1004bala.data.preferences.SortOrder
import com.example.a1004bala.data.preferences.ThemeMode
import com.example.a1004bala.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

class SettingsViewModel(
    private val prefs: UserPreferencesRepository,
    private val backup: BackupRepository
) : ViewModel() {

    private val sortSaveFailure = Channel<Unit>(Channel.CONFLATED)
    val sortSaveFailures = sortSaveFailure.receiveAsFlow()

    private val themeSaveFailure = Channel<Unit>(Channel.CONFLATED)
    val themeSaveFailures = themeSaveFailure.receiveAsFlow()

    private val backupMessage = Channel<BackupMessage>(Channel.BUFFERED)
    val backupMessages = backupMessage.receiveAsFlow()

    private val backupBusy = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        prefs.themeMode,
        prefs.sortOrder,
        backupBusy
    ) { theme, sort, busy ->
        SettingsUiState(themeMode = theme, sortOrder = sort, isBackupBusy = busy)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun onThemeSelected(mode: ThemeMode) {
        viewModelScope.launch {
            try {
                prefs.setThemeMode(mode)
            } catch (_: IOException) {
                themeSaveFailure.trySend(Unit)
            }
        }
    }

    fun onSortSelected(order: SortOrder) {
        viewModelScope.launch {
            try {
                prefs.setSortOrder(order)
            } catch (_: IOException) {
                sortSaveFailure.trySend(Unit)
            }
        }
    }

    private fun runBackup(action: suspend () -> BackupMessage) {
        if (backupBusy.value) return
        backupBusy.value = true
        viewModelScope.launch {
            try {
                backupMessage.send(action())
            } finally {
                backupBusy.value = false
            }
        }
    }

    fun onExportTo(uri: Uri) = runBackup {
        try {
            BackupMessage.Exported(backup.exportTo(uri).bookCount)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            BackupMessage.ExportFailed
        }
    }

    fun onImportFrom(uri: Uri) = runBackup {
        try {
            BackupMessage.Imported(backup.importFrom(uri).bookCount)
        } catch (e: CancellationException) {
            throw e
        } catch (_: InvalidBackupException) {
            BackupMessage.InvalidFile
        } catch (_: IOException) {
            BackupMessage.ImportFailed
        } catch (_: Exception) {
            BackupMessage.InvalidFile
        }
    }
}
