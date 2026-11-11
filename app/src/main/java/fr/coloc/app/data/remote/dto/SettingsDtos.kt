package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class SettingsInput(
    val notifyTasks: Boolean? = null,
    val notifyMessages: Boolean? = null,
    val notifyFridge: Boolean? = null,
)
