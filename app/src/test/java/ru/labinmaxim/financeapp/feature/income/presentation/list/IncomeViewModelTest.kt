package ru.labinmaxim.financeapp.feature.income.presentation.list

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import ru.labinmaxim.financeapp.feature.income.data.repository.IncomeData
import ru.labinmaxim.financeapp.feature.income.data.repository.IncomeRepository
import ru.labinmaxim.financeapp.feature.income.domain.model.Income
import ru.labinmaxim.financeapp.testutil.MainDispatcherRule

@OptIn(ExperimentalCoroutinesApi::class)
class IncomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(UnconfinedTestDispatcher())

    private val repository = mockk<IncomeRepository>()
    private val incomeFlow = MutableStateFlow(IncomeData(items = emptyList(), totalText = "0 ₽"))

    private fun viewModel(): IncomeViewModel {
        every { repository.observeIncome(any(), any()) } returns incomeFlow
        return IncomeViewModel(repository)
    }

    @Test
    fun `shows Content once the repository already has cached items`() = runTest {
        coEvery { repository.refresh(any(), any()) } returns Unit
        val item = income()
        incomeFlow.value = IncomeData(items = listOf(item), totalText = "1 000 ₽")

        val vm = viewModel()

        vm.uiState.test {
            val state = awaitItem() as IncomeUiState.Content
            assertEquals(listOf(item), state.items)
            assertEquals("1 000 ₽", state.totalText)
        }
    }

    @Test
    fun `stays Loading while the initial refresh never completes`() = runTest {
        coEvery { repository.refresh(any(), any()) } coAnswers { delay(Long.MAX_VALUE / 2) }

        val vm = viewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is IncomeUiState.Loading)
        }
    }

    @Test
    fun `moves to Empty once refresh finishes with no data and no error`() = runTest {
        coEvery { repository.refresh(any(), any()) } returns Unit

        val vm = viewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is IncomeUiState.Empty)
        }
    }

    @Test
    fun `stays Empty when offline and the cache is empty`() = runTest {
        // Offline-first: a connectivity failure is not an error — the app keeps
        // working on (empty) cached data; the global offline banner signals offline.
        coEvery { repository.refresh(any(), any()) } throws IOException("offline")

        val vm = viewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is IncomeUiState.Empty)
        }
    }

    @Test
    fun `moves to Error on a real server error when the cache is empty`() = runTest {
        val serverError = HttpException(
            Response.error<Any>(500, "".toResponseBody("application/json".toMediaType())),
        )
        coEvery { repository.refresh(any(), any()) } throws serverError

        val vm = viewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is IncomeUiState.Error)
        }
    }

    @Test
    fun `retry re-triggers a refresh`() = runTest {
        coEvery { repository.refresh(any(), any()) } returns Unit
        val vm = viewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is IncomeUiState.Empty)
            vm.retry()
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 2) { repository.refresh(any(), any()) }
    }

    private fun income(id: String = "1") = Income(
        id = id,
        title = "Salary",
        subtitle = "",
        createdAt = "2026-07-01",
        trailTag = "1",
        trailText = "1 000 ₽",
        emoji = "💰",
    )
}
