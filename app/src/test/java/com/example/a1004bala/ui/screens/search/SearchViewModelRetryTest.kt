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
class SearchViewModelRetryTest {
    @get:Rule val main = MainDispatcherRule()
    private lateinit var fixture: SearchFixture
    @Before fun setUp() { fixture = SearchFixture() }
    @After fun tearDown() { fixture.close(); main.dispatcher.scheduler.runCurrent() }

    @Test fun retryRepeatsTheFailedTrimmedQueryAndCanRecover() = runTest {
        fixture.model.onQueryChange("  абай  ")
        fixture.model.search()
        runCurrent()
        fixture.repository.requests.single().response.completeExceptionally(IOException("offline"))
        runCurrent()
        assertTrue(fixture.model.uiState.value is SearchUiState.Error)

        fixture.model.retry()
        assertEquals(SearchUiState.Loading, fixture.model.uiState.value)
        runCurrent()
        assertEquals(listOf("абай", "абай"), fixture.repository.requests.map { it.query })
        val recovered = listOf(searchBook("recovered"))
        fixture.repository.requests.last().response.complete(recovered)
        runCurrent()

        assertEquals(SearchUiState.Success(recovered), fixture.model.uiState.value)
    }

    @Test fun retryCannotStartDuplicateRequestsWhileLoadingOrAfterSuccess() = runTest {
        fixture.model.retry()
        runCurrent()
        assertTrue(fixture.repository.requests.isEmpty())
        fixture.model.onQueryChange("абай")
        fixture.model.search()
        runCurrent()

        fixture.model.retry()
        runCurrent()
        assertEquals(1, fixture.repository.requests.size)
        val books = listOf(searchBook("found"))
        fixture.repository.requests.single().response.complete(books)
        runCurrent()
        fixture.model.retry()
        runCurrent()

        assertEquals(1, fixture.repository.requests.size)
        assertEquals(SearchUiState.Success(books), fixture.model.uiState.value)
    }

    @Test fun editingAnErrorStartsAFreshQueryRatherThanRetryingTheOldOne() = runTest {
        fixture.model.onQueryChange("old")
        fixture.model.search()
        runCurrent()
        fixture.repository.requests.single().response.completeExceptionally(IOException("offline"))
        runCurrent()
        fixture.model.onQueryChange("new")
        fixture.model.retry()
        runCurrent()
        assertEquals(SearchUiState.Idle, fixture.model.uiState.value)
        assertEquals(1, fixture.repository.requests.size)

        fixture.model.search()
        runCurrent()
        assertEquals("new", fixture.repository.requests.last().query)
        fixture.repository.requests.last().response.complete(emptyList())
        runCurrent()
        fixture.model.retry()
        runCurrent()

        assertEquals(SearchUiState.Empty("new"), fixture.model.uiState.value)
        assertEquals(2, fixture.repository.requests.size)
    }

    @Test fun clearingTheQueryCancelsWorkAndReturnsToIdle() = runTest {
        fixture.model.onQueryChange("абай")
        fixture.model.search()
        runCurrent()
        val pending = fixture.repository.requests.single()
        fixture.model.clear()
        runCurrent()
        pending.response.complete(listOf(searchBook("late")))
        runCurrent()

        assertTrue(pending.cancelled)
        assertEquals("", fixture.model.query.value)
        assertEquals(SearchUiState.Idle, fixture.model.uiState.value)
    }

    @Test fun rapidInputOnlyStartsTheLatestScheduledRequest() = runTest {
        fixture.model.onQueryChange("old")
        fixture.model.search()
        fixture.model.onQueryChange("new")
        fixture.model.search()
        runCurrent()
        assertEquals(listOf("new"), fixture.repository.requests.map { it.query })
        fixture.repository.requests.single().response.complete(emptyList())
        runCurrent()

        assertEquals(SearchUiState.Empty("new"), fixture.model.uiState.value)
    }

    @Test fun clearingBeforeDispatchDoesNotContactTheRepository() = runTest {
        fixture.model.onQueryChange("абай")
        fixture.model.search()
        fixture.model.clear()
        runCurrent()

        assertTrue(fixture.repository.requests.isEmpty())
        assertEquals(SearchUiState.Idle, fixture.model.uiState.value)
    }
}
