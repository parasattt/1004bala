package com.example.a1004bala.data.backup


import com.example.a1004bala.data.local.entity.BookEntity
import com.example.a1004bala.data.local.entity.QuoteEntity
import com.example.a1004bala.data.model.BookStatus
import java.io.StringReader
import java.io.StringWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupJsonTest {

    private val books = listOf(
        BookEntity(id = 1, title = "Абай жолы", author = "Мұхтар Әуезов", totalPages = 540,
            currentPage = 120, status = BookStatus.READING,
            coverUrl = "https://example.com/abai.jpg", createdAt = 1_000L),
        BookEntity(id = 2, title = "1984", author = "George Orwell", totalPages = 328,
            currentPage = 328, status = BookStatus.FINISHED, createdAt = 2_000L)
    )
    private val quotes = listOf(
        QuoteEntity(id = 1, bookId = 1, text = "Адам бол!", page = 42),
        QuoteEntity(id = 2, bookId = 2, text = "Big Brother is watching you", page = null)
    )

    private fun toJson(backup: BackupDto): String =
        StringWriter().also { BackupJson.write(backup, it) }.toString()

    private fun fromJson(json: String): BackupDto = BackupJson.read(StringReader(json))

    @Test
    fun exportThenImport_returnsSameBooksAndQuotes() {
        val json = toJson(buildBackup(books, quotes, exportedAt = 5_000L))
        val content = fromJson(json).toContent()

        assertEquals(books, content.books)
        assertEquals(quotes, content.quotes)
    }

    @Test
    fun exportedJson_containsAppIdAndCyrillicText() {
        val json = toJson(buildBackup(books, quotes))

        assertTrue(json.contains("\"app\": \"BookWorm\""))
        assertTrue(json.contains("Абай жолы"))
        assertTrue(json.contains("\"status\": \"READING\""))
    }

    @Test
    fun notJson_throwsInvalidBackup() {
        assertThrows(InvalidBackupException::class.java) { fromJson("это не json") }
    }

    @Test
    fun emptyFile_throwsInvalidBackup() {
        assertThrows(InvalidBackupException::class.java) { fromJson("") }
    }

    @Test
    fun otherAppFile_throwsInvalidBackup() {
        val dto = fromJson("""{ "app": "OtherApp", "formatVersion": 1, "books": [] }""")
        assertThrows(InvalidBackupException::class.java) { dto.toContent() }
    }

    @Test
    fun newerFormatVersion_throwsInvalidBackup() {
        val dto = fromJson("""{ "app": "BookWorm", "formatVersion": 99, "books": [] }""")
        assertThrows(InvalidBackupException::class.java) { dto.toContent() }
    }

    @Test
    fun allBooksInvalid_throwsInsteadOfWipingLibrary() {
        val dto = fromJson("""{ "app": "BookWorm", "formatVersion": 1,
            "books": [ { "id": 1, "title": "", "totalPages": 0 } ] }""")
        assertThrows(InvalidBackupException::class.java) { dto.toContent() }
    }

    @Test
    fun quoteWithoutBook_isDropped() {
        val dto = fromJson("""{ "app": "BookWorm", "formatVersion": 1,
            "books":  [ { "id": 1, "title": "A", "totalPages": 10, "status": "READING" } ],
            "quotes": [ { "id": 1, "bookId": 1, "text": "ok" },
                        { "id": 2, "bookId": 999, "text": "orphan" } ] }""")

        val content = dto.toContent()

        assertEquals(1, content.quotes.size)
        assertEquals(1, content.quotes.first().bookId)
    }

    @Test
    fun badValues_areRepaired() {
        val dto = fromJson("""{ "app": "BookWorm", "formatVersion": 1,
            "books": [ { "id": 1, "title": "  A  ", "totalPages": 100, "currentPage": 500, "status": "WRONG" },
                       { "id": 2, "title": "B", "totalPages": 50, "currentPage": 3, "status": "FINISHED" } ] }""")

        val (first, second) = dto.toContent().books

        assertEquals("A", first.title)                       // trimmed
        assertEquals(BookStatus.PLANNED, first.status)       // unknown status → default
        assertEquals(100, first.currentPage)                 // clamped to totalPages
        assertEquals(50, second.currentPage)                 // finished → last page
    }
}