package com.abc.careerpulse.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    var isLoading by remember { mutableStateOf(true) }
    var authStatus by remember { mutableStateOf("Checking authentication...") }

    LaunchedEffect(Unit) {
        // Simulate loading
        delay(2000)

        // Check if user is already logged in
        val currentUser = FirebaseAuth.getInstance().currentUser
        authStatus = if (currentUser != null) {
            "User logged in: ${currentUser.email}"
        } else {
            "No user logged in"
        }

        isLoading = false

        // Navigate after showing status
        delay(2000)
        navController.navigate("login")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(60.dp),
            strokeWidth = 4.dp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "CareerPulse",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (!isLoading) {
            Text(
                text = authStatus,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}