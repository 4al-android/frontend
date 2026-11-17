package fr.coloc.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.data.repository.ChatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate
import java.time.ZoneId

internal class ChatViewModel(
    private val repository: ChatRepository,
    private val zone: ZoneId = ZoneId.systemDefault(),
    private val today: () -> LocalDate = { LocalDate.now(zone) },
) : ViewModel() {
    /** Brouillon, chargement, envoi et erreur : la partie de l'état que le repository ne connaît pas. */
    private val local = MutableStateFlow(ChatUiState())
    private var loaded = false
    private var listening: Job? = null

    val uiState: StateFlow<ChatUiState> = combine(repository.messages, repository.typingUsers, local) { messages, typing, screen ->
        chatUiState(
            repository.colocationName, repository.memberCount, repository.userId,
            messages, typing.values.toList(), today(), zone,
        ).copy(draft = screen.draft, loading = screen.loading, sending = screen.sending, error = screen.error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChatUiState(loading = true))

    /** Écran au premier plan : charge si besoin puis écoute le WebSocket. Sert aussi de « Réessayer ». */
    fun onStart() {
        if (listening?.isActive == true) return
        listening = viewModelScope.launch {
            if (!loaded) {
                local.update { it.copy(loading = true, error = null) }
                try {
                    repository.load()
                    loaded = true
                } catch (e: ApiException) {
                    local.update { it.copy(error = e.message) }
                    return@launch
                } catch (e: IOException) {
                    local.update { it.copy(error = e.message ?: "Connexion impossible.") }
                    return@launch
                } finally {
                    local.update { it.copy(loading = false) }
                }
            }
            repository.listen()
            local.update { it.copy(error = "Tu ne fais plus partie de cette colocation.") }
        }
    }

    /** Écran en arrière-plan : on ferme le WebSocket (les notifications push prennent le relais). */
    fun onStop() {
        listening?.cancel()
        listening = null
    }

    fun onDraftChange(text: String) {
        local.update { it.copy(draft = text) }
        if (loaded && text.isNotBlank()) viewModelScope.launch { repository.onTyping() }
    }

    fun onSend() {
        val text = local.value.draft
        if (!loaded || text.isBlank() || local.value.sending) return
        local.update { it.copy(sending = true, error = null) }
        viewModelScope.launch {
            try {
                repository.send(text)
                local.update { it.copy(draft = "") }
            } catch (e: ApiException) {
                local.update { it.copy(error = e.message) }
            } finally {
                local.update { it.copy(sending = false) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                ChatViewModel(app.chatRepository)
            }
        }
    }
}
