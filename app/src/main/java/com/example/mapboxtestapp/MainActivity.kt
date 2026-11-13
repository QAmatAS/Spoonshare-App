package com.example.mapboxtestapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mapboxtestapp.ui.navigation.AppNavHost
import com.example.mapboxtestapp.ui.theme.MapboxTestAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MapboxTestAppTheme {
//                AppNavHost()
            }
        }
    }
}
