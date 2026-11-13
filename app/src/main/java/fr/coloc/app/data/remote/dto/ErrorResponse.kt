package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class ErrorResponse(val error: ErrorBody)

@Serializable
internal data class ErrorBody(val code: String, val message: String)
