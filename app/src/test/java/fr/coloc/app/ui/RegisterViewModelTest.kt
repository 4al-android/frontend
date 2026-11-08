package fr.coloc.app.ui

import fr.coloc.app.ui.auth.register.RegisterStep
import fr.coloc.app.ui.auth.register.RegisterViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterViewModelTest {
    @Test
    fun `onNext parcourt les étapes puis termine`() {
        val vm = RegisterViewModel()
        RegisterStep.entries.forEach { step ->
            assertEquals(step, vm.uiState.value.step)
            assertFalse(vm.uiState.value.finished)
            vm.onNext()
        }
        assertTrue(vm.uiState.value.finished)
        assertEquals(RegisterStep.PROFILE, vm.uiState.value.step)
    }

    @Test
    fun `onBack recule et renvoie false sur la première étape`() {
        val vm = RegisterViewModel()
        vm.onNext()
        assertTrue(vm.onBack())
        assertEquals(RegisterStep.ACCOUNT, vm.uiState.value.step)
        assertFalse(vm.onBack())
        assertEquals(RegisterStep.ACCOUNT, vm.uiState.value.step)
    }
}
