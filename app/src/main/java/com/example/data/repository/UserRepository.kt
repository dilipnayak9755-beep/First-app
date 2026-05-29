package com.example.data.repository

import com.example.data.database.UserDao
import com.example.data.database.UserEntity
import com.example.data.database.SessionDao
import com.example.data.database.SessionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

sealed interface AuthResult {
    data class Success(val email: String, val username: String) : AuthResult
    data class Error(val message: String) : AuthResult
}

class UserRepository(
    private val userDao: UserDao,
    private val sessionDao: SessionDao
) {
    val currentSession: Flow<SessionEntity?> = sessionDao.observeSession()

    suspend fun signup(username: String, email: String, password: String): AuthResult {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            return AuthResult.Error("Please fill in all fields.")
        }
        val trimmedEmail = email.trim().lowercase()
        val trimmedUsername = username.trim()

        if (userDao.getUserByEmail(trimmedEmail) != null) {
            return AuthResult.Error("An account with this email already exists.")
        }
        if (userDao.getUserByUsername(trimmedUsername) != null) {
            return AuthResult.Error("This username is already taken.")
        }

        val newUser = UserEntity(
            email = trimmedEmail,
            username = trimmedUsername,
            passwordHash = password // Simple password storage for simulation/security demonstration
        )
        userDao.insertUser(newUser)

        // Auto-login after successful signup
        val session = SessionEntity(email = trimmedEmail, username = trimmedUsername)
        sessionDao.saveSession(session)

        return AuthResult.Success(trimmedEmail, trimmedUsername)
    }

    suspend fun login(email: String, password: String): AuthResult {
        if (email.isBlank() || password.isBlank()) {
            return AuthResult.Error("Please fill in all fields.")
        }
        val trimmedEmail = email.trim().lowercase()

        val user = userDao.getUserByEmail(trimmedEmail)
            ?: return AuthResult.Error("Invalid email or password.")

        if (user.passwordHash != password) {
            return AuthResult.Error("Invalid email or password.")
        }

        // Save session
        val session = SessionEntity(email = trimmedEmail, username = user.username)
        sessionDao.saveSession(session)

        return AuthResult.Success(trimmedEmail, user.username)
    }

    suspend fun logout() {
        sessionDao.clearSession()
    }

    fun observeUser(email: String): Flow<UserEntity?> {
        return userDao.observeUserByEmail(email)
    }

    suspend fun updateUserProfile(email: String, bio: String, profilePhotoUrl: String?): Boolean {
        val user = userDao.getUserByEmail(email) ?: return false
        val updatedUser = user.copy(bio = bio, profilePhotoUrl = profilePhotoUrl)
        userDao.updateUser(updatedUser)
        return true
    }
}
