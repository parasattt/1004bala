package com.example.a1004bala.ui.screens.search

import com.example.a1004bala.testutil.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelCancellationTest {
    @get:Rule val main = MainDispatcherRule()
    private lateinit var fixture: SearchFixture
    @Before fun setUp() { fixture = SearchFixture() }
    @After fun tearDown() { fixture.close(); main.dispatcher.scheduler.runCurrent() }

    @Test fun editingTheQueryCancelsTheRunningRequestWithoutShowingAnError() = runTest {
        fixture.model.onQueryChange("old")
        fixture.model.search()
        runCurrent()
        val old = fixture.repository.requests.single()

        fixture.model.onQueryChange("new")
        runCurrent()

        assertTrue(old.cancelled)
        assertEquals("new", fixture.model.query.value)
        assertEquals(SearchUiState.Idle, fixture.model.uiState.value)
        assertEquals(1, fixture.repository.requests.size)
    }

    @Test fun aLateSuccessCannotReplaceTheNewerSearchResults() = runTest {
        fixture.repository.ignoreCancellation = true
        fixture.model.onQueryChange("old")
        fixture.model.search()
        runCurrent()
        val old = fixture.repository.requests.single()
        fixture.model.onQueryChange("new")
        fixture.model.search()
        runCurrent()
        val latest = listOf(searchBook("new-result"))
        fixture.repository.requests.last().response.complete(latest)
        runCurrent()

        old.response.complete(listOf(searchBook("obsolete-result")))
        runCurrent()

        assertEquals(SearchUiState.Success(latest), fixture.model.uiState.value)
        assertEquals("new", fixture.model.query.value)
    }

    @Test fun aLateFailureCannotHideTheNewerSearchResults() = runTest {
        fixture.repository.ignoreCancellation = true
        fixture.model.onQueryChange("old")
        fixture.model.search()
        runCurrent()
        val old = fixture.repository.requests.single()
        fixture.model.onQueryChange("new")
        fixture.model.search()
        runCurrent()
        val latest = listOf(searchBook("new-result"))
        fixture.repository.requests.last().response.complete(latest)
        runCurrent()

        old.response.completeExceptionally(IOException("late failure"))
        runCurrent()

        assertEquals(SearchUiState.Success(latest), fixture.model.uiState.value)
    }

    @Test fun repeatedSearchCancelsThePreviousRequestEvenForTheSameQuery() = runTest {
        fixture.model.onQueryChange("абай")
        fixture.model.search()
        runCurrent()
        val first = fixture.repository.requests.single()
        fixture.model.search()
        runCurrent()
        val latest = listOf(searchBook("second-response"))
        fixture.repository.requests.last().response.complete(latest)
        runCurrent()

        assertTrue(first.cancelled)
        assertEquals(listOf("абай", "абай"), fixture.repository.requests.map { it.query })
        assertEquals(SearchUiState.Success(latest), fixture.model.uiState.value)
    }

    @Test fun clearingTheViewModelCancelsItsPendingWork() = runTest {
        fixture.model.onQueryChange("абай")
        fixture.model.search()
        runCurrent()
        val pending = fixture.repository.requests.single()

        fixture.close()
        runCurrent()

        assertTrue(pending.cancelled)
        assertFalse(fixture.model.uiState.value is SearchUiState.Error)
    }
}
