package fr.coloc.app.ui

import fr.coloc.app.ui.auth.register.ColocChoice
import fr.coloc.app.ui.auth.register.RegisterStep
import fr.coloc.app.ui.auth.register.RegisterUiState
import fr.coloc.app.ui.auth.register.RegisterViewModel
import fr.coloc.app.ui.auth.register.UNKNOWN_COLOC_CODE_ERROR
import fr.coloc.app.ui.auth.register.passwordStrengthLabel
import fr.coloc.app.ui.components.initialsOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterViewModelTest {
    private fun validAccount() = RegisterViewModel().apply {
        onFirstName("Rémy")
        onLastName("Thibaut")
        onEmail("remy@coloc.fr")
        onPassword("secret12!")
        onAcceptTerms(true)
        onColocName("Coloc Voltaire")
        onAddress("12 rue Saint-Maur")
        onColocCode("VOLT42")
    }

    @Test
    fun `code d'invitation nettoyé et exigé`() {
        val vm = RegisterViewModel()
        vm.onColocCode("ab-12 cd99")
        assertEquals("AB12CD", vm.uiState.value.colocCode)
        val join = RegisterUiState(step = RegisterStep.JOIN_COLOC, colocCode = "AB12CD")
        assertTrue(join.canContinue)
        assertFalse(join.copy(colocCode = "AB12").canContinue)
    }

    @Test
    fun `profil - chambre et alertes`() {
        val vm = RegisterViewModel()
        with(vm.uiState.value) {
            assertTrue(taskAlerts)
            assertTrue(messageAlerts)
            assertFalse(fridgeAlerts)
        }
        vm.onRoomName("Chambre 1")
        vm.onTaskAlerts(false)
        vm.onFridgeAlerts(true)
        with(vm.uiState.value) {
            assertEquals("Chambre 1", roomName)
            assertFalse(taskAlerts)
            assertTrue(fridgeAlerts)
        }
    }

    @Test
    fun `initiales du profil`() {
        assertEquals("RT", initialsOf("rémy", " Thibaut"))
        assertEquals("R", initialsOf("Rémy", ""))
        assertEquals("", initialsOf("", ""))
    }

    @Test
    fun `code inconnu - erreur qui bloque puis s'efface à la saisie`() {
        val vm = RegisterViewModel()
        vm.onColocCode("ZZZ999")
        vm.onUnknownColocCode()
        assertEquals(UNKNOWN_COLOC_CODE_ERROR, vm.uiState.value.colocCodeError)
        assertFalse(vm.uiState.value.copy(step = RegisterStep.JOIN_COLOC).canContinue)
        vm.onColocCode("ZZZ998")
        assertNull(vm.uiState.value.colocCodeError)
    }

    @Test
    fun `nombre de colocs borné`() {
        val vm = RegisterViewModel()
        vm.onMembers(1)
        assertEquals(2, vm.uiState.value.members)
        vm.onMembers(99)
        assertEquals(12, vm.uiState.value.members)
    }

    @Test
    fun `créer la coloc exige un nom et une adresse`() {
        val ok = RegisterUiState(step = RegisterStep.CREATE_COLOC, colocName = "Voltaire", address = "12 rue Saint-Maur")
        assertTrue(ok.canContinue)
        assertFalse(ok.copy(colocName = " ").canContinue)
        assertFalse(ok.copy(address = "").canContinue)
    }

    @Test
    fun `le choix décide entre rejoindre et créer, dans les deux sens`() {
        val vm = validAccount()
        vm.onNext()
        vm.onColocChoice(ColocChoice.JOIN)
        vm.onNext()
        assertEquals(RegisterStep.JOIN_COLOC, vm.uiState.value.step)
        vm.onNext()
        assertEquals(RegisterStep.PROFILE, vm.uiState.value.step)
        vm.onBack()
        assertEquals(RegisterStep.JOIN_COLOC, vm.uiState.value.step)
        vm.onBack()
        vm.onColocChoice(ColocChoice.CREATE)
        vm.onNext()
        assertEquals(RegisterStep.CREATE_COLOC, vm.uiState.value.step)
        vm.onBack()
        assertEquals(RegisterStep.COLOC_CHOICE, vm.uiState.value.step)
    }

    @Test
    fun `onNext parcourt les étapes puis termine`() {
        val vm = validAccount()
        vm.onColocChoice(ColocChoice.CREATE)
        listOf(
            RegisterStep.ACCOUNT, RegisterStep.COLOC_CHOICE, RegisterStep.CREATE_COLOC, RegisterStep.PROFILE,
        ).forEach { step ->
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
