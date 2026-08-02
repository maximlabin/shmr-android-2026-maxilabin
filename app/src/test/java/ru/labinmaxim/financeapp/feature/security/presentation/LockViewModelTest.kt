package ru.labinmaxim.financeapp.feature.security.presentation

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.labinmaxim.financeapp.core.data.preferences.PinStore

class LockViewModelTest {

    private val store = mockk<PinStore>(relaxed = true)

    private fun viewModel(pinSet: Boolean): LockViewModel {
        every { store.isPinSet } returns MutableStateFlow(pinSet)
        return LockViewModel(store)
    }

    private fun LockViewModel.enter(vararg digits: Int) = digits.forEach(::onDigit)

    @Test
    fun `starts locked when a PIN is set`() {
        assertTrue(viewModel(pinSet = true).uiState.value.isLocked)
    }

    @Test
    fun `starts unlocked when no PIN is set`() {
        assertFalse(viewModel(pinSet = false).uiState.value.isLocked)
    }

    @Test
    fun `typing fills the entered count without unlocking`() {
        val vm = viewModel(pinSet = true)
        vm.enter(1, 2)
        assertEquals(2, vm.uiState.value.enteredCount)
        assertTrue(vm.uiState.value.isLocked)
    }

    @Test
    fun `delete removes the last digit`() {
        val vm = viewModel(pinSet = true)
        vm.enter(1, 2)
        vm.onDelete()
        assertEquals(1, vm.uiState.value.enteredCount)
    }

    @Test
    fun `correct PIN unlocks`() {
        val vm = viewModel(pinSet = true)
        every { store.verify("1234") } returns true

        vm.enter(1, 2, 3, 4)

        assertFalse(vm.uiState.value.isLocked)
    }

    @Test
    fun `wrong PIN stays locked, clears input and flags an error`() {
        val vm = viewModel(pinSet = true)
        every { store.verify(any()) } returns false

        vm.enter(9, 9, 9, 9)

        val state = vm.uiState.value
        assertTrue(state.isLocked)
        assertTrue(state.isError)
        assertEquals(0, state.enteredCount)
    }

    @Test
    fun `typing after an error clears the error flag`() {
        val vm = viewModel(pinSet = true)
        every { store.verify(any()) } returns false
        vm.enter(9, 9, 9, 9)

        vm.onDigit(1)

        assertFalse(vm.uiState.value.isError)
    }
}
