package com.abc.careerpulse

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.abc.careerpulse.presentation.navigation.AppNavigation
import com.abc.careerpulse.ui.theme.CareerPulseTheme
import dagger.hilt.android.AndroidEntryPoint  // ADD THIS BACK

@AndroidEntryPoint  // ADD THIS BACK
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("MainActivity", "=== CareerPulse App Starting ===")

        setContent {
            CareerPulseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}