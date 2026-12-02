package com.example.a1004bala.ui.screens.details

import com.example.a1004bala.data.model.Book
import com.example.a1004bala.data.model.BookStatus
import com.example.a1004bala.data.model.Quote
import com.example.a1004bala.data.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class DetailsTestBookRepository(
    initialBook: Book = Book(id = 1, title = "Абай жолы", author = "Мұхтар Әуезов",
        totalPages = 540, currentPage = 120, status = BookStatus.READING)
) : BookRepository {
    private val books = MutableStateFlow(listOf(initialBook))
    private val quotes = MutableStateFlow(listOf(
        Quote(id = 1, bookId = 1, text = "Адам бол!", page = 42),
        Quote(id = 2, bookId = 1, text = "Оқу — білім бұлағы", page = null)
    ))
    private var nextBookId = 2
    private var nextQuoteId = 3

    override fun getBooks(): Flow<List<Book>> = books.asStateFlow()
    override fun getBook(id: Int): Flow<Book?> = books.map { list -> list.find { it.id == id } }
    override fun getQuotes(bookId: Int): Flow<List<Quote>> =
        quotes.map { list -> list.filter { it.bookId == bookId } }

    override suspend fun addBook(
        title: String, author: String, totalPages: Int, status: BookStatus, coverUrl: String?
    ): Int {
        val id = nextBookId++
        val book = Book(id = id, title = title, author = author, totalPages = totalPages,
            currentPage = if (status == BookStatus.FINISHED) totalPages else 0,
            status = status, coverUrl = coverUrl)
        books.update { it + book }
        return id
    }

    override suspend fun updateBook(book: Book) {
        books.update { list -> list.map { if (it.id == book.id) book else it } }
    }

    override suspend fun updateCurrentPage(bookId: Int, currentPage: Int) {
        books.update { list -> list.map { book ->
            if (book.id != bookId) book else {
                val page = currentPage.coerceIn(0, book.totalPages)
                val status = when {
                    page == book.totalPages -> BookStatus.FINISHED
                    page > 0 -> BookStatus.READING
                    else -> book.status
                }
                book.copy(currentPage = page, status = status)
            }
        } }
    }

    override suspend fun updateStatus(bookId: Int, status: BookStatus) {
        books.update { list -> list.map { book ->
            if (book.id != bookId) book else book.copy(status = status,
                currentPage = if (status == BookStatus.FINISHED) book.totalPages else book.currentPage)
        } }
    }

    override suspend fun deleteBook(bookId: Int) {
        books.update { list -> list.filterNot { it.id == bookId } }
        quotes.update { list -> list.filterNot { it.bookId == bookId } }
    }

    override suspend fun addQuote(bookId: Int, text: String, page: Int?) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        val quote = Quote(id = nextQuoteId++, bookId = bookId, text = cleaned, page = page)
        quotes.update { it + quote }
    }

    override suspend fun deleteQuote(quoteId: Int) {
        quotes.update { list -> list.filterNot { it.id == quoteId } }
    }
}
