package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/** Frame reçue sur `/colocations/{cid}/ws`. `id`, `data` et `at` sont absents pour `resync`. */
@Serializable
internal data class RealtimeEnvelope(
    val type: String,
    val id: Long? = null,
    val data: JsonObject? = null,
    val at: String? = null,
)

internal const val RESYNC = "resync"
