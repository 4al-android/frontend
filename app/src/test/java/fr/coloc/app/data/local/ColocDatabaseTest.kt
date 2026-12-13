package fr.coloc.app.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import fr.coloc.app.data.model.Category
import fr.coloc.app.data.model.TaskScope
import fr.coloc.app.data.remote.RealtimeEvent
import fr.coloc.app.data.remote.api.ChatApi
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.CoursesApi
import fr.coloc.app.data.remote.api.FridgeApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.api.NotificationsApi
import fr.coloc.app.data.remote.api.TasksApi
import fr.coloc.app.data.remote.apiJson
import fr.coloc.app.data.remote.createHttpClient
import fr.coloc.app.data.remote.createRetrofit
import fr.coloc.app.data.remote.dto.RealtimeEnvelope
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.data.remote.api.HomeApi
import fr.coloc.app.data.repository.ChatRepository
import fr.coloc.app.data.repository.ColocRepository
import fr.coloc.app.data.repository.localCard
import fr.coloc.app.domain.usecase.SyncOfflineDataUseCase
import fr.coloc.app.data.repository.ColocationRepository
import fr.coloc.app.data.repository.CoursesRepository
import fr.coloc.app.data.repository.FridgeRepository
import fr.coloc.app.data.repository.NotificationRepository
import fr.coloc.app.data.repository.TasksRepository
import java.time.LocalDate
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.jsonObject
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import retrofit2.Retrofit
import retrofit2.create

@RunWith(RobolectricTestRunner::class)
class ColocDatabaseTest {
    private val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), ColocDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    private val tokens = TokenStore().apply { save(Tokens("access", "refresh"), persist = false) }
    private var colocationId = "c1"
    private val server = MockWebServer().apply {
        dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse =
                json(routes[request.url.encodedPath.removePrefix("/api/v1/").replace("/c2", "/c1")] ?: "{}")
        }
        start()
    }
    private val retrofit: Retrofit = createRetrofit(server.url("/api/v1/").toString(), createHttpClient(server.url("/api/v1/").toString(), tokens))

    private val routes: Map<String, String>
        get() = mapOf(
            "me" to """{"colocation":{"id":"$colocationId","name":"Voltaire"},"user":{"id":"u1","first_name":"Rémy"}}""",
            "colocations/c1" to """{"id":"c1","name":"Voltaire","address_line":"3 rue Voltaire","postal_code":"75011","city":"Paris","invite_code":"VOLT42","stats":{"members":2,"tasks_per_week":5,"expenses_month_cents":12000}}""",
            "colocations/c1/members" to """[{"user_id":"u1","first_name":"Rémy","presence":"home"},{"user_id":"u2","first_name":"Léa","room_label":"Chambre 2"}]""",
            "colocations/c1/fridge/items" to """{"items":[
                {"id":"f1","product":{"name":"Lait","category":"frais"},"quantity":"2","unit":"piece","owner":{"id":"u1","first_name":"Rémy"},"days_left":3},
                {"id":"f2","product":{"name":"Pâtes","category":"epicerie"},"quantity":"1","unit":"piece","consumed_at":"2026-11-01T10:00:00Z"}
            ]}""",
            "colocations/c1/shopping/items" to """{"items":[
                {"id":"s1","product":{"name":"Oeufs","category":"frais"},"quantity":"6","unit":"piece","added_by":{"first_name":"Léa"},"status":"to_buy"},
                {"id":"s2","product":{"name":"Riz","category":"epicerie"},"quantity":"1","unit":"pack","added_by":{"first_name":"Rémy"},"status":"bought"}
            ]}""",
            "colocations/c1/tasks" to """{
                "week":{"label":"2026-W50","number":50,"start":"2026-12-07","end":"2026-12-13"},
                "stats":{"mine":{"done":1,"total":2,"percent":50},"all":{"done":1,"total":3}},
                "streak_weeks":2,
                "todo":[
                    {"id":"t1","title":"Poubelles","due_at":"2026-12-10T20:00:00Z","due_label":"Jeudi","status":"todo","assigned_to":{"id":"u1","first_name":"Rémy"}},
                    {"id":"t2","title":"Vaisselle","due_at":"2026-12-11T20:00:00Z","due_label":"Vendredi","status":"todo","assigned_to":{"id":"u2","first_name":"Léa"}}
                ],
                "done":[{"id":"t3","title":"Courses","due_at":"2026-12-08T20:00:00Z","due_label":"Lundi","status":"done","completed_at":"2026-12-08T19:00:00Z","assigned_to":{"id":"u1","first_name":"Rémy"}}]
            }""",
            "colocations/c1/messages" to """{"items":[{"id":"m1","type":"text","created_at":"2026-12-10T18:00:00Z","content":"Salut","sender":{"id":"u2","first_name":"Léa"},"read_by":["u1"]}]}""",
            "colocations/c1/tasks/history" to """{"items":[{"id":"t0","title":"Ménage","due_at":"2026-11-30T20:00:00Z","due_label":"Lundi","status":"done","completed_at":"2026-11-30T19:00:00Z","assigned_to":{"id":"u2","first_name":"Léa"}}]}""",
            "me/notifications" to """{"items":[{"id":"n1","type":"new_message","title":"Léa","body":"Salut","created_at":"2026-12-10T18:00:00Z"}],"unread_count":1}""",
        )

    private fun json(body: String) = MockResponse.Builder().addHeader("Content-Type", "application/json").body(body).build()

    private fun goOffline() = server.close()

    @After
    fun tearDown() {
        server.close()
        db.close()
    }

    @Test
    fun `le frigo charge en ligne puis se relit depuis Room hors connexion`() = runBlocking {
        FridgeRepository(retrofit.create<FridgeApi>(), retrofit.create<MeApi>(), tokens, db = db).load()

        assertEquals(listOf("f1"), db.fridge().items("c1").map { it.id })
        goOffline()
        val offline = FridgeRepository(retrofit.create<FridgeApi>(), retrofit.create<MeApi>(), tokens, db = db).load()

        val milk = offline.single()
        assertEquals("Lait", milk.name)
        assertEquals(Category.Fresh, milk.category)
        assertEquals(2, milk.quantity)
        assertTrue(milk.mine)
        assertEquals(3, milk.expiresIn)
    }

    @Test
    fun `les courses a acheter se relisent hors connexion`() = runBlocking {
        CoursesRepository(retrofit.create<CoursesApi>(), retrofit.create<MeApi>(), db).load()

        goOffline()
        val offline = CoursesRepository(retrofit.create<CoursesApi>(), retrofit.create<MeApi>(), db).load()

        assertEquals(listOf("Oeufs"), offline.map { it.name })
        assertEquals("6 pièce(s)", offline.single().detail)
        assertEquals("Léa", offline.single().addedBy)
    }

    @Test
    fun `le tableau des taches est reconstruit hors connexion`() = runBlocking {
        val today = { LocalDate.parse("2026-12-09") }
        TasksRepository(retrofit.create<TasksApi>(), retrofit.create<MeApi>(), retrofit.create<ColocationApi>(), db, today)
            .loadBoard(TaskScope.ALL)

        goOffline()
        val repository = TasksRepository(retrofit.create<TasksApi>(), retrofit.create<MeApi>(), retrofit.create<ColocationApi>(), db, today)
        val all = repository.loadBoard(TaskScope.ALL)
        val mine = repository.loadBoard(TaskScope.MINE)

        assertEquals(listOf("t1", "t2"), all.todo.map { it.id })
        assertEquals(listOf("t3"), all.done.map { it.id })
        assertEquals(50, all.week.number)
        assertEquals("2026-12-07", all.week.start)
        assertEquals(1 to 2, mine.stats.myDone to mine.stats.myTotal)
        assertEquals(listOf("t1"), mine.todo.map { it.id })
        assertEquals("t1", mine.nextTask?.id)
    }

    @Test
    fun `les messages du WebSocket sont enregistres et relus hors connexion`() = runBlocking {
        val socket = Channel<RealtimeEvent>(Channel.UNLIMITED)
        val online = ChatRepository(retrofit.create<ChatApi>(), retrofit.create<MeApi>(), retrofit.create<ColocationApi>(), { socket.receiveAsFlow() }, db = db)
        online.load()
        val listening = launch { online.listen() }
        socket.send(event("message.created", """{"message":{"id":"m2","type":"text","created_at":"2026-12-10T18:05:00Z","content":"Ça va ?","sender":{"id":"u1","first_name":"Rémy"},"read_by":["u1","u2"]}}"""))
        socket.send(event("message.deleted", """{"id":"m1"}"""))
        socket.send(event("typing", """{"user_id":"u2","first_name":"Léa","typing":true}"""))
        withTimeout(5_000) {
            while (db.messages().messages("c1").let { it.size < 2 || !it.first().deleted }) delay(10)
        }
        listening.cancel()

        goOffline()
        val offline = ChatRepository(retrofit.create<ChatApi>(), retrofit.create<MeApi>(), retrofit.create<ColocationApi>(), { socket.receiveAsFlow() }, db = db)
        offline.load()

        val messages = offline.messages.value
        assertEquals(listOf("m1", "m2"), messages.map { it.id })
        assertTrue(messages[0].deleted)
        assertNull(messages[0].content)
        assertEquals(listOf("u1", "u2"), messages[1].readBy.sorted())
        assertEquals(2, offline.memberCount)
        assertEquals("u1", offline.userId)
    }

    @Test
    fun `le profil de la coloc et les notifications se relisent hors connexion`() = runBlocking {
        ColocationRepository(retrofit.create<ColocationApi>(), retrofit.create<MeApi>(), db).loadProfile().getOrThrow()
        NotificationRepository(retrofit.create<NotificationsApi>(), tokens, db = db).load()

        goOffline()
        val profile = ColocationRepository(retrofit.create<ColocationApi>(), retrofit.create<MeApi>(), db).loadProfile().getOrThrow()
        val notifications = NotificationRepository(retrofit.create<NotificationsApi>(), tokens, db = db)
        notifications.load()

        assertEquals("3 rue Voltaire · 75011 Paris", profile.address)
        assertEquals("VOLT42", profile.inviteCode)
        assertEquals(120, profile.expensesMonthEuros)
        assertEquals(listOf("Rémy", "Léa"), profile.members.map { it.name })
        assertTrue(profile.members.first().isMe)
        assertEquals(listOf("n1"), notifications.notifications.value.map { it.id })
        assertEquals(1, notifications.unreadCount.value)
    }

    @Test
    fun `changer de coloc efface en cascade les donnees de l ancienne`() = runBlocking {
        FridgeRepository(retrofit.create<FridgeApi>(), retrofit.create<MeApi>(), tokens, db = db).load()
        CoursesRepository(retrofit.create<CoursesApi>(), retrofit.create<MeApi>(), db).load()
        assertEquals(1, db.fridge().items("c1").size)

        colocationId = "c2"
        FridgeRepository(retrofit.create<FridgeApi>(), retrofit.create<MeApi>(), tokens, db = db).load()

        assertEquals("c2", db.colocations().active()?.id)
        assertTrue(db.fridge().items("c1").isEmpty())
        assertTrue(db.shopping().toBuy("c1").isEmpty())
    }

    @Test
    fun `l historique des taches se relit hors connexion sans polluer la semaine`() = runBlocking {
        val today = { LocalDate.parse("2026-12-09") }
        val online = TasksRepository(retrofit.create<TasksApi>(), retrofit.create<MeApi>(), retrofit.create<ColocationApi>(), db, today)
        online.loadHistory()
        online.loadBoard(TaskScope.ALL)

        goOffline()
        val offline = TasksRepository(retrofit.create<TasksApi>(), retrofit.create<MeApi>(), retrofit.create<ColocationApi>(), db, today)

        assertEquals(listOf("t3", "t0"), offline.loadHistory().items.map { it.id })
        assertEquals(listOf("t3"), offline.loadBoard(TaskScope.ALL).done.map { it.id })
    }

    @Test
    fun `la synchronisation remplit les tables sans ouvrir les ecrans`() = runBlocking {
        val fridge = FridgeRepository(retrofit.create<FridgeApi>(), retrofit.create<MeApi>(), tokens, db = db)
        val courses = CoursesRepository(retrofit.create<CoursesApi>(), retrofit.create<MeApi>(), db)
        val tasks = TasksRepository(retrofit.create<TasksApi>(), retrofit.create<MeApi>(), retrofit.create<ColocationApi>(), db)
        val coloc = ColocationRepository(retrofit.create<ColocationApi>(), retrofit.create<MeApi>(), db)
        val socket = Channel<RealtimeEvent>()
        val chat = ChatRepository(retrofit.create<ChatApi>(), retrofit.create<MeApi>(), retrofit.create<ColocationApi>(), { socket.receiveAsFlow() }, db = db)
        val notifications = NotificationRepository(retrofit.create<NotificationsApi>(), tokens, db = db)
        val home = ColocRepository(retrofit.create<HomeApi>(), retrofit.create<MeApi>(), retrofit.create<ColocationApi>(), tokens, db = db)

        SyncOfflineDataUseCase(home, fridge, courses, tasks, coloc, chat, notifications)()

        assertEquals(1, db.fridge().items("c1").size)
        assertEquals(1, db.shopping().toBuy("c1").size)
        assertEquals("VOLT42", db.colocations().find("c1")?.inviteCode)
        assertEquals(2, db.colocations().members("c1").size)
        assertEquals(listOf("t0", "t3"), db.tasks().history("c1").map { it.id }.sorted())
        assertEquals(1, db.messages().messages("c1").size)
        assertEquals(1, db.notifications().all().size)
        assertTrue(server.requestCount > 0)
        assertTrue((0 until server.requestCount).none { server.takeRequest().url.encodedPath.endsWith("/messages/read") })
    }

    @Test
    fun `les widgets lisent Room hors connexion`() = runBlocking {
        FridgeRepository(retrofit.create<FridgeApi>(), retrofit.create<MeApi>(), tokens, db = db).load()
        CoursesRepository(retrofit.create<CoursesApi>(), retrofit.create<MeApi>(), db).load()
        TasksRepository(retrofit.create<TasksApi>(), retrofit.create<MeApi>(), retrofit.create<ColocationApi>(), db).loadBoard(TaskScope.ALL)
        val today = LocalDate.parse("2026-12-09")

        val shopping = db.localCard(WidgetKind.SHOPPING, today)
        val fridge = db.localCard(WidgetKind.FRIDGE, today)
        val tasks = db.localCard(WidgetKind.TASKS, today)
        val next = db.localCard(WidgetKind.NEXT, today)

        assertEquals("1", shopping?.value)
        assertEquals(listOf("Oeufs"), shopping?.rows?.map { it.title })
        assertEquals(listOf("Lait" to "3 j"), fridge?.rows?.map { it.title to it.badge })
        assertEquals("1", tasks?.value)
        assertEquals("Poubelles", next?.rows?.single()?.title)
        assertEquals("Indisponible hors connexion.", db.localCard(WidgetKind.EXPENSES, today)?.note)
    }

    private fun event(type: String, data: String) =
        RealtimeEvent.Received(RealtimeEnvelope(type, 1, apiJson.parseToJsonElement(data).jsonObject))
}
