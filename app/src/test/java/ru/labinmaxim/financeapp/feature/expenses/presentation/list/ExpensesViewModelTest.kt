package ru.labinmaxim.financeapp.feature.expenses.presentation.list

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
import ru.labinmaxim.financeapp.feature.expenses.data.repository.ExpensesData
import ru.labinmaxim.financeapp.feature.expenses.data.repository.ExpensesRepository
import ru.labinmaxim.financeapp.feature.expenses.domain.model.Expenses
import ru.labinmaxim.financeapp.testutil.MainDispatcherRule

@OptIn(ExperimentalCoroutinesApi::class)
class ExpensesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(UnconfinedTestDispatcher())

    private val repository = mockk<ExpensesRepository>()
    private val expensesFlow = MutableStateFlow(ExpensesData(items = emptyList(), totalText = "0 ₽"))

    private fun viewModel(): ExpensesViewModel {
        every { repository.observeExpenses(any(), any()) } returns expensesFlow
        return ExpensesViewModel(repository)
    }

    @Test
    fun `shows Content once the repository already has cached items`() = runTest {
        coEvery { repository.refresh(any(), any()) } returns Unit
        val item = expense()
        expensesFlow.value = ExpensesData(items = listOf(item), totalText = "500 ₽")

        val vm = viewModel()

        vm.uiState.test {
            val state = awaitItem() as ExpensesUiState.Content
            assertEquals(listOf(item), state.items)
            assertEquals("500 ₽", state.totalText)
        }
    }

    @Test
    fun `stays Loading while the initial refresh never completes`() = runTest {
        coEvery { repository.refresh(any(), any()) } coAnswers { delay(Long.MAX_VALUE / 2) }

        val vm = viewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is ExpensesUiState.Loading)
        }
    }

    @Test
    fun `moves to Empty once refresh finishes with no data and no error`() = runTest {
        coEvery { repository.refresh(any(), any()) } returns Unit

        val vm = viewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is ExpensesUiState.Empty)
        }
    }

    @Test
    fun `stays Empty when offline and the cache is empty`() = runTest {
        // Offline-first: a connectivity failure is not an error — the app keeps
        // working on (empty) cached data; the global offline banner signals offline.
        coEvery { repository.refresh(any(), any()) } throws IOException("offline")

        val vm = viewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is ExpensesUiState.Empty)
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
            assertTrue(awaitItem() is ExpensesUiState.Error)
        }
    }

    @Test
    fun `retry re-triggers a refresh`() = runTest {
        coEvery { repository.refresh(any(), any()) } returns Unit
        val vm = viewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is ExpensesUiState.Empty)
            vm.retry()
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 2) { repository.refresh(any(), any()) }
    }

    private fun expense(id: String = "1") = Expenses(
        id = id,
        title = "Food",
        subtitle = "",
        createdAt = "2026-07-01",
        trailTag = "1",
        trailText = "500 ₽",
        emoji = "🍔",
    )
}
