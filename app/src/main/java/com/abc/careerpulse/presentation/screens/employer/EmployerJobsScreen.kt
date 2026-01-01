@file:OptIn(ExperimentalMaterial3Api::class)

package com.abc.careerpulse.presentation.screens.employer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.abc.careerpulse.data.models.Job
import com.abc.careerpulse.presentation.navigation.Screen
import com.abc.careerpulse.presentation.viewmodels.JobViewModel

@Composable
fun EmployerJobsScreen(
    companyId: String,
    navController: NavController
) {
    val viewModel: JobViewModel = viewModel()
    val employerJobs by viewModel.employerJobs.collectAsState()
    val jobState by viewModel.jobState.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedJobToDelete by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(companyId) {
        viewModel.loadEmployerJobs(companyId)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.PostJob.route) }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Post Job")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Posted Jobs",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = "${employerJobs.size} jobs",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Jobs List
            if (employerJobs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkOutline,
                            contentDescription = "No jobs",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = "No jobs posted yet",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Post your first job to get started",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = { navController.navigate(Screen.PostJob.route) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Post Job",
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text("Post Job")
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(employerJobs) { job ->
                        EmployerJobCard(
                            job = job,
                            onViewApplications = {
                                navController.navigate("${Screen.Applications.route}/${job.id}")
                            },
                            onEditJob = {
                                viewModel.selectJob(job)
                                navController.navigate(Screen.PostJob.route)
                            },
                            onDeleteJob = {
                                selectedJobToDelete = job
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && selectedJobToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                selectedJobToDelete = null
            },
            title = { Text("Delete Job") },
            text = { Text("Are you sure you want to delete this job posting? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedJobToDelete?.let { job ->
                            viewModel.deleteJob(job.id)
                        }
                        showDeleteDialog = false
                        selectedJobToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        selectedJobToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun EmployerJobCard(
    job: Job,
    onViewApplications: () -> Unit,
    onEditJob: () -> Unit,
    onDeleteJob: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = job.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${job.location} • ${job.postedDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Fixed Badge - removed the problematic fontWeight
                Badge {
                    Text(text = job.jobType)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = job.description.take(100) + if (job.description.length > 100) "..." else "",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Applications: ${job.applicationsCount}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onViewApplications,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = "View Applications"
                        )
                    }

                    IconButton(
                        onClick = onEditJob,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Job"
                        )
                    }

                    IconButton(
                        onClick = onDeleteJob,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Job",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}