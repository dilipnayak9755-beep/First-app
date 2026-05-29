package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.FeedViewModel

enum class AuthScreen {
    Login,
    Signup
}

enum class MainTab {
    Feed,
    CreatePost,
    Profile
}

class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()
    private val feedViewModel: FeedViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                CodeGramApp(authViewModel, feedViewModel)
            }
        }
    }
}

@Composable
fun CodeGramApp(
    authViewModel: AuthViewModel,
    feedViewModel: FeedViewModel
) {
    val session by authViewModel.currentSession.collectAsState()
    var currentAuthScreen by remember { mutableStateOf(AuthScreen.Login) }
    var currentTab by remember { mutableStateOf(MainTab.Feed) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        val activeSession = session
        if (activeSession == null) {
            // Unauthenticated Flow
            Crossfade(targetState = currentAuthScreen, label = "AuthNavigationTransit") { screen ->
                when (screen) {
                    AuthScreen.Login -> {
                        LoginScreen(
                            authViewModel = authViewModel,
                            onNavigateToSignup = { currentAuthScreen = AuthScreen.Signup },
                            onLoginSuccess = { currentTab = MainTab.Feed }
                        )
                    }
                    AuthScreen.Signup -> {
                        SignupScreen(
                            authViewModel = authViewModel,
                            onNavigateToLogin = { currentAuthScreen = AuthScreen.Login },
                            onSignupSuccess = { currentTab = MainTab.Feed }
                        )
                    }
                }
            }
        } else {
            // Authenticated Flow
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    NavigationBar(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bottom_nav_bar")
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        NavigationBarItem(
                            selected = currentTab == MainTab.Feed,
                            onClick = { currentTab = MainTab.Feed },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == MainTab.Feed) Icons.Filled.Home else Icons.Outlined.Home,
                                    contentDescription = "Feed"
                                )
                            },
                            label = { Text("Feed") },
                            modifier = Modifier.testTag("nav_feed_item")
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.CreatePost,
                            onClick = { currentTab = MainTab.CreatePost },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == MainTab.CreatePost) Icons.Filled.AddBox else Icons.Outlined.AddBox,
                                    contentDescription = "Post"
                                )
                            },
                            label = { Text("Post") },
                            modifier = Modifier.testTag("nav_create_post_item")
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.Profile,
                            onClick = { currentTab = MainTab.Profile },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == MainTab.Profile) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle,
                                    contentDescription = "Profile"
                                )
                            },
                            label = { Text("Profile") },
                            modifier = Modifier.testTag("nav_profile_item")
                        )
                    }
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    when (currentTab) {
                        MainTab.Feed -> {
                            FeedScreen(
                                currentEmail = activeSession.email,
                                feedViewModel = feedViewModel
                            )
                        }
                        MainTab.CreatePost -> {
                            CreatePostScreen(
                                currentEmail = activeSession.email,
                                feedViewModel = feedViewModel,
                                onPostCreated = { currentTab = MainTab.Feed }
                            )
                        }
                        MainTab.Profile -> {
                            ProfileScreen(
                                currentEmail = activeSession.email,
                                authViewModel = authViewModel,
                                onLogoutFinished = {
                                    currentAuthScreen = AuthScreen.Login
                                    currentTab = MainTab.Feed
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
