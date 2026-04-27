package com.example.chiltest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.chiltest.presentation.navigation.AppNavigation
import com.example.chiltest.ui.theme.ChiltestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChiltestTheme {
                AppNavigation()
            }
        }
    }
}
