package fr.coloc.app.ui.colocprofile

import fr.coloc.app.data.repository.ColocProfileData
import fr.coloc.app.data.repository.ColocationRepository
import fr.coloc.app.domain.usecase.LoadColocProfileUseCase
import fr.coloc.app.testing.MainDispatcherRule
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.wheneverBlocking

class ColocProfileViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val data = mock<ColocProfileData>()
    private val repository = mock<ColocationRepository> {
        onBlocking { loadProfile() } doReturn Result.success(data)
    }

    @Test
    fun `charge le profil de la coloc`() {
        val state = ColocProfileViewModel(LoadColocProfileUseCase(repository)).uiState.value
        assertSame(data, state.data)
        assertFalse(state.loading)
        assertNull(state.error)
    }

    @Test
    fun `un échec puis un nouvel essai réussi efface l'erreur`() {
        wheneverBlocking { repository.loadProfile() } doReturn Result.failure(IOException("Hors ligne"))
        val vm = ColocProfileViewModel(LoadColocProfileUseCase(repository))
        assertEquals("Hors ligne", vm.uiState.value.error)
        wheneverBlocking { repository.loadProfile() } doReturn Result.success(data)
        vm.load()
        assertNull(vm.uiState.value.error)
        assertSame(data, vm.uiState.value.data)
    }
}
