package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PlayerPreferencesRepository
import com.example.data.SnakeDatabase
import com.example.data.SnakeRepository
import com.example.ui.NeonSnakeApp
import com.example.ui.SnakeViewModel
import com.example.ui.theme.NeonSnakeTheme

class MainActivity : ComponentActivity() {

    private val snakeRepository: SnakeRepository by lazy {
        val db = SnakeDatabase.getInstance(applicationContext)
        val prefs = PlayerPreferencesRepository(applicationContext)
        SnakeRepository(db.gameRunDao(), prefs)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            NeonSnakeTheme {
                val snakeViewModel: SnakeViewModel = viewModel(
                    factory = SnakeViewModel.provideFactory(snakeRepository)
                )
                NeonSnakeApp(viewModel = snakeViewModel)
            }
        }
    }
}
