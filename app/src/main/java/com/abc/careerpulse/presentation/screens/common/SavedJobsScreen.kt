package com.abc.careerpulse.presentation.screens.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.abc.careerpulse.data.models.Job
import com.abc.careerpulse.presentation.components.JobCard
import com.abc.careerpulse.presentation.navigation.Screen
import com.abc.careerpulse.presentation.viewmodels.JobViewModel
import com.abc.careerpulse.presentation.viewmodels.UserViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedJobsScreen(
    userId: String,
    navController: NavController
) {
    val userViewModel: UserViewModel = viewModel()
    val jobViewModel: JobViewModel = viewModel()

    val savedJobIds by userViewModel.savedJobIds.collectAsState()
    val allJobs by jobViewModel.jobs.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(userId) {
        userViewModel.loadSavedJobs(userId)
        jobViewModel.loadAllJobs()
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Saved Jobs",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = MaterialTheme.typography.headlineMedium.fontWeight
            )

            Text(
                text = "${savedJobIds.size} saved",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (savedJobIds.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkBorder,
                        contentDescription = "No saved jobs",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "No saved jobs",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Save jobs to view them here",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = { navController.navigate(Screen.Search.route) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Browse Jobs",
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Browse Jobs")
                    }
                }
            }
        } else {
            val savedJobs = allJobs.filter { job ->
                savedJobIds.contains(job.id)
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(savedJobs) { job ->
                    SavedJobCard(
                        job = job,
                        userId = userId,
                        onJobClick = {
                            jobViewModel.selectJob(job)
                            navController.navigate(Screen.JobDetail.route)
                        },
                        onUnsave = {
                            userViewModel.unsaveJob(userId, job.id)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedJobCard(
    job: Job,
    userId: String,
    onJobClick: () -> Unit,
    onUnsave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onJobClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            JobCard(
                job = job,
                onClick = onJobClick,
                modifier = Modifier.padding(16.dp)
            )

            IconButton(
                onClick = onUnsave,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = "Unsave",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}