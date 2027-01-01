package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.GummyTrackerApp
import com.example.viewmodel.GmpViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: GmpViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GummyTrackerApp(viewModel = viewModel)
        }
    }
}
