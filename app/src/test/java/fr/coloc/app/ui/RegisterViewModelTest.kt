package fr.coloc.app.ui

import fr.coloc.app.ui.auth.register.AccountForm
import fr.coloc.app.ui.auth.register.ColocChoice
import fr.coloc.app.ui.auth.register.CreateColocForm
import fr.coloc.app.ui.auth.register.JoinColocForm
import fr.coloc.app.ui.auth.register.ProfileForm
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
    private val account = AccountForm("Rémy", "Thibaut", "remy@coloc.fr", "secret12!", acceptTerms = true)

    private fun filledViewModel() = RegisterViewModel().apply {
        onAccount(account)
        onCreate(CreateColocForm(name = "Coloc Voltaire", street = "12 rue Saint-Maur", postalCode = "75011", city = "Paris"))
        onJoin(JoinColocForm(code = "VOLT42"))
    }

    // --- Navigation ---

    @Test
    fun `onNext parcourt les étapes puis termine`() {
        val vm = filledViewModel()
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
    fun `le choix décide entre rejoindre et créer, dans les deux sens`() {
        val vm = filledViewModel()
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
    fun `onNext bloque tant que le compte est invalide`() {
        val vm = filledViewModel()
        vm.onAccount(account.copy(acceptTerms = false))
        vm.onNext()
        assertEquals(RegisterStep.ACCOUNT, vm.uiState.value.step)
    }

    @Test
    fun `onBack recule et renvoie false sur la première étape`() {
        val vm = filledViewModel()
        vm.onNext()
        assertTrue(vm.onBack())
        assertEquals(RegisterStep.ACCOUNT, vm.uiState.value.step)
        assertFalse(vm.onBack())
        assertEquals(RegisterStep.ACCOUNT, vm.uiState.value.step)
    }

    // --- Compte ---

    @Test
    fun `validation du compte`() {
        assertTrue(account.isValid)
        assertFalse(account.copy(firstName = " ").isValid)
        assertFalse(account.copy(lastName = "").isValid)
        assertFalse(account.copy(email = "remy").isValid)
        assertTrue(account.copy(email = "remy").emailError)
        assertFalse(account.copy(email = "").emailError)
        assertFalse(account.copy(password = "secret123").isValid)
    }

    @Test
    fun `force du mot de passe`() {
        assertEquals(0, AccountForm(password = "abc").passwordStrength)
        assertEquals(2, AccountForm(password = "abcdefg1").passwordStrength)
        assertEquals(3, AccountForm(password = "abcdefg1!").passwordStrength)
        assertEquals("Faible", passwordStrengthLabel(1))
        assertEquals("Moyen", passwordStrengthLabel(2))
        assertEquals("Solide", passwordStrengthLabel(3))
    }

    // --- Rejoindre une coloc ---

    @Test
    fun `code d'invitation nettoyé et exigé`() {
        val vm = RegisterViewModel()
        vm.onJoin(JoinColocForm(code = "ab-12 cd99"))
        assertEquals("AB12CD", vm.uiState.value.join.code)
        assertTrue(JoinColocForm(code = "AB12CD").isValid)
        assertFalse(JoinColocForm(code = "AB12").isValid)
    }

    @Test
    fun `code inconnu - erreur qui bloque puis s'efface à la saisie`() {
        val vm = RegisterViewModel()
        vm.onJoin(JoinColocForm(code = "ZZZ999"))
        vm.onUnknownColocCode()
        val join = vm.uiState.value.join
        assertEquals(UNKNOWN_COLOC_CODE_ERROR, join.error)
        assertFalse(join.isValid)
        vm.onJoin(join.copy(code = "ZZZ998"))
        assertNull(vm.uiState.value.join.error)
    }

    @Test
    fun `l'erreur reste si le code ne change pas`() {
        val vm = RegisterViewModel()
        vm.onJoin(JoinColocForm(code = "ZZZ999"))
        vm.onUnknownColocCode()
        vm.onJoin(vm.uiState.value.join.copy(code = "zzz-999"))
        assertEquals(UNKNOWN_COLOC_CODE_ERROR, vm.uiState.value.join.error)
    }

    // --- Créer une coloc ---

    @Test
    fun `nombre de colocs borné`() {
        val vm = RegisterViewModel()
        vm.onCreate(CreateColocForm(members = 1))
        assertEquals(2, vm.uiState.value.create.members)
        vm.onCreate(CreateColocForm(members = 99))
        assertEquals(12, vm.uiState.value.create.members)
    }

    @Test
    fun `créer la coloc exige un nom et une adresse`() {
        val ok = CreateColocForm(name = "Voltaire", street = "12 rue Saint-Maur", postalCode = "75011", city = "Paris")
        assertTrue(ok.isValid)
        assertFalse(ok.copy(name = " ").isValid)
        assertFalse(ok.copy(street = "").isValid)
        assertFalse(ok.copy(postalCode = "7501").isValid)
        assertFalse(ok.copy(city = " ").isValid)
        assertTrue(RegisterUiState(step = RegisterStep.CREATE_COLOC, create = ok).canContinue)
    }

    @Test
    fun `code postal limité à 5 chiffres`() {
        val vm = RegisterViewModel()
        vm.onCreate(CreateColocForm(postalCode = "75 0a11-9"))
        assertEquals("75011", vm.uiState.value.create.postalCode)
    }

    // --- Profil ---

    @Test
    fun `profil - chambre et alertes`() {
        val vm = RegisterViewModel()
        with(vm.uiState.value.profile) {
            assertTrue(taskAlerts)
            assertTrue(messageAlerts)
            assertFalse(fridgeAlerts)
        }
        vm.onProfile(ProfileForm(roomName = "Chambre 1", taskAlerts = false, fridgeAlerts = true))
        with(vm.uiState.value.profile) {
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
}
