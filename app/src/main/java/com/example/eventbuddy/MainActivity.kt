package com.example.eventbuddy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.eventbuddy.Navigation.AppNavigation
//import com.example.eventbuddy.Screen.EventDetailsScreen
import com.example.eventbuddy.ui.theme.EventBuddyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EventBuddyTheme {
                AppNavigation()
            }
        }
    }
}

