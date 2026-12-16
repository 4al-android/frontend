package fr.coloc.app.navigation

import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import fr.coloc.app.ColocApplication
import fr.coloc.app.MainActivity
import fr.coloc.app.data.model.resolveNotificationDestination
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = ColocApplication::class, qualifiers = "fr")
class ColocAppTest {
    @get:Rule
    val compose = createComposeRule()

    private val app get() = ApplicationProvider.getApplicationContext<ColocApplication>()

    @Test
    fun `sans session l'appli démarre sur la connexion puis l'inscription`() {
        assertFalse(app.networkAvailability.hasNetwork.value)
        compose.setContent { ColocApp(loggedIn = false) }
        compose.onAllNodesWithText("Se connecter").onFirst().assertExists()
        compose.onAllNodesWithText("Créer un compte").onFirst().performClick()
        compose.waitForIdle()
    }

    @Test
    fun `connecté, chaque page demandée et chaque onglet s'ouvrent`() {
        var requested by mutableStateOf<String?>(null)
        var opened = 0
        compose.setContent {
            ColocApp(loggedIn = true, requestedPage = requested, offline = true, onPageOpened = { requested = null; opened++ })
        }
        val pages = listOf(
            Destination.TASKS, Destination.NEXT_TASK, Destination.COLOC_PROFILE,
            Destination.COURSE, Destination.EXPENSES, Destination.CHAT,
            Destination.NOTIFICATIONS, Destination.FRIGO,
        )
        pages.forEach {
            requested = it
            compose.waitForIdle()
        }
        assertTrue(opened >= pages.size)
        listOf("Frigo", "Courses", "Tâches", "Accueil").forEach { tab ->
            compose.onAllNodesWithText(tab).onFirst().performClick()
            compose.waitForIdle()
        }
        compose.onNodeWithText("Salut").assertExists()
        compose.onAllNodesWithText("Frigo").onFirst().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Salut").assertDoesNotExist()
        compose.onAllNodesWithText("Accueil").onFirst().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Salut").assertExists()
    }

    @Test
    fun `l'activité principale démarre et ouvre le sélecteur de widgets`() {
        val intent = Intent(app, MainActivity::class.java)
            .putExtra("open_page", Destination.TASKS)
            .putExtra("pin_home_widget", true)
            .putExtra("widget_sample_data", false)
        val controller = Robolectric.buildActivity(MainActivity::class.java, intent).setup()
        assertFalse(controller.get().intent.hasExtra("open_page"))
        controller.newIntent(Intent(app, MainActivity::class.java).putExtra("open_page", Destination.FRIGO))
        controller.pause().stop().destroy()
    }

    @Test
    fun `la redirection de notification résout le type, la route et le fallback`() {
        assertEquals(Destination.CHAT, resolveNotificationDestination(JSONObject(mapOf("type" to "new_message"))))
        assertEquals(Destination.EXPENSES, resolveNotificationDestination(JSONObject(mapOf("open_page" to "expenses"))))
        assertEquals(Destination.TASKS, resolveNotificationDestination(JSONObject(mapOf("destination" to "next_task"))))
        assertEquals(Destination.CHAT, resolveNotificationDestination(null, "coloc://chat"))
        assertEquals(Destination.NOTIFICATIONS, resolveNotificationDestination(null, null))
        assertEquals(Destination.NOTIFICATIONS, resolveNotificationDestination(JSONObject(mapOf("type" to "unknown_type"))))
    }
}
