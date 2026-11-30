package com.example.a1004bala.data.backup

import com.example.a1004bala.data.local.entity.BookEntity
import com.example.a1004bala.data.local.entity.QuoteEntity
import com.example.a1004bala.data.model.BookStatus
import com.example.a1004bala.data.preferences.enumOrDefault

data class BackupContent(
    val books: List<BookEntity>,
    val quotes: List<QuoteEntity>
)


fun BookEntity.toBackup(): BackupBookDto = BackupBookDto(
    id = id,
    title = title,
    author = author,
    totalPages = totalPages,
    currentPage = currentPage,
    status = status.name,
    coverUrl = coverUrl,
    createdAt = createdAt
)

fun QuoteEntity.toBackup(): BackupQuoteDto = BackupQuoteDto(
    id = id,
    bookId = bookId,
    text = text,
    page = page
)

fun buildBackup(
    books: List<BookEntity>,
    quotes: List<QuoteEntity>,
    exportedAt: Long = System.currentTimeMillis()
): BackupDto = BackupDto(
    app = BACKUP_APP_ID,
    formatVersion = BACKUP_FORMAT_VERSION,
    exportedAt = exportedAt,
    books = books.map { it.toBackup() },
    quotes = quotes.map { it.toBackup() }
)


fun BackupDto.toContent(): BackupContent {
    if (app != BACKUP_APP_ID) throw InvalidBackupException("Not a BookWorm backup")
    val version = formatVersion ?: throw InvalidBackupException("Missing format version")
    if (version > BACKUP_FORMAT_VERSION) {
        throw InvalidBackupException("Backup was created by a newer app version")
    }
    val rawBooks = books ?: throw InvalidBackupException("Missing books list")

    val validBooks = rawBooks.mapNotNull { it.toEntityOrNull() }.distinctBy { it.id }
    if (rawBooks.isNotEmpty() && validBooks.isEmpty()) {
        throw InvalidBackupException("Backup contains no valid books")
    }

    val bookIds = validBooks.map { it.id }.toSet()
    val validQuotes = quotes.orEmpty()
        .mapNotNull { it.toEntityOrNull() }
        .filter { it.bookId in bookIds }
        .distinctBy { it.id }

    return BackupContent(validBooks, validQuotes)
}

internal fun BackupBookDto.toEntityOrNull(): BookEntity? {
    val bookId = id?.takeIf { it > 0 } ?: return null
    val cleanTitle = title?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val pages = totalPages?.takeIf { it > 0 } ?: return null
    val bookStatus = enumOrDefault(status, BookStatus.PLANNED)
    val page = if (bookStatus == BookStatus.FINISHED) pages else (currentPage ?: 0).coerceIn(0, pages)

    return BookEntity(
        id = bookId,
        title = cleanTitle,
        author = author?.trim().orEmpty(),
        totalPages = pages,
        currentPage = page,
        status = bookStatus,
        coverUrl = coverUrl?.trim()?.takeIf { it.isNotEmpty() },
        createdAt = createdAt ?: System.currentTimeMillis()
    )
}

internal fun BackupQuoteDto.toEntityOrNull(): QuoteEntity? {
    val quoteId = id?.takeIf { it > 0 } ?: return null
    val parentId = bookId ?: return null
    val cleanText = text?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return QuoteEntity(
        id = quoteId,
        bookId = parentId,
        text = cleanText,
        page = page?.takeIf { it > 0 }
    )
}