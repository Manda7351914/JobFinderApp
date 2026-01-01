package com.abc.careerpulse.presentation.screens.jobseeker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobListScreen(
    navController: NavController
) {
    val viewModel: JobViewModel = viewModel()
    val jobs by viewModel.jobs.collectAsState()
    val jobState by viewModel.jobState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadAllJobs()
        viewModel.loadCategories()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                viewModel.loadAllJobs(searchQuery = it)
            },
            label = { Text("Search jobs...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Categories Filter
        val categories by viewModel.categories.collectAsState()
        var selectedCategory by remember { mutableStateOf<Job.JobCategory?>(null) }

        Text(
            text = "Categories",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            items(categories) { category ->
                com.abc.careerpulse.presentation.components.CategoryChip(
                    category = category,
                    isSelected = selectedCategory == category,
                    onClick = {
                        selectedCategory = if (selectedCategory == category) null else category
                        viewModel.loadAllJobs(category = selectedCategory, searchQuery = searchQuery)
                    }
                )
            }
        }

        // Job Type Filter
        var selectedJobType by remember { mutableStateOf<Job.JobType?>(null) }

        Text(
            text = "Job Type",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Job.JobType.values().forEach { type ->
                FilterChip(
                    selected = selectedJobType == type,
                    onClick = {
                        selectedJobType = if (selectedJobType == type) null else type
                        viewModel.loadAllJobs(
                            category = selectedCategory,
                            jobType = selectedJobType,
                            searchQuery = searchQuery
                        )
                    },
                    label = { Text(type.name.replace("_", " ")) }
                )
            }
        }

        // Job List
        if (jobState is JobViewModel.JobState.Loading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (jobs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "No jobs",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No jobs found",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Try adjusting your search or filters",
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
                items(jobs) { job ->
                    JobCard(
                        job = job,
                        onClick = {
                            viewModel.selectJob(job)
                            navController.navigate(Screen.JobDetail.route)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (jobState is JobViewModel.JobState.Error) {
            val errorMessage = (jobState as JobViewModel.JobState.Error).message
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}