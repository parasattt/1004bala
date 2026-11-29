package com.example.a1004bala.ui.screens.settings

sealed interface BackupMessage {
    data class Exported(val bookCount: Int) : BackupMessage
    data class Imported(val bookCount: Int) : BackupMessage
    data object ExportFailed : BackupMessage
    data object ImportFailed : BackupMessage
    data object InvalidFile : BackupMessage
}
