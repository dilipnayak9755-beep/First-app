package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val username: String,
    val passwordHash: String,
    val bio: String = "No bio yet.",
    val profilePhotoUrl: String? = null
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val username: String,
    val profilePhotoUrl: String? = null,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: Int = 1, // Only 1 active session allowed
    val email: String,
    val username: String
)
