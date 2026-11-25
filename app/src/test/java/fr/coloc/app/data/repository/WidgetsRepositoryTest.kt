package fr.coloc.app.data.repository

import fr.coloc.app.data.local.SavedWidgetCard
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.Tokens
import fr.coloc.app.data.local.WidgetCardDao
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.data.remote.createRetrofit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.create

class WidgetsRepositoryTest {
    private val server = MockWebServer().apply { start() }
    private val tokens = TokenStore()
    private val retrofit = createRetrofit(server.url("/api/v1/").toString(), tokens)
    private val cache = object : WidgetCardDao {
        private val values = MutableStateFlow(emptyMap<String, SavedWidgetCard>())
        override fun observe(kind: String) = values.map { it[kind] }
        override suspend fun put(card: SavedWidgetCard) { values.value += card.kind to card }
        override suspend fun remove(kind: String) { values.value -= kind }
    }
    private val repository = WidgetsRepository(retrofit.create(), retrofit.create(), tokens, cache)

    @After fun close() = server.close()

    @Test fun tokenRenewalKeepsShoppingButAccountChangeHidesIt() = runTest {
        tokens.save(Tokens("first", "refresh"), false)
        respond("""{"colocation":{"id":"c1"}}""")
        respond("""{"to_buy_count":1,"items":[{"id":"a","name":"Lait","status":"bought"}]}""")
        val card = repository.refresh(WidgetKind.SHOPPING)
        assertEquals("Lait", card.rows.single().title)
        assertEquals(true, card.rows.single().checked)
        assertEquals("/api/v1/me", server.takeRequest().url.encodedPath)
        assertEquals("/api/v1/colocations/c1/widgets/shopping", server.takeRequest().url.encodedPath)
        tokens.update(Tokens("renewed", "second-refresh"))
        assertEquals(card, repository.cachedCard(WidgetKind.SHOPPING).first())
        tokens.clear()
        assertEquals("Connecte-toi dans Coloc.", repository.cachedCard(WidgetKind.SHOPPING).first()?.note)
        tokens.save(Tokens("other", "other-refresh"), false)
        assertNull(repository.cachedCard(WidgetKind.SHOPPING).first())
    }

    @Test fun twoWidgetsShareOneColocationLookupAndIncludeMembersAtWork() = runTest {
        tokens.save(Tokens("first", "refresh"), false)
        respond("""{"colocation":{"id":"c1"}}""")
        respond("""{"home":[],"work":[{"user_id":"u1","first_name":"Léa","presence":"work"}],"away":[],"summary_label":"Au travail"}""")
        respond("""{"todo_count":3,"next":[]}""")
        val presence = repository.refresh(WidgetKind.PRESENCE)
        val tasks = repository.refresh(WidgetKind.TASKS)
        assertEquals("Léa", presence.rows.single().title)
        assertEquals("work", presence.rows.single().detail)
        assertEquals("3", tasks.value)
        assertEquals(3, server.requestCount)
    }

    private fun respond(body: String) = server.enqueue(MockResponse.Builder().body(body).build())
}
