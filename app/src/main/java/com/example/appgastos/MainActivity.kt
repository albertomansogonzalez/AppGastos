package com.example.appgastos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appgastos.ui.screens.HomeScreen
import com.example.appgastos.ui.theme.AppGastosTheme
import com.example.appgastos.ui.viewmodel.GastosViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppGastosTheme {
                val viewModel: GastosViewModel = viewModel()
                HomeScreen(viewModel = viewModel)
            }
        }
    }
}
