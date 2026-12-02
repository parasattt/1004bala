package com.example.a1004bala.data.backup

import com.example.a1004bala.data.local.entity.BookEntity
import com.example.a1004bala.data.model.BookStatus
import java.io.StringReader
import java.io.StringWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRoundTripTest {
    private val books = listOf(
        BookEntity(id = 41, title = "Абай жолы", author = "Мұхтар Әуезов",
            totalPages = 540, currentPage = 123, status = BookStatus.READING,
            coverUrl = "https://books.google.com/cover?id=abai&zoom=1", createdAt = 1_700_000_000_123L),
        BookEntity(id = 7, title = "Жоспардағы кітап", author = "Автор",
            totalPages = 1, currentPage = 0, status = BookStatus.PLANNED,
            coverUrl = null, createdAt = 1_800_000_000_456L),
        BookEntity(id = 2_000_000_000, title = "Finished", author = "Writer",
            totalPages = 328, currentPage = 328, status = BookStatus.FINISHED,
            coverUrl = null, createdAt = 2_200_000_000_789L)
    )

    @Test
    fun roundTripRetainsEveryBookFieldAndOriginalOrder() {
        val backup = buildBackup(books, emptyList(), exportedAt = 2_300_000_000_000L)
        val restored = decode(encode(backup))

        assertEquals(backup, restored)
        assertEquals(books, restored.toContent().books)
    }

    @Test
    fun roundTripPreservesAppVersionAndMillisecondTimestamps() {
        val restored = decode(encode(buildBackup(books, emptyList(), exportedAt = 2_300_000_000_123L)))

        assertEquals(BACKUP_APP_ID, restored.app)
        assertEquals(BACKUP_FORMAT_VERSION, restored.formatVersion)
        assertEquals(2_300_000_000_123L, restored.exportedAt)
        assertEquals(books.map { it.createdAt }, restored.toContent().books.map { it.createdAt })
    }

    @Test
    fun emptyLibraryRemainsAValidEmptyBackup() {
        val backup = buildBackup(emptyList(), emptyList(), exportedAt = 123L)
        val restored = decode(encode(backup))

        assertEquals(backup, restored)
        assertTrue(restored.toContent().books.isEmpty())
        assertTrue(restored.toContent().quotes.isEmpty())
    }

    private fun encode(backup: BackupDto): String =
        StringWriter().also { BackupJson.write(backup, it) }.toString()

    private fun decode(json: String): BackupDto = BackupJson.read(StringReader(json))
}
