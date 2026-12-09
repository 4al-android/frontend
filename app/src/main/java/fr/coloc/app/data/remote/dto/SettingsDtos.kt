package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class SettingsInput(
    val notifyTasks: Boolean? = null,
    val notifyMessages: Boolean? = null,
    val notifyFridge: Boolean? = null,
)

@Serializable
internal data class MeResponse(val id: String? = null, val colocation: MyColocation? = null)

@Serializable
internal data class MyColocation(val id: String, val name: String? = null)

@Serializable
internal data class AvatarUrlDto(val avatarUrl: String)
