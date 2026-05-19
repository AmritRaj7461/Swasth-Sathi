package com.example.swasthsathi.data.auth

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

// Hardcoded demo ASHA Worker credentials
private val VALID_CREDENTIALS = mapOf(
    "asha001" to "asha@1234",
    "asha002" to "worker@456",
    "admin" to "admin@123"
)

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("swasth_session", Context.MODE_PRIVATE)

    fun login(username: String, password: String): LoginResult {
        val trimmedUser = username.trim().lowercase()
        val trimmedPass = password.trim()

        return when {
            trimmedUser.isBlank() -> LoginResult.Error("Please enter your ASHA Worker ID")
            trimmedPass.isBlank() -> LoginResult.Error("Please enter your password")
            trimmedUser.length < 4 -> LoginResult.Error("Worker ID must be at least 4 characters")
            trimmedPass.length < 6 -> LoginResult.Error("Password must be at least 6 characters")
            VALID_CREDENTIALS[trimmedUser] == trimmedPass -> {
                prefs.edit()
                    .putString("logged_in_user", trimmedUser)
                    .putBoolean("is_logged_in", true)
                    .apply()
                LoginResult.Success(trimmedUser)
            }
            else -> LoginResult.Error("Invalid Worker ID or password. Please try again.")
        }
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    fun getLoggedInUser(): String = prefs.getString("logged_in_user", "") ?: ""

    fun logout() {
        prefs.edit()
            .putBoolean("is_logged_in", false)
            .remove("logged_in_user")
            .apply()
    }

    fun getValidUsernames(): List<String> = VALID_CREDENTIALS.keys.toList()
}

sealed class LoginResult {
    data class Success(val username: String) : LoginResult()
    data class Error(val message: String) : LoginResult()
}
