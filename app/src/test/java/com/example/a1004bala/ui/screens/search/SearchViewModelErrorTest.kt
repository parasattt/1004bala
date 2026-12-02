package com.example.a1004bala.ui.screens.search

import com.example.a1004bala.testutil.MainDispatcherRule
import com.google.gson.JsonSyntaxException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelErrorTest {
    @get:Rule val main = MainDispatcherRule()
    private lateinit var fixture: SearchFixture
    @Before fun setUp() { fixture = SearchFixture() }
    @After fun tearDown() { fixture.close(); main.dispatcher.scheduler.runCurrent() }

    @Test fun networkFailuresLeaveLoadingAndKeepTheEnteredQuery() = runTest {
        for (failure in listOf(IOException("offline"), UnknownHostException("host"), SocketTimeoutException("timeout"))) {
            fixture.model.onQueryChange("абай")
            fixture.model.search()
            runCurrent()
            fixture.repository.requests.last().response.completeExceptionally(failure)
            runCurrent()

            val error = fixture.model.uiState.value as SearchUiState.Error
            assertEquals("Байланыс жоқ", error.title)
            assertTrue(error.message.isNotBlank())
            assertEquals("абай", fixture.model.query.value)
        }
    }

    @Test fun httpFailuresReportStatusAndNeverExposeTheRawServerBody() = runTest {
        for (status in listOf(401, 403, 500, 503)) {
            fixture.model.onQueryChange("query-$status")
            fixture.model.search()
            runCurrent()
            fixture.repository.requests.last().response.completeExceptionally(
                HttpException(Response.error<Unit>(status, "private server details".toResponseBody()))
            )
            runCurrent()

            val error = fixture.model.uiState.value as SearchUiState.Error
            assertTrue(error.message.contains(status.toString()))
            assertFalse(error.message.contains("private server details"))
            assertNotEquals("Байланыс жоқ", error.title)
        }
    }

    @Test fun quotaFailureHasAnActionableLimitMessage() = runTest {
        fixture.model.onQueryChange("абай")
        fixture.model.search()
        runCurrent()
        fixture.repository.requests.single().response.completeExceptionally(
            HttpException(Response.error<Unit>(429, "quota".toResponseBody()))
        )
        runCurrent()

        val error = fixture.model.uiState.value as SearchUiState.Error
        assertTrue(error.message.contains("шектелді"))
        assertNotEquals("Байланыс жоқ", error.title)
    }

    @Test fun invalidJsonBecomesAReadableErrorRatherThanAnEmptyResult() = runTest {
        fixture.model.onQueryChange("абай")
        fixture.model.search()
        runCurrent()
        fixture.repository.requests.single().response.completeExceptionally(JsonSyntaxException("raw payload"))
        runCurrent()

        val error = fixture.model.uiState.value as SearchUiState.Error
        assertTrue(error.message.isNotBlank())
        assertFalse(error.message.contains("raw payload"))
        assertEquals("абай", fixture.model.query.value)
    }
}
