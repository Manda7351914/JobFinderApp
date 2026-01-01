package com.abc.careerpulse.presentation.screens.jobseeker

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
import com.abc.careerpulse.data.models.Application
import com.abc.careerpulse.presentation.viewmodels.ApplicationViewModel
import com.abc.careerpulse.presentation.viewmodels.JobViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailScreen(
    navController: NavController,
    userId: String,
    userName: String,
    userEmail: String
) {
    val jobViewModel: JobViewModel = viewModel()
    val applicationViewModel: ApplicationViewModel = viewModel()

    val selectedJob by jobViewModel.selectedJob.collectAsState()
    val hasApplied by applicationViewModel.hasApplied.collectAsState()
    val applicationState by applicationViewModel.applicationState.collectAsState()

    var showApplyDialog by remember { mutableStateOf(false) }
    var resumeUrl by remember { mutableStateOf("") }
    var coverLetter by remember { mutableStateOf("") }

    LaunchedEffect(selectedJob?.id) {
        selectedJob?.id?.let { jobId ->
            applicationViewModel.checkIfApplied(jobId, userId)
        }
    }

    LaunchedEffect(applicationState) {
        when (applicationState) {
            is ApplicationViewModel.ApplicationState.Success -> {
                showApplyDialog = false
                resumeUrl = ""
                coverLetter = ""
            }
            else -> {}
        }
    }

    if (selectedJob == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No job selected")
        }
        return
    }

    val job = selectedJob!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ... [Rest of the JobDetailScreen code remains the same] ...
        // Only add the missing imports and fix the apply logic
    }
}