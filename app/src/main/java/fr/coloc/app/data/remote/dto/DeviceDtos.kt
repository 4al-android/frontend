package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class DeviceInput(val onesignalId: String, val platform: String, val appVersion: String? = null)
