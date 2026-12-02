package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ui.components.DinodexLoadingSplashScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.JournalViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: JournalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = JournalLeatherDark
                ) {
                    MainAppContainer(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MainAppContainer(viewModel: JournalViewModel) {
    var showSplash by remember { mutableStateOf(true) }
    val isDatabaseReady by viewModel.isDatabaseInitialized.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        // Main Journal screen is mounted immediately to load creatures & Room in the background
        JournalScreen(
            viewModel = viewModel,
            onOpenDinodexCover = { showSplash = true }
        )

        // Dinodex rugged armored cover splash screen sits on top until loading completes
        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(500))
        ) {
            DinodexLoadingSplashScreen(
                isDatabaseReady = isDatabaseReady,
                onDismiss = { showSplash = false }
            )
        }
    }
}
