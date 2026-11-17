package fr.coloc.app.ui

import fr.coloc.app.data.model.Message
import fr.coloc.app.data.model.MessageType
import fr.coloc.app.ui.chat.ChatItem
import fr.coloc.app.ui.chat.chatUiState
import fr.coloc.app.ui.chat.typingLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class ChatUiStateTest {
    private val today = LocalDate.of(2026, 11, 17)

    private fun message(id: String, sender: String?, at: String, type: MessageType = MessageType.TEXT, readBy: List<String> = emptyList()) =
        Message(id, type, sender, sender?.let { mapOf("me" to "Rémy", "lea" to "Léa")[it] }, "texte $id", at, readBy = readBy)

    private fun state(vararg messages: Message, members: Int = 4, typing: List<String> = emptyList()) =
        chatUiState("Coloc Voltaire", members, "me", messages.toList(), typing, today, ZoneOffset.UTC)

    @Test
    fun `les messages consécutifs d'une personne forment un groupe daté`() {
        val items = state(
            message("1", "lea", "2026-11-16T20:00:00Z"),
            message("2", "lea", "2026-11-17T09:10:00Z"),
            message("3", "lea", "2026-11-17T09:12:00Z"),
            message("4", "me", "2026-11-17T18:02:00Z", readBy = listOf("me", "lea")),
            message("5", "me", "2026-11-17T18:03:00Z"),
        ).items

        assertEquals(listOf("Hier", "Aujourd'hui"), items.filterIsInstance<ChatItem.Day>().map { it.label })
        val groups = items.filterIsInstance<ChatItem.Group>()
        assertEquals(listOf(listOf("1"), listOf("2", "3"), listOf("4", "5")), groups.map { g -> g.messages.map { it.id } })
        assertEquals("09:12", groups[1].time)
        assertEquals("LÉ", groups[1].initials)
        assertFalse(groups[1].mine)
        assertTrue(groups[2].mine)
        assertFalse("le dernier message n'est lu que par moi", groups[2].read)
    }

    @Test
    fun `un message système coupe le groupe`() {
        val items = state(
            message("1", "lea", "2026-11-17T09:00:00Z"),
            message("2", null, "2026-11-17T09:01:00Z", MessageType.SYSTEM),
            message("3", "lea", "2026-11-17T09:02:00Z"),
        ).items

        assertEquals(listOf("Day", "Group", "System", "Group"), items.map { it::class.simpleName })
        assertEquals("texte 2", (items[2] as ChatItem.System).text)
    }

    @Test
    fun `en-tête et indicateur de saisie`() {
        val state = state(members = 1, typing = listOf("Racim"))
        assertEquals("1 membre", state.subtitle)
        assertEquals("Racim écrit…", state.typing)
        assertEquals("RA", state.typingInitials)
        assertEquals("Racim et Léa écrivent…", typingLabel(listOf("Racim", "Léa")))
        assertNull(typingLabel(emptyList()))
    }
}
