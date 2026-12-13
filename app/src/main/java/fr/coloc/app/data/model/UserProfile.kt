package fr.coloc.app.data.model

internal data class UserProfile(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val avatarUrl: String? = null,
)

internal class PickedFile(val bytes: ByteArray, val mimeType: String)
