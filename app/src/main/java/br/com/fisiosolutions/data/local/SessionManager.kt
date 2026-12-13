package br.com.fisiosolutions.data.local

import android.content.Context
import android.content.SharedPreferences
import br.com.fisiosolutions.domain.model.UserNameFormatter
import br.com.fisiosolutions.domain.model.UserProfile

class SessionManager(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val dbHelper = AuthDbHelper.getInstance(context)

    companion object {
        private const val PREF_NAME = "FisioSolutionsSession"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_EXPIRES_AT = "expires_at"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_PROFESSION = "user_profession"
        private const val KEY_USER_BIRTH_DATE = "user_birth_date"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_IS_GOOGLE_USER = "is_google_user"

        @Volatile
        private var instance: SessionManager? = null

        fun getInstance(context: Context): SessionManager {
            return instance ?: synchronized(this) {
                instance ?: SessionManager(context.applicationContext).also { instance = it }
            }
        }
    }

    fun saveSession(user: UserProfile, token: String, expiresAt: String) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_TOKEN, token)
            putString(KEY_EXPIRES_AT, expiresAt)
            putInt(KEY_USER_ID, user.id)
            putString(KEY_USER_NAME, user.fullName)
            putString(KEY_USER_EMAIL, user.email)
            putString(KEY_USER_PROFESSION, user.profession)
            putString(KEY_USER_BIRTH_DATE, user.birthDate)
            putString(KEY_USER_ROLE, user.role.ifBlank { "cliente" })
            putBoolean(KEY_IS_GOOGLE_USER, user.isGoogleUser)
            apply()
        }

        dbHelper.saveSession(user, token, expiresAt)
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) && getToken() != null
    }

    fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }

    fun getCurrentUser(): UserProfile? {
        if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) {
            val activeSession = dbHelper.getActiveSession()
            if (activeSession != null) {
                val (user, token) = activeSession
                saveSession(user, token, "")
                return user
            }
            return null
        }

        val rawName = prefs.getString(KEY_USER_NAME, "") ?: ""
        val email = prefs.getString(KEY_USER_EMAIL, "") ?: ""
        val fullName = UserNameFormatter.getBestDisplayName(rawName, email)

        return UserProfile(
            id = prefs.getInt(KEY_USER_ID, 0),
            fullName = fullName,
            birthDate = prefs.getString(KEY_USER_BIRTH_DATE, "") ?: "",
            email = email,
            profession = prefs.getString(KEY_USER_PROFESSION, "") ?: "",
            role = prefs.getString(KEY_USER_ROLE, "cliente") ?: "cliente",
            isGoogleUser = prefs.getBoolean(KEY_IS_GOOGLE_USER, false)
        )
    }

    fun updateUserProfile(user: UserProfile) {
        prefs.edit().apply {
            putString(KEY_USER_NAME, user.fullName)
            putString(KEY_USER_EMAIL, user.email)
            putString(KEY_USER_PROFESSION, user.profession)
            putString(KEY_USER_BIRTH_DATE, user.birthDate)
            putString(KEY_USER_ROLE, user.role.ifBlank { "cliente" })
            putBoolean(KEY_IS_GOOGLE_USER, user.isGoogleUser)
            apply()
        }
        val token = getToken() ?: ""
        val expiresAt = prefs.getString(KEY_EXPIRES_AT, "") ?: ""
        dbHelper.saveSession(user, token, expiresAt)
    }

    fun clearSession() {
        prefs.edit().clear().apply()
        dbHelper.clearSession()
    }
}
