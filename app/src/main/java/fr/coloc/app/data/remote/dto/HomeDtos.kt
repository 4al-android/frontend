package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
internal data class HomeViewDto(
    val greeting: GreetingDto,
    val badges: BadgesDto,
    val tasksWeek: TasksWeekDto,
    val fridgeWatch: List<FridgeWatchItemDto> = emptyList(),
    val feed: List<FeedItemDto> = emptyList(),
)

@Serializable
internal data class GreetingDto(
    val firstName: String,
    val avatarUrl: String? = null,
    val date: String,
)

@Serializable
internal data class BadgesDto(
    val unreadMessages: Long = 0,
    val unreadNotifications: Long = 0,
)

@Serializable
internal data class WeekRangeDto(
    val start: String,
    val end: String,
)

@Serializable
internal data class TasksWeekDto(
    val done: Long = 0,
    val total: Long = 0,
    val percent: Int = 0,
    val week: WeekRangeDto? = null,
    val byMember: List<MemberProgressDto> = emptyList(),
)

@Serializable
internal data class MemberProgressDto(
    val userId: String,
    val avatarUrl: String? = null,
    val done: Long = 0,
    val total: Long = 0,
)

@Serializable
internal data class FridgeWatchItemDto(
    val itemId: String,
    val name: String,
    val reason: String,
    val label: String,
)

@Serializable
internal data class FeedItemDto(
    val id: String,
    val type: String,
    val actor: FeedActorDto,
    val payload: JsonElement? = null,
    val createdAt: String,
    val thanksCount: Long = 0,
    val thankedByMe: Boolean = false,
    val thanksUsers: List<String> = emptyList(),
)

@Serializable
internal data class FeedActorDto(
    val id: String,
    val firstName: String,
    val avatarUrl: String? = null,
)

@Serializable
internal data class FeedPageDto(
    val items: List<FeedItemDto>,
    val nextCursor: String? = null,
)

@Serializable
internal data class ThanksCountDto(
    val thanksCount: Long,
)
