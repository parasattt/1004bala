package com.example.a1004bala.data.backup

import android.net.Uri

interface BackupRepository {
    suspend fun exportTo(uri: Uri): BackupResult
    suspend fun importFrom(uri: Uri): BackupResult
}

data class BackupResult(val bookCount: Int, val quoteCount: Int)

class InvalidBackupException(message: String, cause: Throwable? = null) : Exception(message, cause)