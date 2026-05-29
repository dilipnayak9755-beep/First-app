package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.PostEntity
import com.example.data.repository.PostRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FeedViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val postRepository = PostRepository(database.postDao(), database.userDao())

    val feedPosts: StateFlow<List<PostEntity>> = postRepository.allPosts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    fun createPost(userEmail: String, content: String, onFinished: (Boolean) -> Unit) {
        if (content.isBlank()) {
            onFinished(false)
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val success = postRepository.createPost(userEmail, content)
            _isSubmitting.value = false
            onFinished(success)
        }
    }

    fun deletePost(postId: Int) {
        viewModelScope.launch {
            postRepository.deletePost(postId)
        }
    }
}
