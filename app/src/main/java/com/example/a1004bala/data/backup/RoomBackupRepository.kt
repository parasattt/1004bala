package com.example.a1004bala.data.backup

import android.content.ContentResolver
import android.net.Uri
import androidx.room.withTransaction
import com.example.a1004bala.data.local.BookWormDatabase
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RoomBackupRepository(
    private val database: BookWormDatabase,
    private val contentResolver: ContentResolver,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : BackupRepository {

    private val bookDao = database.bookDao()
    private val quoteDao = database.quoteDao()

    override suspend fun exportTo(uri: Uri): BackupResult = withContext(ioDispatcher) {
        val (books, quotes) = database.withTransaction {
            bookDao.getAllOnce() to quoteDao.getAllOnce()
        }
        val output = try {
            contentResolver.openOutputStream(uri, "wt")
        } catch (e: SecurityException) {
            throw IOException("No permission to write $uri", e)
        } ?: throw IOException("Cannot open $uri for writing")

        output.bufferedWriter(Charsets.UTF_8).use { writer ->
            BackupJson.write(buildBackup(books, quotes), writer)
        }
        BackupResult(bookCount = books.size, quoteCount = quotes.size)
    }

    override suspend fun importFrom(uri: Uri): BackupResult = withContext(ioDispatcher) {
        val input = try {
            contentResolver.openInputStream(uri)
        } catch (e: SecurityException) {
            throw IOException("No permission to read $uri", e)
        } ?: throw IOException("Cannot open $uri for reading")

        val content = input.bufferedReader(Charsets.UTF_8).use { reader ->
            BackupJson.read(reader)
        }.toContent()

        database.withTransaction {
            quoteDao.deleteAll()
            bookDao.deleteAll()
            bookDao.insertAll(content.books)
            quoteDao.insertAll(content.quotes)
        }
        BackupResult(bookCount = content.books.size, quoteCount = content.quotes.size)
    }
}