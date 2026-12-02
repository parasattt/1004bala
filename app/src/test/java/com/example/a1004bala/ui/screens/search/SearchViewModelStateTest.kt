package com.example.a1004bala.ui.screens.search

import com.example.a1004bala.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelStateTest {
    @get:Rule val main = MainDispatcherRule()
    private lateinit var fixture: SearchFixture
    @Before fun setUp() { fixture = SearchFixture() }
    @After fun tearDown() { fixture.close(); main.dispatcher.scheduler.runCurrent() }

    @Test fun blankSearchKeepsIdleWithoutCallingRepository() = runTest {
        assertEquals(SearchUiState.Idle, fixture.model.uiState.value)
        fixture.model.onQueryChange("   ")
        fixture.model.search()
        runCurrent()

        assertEquals(SearchUiState.Idle, fixture.model.uiState.value)
        assertTrue(fixture.repository.requests.isEmpty())
    }

    @Test fun searchStaysLoadingUntilResponseThenShowsActualBooks() = runTest {
        fixture.model.onQueryChange("абай")
        fixture.model.search()
        assertEquals(SearchUiState.Loading, fixture.model.uiState.value)
        runCurrent()
        assertEquals(listOf("абай"), fixture.repository.requests.map { it.query })
        assertEquals(SearchUiState.Loading, fixture.model.uiState.value)

        val books = listOf(searchBook("google-volume-1"), searchBook("google-volume-2"))
        fixture.repository.requests.single().response.complete(books)
        runCurrent()

        assertEquals(SearchUiState.Success(books), fixture.model.uiState.value)
    }

    @Test fun emptyResponseShowsTheTrimmedSubmittedQuery() = runTest {
        fixture.model.onQueryChange("  qwxzqwxz  ")
        fixture.model.search()
        runCurrent()
        assertEquals("qwxzqwxz", fixture.repository.requests.single().query)
        fixture.repository.requests.single().response.complete(emptyList())
        runCurrent()

        assertEquals(SearchUiState.Empty("qwxzqwxz"), fixture.model.uiState.value)
    }
}
