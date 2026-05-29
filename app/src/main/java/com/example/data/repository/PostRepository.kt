package com.example.data.repository

import com.example.data.database.PostDao
import com.example.data.database.PostEntity
import com.example.data.database.UserDao
import kotlinx.coroutines.flow.Flow

class PostRepository(
    private val postDao: PostDao,
    private val userDao: UserDao
) {
    val allPosts: Flow<List<PostEntity>> = postDao.observeAllPosts()

    suspend fun createPost(userEmail: String, content: String): Boolean {
        if (content.isBlank()) return false
        val user = userDao.getUserByEmail(userEmail) ?: return false

        val newPost = PostEntity(
            userEmail = userEmail,
            username = user.username,
            profilePhotoUrl = user.profilePhotoUrl,
            content = content,
            timestamp = System.currentTimeMillis()
        )
        postDao.insertPost(newPost)
        return true
    }

    suspend fun deletePost(postId: Int) {
        postDao.deletePostById(postId)
    }
}
