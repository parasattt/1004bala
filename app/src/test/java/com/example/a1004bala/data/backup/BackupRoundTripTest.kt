package com.example.a1004bala.data.backup

import com.example.a1004bala.data.local.entity.BookEntity
import com.example.a1004bala.data.local.entity.QuoteEntity
import com.example.a1004bala.data.model.BookStatus
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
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

    @Test
    fun quoteIdsOwnershipAndNullablePagesSurviveRoundTrip() {
        val quotes = listOf(
            QuoteEntity(id = 91, bookId = 41, text = "Бірінші", page = 123),
            QuoteEntity(id = 8, bookId = 7, text = "Бірдей мәтін", page = null),
            QuoteEntity(id = 92, bookId = 41, text = "Бірдей мәтін", page = null),
            QuoteEntity(id = 2_000_000_001, bookId = 2_000_000_000, text = "Last page", page = 328)
        )
        val backup = buildBackup(books, quotes, exportedAt = 999L)
        val restored = decode(encode(backup))

        assertEquals(backup, restored)
        assertEquals(quotes, restored.toContent().quotes)
        assertTrue(restored.toContent().quotes.all { quote -> books.any { it.id == quote.bookId } })
    }

    @Test
    fun utf8StreamsPreserveKazakhEmojiAndEscapedJsonCharacters() {
        val specialBook = books.first().copy(
            title = "Ә Ғ Қ Ң Ө Ұ Ү Һ І 🐛 \"Кітап\" <Book> & Friends",
            author = "Мұхтар Әуезов / Writer"
        )
        val quote = QuoteEntity(id = 4, bookId = specialBook.id,
            text = "Бірінші жол\nЕкінші\tжол: \"дәйексөз\" \\ <tag> & 🐛", page = null)
        val backup = buildBackup(listOf(specialBook), listOf(quote), exportedAt = 123L)
        val output = ByteArrayOutputStream()
        OutputStreamWriter(output, Charsets.UTF_8).use { BackupJson.write(backup, it) }
        val restored = InputStreamReader(ByteArrayInputStream(output.toByteArray()), Charsets.UTF_8)
            .use { BackupJson.read(it) }

        assertEquals(backup, restored)
        assertEquals(listOf(specialBook), restored.toContent().books)
        assertEquals(listOf(quote), restored.toContent().quotes)
    }

    private fun encode(backup: BackupDto): String =
        StringWriter().also { BackupJson.write(backup, it) }.toString()

    private fun decode(json: String): BackupDto = BackupJson.read(StringReader(json))
}
