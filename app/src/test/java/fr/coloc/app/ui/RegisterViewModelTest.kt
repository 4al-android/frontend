package fr.coloc.app.ui

import fr.coloc.app.domain.usecase.CreateColocationUseCase
import fr.coloc.app.domain.usecase.JoinColocationUseCase
import fr.coloc.app.domain.usecase.RegisterAccountUseCase
import fr.coloc.app.domain.usecase.SaveProfileUseCase
import fr.coloc.app.testing.FakeBackend
import fr.coloc.app.testing.MainDispatcherRule
import fr.coloc.app.testing.httpError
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
import org.junit.Rule
import org.junit.Test

class RegisterViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val backend = FakeBackend()

    private fun newViewModel() = RegisterViewModel(
        RegisterAccountUseCase(backend.authRepository),
        JoinColocationUseCase(backend.colocationRepository),
        CreateColocationUseCase(backend.colocationRepository),
        SaveProfileUseCase(backend.colocationRepository, backend.authRepository),
    )

    private val account = AccountForm("Rémy", "Thibaut", "remy@coloc.fr", "secret12!", acceptTerms = true)

    private fun filledViewModel() = newViewModel().apply {
        onAccount(account)
        onCreate(CreateColocForm(name = "Coloc Voltaire", street = "12 rue Saint-Maur", postalCode = "75011", city = "Paris"))
        onJoin(JoinColocForm(code = "VOLT42VOLT42"))
    }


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
    fun `le choix décide entre rejoindre et créer, avec retour au choix`() {
        val vm = filledViewModel()
        vm.onNext()
        vm.onColocChoice(ColocChoice.JOIN)
        vm.onNext()
        assertEquals(RegisterStep.JOIN_COLOC, vm.uiState.value.step)
        vm.onBack()
        assertEquals(RegisterStep.COLOC_CHOICE, vm.uiState.value.step)
        vm.onColocChoice(ColocChoice.CREATE)
        vm.onNext()
        assertEquals(RegisterStep.CREATE_COLOC, vm.uiState.value.step)
    }

    @Test
    fun `onNext bloque tant que le compte est invalide`() {
        val vm = filledViewModel()
        vm.onAccount(account.copy(acceptTerms = false))
        vm.onNext()
        assertEquals(RegisterStep.ACCOUNT, vm.uiState.value.step)
        assertTrue(backend.auth.registrations.isEmpty())
    }

    @Test
    fun `onBack renvoie false sur la première étape`() {
        val vm = filledViewModel()
        assertFalse(vm.onBack())
        assertEquals(RegisterStep.ACCOUNT, vm.uiState.value.step)
    }

    @Test
    fun `chaque étape appelle l'API au moment où on la valide`() {
        val vm = filledViewModel()
        vm.onColocChoice(ColocChoice.CREATE)
        vm.onNext()
        assertEquals(1, backend.auth.registrations.size)
        assertTrue(backend.colocations.created.isEmpty())
        vm.onNext()
        vm.onNext()
        assertEquals(1, backend.colocations.created.size)
        assertEquals("c1", vm.uiState.value.colocationId)
        assertTrue(backend.me.settings.isEmpty())
    }

    @Test
    fun `retour bloqué une fois le compte puis la coloc enregistrés`() {
        val vm = filledViewModel()
        vm.onNext()
        assertFalse(vm.uiState.value.canGoBack)
        assertTrue(vm.onBack())
        assertEquals(RegisterStep.COLOC_CHOICE, vm.uiState.value.step)
        vm.onNext()
        vm.onNext()
        assertEquals(RegisterStep.PROFILE, vm.uiState.value.step)
        assertTrue(vm.onBack())
        assertEquals(RegisterStep.PROFILE, vm.uiState.value.step)
    }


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


    @Test
    fun `code d'invitation nettoyé et exigé`() {
        val vm = newViewModel()
        vm.onJoin(JoinColocForm(code = " vlt-4827é"))
        assertEquals("VLT-4827", vm.uiState.value.join.code)
        assertTrue(vm.uiState.value.join.isValid)
        vm.onJoin(JoinColocForm(code = "abcd-efgh-ijkl"))
        assertEquals("ABCD-EFGH-IJ", vm.uiState.value.join.code)
        assertTrue(JoinColocForm(code = "AB12").isValid)
        listOf("AB1", "-AB12", "AB12-", "ABCDEFGHIJKLM").forEach { assertFalse(it, JoinColocForm(code = it).isValid) }
    }

    @Test
    fun `code inconnu - erreur qui bloque puis s'efface à la saisie`() {
        val vm = newViewModel()
        vm.onJoin(JoinColocForm(code = "ZZZ999ZZZ999"))
        vm.onUnknownColocCode()
        val join = vm.uiState.value.join
        assertEquals(UNKNOWN_COLOC_CODE_ERROR, join.error)
        assertFalse(join.isValid)
        vm.onJoin(join.copy(code = "ZZZ999ZZZ998"))
        assertNull(vm.uiState.value.join.error)
    }

    @Test
    fun `l'erreur reste si le code ne change pas`() {
        val vm = newViewModel()
        vm.onJoin(JoinColocForm(code = "ZZZ999ZZZ999"))
        vm.onUnknownColocCode()
        vm.onJoin(vm.uiState.value.join.copy(code = "zzz999 zzz999"))
        assertEquals(UNKNOWN_COLOC_CODE_ERROR, vm.uiState.value.join.error)
    }


    @Test
    fun `nombre de colocs borné`() {
        val vm = newViewModel()
        vm.onCreate(CreateColocForm(members = 1))
        assertEquals(2, vm.uiState.value.create.members)
        vm.onCreate(CreateColocForm(members = 99))
        assertEquals(6, vm.uiState.value.create.members)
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
        val vm = newViewModel()
        vm.onCreate(CreateColocForm(postalCode = "75 0a11-9"))
        assertEquals("75011", vm.uiState.value.create.postalCode)
    }


    @Test
    fun `profil - chambre et alertes`() {
        val vm = newViewModel()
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

    private fun RegisterViewModel.finish(choice: ColocChoice) {
        onColocChoice(choice)
        repeat(4) { onNext() }
    }

    @Test
    fun `fin du parcours - inscription, création de coloc et alertes`() {
        val vm = filledViewModel()
        vm.onProfile(ProfileForm(roomName = " Chambre 1 ", fridgeAlerts = true))
        vm.finish(ColocChoice.CREATE)

        assertTrue(vm.uiState.value.finished)
        assertEquals("remy@coloc.fr", backend.auth.registrations.single().email)
        with(backend.colocations.created.single()) {
            assertEquals("Coloc Voltaire", name)
            assertEquals("12 rue Saint-Maur", addressLine)
            assertEquals("75011", postalCode)
            assertEquals("Paris", city)
        }
        assertEquals("c1" to "Chambre 1", backend.colocations.rooms.single())
        assertEquals(true, backend.me.settings.single().notifyFridge)
        assertTrue(backend.tokens.isLoggedIn)
    }

    @Test
    fun `fin du parcours - rejoindre avec le code`() {
        val vm = filledViewModel()
        vm.finish(ColocChoice.JOIN)
        assertTrue(vm.uiState.value.finished)
        assertEquals("VOLT42VOLT42", backend.colocations.joined.single().first)
        assertTrue(backend.colocations.rooms.isEmpty())
        assertTrue(backend.me.avatars.isEmpty())
    }

    @Test
    fun `fin du parcours - la photo choisie est envoyée`() {
        val vm = filledViewModel()
        vm.onProfile(ProfileForm(photoUri = "content://photo/1"))
        vm.finish(ColocChoice.JOIN)
        assertTrue(vm.uiState.value.finished)
        assertEquals(1, backend.me.avatars.size)
    }

    @Test
    fun `fin du parcours - un échec de photo bloque la fin et affiche l’erreur`() {
        val vm = filledViewModel()
        backend.me.avatarFailure = httpError(413, message = "Image trop lourde")
        vm.onProfile(ProfileForm(photoUri = "content://photo/1"))
        vm.finish(ColocChoice.JOIN)
        assertFalse(vm.uiState.value.finished)
        assertEquals("Image trop lourde", vm.uiState.value.error)
    }

    @Test
    fun `code inconnu côté serveur - on reste sur l'étape code sans réinscription`() {
        val vm = filledViewModel()
        backend.colocations.failure = httpError(404)
        vm.finish(ColocChoice.JOIN)

        with(vm.uiState.value) {
            assertFalse(finished)
            assertFalse(loading)
            assertEquals(RegisterStep.JOIN_COLOC, step)
            assertEquals(UNKNOWN_COLOC_CODE_ERROR, join.error)
            assertTrue(registered)
        }

        backend.colocations.failure = null
        vm.onJoin(JoinColocForm(code = "VOLT42VOLT43"))
        repeat(2) { vm.onNext() }
        assertTrue(vm.uiState.value.finished)
        assertEquals(1, backend.auth.registrations.size)
    }

    @Test
    fun `e-mail déjà utilisé - on reste sur l'étape compte avec le message`() {
        val vm = filledViewModel()
        backend.auth.failure = httpError(409, "email_taken", "E-mail déjà utilisé.")
        vm.onNext()

        with(vm.uiState.value) {
            assertFalse(loading)
            assertFalse(registered)
            assertEquals("E-mail déjà utilisé.", error)
            assertEquals(RegisterStep.ACCOUNT, step)
        }

        backend.auth.failure = null
        vm.onAccount(account.copy(email = "remy2@coloc.fr"))
        assertNull(vm.uiState.value.error)
        vm.onNext()
        assertEquals(RegisterStep.COLOC_CHOICE, vm.uiState.value.step)
        assertEquals("remy2@coloc.fr", backend.auth.registrations.last().email)
    }

    @Test
    fun `échec à la création de coloc - message affiché sur l'étape`() {
        val vm = filledViewModel()
        backend.colocations.failure = httpError(409, "already_member", "Tu as déjà une coloc.")
        vm.onColocChoice(ColocChoice.CREATE)
        repeat(3) { vm.onNext() }

        with(vm.uiState.value) {
            assertEquals(RegisterStep.CREATE_COLOC, step)
            assertEquals("Tu as déjà une coloc.", error)
            assertNull(colocationId)
        }
    }
}
