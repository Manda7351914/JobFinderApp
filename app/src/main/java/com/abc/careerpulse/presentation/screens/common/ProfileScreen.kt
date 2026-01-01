package com.abc.careerpulse.presentation.screens.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.abc.careerpulse.presentation.viewmodels.AuthViewModel
import com.abc.careerpulse.presentation.viewmodels.UserViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController
) {
    val authViewModel: AuthViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()

    // Get user data from view models
    val authUserState by authViewModel.currentUser.collectAsState()
    val userData by userViewModel.userData.collectAsState()

    // Also get Firebase current user directly as fallback
    val firebaseUser = FirebaseAuth.getInstance().currentUser

    LaunchedEffect(Unit) {
        // Load user data when screen appears
        val userId = firebaseUser?.uid
        if (userId != null) {
            userViewModel.loadUserData(userId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Profile Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Image
                Box(
                    modifier = Modifier.size(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Box(
                            modifier = Modifier.size(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                modifier = Modifier.size(50.dp),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = userData?.fullName ?: firebaseUser?.displayName ?: firebaseUser?.email ?: "User",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = firebaseUser?.email ?: userData?.email ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Badge(
                    containerColor = when (userData?.userType) {
                        com.abc.careerpulse.data.models.User.UserType.EMPLOYER ->
                            MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.tertiary
                    }
                ) {
                    Text(
                        text = userData?.userType?.name?.replace("_", " ") ?: "Job Seeker",
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        // TODO: Implement edit profile
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Edit Profile")
                }
            }
        }

        // Profile Details
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Personal Info
                Column {
                    Text(
                        text = "Personal Information",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    ProfileItem(
                        icon = Icons.Default.Email,
                        title = "Email",
                        value = firebaseUser?.email ?: userData?.email ?: "Not available"
                    )

                    if (userData != null) {
                        ProfileItem(
                            icon = Icons.Default.AccountCircle,
                            title = "Username",
                            value = userData!!.username
                        )

                        ProfileItem(
                            icon = Icons.Default.Phone,
                            title = "Phone",
                            value = userData!!.phone.ifEmpty { "Not set" }
                        )

                        ProfileItem(
                            icon = Icons.Default.LocationOn,
                            title = "Location",
                            value = userData!!.location.ifEmpty { "Not set" }
                        )
                    }
                }

                // Professional Info
                if (userData?.userType == com.abc.careerpulse.data.models.User.UserType.JOB_SEEKER) {
                    Column {
                        Text(
                            text = "Professional Information",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        ProfileItem(
                            icon = Icons.Default.Work,
                            title = "Experience",
                            value = userData!!.experience.ifEmpty { "Not set" }
                        )

                        ProfileItem(
                            icon = Icons.Default.School,
                            title = "Education",
                            value = userData!!.education.ifEmpty { "Not set" }
                        )
                    }
                }

                // Company Info (for employers)
                if (userData?.userType == com.abc.careerpulse.data.models.User.UserType.EMPLOYER) {
                    Column {
                        Text(
                            text = "Company Information",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        ProfileItem(
                            icon = Icons.Default.Business,
                            title = "Company Name",
                            value = userData!!.companyName.ifEmpty { "Not set" }
                        )

                        ProfileItem(
                            icon = Icons.Default.Description,
                            title = "Company Description",
                            value = userData!!.companyDescription.ifEmpty { "Not set" }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logout Button
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            ListItem(
                headlineContent = { Text("Logout") },
                leadingContent = {
                    Icon(Icons.Default.Logout, contentDescription = "Logout")
                },
                modifier = Modifier.clickable {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ProfileItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}