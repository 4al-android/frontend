package fr.coloc.app.data.remote

import fr.coloc.app.data.remote.dto.RESYNC
import fr.coloc.app.data.remote.dto.RealtimeEnvelope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.SerializationException
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

internal sealed interface RealtimeEvent {
    data class Received(val envelope: RealtimeEnvelope) : RealtimeEvent

    /** Des évènements ont pu être perdus (connexion, `resync`, serveur redémarré) : recharger en REST. */
    data object Resync : RealtimeEvent

    /** L'utilisateur n'est plus membre de la coloc : la connexion n'est pas relancée. */
    data object Kicked : RealtimeEvent
}

/**
 * WebSocket temps réel d'une colocation (voir `app/websocket.md`).
 * Le client OkHttp authentifié ajoute le token et le rafraîchit sur 401.
 * Collecter [events] ouvre la connexion, annuler la collecte la ferme.
 */
internal class RealtimeClient(private val client: OkHttpClient, private val baseUrl: String) {

    fun events(colocId: String): Flow<RealtimeEvent> = flow {
        var lastId: Long? = null
        var attempt = 0
        while (true) {
            val since = lastId?.let { "?since=$it" }.orEmpty()
            val code = try {
                frames("${baseUrl}colocations/$colocId/ws$since").collect { frame ->
                    if (frame == null) {
                        attempt = 0
                        emit(RealtimeEvent.Resync)
                        return@collect
                    }
                    val envelope = parse(frame) ?: return@collect
                    if (envelope.type == RESYNC) {
                        emit(RealtimeEvent.Resync)
                        return@collect
                    }
                    val id = envelope.id ?: return@collect
                    val previous = lastId
                    if (previous != null && id <= previous) emit(RealtimeEvent.Resync)
                    lastId = id
                    emit(RealtimeEvent.Received(envelope))
                }
                NORMAL_CLOSURE
            } catch (closed: SocketClosed) {
                closed.code
            }
            when (code) {
                NOT_A_MEMBER, HTTP_FORBIDDEN -> return@flow emit(RealtimeEvent.Kicked)
                // Le prochain handshake part avec l'ancien token : le 401 déclenche le refresh.
                TOKEN_EXPIRED -> Unit
                else -> delay(backoffMs(attempt++))
            }
        }
    }

    /** Une connexion : `null` à l'ouverture, puis le texte de chaque frame. */
    private fun frames(url: String): Flow<String?> = callbackFlow {
        val socket = client.newWebSocket(
            Request.Builder().url(url).build(),
            object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    trySend(null)
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    trySend(text)
                }

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                    webSocket.close(code, null)
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    close(SocketClosed(code))
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    close(SocketClosed(response?.code ?: NETWORK_FAILURE))
                }
            },
        )
        awaitClose { socket.close(NORMAL_CLOSURE, null) }
    }

    private fun parse(text: String): RealtimeEnvelope? = try {
        apiJson.decodeFromString<RealtimeEnvelope>(text)
    } catch (_: SerializationException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    private class SocketClosed(val code: Int) : Exception()

    private companion object {
        const val NORMAL_CLOSURE = 1000
        const val NETWORK_FAILURE = -1
        const val HTTP_FORBIDDEN = 403
        const val TOKEN_EXPIRED = 4401
        const val NOT_A_MEMBER = 4403

        fun backoffMs(attempt: Int): Long = (1_000L shl attempt.coerceAtMost(5)).coerceAtMost(30_000L)
    }
}
