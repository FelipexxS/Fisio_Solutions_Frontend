package br.com.fisiosolutions.domain.model

data class UserProfile(
    val id: Int = 0,
    val fullName: String,
    val birthDate: String,
    val email: String,
    val profession: String,
    val role: String = "cliente",
    val matricula: String? = null,
    val profilePictureUrl: String? = null,
    val isGoogleUser: Boolean = false
) {
    val isAdmin: Boolean
        get() = role.trim().equals("admin", ignoreCase = true)
}

data class AuthResult(
    val success: Boolean,
    val token: String? = null,
    val user: UserProfile? = null,
    val errorMessage: String? = null
)

data class ForgotPasswordResult(
    val success: Boolean,
    val message: String
)
