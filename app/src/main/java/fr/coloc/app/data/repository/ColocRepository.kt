package fr.coloc.app.data.repository

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.local.ColocDatabase
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.demoActivity
import fr.coloc.app.data.local.demoContributions
import fr.coloc.app.data.model.Activity
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.model.formatRelativeTime
import fr.coloc.app.data.model.initialsForName
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.HomeApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.FeedItemDto
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Vie de la coloc : membre connecté, badges, tâches de la semaine et fil d'activité. */
internal class ColocRepository(
    private val homeApi: HomeApi? = null,
    private val meApi: MeApi? = null,
    private val colocationApi: ColocationApi? = null,
    private val tokens: TokenStore? = null,
    currentUser: Owner = Owner.Remy,
    contributions: List<Contribution> = demoContributions,
    activity: Activity = demoActivity,
    private val db: ColocDatabase? = null,
) {
    var currentUser: Owner = currentUser
        private set

    private val hasLiveBackend = tokens != null && homeApi != null && meApi != null

    private val _userName = MutableStateFlow(if (hasLiveBackend) "" else currentUser.label)
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userInitials = MutableStateFlow(if (hasLiveBackend) "" else currentUser.initials)
    val userInitials: StateFlow<String> = _userInitials.asStateFlow()

    private val _userPhoto = MutableStateFlow<String?>(null)
    val userPhoto: StateFlow<String?> = _userPhoto.asStateFlow()
    private var myId: String? = null
    private var memberPhotos: Map<String, String> = emptyMap()
    private var memberPhotosByName: Map<String, String> = emptyMap()

    private val _greetingDate = MutableStateFlow<LocalDate?>(null)
    val greetingDate: StateFlow<LocalDate?> = _greetingDate.asStateFlow()

    private val _weekStartDate = MutableStateFlow<LocalDate?>(null)
    val weekStartDate: StateFlow<LocalDate?> = _weekStartDate.asStateFlow()

    private val _tasksSummary = MutableStateFlow<Pair<Int, Int>?>(null)
    val tasksSummary: StateFlow<Pair<Int, Int>?> = _tasksSummary.asStateFlow()

    private val _unreadMessages = MutableStateFlow(0)
    val unreadMessages: StateFlow<Int> = _unreadMessages.asStateFlow()

    private val _unreadNotifications = MutableStateFlow(0)
    val unreadNotifications: StateFlow<Int> = _unreadNotifications.asStateFlow()

    private val _contributions = MutableStateFlow(if (hasLiveBackend) emptyList() else contributions)
    val contributions: StateFlow<List<Contribution>> = _contributions.asStateFlow()

    private val _activity = MutableStateFlow(if (hasLiveBackend) emptyActivity() else activity)
    val activity: StateFlow<Activity> = _activity.asStateFlow()

    private val _feed = MutableStateFlow(if (hasLiveBackend) emptyList() else listOf(activity))
    val feed: StateFlow<List<Activity>> = _feed.asStateFlow()

    private var currentEventId: String? = null
    private var colocationId: String? = null
    private var loadedSession = tokens?.session?.value

    private val loading = Mutex()

    suspend fun load(): Boolean = loading.withLock { loadHome() }

    private suspend fun loadHome(): Boolean {
        val session = tokens?.session?.value
        if (session != loadedSession) {
            loadedSession = session
            currentUser = Owner.Remy
            currentEventId = null
            colocationId = null
            _userName.value = ""
            _userInitials.value = ""
            _userPhoto.value = null
            myId = null
            memberPhotos = emptyMap()
            memberPhotosByName = emptyMap()
            _greetingDate.value = null
            _weekStartDate.value = null
            _tasksSummary.value = null
            _unreadMessages.value = 0
            _unreadNotifications.value = 0
            _contributions.value = emptyList()
            _activity.value = emptyActivity()
            _feed.value = emptyList()
        }
        if (tokens?.hasOfflineSession == true && homeApi != null && meApi != null) {
            val colocation = runCatching { meApi?.activeColocation(db?.colocations()) }.getOrNull() ?: return false
            val cid = colocation.id
            colocationId = cid
            val homeData = apiCall { homeApi.home(cid) }.getOrElse { error ->
                return error.isOffline() && loadOffline(colocation)
            }

            val userFirstName = homeData.greeting.firstName.ifBlank { colocation.myFirstName.orEmpty() }
            _userName.value = userFirstName
            _userInitials.value = initialsForName(userFirstName)
            myId = colocation.myUserId
            _userPhoto.value = (homeData.greeting.avatarUrl ?: colocation.myAvatarUrl)?.let(::mediaUrl)
            Owner.entries.find { it.label.equals(userFirstName, ignoreCase = true) }?.let {
                currentUser = it
            }

            _greetingDate.value = runCatching { LocalDate.parse(homeData.greeting.date) }.getOrNull()
            _weekStartDate.value = homeData.tasksWeek.week?.start?.let {
                runCatching { LocalDate.parse(it) }.getOrNull()
            }
            _tasksSummary.value = homeData.tasksWeek.done.toInt() to homeData.tasksWeek.total.toInt()
            _unreadMessages.value = homeData.badges.unreadMessages.toInt()
            _unreadNotifications.value = homeData.badges.unreadNotifications.toInt()

            val members = colocationApi?.let { apiCall { it.members(cid) }.getOrNull() }.orEmpty()
            if (members.isNotEmpty()) db?.colocations()?.replaceMembers(cid, members.map { it.toEntity(cid) })
            val memberNames = members.associate { it.userId to it.firstName }
            memberPhotos = members.mapNotNull { m -> m.avatarUrl?.let { m.userId to mediaUrl(it) } }.toMap()
            memberPhotosByName = members.mapNotNull { m -> m.avatarUrl?.let { m.firstName to mediaUrl(it) } }.toMap()

            _contributions.value = homeData.tasksWeek.byMember.map { progress ->
                val firstName = memberNames[progress.userId]?.takeIf { it.isNotBlank() } ?: "?"
                Contribution(
                    name = firstName,
                    initials = initialsForName(firstName),
                    done = progress.done.toInt(),
                    total = progress.total.toInt(),
                    photo = photoOf(progress.userId, progress.avatarUrl),
                )
            }

            val mappedFeed = homeData.feed.map(::activityFromDto)
            _feed.value = mappedFeed
            val first = mappedFeed.firstOrNull()
            if (first != null) {
                currentEventId = first.id
                _activity.value = first
            } else {
                currentEventId = null
                _activity.value = emptyActivity()
            }
            return true
        }
        return false
    }

    private suspend fun loadOffline(colocation: ActiveColocation): Boolean {
        val dao = db ?: return false
        val members = dao.colocations().members(colocation.id)
        val monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val tasks = dao.tasks().between(colocation.id, monday.toString(), monday.plusDays(7).toString())
        if (members.isEmpty() && tasks.isEmpty()) return false
        val firstName = members.firstOrNull { it.userId == colocation.myUserId }?.firstName.orEmpty()
        _userName.value = firstName
        _userInitials.value = initialsForName(firstName)
        _contributions.value = tasks.groupBy { it.assigneeId }.values.map { assigned ->
            val name = assigned.first().assigneeName
            Contribution(name, initialsForName(name), assigned.count { it.status == "done" }, assigned.size)
        }
        _tasksSummary.value = tasks.count { it.status == "done" } to tasks.size
        _feed.value = emptyList()
        _activity.value = emptyActivity()
        return true
    }

    suspend fun loadFeed() {
        val cid = colocationId ?: return
        if (tokens?.hasOfflineSession == true && homeApi != null) {
            val page = apiCall { homeApi.feed(cid, limit = 20) }.getOrNull() ?: return
            val mapped = page.items.map(::activityFromDto)
            _feed.value = mapped
            mapped.firstOrNull()?.let { first ->
                currentEventId = first.id
                _activity.value = first
            }
        }
    }

    suspend fun toggleThanks(targetEventId: String? = null) {
        if (tokens?.isOfflineOnly == true) return
        val eventId = targetEventId ?: currentEventId
        val target = _feed.value.find { it.id == eventId } ?: _activity.value
        val willThank = !target.thanked
        val optimisticCount = (target.thanks + if (willThank) 1 else -1).coerceAtLeast(0)

        updateEventThanks(eventId, optimisticCount, willThank)

        val cid = colocationId
        if (tokens?.isLoggedIn == true && homeApi != null && cid != null && !eventId.isNullOrBlank()) {
            try {
                val count = if (willThank) {
                    apiCall { homeApi.react(cid, eventId) }.getOrThrow()
                } else {
                    apiCall { homeApi.deleteReaction(cid, eventId) }.getOrThrow()
                }
                updateEventThanks(eventId, count.thanksCount.toInt(), willThank)
            } catch (_: Exception) {}
        }
    }

    private fun updateEventThanks(eventId: String?, count: Int, thanked: Boolean) {
        if (eventId == null || _activity.value.id == eventId || _activity.value.id == "demo") {
            _activity.update { it.copy(thanks = count, thanked = thanked) }
        }
        if (eventId != null) {
            _feed.update { list ->
                list.map { if (it.id == eventId) it.copy(thanks = count, thanked = thanked) else it }
            }
        }
    }

    private fun photoOf(userId: String?, explicit: String?): String? =
        explicit?.let(::mediaUrl) ?: memberPhotos[userId] ?: _userPhoto.value?.takeIf { userId != null && userId == myId }

    private fun photoOfName(name: String): String? =
        memberPhotosByName[name] ?: _userPhoto.value?.takeIf { name.equals(_userName.value, ignoreCase = true) }

    private fun activityFromDto(item: FeedItemDto): Activity {
        val actorName = item.actor.firstName
        val payloadObj = item.payload?.let { runCatching { it.jsonObject }.getOrNull() }
        val thankedInitials = item.thanksUsers.map(::initialsForName)
        val thankedPhotos = item.thanksUsers.map(::photoOfName)
        val authorPhoto = photoOf(item.actor.id, item.actor.avatarUrl)
        val timeAgo = formatRelativeTime(item.createdAt)

        return when (item.type) {
            "shopping_done" -> {
                val store = payloadObj.str("store") ?: AppText.get(R.string.activity_default_store)
                val items = payloadObj?.get("items")?.let { el ->
                    runCatching { el.jsonArray.mapNotNull { it.jsonPrimitive.contentOrNull } }.getOrNull()
                }.orEmpty()
                val articlesCount = payloadObj.int("items_count") ?: items.size
                val totalCents = payloadObj.int("total_cents") ?: 0
                val inFridge = payloadObj.int("to_fridge_count") ?: items.size
                Activity(
                    id = item.id,
                    type = item.type,
                    authorName = actorName,
                    authorInitials = initialsForName(actorName),
                    title = AppText.get(R.string.activity_shopping_title, actorName),
                    timeAgo = timeAgo,
                    place = store,
                    items = items,
                    articles = maxOf(articlesCount, items.size),
                    totalCents = totalCents,
                    inFridge = inFridge,
                    thanks = item.thanksCount.toInt(),
                    thankedByInitials = thankedInitials,
                    thanked = item.thankedByMe,
                    authorPhoto = authorPhoto,
                    thankedByPhotos = thankedPhotos,
                )
            }
            else -> {
                val (title, detail) = describeActivity(item.type, actorName, payloadObj)
                Activity(
                    id = item.id,
                    type = item.type,
                    authorName = actorName,
                    authorInitials = initialsForName(actorName),
                    title = title,
                    timeAgo = timeAgo,
                    place = detail,
                    items = if (detail.isNotBlank()) listOf(detail) else emptyList(),
                    articles = 1,
                    totalCents = payloadObj.int("amount_cents") ?: 0,
                    inFridge = 0,
                    thanks = item.thanksCount.toInt(),
                    thankedByInitials = thankedInitials,
                    thanked = item.thankedByMe,
                    authorPhoto = authorPhoto,
                    thankedByPhotos = thankedPhotos,
                )
            }
        }
    }

    private fun describeActivity(type: String, actor: String, payload: JsonObject?): Pair<String, String> = when (type) {
        "task_completed" -> AppText.get(R.string.activity_task_completed, actor) to (payload.str("title") ?: "")
        "task_acknowledged" -> AppText.get(R.string.activity_task_taken, actor) to (payload.str("title") ?: "")
        "fridge_item_added" -> AppText.get(R.string.activity_fridge_added, actor) to (payload.str("name") ?: payload.str("product_name") ?: "")
        "expense_added" -> {
            val label = payload.str("label").orEmpty()
            val cents = payload.int("amount_cents")
            val amount = cents?.let { String.format(Locale.FRANCE, "%.2f €", it / 100.0) }.orEmpty()
            AppText.get(R.string.activity_expense_added, actor) to listOf(label, amount).filter { it.isNotBlank() }.joinToString(" · ")
        }
        "settlement_done" -> {
            val to = payload.str("to_first_name")
            val cents = payload.int("amount_cents")
            val amount = cents?.let { String.format(Locale.FRANCE, "%.2f €", it / 100.0) }.orEmpty()
            val title = if (!to.isNullOrBlank()) AppText.get(R.string.activity_settled_with, actor, to) else AppText.get(R.string.activity_settled, actor)
            title to amount
        }
        "member_joined" -> AppText.get(R.string.activity_member_joined, actor) to ""
        "member_left" -> AppText.get(R.string.activity_member_left, actor) to ""
        "house_rule_added" -> AppText.get(R.string.activity_rule_added, actor) to (payload.str("title") ?: payload.str("text") ?: "")
        else -> AppText.get(R.string.activity_other, actor) to ""
    }

    private fun JsonObject?.str(key: String): String? =
        this?.get(key)?.let { runCatching { it.jsonPrimitive.contentOrNull }.getOrNull() }?.takeIf { it.isNotBlank() }

    private fun JsonObject?.int(key: String): Int? =
        this?.get(key)?.let { runCatching { it.jsonPrimitive.intOrNull }.getOrNull() }

    private fun emptyActivity() = Activity(
        id = "",
        type = "",
        authorName = "",
        authorInitials = "",
        title = "",
        timeAgo = "",
        place = "",
        items = emptyList(),
        articles = 0,
        totalCents = 0,
        inFridge = 0,
        thanks = 0,
        thankedByInitials = emptyList(),
    )
}
