package fr.coloc.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.AppText
import fr.coloc.app.ColocApplication
import fr.coloc.app.R
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.domain.usecase.ListenChatUseCase
import fr.coloc.app.domain.usecase.LoadChatUseCase
import fr.coloc.app.domain.usecase.ObserveChatUseCase
import fr.coloc.app.domain.usecase.SendChatMessageUseCase
import fr.coloc.app.domain.usecase.SendTypingUseCase
import java.io.IOException
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ChatViewModel(
    private val observeChat: ObserveChatUseCase,
    private val loadChat: LoadChatUseCase,
    private val listenChat: ListenChatUseCase,
    private val sendMessage: SendChatMessageUseCase,
    private val sendTyping: SendTypingUseCase,
    private val zone: ZoneId = ZoneId.systemDefault(),
    private val today: () -> LocalDate = { LocalDate.now(zone) },
) : ViewModel() {
    private val local = MutableStateFlow(ChatUiState())
    private var loaded = false
    private var listening: Job? = null

    val uiState: StateFlow<ChatUiState> =
        combine(observeChat.messages, observeChat.typingUsers, local) { messages, typing, screen ->
            chatUiState(
                observeChat.colocationName, observeChat.memberCount, observeChat.userId,
                messages, typing.values.toList(), today(), zone,
            ).copy(draft = screen.draft, loading = screen.loading, sending = screen.sending, error = screen.error)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChatUiState(loading = true))

    fun onStart(readOnly: Boolean = false) {
        if (listening?.isActive == true) return
        listening = viewModelScope.launch {
            if (!loaded) {
                local.update { it.copy(loading = true, error = null) }
                try {
                    loadChat()
                    loaded = true
                } catch (e: ApiException) {
                    local.update { it.copy(error = e.message) }
                    return@launch
                } catch (e: IOException) {
                    local.update { it.copy(error = e.message ?: AppText.get(R.string.error_connection)) }
                    return@launch
                } finally {
                    local.update { it.copy(loading = false) }
                }
            }
            if (readOnly) return@launch
            listenChat()
            local.update { it.copy(error = AppText.get(R.string.chat_left_coloc)) }
        }
    }

    fun onStop() {
        listening?.cancel()
        listening = null
    }

    fun onDraftChange(text: String) {
        local.update { it.copy(draft = text) }
        if (loaded && text.isNotBlank()) viewModelScope.launch { sendTyping() }
    }

    fun onSend() {
        val text = local.value.draft
        if (!loaded || text.isBlank() || local.value.sending) return
        local.update { it.copy(sending = true, error = null) }
        viewModelScope.launch {
            try {
                sendMessage(text)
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
                ChatViewModel(
                    app.observeChatUseCase,
                    app.loadChatUseCase,
                    app.listenChatUseCase,
                    app.sendChatMessageUseCase,
                    app.sendTypingUseCase,
                )
            }
        }
    }
}
