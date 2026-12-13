package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class NewColocationInput(
    val name: String,
    val addressLine: String,
    val postalCode: String,
    val city: String,
    val countryCode: String,
    val isPublic: Boolean,
    val maxMembers: Int,
    val roomLabel: String? = null,
)

@Serializable
internal data class JoinInput(val roomLabel: String? = null)

@Serializable
internal data class RoomInput(val roomLabel: String)

@Serializable
internal data class ColocationDto(val id: String, val name: String, val city: String, val inviteCode: String)

@Serializable
internal data class CreatedColocation(val colocation: ColocationDto, val inviteCode: String)

@Serializable
internal data class JoinedColocation(val colocation: ColocationDto)

@Serializable
internal data class MemberDto(
    val userId: String,
    val firstName: String,
    val roomLabel: String? = null,
    val presence: String? = null,
    val avatarUrl: String? = null,
)

@Serializable
internal data class ColocationStatsDto(
    val expensesMonthCents: Long = 0,
    val members: Long = 0,
    val tasksPerWeek: Long = 0,
)

@Serializable
internal data class ColocationDetailDto(
    val id: String,
    val name: String,
    val addressLine: String = "",
    val postalCode: String = "",
    val city: String = "",
    val inviteCode: String = "",
    val isPublic: Boolean = false,
    val membersCount: Long = 0,
    val stats: ColocationStatsDto = ColocationStatsDto(),
)
