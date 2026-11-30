package com.example.a1004bala.data.backup

import android.net.Uri
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class FakeBackupRepository: BackupRepository {
    override suspend fun exportTo(uri: Uri): BackupResult {
        delay(500.milliseconds)
        return BackupResult(bookCount = 0, quoteCount = 0)
    }

    override suspend fun importFrom(uri: Uri): BackupResult {
        delay(500.milliseconds)
        return BackupResult(bookCount = 0, quoteCount = 0)
    }
}