package fr.coloc.app.data.repository

import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.demoActivity
import fr.coloc.app.data.local.demoContributions
import fr.coloc.app.data.model.Activity
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.HomeApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.contentOrNull

/** Vie de la coloc : membre connecté, tâches de la semaine et fil d'activité. */
internal class ColocRepository(
    private val homeApi: HomeApi? = null,
    private val meApi: MeApi? = null,
    private val colocationApi: ColocationApi? = null,
    private val tokens: TokenStore? = null,
    currentUser: Owner = Owner.Remy,
    contributions: List<Contribution> = demoContributions,
    activity: Activity = demoActivity,
) {
    var currentUser: Owner = currentUser
        private set

    private val _contributions = MutableStateFlow(if (tokens?.hasOfflineSession == true) emptyList() else contributions)
    val contributions: StateFlow<List<Contribution>> = _contributions.asStateFlow()

    private val _activity = MutableStateFlow(if (tokens?.hasOfflineSession == true) emptyActivity() else activity)
    val activity: StateFlow<Activity> = _activity.asStateFlow()

    private var currentEventId: String? = null
    private var colocationId: String? = null
    private var loadedSession = tokens?.session?.value

    suspend fun load(): Boolean {
        val session = tokens?.session?.value
        if (session != loadedSession) {
            loadedSession = session
            currentUser = Owner.Remy
            currentEventId = null
            colocationId = null
            _contributions.value = emptyList()
            _activity.value = emptyActivity()
        }
        if (tokens?.hasOfflineSession == true && homeApi != null && meApi != null) {
            val meData = apiCall { meApi.getMe() }.getOrNull()
            val cid = meData?.colocation?.id ?: return false
            colocationId = cid
            val homeData = apiCall { homeApi.home(cid) }.getOrNull() ?: return false

            val userFirstName = homeData.greeting.firstName
            Owner.entries.find { it.label.equals(userFirstName, ignoreCase = true) }?.let {
                currentUser = it
            }

            val members = colocationApi?.let { apiCall { it.members(cid) }.getOrNull() }.orEmpty()
            val memberNames = members.associate { it.userId to it.firstName }

            val newContributions = homeData.tasksWeek.byMember.map { progress ->
                val firstName = memberNames[progress.userId] ?: "Membre"
                val owner = Owner.entries.find { it.label.equals(firstName, ignoreCase = true) }
                    ?: Owner.Remy
                Contribution(owner, progress.done.toInt(), progress.total.toInt())
            }
            if (newContributions.isNotEmpty()) {
                _contributions.value = newContributions
            }

            val firstFeed = homeData.feed.firstOrNull()
            if (firstFeed != null) {
                currentEventId = firstFeed.id
                val authorOwner = Owner.entries.find { it.label.equals(firstFeed.actor.firstName, ignoreCase = true) }
                    ?: Owner.Racim

                val payloadObj = firstFeed.payload?.let { runCatching { it.jsonObject }.getOrNull() }
                val store = payloadObj?.get("store")?.jsonPrimitive?.contentOrNull ?: "Course coloc"
                val items = payloadObj?.get("items")?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }
                    ?: listOf("Articles")
                val totalCents = payloadObj?.get("total_cents")?.jsonPrimitive?.intOrNull ?: 0
                val inFridge = payloadObj?.get("to_fridge_count")?.jsonPrimitive?.intOrNull ?: items.size

                val thankedByList = firstFeed.thanksUsers.mapNotNull { name ->
                    Owner.entries.find { it.label.equals(name, ignoreCase = true) }
                }

                _activity.value = Activity(
                    author = authorOwner,
                    timeAgo = "Récemment",
                    place = store,
                    items = items,
                    articles = items.size,
                    totalCents = totalCents,
                    inFridge = inFridge,
                    thanks = firstFeed.thanksCount.toInt(),
                    thankedBy = thankedByList,
                    thanked = firstFeed.thankedByMe,
                )
            }
            return true
        }
        return false
    }

    suspend fun toggleThanks() {
        if (tokens?.isOfflineOnly == true) return
        val current = _activity.value
        val willThank = !current.thanked
        _activity.update { it.copy(thanked = willThank) }

        val eventId = currentEventId
        val cid = colocationId
        if (tokens?.isLoggedIn == true && homeApi != null && cid != null && eventId != null) {
            try {
                if (willThank) {
                    val count = apiCall { homeApi.react(cid, eventId) }.getOrThrow()
                    _activity.update { it.copy(thanks = count.thanksCount.toInt(), thanked = true) }
                } else {
                    val count = apiCall { homeApi.deleteReaction(cid, eventId) }.getOrThrow()
                    _activity.update { it.copy(thanks = count.thanksCount.toInt(), thanked = false) }
                }
            } catch (_: Exception) {}
        }
    }

    private fun emptyActivity() = Activity(Owner.Remy, "", "", emptyList(), 0, 0, 0, 0, emptyList())
}
