package com.example.duellpcounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.duellpcounter.data.LocalMatchRepository
import com.example.duellpcounter.presentation.MatchViewModelFactory
import com.example.duellpcounter.ui.DuelApp
import com.example.duellpcounter.ui.theme.DuelLpCounterTheme

class MainActivity : ComponentActivity() {
    private val viewModelFactory by lazy {
        MatchViewModelFactory(
            repository = LocalMatchRepository(applicationContext)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DuelLpCounterTheme {
                DuelApp(viewModelFactory = viewModelFactory)
            }
        }
    }
}
