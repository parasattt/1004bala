package com.example.a1004bala.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a1004bala.data.model.BookStatus
import com.example.a1004bala.data.preferences.SortOrder
import com.example.a1004bala.data.preferences.UserPreferencesRepository
import com.example.a1004bala.data.repository.BookRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.Collator
import java.util.Locale

class LibraryViewModel(
    private val repository: BookRepository,
    private val preferences: UserPreferencesRepository
) : ViewModel() {
    private val selectedStatus = MutableStateFlow(BookStatus.READING)
    private val sortSaveFailure = Channel<Unit>(Channel.CONFLATED)
    private val deleteFailure = Channel<Unit>(Channel.CONFLATED)
    val sortSaveFailures = sortSaveFailure.receiveAsFlow()
    val deleteFailures = deleteFailure.receiveAsFlow()

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.getBooks(),
        selectedStatus,
        preferences.sortOrder
    ) { books, status, sortOrder ->
        val visibleBooks = books.filter { it.status == status }
        val sortedBooks = when (sortOrder) {
            SortOrder.RECENT -> visibleBooks
            SortOrder.TITLE -> {
                val titleCollator = Collator.getInstance(Locale.forLanguageTag("kk-KZ")).apply {
                    strength = Collator.SECONDARY
                }
                visibleBooks.sortedWith { first, second ->
                    titleCollator.compare(first.title, second.title)
                }
            }
            SortOrder.PROGRESS -> visibleBooks.sortedByDescending { it.progress }
        }

        LibraryUiState(
            selectedStatus = status,
            books = sortedBooks,
            sortOrder = sortOrder,
            isLoading = false,
            counts = BookStatus.tabOrder.associateWith { tabStatus ->
                books.count { it.status == tabStatus }
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState()
    )

    fun onTabSelected(status: BookStatus) {
        selectedStatus.value = status
    }

    fun onSortSelected(order: SortOrder) {
        viewModelScope.launch {
            try {
                preferences.setSortOrder(order)
            } catch (_: IOException) {
                sortSaveFailure.trySend(Unit)
            }
        }
    }

    fun deleteBook(bookId: Int) {
        viewModelScope.launch {
            try {
                repository.deleteBook(bookId)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                deleteFailure.trySend(Unit)
            }
        }
    }
}
