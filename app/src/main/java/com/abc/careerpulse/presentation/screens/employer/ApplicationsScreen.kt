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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.abc.careerpulse.data.models.Application
import com.abc.careerpulse.data.models.ApplicationStatus
import com.abc.careerpulse.presentation.viewmodels.ApplicationViewModel

@Composable
fun ApplicationsScreen(
    jobId: String,
    navController: NavController? = null
) {
    val viewModel: ApplicationViewModel = viewModel()
    val applications by viewModel.applications.collectAsState()
    val applicationState by viewModel.applicationState.collectAsState()

    var selectedApplication by remember { mutableStateOf<Application?>(null) }
    var showStatusDialog by remember { mutableStateOf(false) }

    LaunchedEffect(jobId) {
        viewModel.getApplicationsForJob(jobId)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Applications") },
                navigationIcon = {
                    // FIXED: Use explicit null check and return IconButton or null
                    if (navController != null) {
                        IconButton(
                            onClick = { navController.popBackStack() }
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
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
                    text = "Applications",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${applications.size} applicants",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Filter Chips
            if (applications.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ApplicationStatus.values().forEach { status ->
                        val count = applications.count { it.status == status }
                        if (count > 0) {
                            FilterChip(
                                selected = true,
                                onClick = { /* Filter by status */ },
                                label = { Text("${status.name} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = when (status) {
                                        ApplicationStatus.PENDING -> Color(0xFFFFF3E0)
                                        ApplicationStatus.REVIEWED -> Color(0xFFE3F2FD)
                                        ApplicationStatus.SHORTLISTED -> Color(0xFFE8F5E8)
                                        ApplicationStatus.REJECTED -> Color(0xFFFFEBEE)
                                        ApplicationStatus.ACCEPTED -> Color(0xFFE8F5E8)
                                    },
                                    selectedLabelColor = when (status) {
                                        ApplicationStatus.PENDING -> Color(0xFFF57C00)
                                        ApplicationStatus.REVIEWED -> Color(0xFF1976D2)
                                        ApplicationStatus.SHORTLISTED -> Color(0xFF388E3C)
                                        ApplicationStatus.REJECTED -> Color(0xFFD32F2F)
                                        ApplicationStatus.ACCEPTED -> Color(0xFF388E3C)
                                    }
                                )
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Applications List
            if (applications.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonOutline,
                            contentDescription = "No applications",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "No Applications Yet",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Applications for this job will appear here",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(applications) { application ->
                        ApplicationCard(
                            application = application,
                            onClick = { selectedApplication = application }
                        )
                    }
                }
            }
        }
    }

    // Application Detail Dialog
    selectedApplication?.let { application ->
        AlertDialog(
            onDismissRequest = { selectedApplication = null },
            title = { Text("Application Details") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Applicant Info
                    Column {
                        Text(
                            text = "Applicant Information",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Name: ${application.applicantName}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = "Email: ${application.applicantEmail}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = "Applied on: ${application.appliedDate}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Application Details
                    Column {
                        Text(
                            text = "Cover Letter",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = application.coverLetter.ifEmpty { "No cover letter provided" },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Status
                    Column {
                        Text(
                            text = "Status",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = when (application.status) {
                                ApplicationStatus.PENDING -> Color(0xFFFFF3E0)
                                ApplicationStatus.REVIEWED -> Color(0xFFE3F2FD)
                                ApplicationStatus.SHORTLISTED -> Color(0xFFE8F5E8)
                                ApplicationStatus.REJECTED -> Color(0xFFFFEBEE)
                                ApplicationStatus.ACCEPTED -> Color(0xFFE8F5E8)
                            }
                        ) {
                            Text(
                                text = application.status.name,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                color = when (application.status) {
                                    ApplicationStatus.PENDING -> Color(0xFFF57C00)
                                    ApplicationStatus.REVIEWED -> Color(0xFF1976D2)
                                    ApplicationStatus.SHORTLISTED -> Color(0xFF388E3C)
                                    ApplicationStatus.REJECTED -> Color(0xFFD32F2F)
                                    ApplicationStatus.ACCEPTED -> Color(0xFF388E3C)
                                }
                            )
                        }
                    }

                    // Resume Link
                    if (application.resumeUrl.isNotEmpty()) {
                        Column {
                            Text(
                                text = "Resume",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = application.resumeUrl,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showStatusDialog = true }
                    ) {
                        Text("Update Status")
                    }

                    TextButton(
                        onClick = { selectedApplication = null }
                    ) {
                        Text("Close")
                    }
                }
            }
        )
    }

    // Status Update Dialog
    if (showStatusDialog && selectedApplication != null) {
        var selectedStatus by remember {
            mutableStateOf(selectedApplication!!.status)
        }
        var notes by remember { mutableStateOf(selectedApplication!!.notes) }

        AlertDialog(
            onDismissRequest = { showStatusDialog = false },
            title = { Text("Update Application Status") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Status Selection
                    Column {
                        Text(
                            text = "Select Status",
                            style = MaterialTheme.typography.labelLarge
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ApplicationStatus.values().forEach { status ->
                                FilterChip(
                                    selected = selectedStatus == status,
                                    onClick = { selectedStatus = status },
                                    label = { Text(status.name) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Notes
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedApplication?.let { application ->
                            viewModel.updateApplicationStatus(
                                application.id,
                                selectedStatus,
                                notes
                            )
                        }
                        showStatusDialog = false
                        selectedApplication = null
                    }
                ) {
                    Text("Update")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showStatusDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ApplicationCard(
    application: Application,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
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
                        text = application.applicantName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = application.applicantEmail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = when (application.status) {
                        ApplicationStatus.PENDING -> Color(0xFFFFF3E0)
                        ApplicationStatus.REVIEWED -> Color(0xFFE3F2FD)
                        ApplicationStatus.SHORTLISTED -> Color(0xFFE8F5E8)
                        ApplicationStatus.REJECTED -> Color(0xFFFFEBEE)
                        ApplicationStatus.ACCEPTED -> Color(0xFFE8F5E8)
                    }
                ) {
                    Text(
                        text = application.status.name,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = when (application.status) {
                            ApplicationStatus.PENDING -> Color(0xFFF57C00)
                            ApplicationStatus.REVIEWED -> Color(0xFF1976D2)
                            ApplicationStatus.SHORTLISTED -> Color(0xFF388E3C)
                            ApplicationStatus.REJECTED -> Color(0xFFD32F2F)
                            ApplicationStatus.ACCEPTED -> Color(0xFF388E3C)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Applied on: ${application.appliedDate}",
                style = MaterialTheme.typography.bodySmall
            )

            if (application.coverLetter.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = application.coverLetter.take(100) + if (application.coverLetter.length > 100) "..." else "",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2
                )
            }
        }
    }
}