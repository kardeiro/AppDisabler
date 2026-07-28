package com.kardeiro.appdisabler

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.kardeiro.appdisabler.ui.navigation.AppNavigation
import com.kardeiro.appdisabler.ui.theme.AppDisablerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppDisablerTheme {
                val navController = rememberNavController()
                AppNavigation(navController = navController)
            }
        }
    }
}
