package com.example.a1004bala.ui.screens.search

import androidx.lifecycle.ViewModelStore
import com.example.a1004bala.data.model.SearchBook
import com.example.a1004bala.data.repository.BooksRemoteRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

internal class ControlledBooksRepository : BooksRemoteRepository {
    class Request(val query: String) {
        val response = CompletableDeferred<List<SearchBook>>()
        var cancelled = false
    }

    val requests = mutableListOf<Request>()
    var ignoreCancellation = false

    override suspend fun search(query: String): List<SearchBook> {
        val request = Request(query).also { requests += it }
        return try {
            if (ignoreCancellation) withContext(NonCancellable) { request.response.await() }
            else request.response.await()
        } catch (e: CancellationException) {
            request.cancelled = true
            throw e
        } finally {
            if (!currentCoroutineContext().isActive) request.cancelled = true
        }
    }

    override suspend fun getBook(volumeId: String): SearchBook =
        error("Search must not request an individual volume")
}

internal class SearchFixture : AutoCloseable {
    val repository = ControlledBooksRepository()
    private val store = ViewModelStore()
    val model = SearchViewModel(repository).also { store.put("search", it) }

    override fun close() {
        store.clear()
        repository.requests.forEach { it.response.cancel() }
    }
}

internal fun searchBook(id: String) = SearchBook(
    id = id, title = "Кітап $id", author = "Автор",
    pageCount = 300, year = "2026", coverUrl = null
)
