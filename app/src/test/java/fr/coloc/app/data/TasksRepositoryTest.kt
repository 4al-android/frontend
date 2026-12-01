package fr.coloc.app.data

import com.sun.net.httpserver.HttpServer
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.Tokens
import fr.coloc.app.data.model.TaskScope
import fr.coloc.app.data.model.TaskStatus
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.api.TasksApi
import fr.coloc.app.data.remote.createRetrofit
import fr.coloc.app.data.repository.TasksRepository
import java.net.InetSocketAddress
import java.util.concurrent.LinkedBlockingQueue
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.create

class TasksRepositoryTest {
    private data class Reply(val status: Int, val body: String)
    private data class Request(val path: String, val method: String, val body: String)

    private val replies = LinkedBlockingQueue<Reply>()
    private val requests = LinkedBlockingQueue<Request>()
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/") { exchange ->
            requests.add(
                Request(
                    exchange.requestURI.toString(),
                    exchange.requestMethod,
                    exchange.requestBody.bufferedReader().use { it.readText() },
                ),
            )
            val reply = replies.poll() ?: Reply(500, "{}")
            val bytes = reply.body.toByteArray(Charsets.UTF_8)
            exchange.sendResponseHeaders(reply.status, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
            exchange.close()
        }
        start()
    }

    private val tokens = TokenStore().apply { save(Tokens("access", "refresh"), persist = true) }
    private val retrofit = createRetrofit("http://127.0.0.1:${server.address.port}/api/v1/", tokens)
    private val repository = TasksRepository(
        retrofit.create<TasksApi>(),
        retrofit.create<MeApi>(),
        retrofit.create<ColocationApi>(),
    )

    @After
    fun stopServer() = server.stop(0)

    @Test
    fun loadsBoardCompletesAndUndoesTask() = runBlocking {
        replies.add(Reply(200, """{"colocation":{"id":"c1","name":"Coloc"},"user":{"id":"u1","first_name":"Rémy"}}"""))
        replies.add(
            Reply(
                200,
                """{
                    "week":{"label":"2026-W45","number":45,"start":"2026-11-03","end":"2026-11-09"},
                    "stats":{"mine":{"done":3,"total":4,"percent":75},"all":{"done":7,"total":10}},
                    "next_task":{"id":"t1","title":"Sortir les poubelles","due_at":"2026-11-03T20:00:00Z","due_label":"Aujourd'hui 20:00","status":"todo","assigned_to":{"id":"u1","first_name":"Rémy"},"recurrence_label":"Chaque mardi","thanks_count":0,"version":1,"updated_at":"2026-11-03T10:00:00Z"},
                    "streak_weeks":4,
                    "todo":[{"id":"t1","title":"Sortir les poubelles","due_at":"2026-11-03T20:00:00Z","due_label":"Aujourd'hui 20:00","status":"todo","assigned_to":{"id":"u1","first_name":"Rémy"},"recurrence_label":"Chaque mardi","thanks_count":0,"version":1,"updated_at":"2026-11-03T10:00:00Z"}],
                    "done":[]
                }""",
            ),
        )
        replies.add(
            Reply(
                200,
                """{"id":"t1","title":"Sortir les poubelles","due_at":"2026-11-03T20:00:00Z","due_label":"Aujourd'hui 20:00","status":"done","completed_at":"2026-11-03T20:05:00Z","assigned_to":{"id":"u1","first_name":"Rémy"},"thanks_count":0,"version":2,"updated_at":"2026-11-03T20:05:00Z","streak_weeks":4}""",
            ),
        )

        val board = repository.loadBoard(TaskScope.MINE)
        assertEquals(45, board.week.number)
        assertEquals(75, board.stats.myPercent)
        assertEquals(4, board.streakWeeks)
        assertEquals(1, board.todo.size)
        assertEquals("Sortir les poubelles", board.nextTask?.title)

        val (completed, streak) = repository.complete("t1")
        assertEquals(TaskStatus.DONE, completed.status)
        assertEquals(4, streak)

        val meReq = requests.take()
        val listReq = requests.take()
        val completeReq = requests.take()
        assertTrue(meReq.path.endsWith("/me"))
        assertTrue(listReq.path.contains("/colocations/c1/tasks?scope=mine"))
        assertTrue(completeReq.path.endsWith("/colocations/c1/tasks/t1/complete"))
    }
}
