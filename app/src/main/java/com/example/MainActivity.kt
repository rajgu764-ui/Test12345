package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.screens.MainAppLayout
import com.example.ui.viewmodel.ScreenRecorderViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize the ScreenRecorderViewModel
        val viewModel = ViewModelProvider(this)[ScreenRecorderViewModel::class.java]
        
        setContent {
            MainAppLayout(viewModel = viewModel)
        }
    }
}
