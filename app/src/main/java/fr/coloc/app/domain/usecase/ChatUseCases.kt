package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.Message
import fr.coloc.app.data.repository.ChatRepository
import kotlinx.coroutines.flow.StateFlow

internal class ObserveChatUseCase(private val chat: ChatRepository) {
    val messages: StateFlow<List<Message>> get() = chat.messages
    val typingUsers: StateFlow<Map<String, String>> get() = chat.typingUsers
    val colocationName: String get() = chat.colocationName
    val memberCount: Int get() = chat.memberCount
    val userId: String? get() = chat.userId
}

internal class LoadChatUseCase(private val chat: ChatRepository) {
    suspend operator fun invoke() = chat.load()
}

internal class ListenChatUseCase(private val chat: ChatRepository) {
    suspend operator fun invoke() = chat.listen()
}

internal class SendChatMessageUseCase(private val chat: ChatRepository) {
    suspend operator fun invoke(text: String) = chat.send(text)
}

internal class SendTypingUseCase(private val chat: ChatRepository) {
    suspend operator fun invoke() = chat.onTyping()
}
