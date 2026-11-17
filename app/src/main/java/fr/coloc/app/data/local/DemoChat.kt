package fr.coloc.app.data.local

import fr.coloc.app.data.model.Message
import fr.coloc.app.data.model.MessageType

/** Conversation de la maquette, pour les previews de la messagerie (utilisateur courant : « me »). */
internal val demoMessages = listOf(
    Message("1", MessageType.TEXT, "lea", "Léa", "Quelqu'un a vu mes clés ?", "2026-11-17T09:11:00Z"),
    Message("2", MessageType.TEXT, "lea", "Léa", "Je crois que je les ai laissées dans la cuisine", "2026-11-17T09:12:00Z"),
    Message("3", MessageType.SYSTEM, null, null, "Racim a validé « Aspirateur salon »", "2026-11-17T12:30:00Z"),
    Message(
        "4", MessageType.TEXT, "me", "Rémy", "Je passe au Carrefour ce soir, il manque quoi ?",
        "2026-11-17T18:02:00Z", readBy = listOf("me", "erwan"),
    ),
    Message("5", MessageType.TEXT, "erwan", "Erwan", "Liquide vaisselle et sacs poubelle stp", "2026-11-17T18:04:00Z"),
    Message(
        "6", MessageType.SHARED_ENTITY, "erwan", "Erwan", "Tout est dans la liste", "2026-11-17T18:05:00Z",
        sharedSummary = "5 articles · ~13,64 €",
    ),
    Message("7", MessageType.TEXT, "me", "Rémy", "Ok je prends tout !", "2026-11-17T18:06:00Z"),
    Message(
        "8", MessageType.TEXT, "me", "Rémy", "Je mets le lait direct au frigo",
        "2026-11-17T18:07:00Z", readBy = listOf("me", "lea"),
    ),
)
