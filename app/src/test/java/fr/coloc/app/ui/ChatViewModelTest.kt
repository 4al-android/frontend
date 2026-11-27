package fr.coloc.app.ui

import fr.coloc.app.data.remote.RealtimeEvent
import fr.coloc.app.data.remote.dto.MessageDto
import fr.coloc.app.data.remote.dto.UserRefDto
import fr.coloc.app.data.repository.ChatRepository
import fr.coloc.app.domain.usecase.ListenChatUseCase
import fr.coloc.app.domain.usecase.LoadChatUseCase
import fr.coloc.app.domain.usecase.ObserveChatUseCase
import fr.coloc.app.domain.usecase.SendChatMessageUseCase
import fr.coloc.app.domain.usecase.SendTypingUseCase
import fr.coloc.app.testing.FakeChatApi
import fr.coloc.app.testing.FakeChatColocations
import fr.coloc.app.testing.FakeChatMe
import fr.coloc.app.testing.MainDispatcherRule
import fr.coloc.app.testing.httpError
import fr.coloc.app.ui.chat.ChatItem
import fr.coloc.app.ui.chat.ChatViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val api = FakeChatApi().apply {
        page = listOf(MessageDto("m1", "text", "2026-11-17T09:12:00Z", UserRefDto("u2", "Léa"), "Salut"))
    }
    private val me = FakeChatMe()
    private val socket = Channel<RealtimeEvent>(Channel.UNLIMITED)
    // Créé après MainDispatcherRule.starting : uiState capture Dispatchers.Main dès la construction.
    private val vm by lazy {
        val repo = ChatRepository(api, me, FakeChatColocations(), { socket.receiveAsFlow() })
        ChatViewModel(
            ObserveChatUseCase(repo),
            LoadChatUseCase(repo),
            ListenChatUseCase(repo),
            SendChatMessageUseCase(repo),
            SendTypingUseCase(repo),
            ZoneOffset.UTC,
        ) { LocalDate.of(2026, 11, 17) }
    }

    private fun test(block: suspend () -> Unit) = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        block()
    }

    @Test
    fun `onStart charge la coloc et ses messages`() = test {
        vm.onStart()

        val state = vm.uiState.value
        assertFalse(state.loading)
        assertEquals("Coloc Voltaire", state.title)
        assertEquals("2 membres", state.subtitle)
        assertEquals(listOf("Aujourd'hui"), state.items.filterIsInstance<ChatItem.Day>().map { it.label })
        assertEquals("Léa", state.items.filterIsInstance<ChatItem.Group>().single().senderName)
    }

    @Test
    fun `sans coloc un message explique quoi faire`() = test {
        me.colocation = null

        vm.onStart()

        assertEquals("Rejoignez une colocation pour accéder à la messagerie.", vm.uiState.value.error)
    }

    @Test
    fun `envoyer vide le brouillon et signale la saisie`() = test {
        vm.onStart()

        vm.onDraftChange("Coucou")
        vm.onSend()

        assertEquals("Coucou", api.sent.single().content)
        assertEquals(listOf(true, false), api.typing)
        assertEquals("", vm.uiState.value.draft)
        assertFalse(vm.uiState.value.sending)
    }

    @Test
    fun `un envoi refusé garde le brouillon et affiche l'erreur`() = test {
        api.sendFailure = httpError(400, message = "Message trop long.")
        vm.onStart()

        vm.onDraftChange("Coucou")
        vm.onSend()

        assertEquals("Coucou", vm.uiState.value.draft)
        assertEquals("Message trop long.", vm.uiState.value.error)
    }

    @Test
    fun `un membre retiré de la coloc est prévenu`() = test {
        vm.onStart()

        socket.send(RealtimeEvent.Kicked)

        assertEquals("Tu ne fais plus partie de cette colocation.", vm.uiState.value.error)
    }
}
