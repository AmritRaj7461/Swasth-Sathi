package com.example.swasthsathi.viewmodel

import androidx.lifecycle.ViewModel
import com.example.swasthsathi.data.auth.LoginResult
import com.example.swasthsathi.data.auth.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {

    // Auth state exposed as Flow so UI reacts to changes
    private val _loginState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val loginState: StateFlow<LoginUiState> = _loginState

    // Session check (called once at nav graph start)
    fun isLoggedIn() = sessionManager.isLoggedIn()
    fun getLoggedInUser() = sessionManager.getLoggedInUser()

    fun login(username: String, password: String) {
        _loginState.value = LoginUiState.Loading
        val result = sessionManager.login(username, password)
        _loginState.value = when (result) {
            is LoginResult.Success -> LoginUiState.Success(result.username)
            is LoginResult.Error  -> LoginUiState.Error(result.message)
        }
    }

    fun logout() {
        sessionManager.logout()
        _loginState.value = LoginUiState.LoggedOut
    }

    fun resetState() {
        _loginState.value = LoginUiState.Idle
    }
}

sealed class LoginUiState {
    object Idle      : LoginUiState()
    object Loading   : LoginUiState()
    object LoggedOut : LoginUiState()
    data class Success(val username: String) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}
