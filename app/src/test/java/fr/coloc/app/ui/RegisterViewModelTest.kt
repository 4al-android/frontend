package fr.coloc.app.ui

import fr.coloc.app.ui.auth.register.ColocChoice
import fr.coloc.app.ui.auth.register.RegisterStep
import fr.coloc.app.ui.auth.register.RegisterUiState
import fr.coloc.app.ui.auth.register.RegisterViewModel
import fr.coloc.app.ui.auth.register.passwordStrengthLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterViewModelTest {
    private fun validAccount() = RegisterViewModel().apply {
        onFirstName("Rémy")
        onLastName("Thibaut")
        onEmail("remy@coloc.fr")
        onPassword("secret12!")
        onAcceptTerms(true)
    }

    @Test
    fun `rejoindre saute la création de coloc, dans les deux sens`() {
        val vm = validAccount()
        vm.onNext()
        vm.onColocChoice(ColocChoice.JOIN)
        vm.onNext()
        assertEquals(RegisterStep.PROFILE, vm.uiState.value.step)
        assertTrue(vm.onBack())
        assertEquals(RegisterStep.COLOC_CHOICE, vm.uiState.value.step)
    }

    @Test
    fun `onNext parcourt les étapes puis termine`() {
        val vm = validAccount()
        vm.onColocChoice(ColocChoice.CREATE)
        RegisterStep.entries.forEach { step ->
            assertEquals(step, vm.uiState.value.step)
            assertFalse(vm.uiState.value.finished)
            vm.onNext()
        }
        assertTrue(vm.uiState.value.finished)
        assertEquals(RegisterStep.PROFILE, vm.uiState.value.step)
    }

    @Test
    fun `onNext bloque tant que le compte est invalide`() {
        val vm = validAccount()
        vm.onAcceptTerms(false)
        vm.onNext()
        assertEquals(RegisterStep.ACCOUNT, vm.uiState.value.step)
    }

    @Test
    fun `onBack recule et renvoie false sur la première étape`() {
        val vm = validAccount()
        vm.onNext()
        assertTrue(vm.onBack())
        assertEquals(RegisterStep.ACCOUNT, vm.uiState.value.step)
        assertFalse(vm.onBack())
        assertEquals(RegisterStep.ACCOUNT, vm.uiState.value.step)
    }

    @Test
    fun `validation du compte`() {
        val ok = RegisterUiState(
            firstName = "Rémy", lastName = "Thibaut", email = "remy@coloc.fr", password = "secret12!", acceptTerms = true,
        )
        assertTrue(ok.canContinue)
        assertFalse(ok.copy(firstName = " ").canContinue)
        assertFalse(ok.copy(lastName = "").canContinue)
        assertFalse(ok.copy(email = "remy").canContinue)
        assertTrue(ok.copy(email = "remy").emailError)
        assertFalse(ok.copy(email = "").emailError)
        assertFalse(ok.copy(password = "secret123").canContinue)
    }

    @Test
    fun `force du mot de passe`() {
        assertEquals(0, RegisterUiState(password = "abc").passwordStrength)
        assertEquals(2, RegisterUiState(password = "abcdefg1").passwordStrength)
        assertEquals(3, RegisterUiState(password = "abcdefg1!").passwordStrength)
        assertEquals("Faible", passwordStrengthLabel(1))
        assertEquals("Moyen", passwordStrengthLabel(2))
        assertEquals("Solide", passwordStrengthLabel(3))
    }
}
