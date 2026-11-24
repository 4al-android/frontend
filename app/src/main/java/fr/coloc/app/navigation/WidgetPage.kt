package fr.coloc.app.navigation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import fr.coloc.app.ColocApplication
import kotlinx.coroutines.CancellationException

@Composable
internal fun WidgetPage(route: String) {
    val app = LocalContext.current.applicationContext as ColocApplication
    val title = when (route) {
        Destination.TASKS -> "Tâches"
        Destination.NEXT_TASK -> "Prochaine tâche"
        Destination.COLOC_PROFILE -> "Présence dans la coloc"
        else -> "Colocs proches"
    }
    val rows by produceState(listOf("Chargement…"), route) {
        value = try {
            app.widgetsRepository.loadWidget { cid ->
                when (route) {
                    Destination.TASKS -> tasks(cid).let { data ->
                        listOf("${data.todoCount} à faire") + data.next.map { "${it.title} · ${it.dueLabel}" }
                    }
                    Destination.NEXT_TASK -> listOf(nextTask(cid).task?.let { "${it.title} · ${it.dueLabel}" } ?: "Aucune tâche prévue.")
                    Destination.COLOC_PROFILE -> presence(cid).let { data ->
                        data.home.map { "${it.firstName} · À la maison" } + data.away.map { "${it.firstName} · Absent" }
                    }
                    else -> {
                        val detail = mapDetail(cid)
                        val point = detail.publicLocation ?: detail.location
                        if (point == null) listOf("Position indisponible.")
                        else nearby(point.latitude, point.longitude).let { listOf("${it.colocationsCount} colocs à proximité", "${it.roomsAvailableCount} chambres libres") }
                    }
                }
            } ?: listOf("Rejoins une colocation.")
        } catch (cancel: CancellationException) { throw cancel }
        catch (_: Exception) { listOf("Chargement impossible.") }
    }
    Text(title, style = MaterialTheme.typography.headlineMedium)
    rows.forEach { Text(it) }
}
