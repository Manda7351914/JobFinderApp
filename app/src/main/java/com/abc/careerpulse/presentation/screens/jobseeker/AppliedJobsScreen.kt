package com.abc.careerpulse.presentation.screens.jobseeker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abc.careerpulse.data.models.ApplicationStatus
import com.abc.careerpulse.data.models.Job
import com.abc.careerpulse.presentation.navigation.Screen
import com.abc.careerpulse.presentation.viewmodels.ApplicationViewModel
import com.abc.careerpulse.presentation.viewmodels.JobViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppliedJobsScreen(
    userId: String,
    navController: NavController
) {
    val applicationViewModel: ApplicationViewModel = hiltViewModel()
    val jobViewModel: JobViewModel = hiltViewModel()

    val applications by applicationViewModel.applicantApplications.collectAsState()
    val isLoading by applicationViewModel.isLoading.collectAsState()
    val allJobs by jobViewModel.jobs.collectAsState()

    var selectedStatus by remember { mutableStateOf<ApplicationStatus?>(null) }

    LaunchedEffect(userId) {
        applicationViewModel.getApplicationsForApplicant(userId)
        jobViewModel.loadAllJobs()
    }

    // Filter applications by status
    val filteredApplications = applications.filter { application ->
        selectedStatus == null || application.status == selectedStatus
    }

    // Get job details for each application
    val appliedJobs = filteredApplications.mapNotNull { application ->
        allJobs.find { it.id == application.jobId }?.let { job ->
            job to application
        }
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
                text = "Applied Jobs",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = MaterialTheme.typography.headlineMedium.fontWeight
            )

            Text(
                text = "${applications.size} applications",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Status Filter Chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // All filter
            FilterChip(
                selected = selectedStatus == null,
                onClick = { selectedStatus = null },
                label = { Text("All (${applications.size})") }
            )

            // Status filters
            ApplicationStatus.values().forEach { status ->
                val count = applications.count { it.status == status }
                if (count > 0) {
                    FilterChip(
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = status },
                        label = { Text("${status.name} ($count)") }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (appliedJobs.isEmpty()) {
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
                        contentDescription = "No applications",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = if (selectedStatus != null)
                            "No ${selectedStatus?.name?.lowercase()} applications"
                        else "No applications yet",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = if (selectedStatus != null)
                            "You don't have any ${selectedStatus?.name?.lowercase()} job applications"
                        else "Apply for jobs to see them here",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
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
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(appliedJobs) { (job, application) ->
                    AppliedJobCard(
                        job = job,
                        application = application,
                        onJobClick = {
                            jobViewModel.selectJob(job)
                            navController.navigate(Screen.JobDetail.route)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppliedJobCard(
    job: Job,
    application: com.abc.careerpulse.data.models.Application,
    onJobClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onJobClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = job.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = MaterialTheme.typography.titleMedium.fontWeight
                    )

                    Text(
                        text = "${job.companyName} • ${job.location}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                StatusBadge(status = application.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Applied: ${application.appliedDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = job.jobType,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (application.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Notes: ${application.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun StatusBadge(status: ApplicationStatus) {
    val (backgroundColor, textColor) = when (status) {
        ApplicationStatus.PENDING -> Color(0xFFFFF3E0) to Color(0xFFF57C00)
        ApplicationStatus.REVIEWED -> Color(0xFFE3F2FD) to Color(0xFF1976D2)
        ApplicationStatus.SHORTLISTED -> Color(0xFFE8F5E8) to Color(0xFF388E3C)
        ApplicationStatus.REJECTED -> Color(0xFFFFEBEE) to Color(0xFFD32F2F)
        ApplicationStatus.ACCEPTED -> Color(0xFFE8F5E8) to Color(0xFF388E3C)
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = backgroundColor
    ) {
        Text(
            text = status.name,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            color = textColor
        )
    }
}