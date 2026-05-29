package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.SessionEntity
import com.example.data.database.UserEntity
import com.example.data.repository.AuthResult
import com.example.data.repository.UserRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val username: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    val userRepository = UserRepository(database.userDao(), database.sessionDao())

    val currentSession: StateFlow<SessionEntity?> = userRepository.currentSession
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = userRepository.login(email, password)) {
                is AuthResult.Success -> {
                    _uiState.value = AuthUiState.Success(result.username)
                }
                is AuthResult.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
            }
        }
    }

    fun signup(username: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = userRepository.signup(username, email, password)) {
                is AuthResult.Success -> {
                    _uiState.value = AuthUiState.Success(result.username)
                }
                is AuthResult.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepository.logout()
            _uiState.value = AuthUiState.Idle
        }
    }

    fun clearError() {
        if (_uiState.value is AuthUiState.Error) {
            _uiState.value = AuthUiState.Idle
        }
    }

    // Observe active user details
    fun observeUser(email: String): Flow<UserEntity?> {
        return userRepository.observeUser(email)
    }

    // Edit and save user bio and optional photo URL
    fun updateProfile(email: String, bio: String, photoUrl: String?, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = userRepository.updateUserProfile(email, bio, photoUrl)
            onComplete(success)
        }
    }
}
