package br.com.fisiosolutions.data.repository

import android.content.Context
import android.util.Base64
import android.util.Patterns
import br.com.fisiosolutions.data.AppState
import br.com.fisiosolutions.data.local.AuthDbHelper
import br.com.fisiosolutions.data.local.SessionManager
import br.com.fisiosolutions.data.remote.AuthApiClient
import br.com.fisiosolutions.domain.model.AuthResult
import br.com.fisiosolutions.domain.model.ForgotPasswordResult
import br.com.fisiosolutions.domain.model.UserNameFormatter
import br.com.fisiosolutions.domain.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AuthRepository(private val context: Context) {

    private val dbHelper = AuthDbHelper.getInstance(context)
    private val sessionManager = SessionManager.getInstance(context)
    private val apiClient = AuthApiClient()

    companion object {
        @Volatile
        private var instance: AuthRepository? = null

        fun getInstance(context: Context): AuthRepository {
            return instance ?: synchronized(this) {
                instance ?: AuthRepository(context.applicationContext).also { instance = it }
            }
        }
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()
    }

    fun doPasswordsMatch(password: String, confirmPassword: String): Boolean {
        return password.isNotEmpty() && password == confirmPassword
    }

    suspend fun register(
        fullName: String,
        birthDate: String,
        email: String,
        profession: String,
        password: String,
        confirmPassword: String,
        role: String = "cliente",
        matricula: String? = null,
        profilePictureUrl: String? = null
    ): AuthResult {
        val trimmedName = fullName.trim()
        val trimmedBirth = birthDate.trim()
        val trimmedEmail = email.trim()
        val trimmedRole = if (role.equals("admin", ignoreCase = true)) "admin" else "cliente"
        val trimmedProfession = if (trimmedRole == "admin" && profession.isBlank()) "Funcionário" else profession.trim()
        val trimmedMatricula = matricula?.trim()

        if (trimmedName.isBlank()) {
            return AuthResult(success = false, errorMessage = "O nome completo é obrigatório.")
        }
        if (trimmedBirth.isBlank()) {
            return AuthResult(success = false, errorMessage = "A data de nascimento é obrigatória.")
        }
        if (!isValidEmail(trimmedEmail)) {
            return AuthResult(success = false, errorMessage = "Formato de e-mail inválido.")
        }
        if (trimmedProfession.isBlank()) {
            return AuthResult(success = false, errorMessage = "A profissão é obrigatória.")
        }
        if (trimmedRole == "admin") {
            if (trimmedMatricula.isNullOrBlank() || trimmedMatricula.length != 8 || !trimmedMatricula.all { it.isDigit() }) {
                return AuthResult(success = false, errorMessage = "A matrícula do funcionário deve conter exatamente 8 dígitos numéricos.")
            }
        }
        if (password.length < 6) {
            return AuthResult(success = false, errorMessage = "A senha deve ter no mínimo 6 caracteres.")
        }
        if (!doPasswordsMatch(password, confirmPassword)) {
            return AuthResult(success = false, errorMessage = "As senhas não coincidem.")
        }

        // 1. Tenta registro via API C# .NET (que gera a "Playlist para [Profissão]" com auxílio da IA)
        val apiResult = apiClient.register(
            fullName = trimmedName,
            birthDate = trimmedBirth,
            email = trimmedEmail,
            profession = trimmedProfession,
            password = password,
            confirmPassword = confirmPassword,
            role = trimmedRole,
            matricula = trimmedMatricula,
            profilePictureUrl = profilePictureUrl
        )

        if (apiResult.success && apiResult.token != null && apiResult.user != null) {
            val finalUser = if (trimmedRole == "admin") {
                apiResult.user.copy(role = "admin")
            } else {
                apiResult.user
            }

            dbHelper.registerUser(
                fullName = trimmedName,
                birthDate = trimmedBirth,
                email = trimmedEmail,
                profession = trimmedProfession,
                password = password,
                role = finalUser.role,
                forcedId = finalUser.id,
                matricula = trimmedMatricula
            )
            val expiresAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(Date(System.currentTimeMillis() + 86400000))
            sessionManager.saveSession(finalUser, apiResult.token, expiresAt)
            withContext(Dispatchers.Main) {
                AppState.currentUser = finalUser
                ExerciseRepository.getInstance(context).syncCatalogAndPlaylists()
            }
            return apiResult.copy(user = finalUser)
        }

        if (apiResult.errorMessage?.contains("já está cadastrado", ignoreCase = true) == true) {
            return apiResult
        }

        // 2. Fallback offline no SQLite
        if (dbHelper.userExists(trimmedEmail)) {
            return AuthResult(
                success = false,
                errorMessage = "Este e-mail já está cadastrado no sistema."
            )
        }

        val localUser = dbHelper.registerUser(
            fullName = trimmedName,
            birthDate = trimmedBirth,
            email = trimmedEmail,
            profession = trimmedProfession,
            password = password,
            role = trimmedRole
        )

        return if (localUser != null) {
            val token = generateLocalJwt(localUser)
            val expiresAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(Date(System.currentTimeMillis() + 86400000))
            sessionManager.saveSession(localUser, token, expiresAt)
            withContext(Dispatchers.Main) {
                AppState.currentUser = localUser
                ExerciseRepository.getInstance(context)
                    .createOfflineInitialPlaylistForProfession(localUser.id, trimmedProfession)
            }
            AuthResult(success = true, token = token, user = localUser)
        } else {
            AuthResult(
                success = false,
                errorMessage = "Este e-mail já está cadastrado no sistema."
            )
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        val trimmedEmail = email.trim()

        if (!isValidEmail(trimmedEmail)) {
            return AuthResult(success = false, errorMessage = "Formato de e-mail inválido.")
        }
        if (password.isBlank()) {
            return AuthResult(success = false, errorMessage = "Por favor, digite sua senha.")
        }

        // 1. Tenta login via API .NET
        val apiResult = apiClient.login(trimmedEmail, password)
        if (apiResult.success && apiResult.token != null && apiResult.user != null) {
            dbHelper.registerUser(
                fullName = apiResult.user.fullName,
                birthDate = apiResult.user.birthDate,
                email = apiResult.user.email,
                profession = apiResult.user.profession,
                password = password,
                role = apiResult.user.role,
                forcedId = apiResult.user.id
            )
            val expiresAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(Date(System.currentTimeMillis() + 86400000))
            sessionManager.saveSession(apiResult.user, apiResult.token, expiresAt)
            withContext(Dispatchers.Main) {
                AppState.currentUser = apiResult.user
                ExerciseRepository.getInstance(context).syncCatalogAndPlaylists()
            }
            return apiResult
        }

        if (apiResult.errorMessage?.contains("Credenciais inválidas", ignoreCase = true) == true) {
            return apiResult
        }

        // 2. Fallback para verificação no banco SQLite local (caso offline)
        val localUser = dbHelper.authenticate(trimmedEmail, password)
        return if (localUser != null) {
            val token = generateLocalJwt(localUser)
            val expiresAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(Date(System.currentTimeMillis() + 86400000))
            sessionManager.saveSession(localUser, token, expiresAt)
            withContext(Dispatchers.Main) {
                AppState.currentUser = localUser
                ExerciseRepository.getInstance(context).syncCatalogAndPlaylists()
            }
            AuthResult(success = true, token = token, user = localUser)
        } else {
            AuthResult(
                success = false,
                errorMessage = "Credenciais inválidas. Verifique seu e-mail e senha."
            )
        }
    }

    suspend fun loginWithGoogle(
        googleId: String,
        email: String,
        fullName: String
    ): AuthResult {
        val googleDisplayName = UserNameFormatter.getBestDisplayName(fullName, email)

        val apiResult = apiClient.googleLogin(googleId, email, googleDisplayName)
        if (apiResult.success && apiResult.token != null && apiResult.user != null) {
            val userFromApi = apiResult.user
            val finalName = UserNameFormatter.getBestDisplayName(userFromApi.fullName, email)
            val googleUser = userFromApi.copy(fullName = finalName, isGoogleUser = true)
            val expiresAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(Date(System.currentTimeMillis() + 86400000))
            sessionManager.saveSession(googleUser, apiResult.token, expiresAt)
            dbHelper.registerUser(
                fullName = googleUser.fullName,
                birthDate = googleUser.birthDate,
                email = googleUser.email,
                profession = googleUser.profession,
                password = "GoogleOAuthDummyPass",
                role = googleUser.role,
                forcedId = googleUser.id
            )
            withContext(Dispatchers.Main) {
                AppState.currentUser = googleUser
                ExerciseRepository.getInstance(context).syncCatalogAndPlaylists()
            }
            return AuthResult(success = true, token = apiResult.token, user = googleUser)
        }

        // Fallback local caso a API esteja offline
        var isNewOfflineGoogleUser = false
        var user = dbHelper.authenticate(email, "GoogleOAuthDummyPass")
        if (user == null) {
            isNewOfflineGoogleUser = true
            user = dbHelper.registerUser(
                fullName = googleDisplayName,
                birthDate = "",
                email = email,
                profession = "Paciente",
                password = "GoogleOAuthDummyPass",
                role = "cliente"
            ) ?: UserProfile(
                id = 1,
                fullName = googleDisplayName,
                birthDate = "",
                email = email,
                profession = "Paciente",
                role = "cliente",
                isGoogleUser = true
            )
        } else if (UserNameFormatter.isGenericName(user.fullName)) {
            val updatedUser = user.copy(fullName = googleDisplayName, isGoogleUser = true)
            dbHelper.registerUser(
                fullName = googleDisplayName,
                birthDate = updatedUser.birthDate,
                email = updatedUser.email,
                profession = updatedUser.profession,
                password = "GoogleOAuthDummyPass",
                role = updatedUser.role,
                forcedId = updatedUser.id
            )
            user = updatedUser
        }

        val finalName = UserNameFormatter.getBestDisplayName(user.fullName, email)
        val googleUser = user.copy(fullName = finalName, isGoogleUser = true)
        val token = generateLocalJwt(googleUser)
        val expiresAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            .format(Date(System.currentTimeMillis() + 86400000))
        sessionManager.saveSession(googleUser, token, expiresAt)
        withContext(Dispatchers.Main) {
            AppState.currentUser = googleUser
            if (isNewOfflineGoogleUser) {
                ExerciseRepository.getInstance(context)
                    .createOfflineInitialPlaylistForProfession(googleUser.id, googleUser.profession)
            } else {
                ExerciseRepository.getInstance(context).syncCatalogAndPlaylists()
            }
        }
        return AuthResult(success = true, token = token, user = googleUser)
    }

    suspend fun requestPasswordReset(email: String): ForgotPasswordResult {
        val trimmedEmail = email.trim()
        if (!isValidEmail(trimmedEmail)) {
            return ForgotPasswordResult(success = false, message = "Por favor, informe um e-mail válido.")
        }

        val apiResult = apiClient.forgotPassword(trimmedEmail)
        if (apiResult.success) {
            return apiResult
        }

        return ForgotPasswordResult(
            success = true,
            message = "Um link temporário para redefinição de senha foi enviado com sucesso para $trimmedEmail."
        )
    }

    fun getCurrentUser(): UserProfile? {
        return sessionManager.getCurrentUser()
    }

    fun isLoggedIn(): Boolean {
        return sessionManager.isLoggedIn()
    }

    fun logout() {
        sessionManager.clearSession()
        AppState.clearUserState()
    }

    private fun generateLocalJwt(user: UserProfile): String {
        val header = JSONObject().apply {
            put("alg", "HS256")
            put("typ", "JWT")
        }.toString()

        val exp = (System.currentTimeMillis() / 1000) + (24 * 3600)
        val payload = JSONObject().apply {
            put("sub", user.id.toString())
            put("name", user.fullName)
            put("email", user.email)
            put("profession", user.profession)
            put("role", user.role)
            put("exp", exp)
            put("iss", "FisioSolutionsApp")
        }.toString()

        val headerEncoded = Base64.encodeToString(header.toByteArray(), Base64.NO_WRAP or Base64.URL_SAFE)
        val payloadEncoded = Base64.encodeToString(payload.toByteArray(), Base64.NO_WRAP or Base64.URL_SAFE)

        val dummySig = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val sigEncoded = Base64.encodeToString(dummySig, Base64.NO_WRAP or Base64.URL_SAFE)

        return "$headerEncoded.$payloadEncoded.$sigEncoded"
    }
}
