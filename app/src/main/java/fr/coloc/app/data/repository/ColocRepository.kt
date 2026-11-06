package fr.coloc.app.data.repository

import fr.coloc.app.data.local.demoActivity
import fr.coloc.app.data.local.demoContributions
import fr.coloc.app.data.model.Activity
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.data.model.Owner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Vie de la coloc : membre connecté, tâches de la semaine et fil d'activité. */
internal class ColocRepository(
    val currentUser: Owner = Owner.Remy,
    contributions: List<Contribution> = demoContributions,
    activity: Activity = demoActivity,
) {
    private val _contributions = MutableStateFlow(contributions)
    val contributions: StateFlow<List<Contribution>> = _contributions.asStateFlow()

    private val _activity = MutableStateFlow(activity)
    val activity: StateFlow<Activity> = _activity.asStateFlow()

    fun toggleThanks() = _activity.update { it.copy(thanked = !it.thanked) }
}
