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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.abc.careerpulse.data.models.Job
import com.abc.careerpulse.presentation.components.JobCard
import com.abc.careerpulse.presentation.components.JobFilterDialog
import com.abc.careerpulse.presentation.navigation.Screen
import com.abc.careerpulse.presentation.viewmodels.JobViewModel
import com.abc.careerpulse.presentation.viewmodels.SearchViewModel
import kotlinx.coroutines.delay

import androidx.compose.foundation.layout.ExperimentalLayoutApi

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    navController: NavController
) {
    val searchViewModel: SearchViewModel = viewModel()
    val jobViewModel: JobViewModel = viewModel()

    val searchResults by searchViewModel.searchResults.collectAsState()
    val searchState by searchViewModel.searchState.collectAsState()
    val currentFilters by searchViewModel.currentFilters.collectAsState()
    val recentJobs by searchViewModel.recentJobs.collectAsState()
    val featuredJobs by searchViewModel.featuredJobs.collectAsState()

    val categories by jobViewModel.categories.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showFilterDialog by remember { mutableStateOf(false) }

    // Debounced search
    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotBlank()) {
            delay(500) // Debounce for 500ms
            searchViewModel.searchJobs(
                currentFilters.copy(query = searchQuery)
            )
        }
    }

    LaunchedEffect(Unit) {
        searchViewModel.loadRecentJobs()
        searchViewModel.loadFeaturedJobs()
        jobViewModel.loadCategories()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search jobs, companies, skills...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            IconButton(
                onClick = { showFilterDialog = true },
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.offset(x = (-4).dp, y = 4.dp)
                ) {
                    if (currentFilters.hasFilters) {
                        Text("1")
                    }
                }
                Icon(Icons.Default.Tune, contentDescription = "Filters")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Filters Display
        if (currentFilters.hasFilters) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Active Filters:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    currentFilters.category?.let { category ->
                        FilterChip(
                            selected = true,
                            onClick = {
                                searchViewModel.searchJobs(
                                    currentFilters.copy(category = null)
                                )
                            },
                            label = {
                                Text("Category: ${category.name}")
                            },
                            trailingIcon = {
                                Icon(Icons.Default.Close, contentDescription = "Remove")
                            }
                        )
                    }

                    currentFilters.jobType?.let { jobType ->
                        FilterChip(
                            selected = true,
                            onClick = {
                                searchViewModel.searchJobs(
                                    currentFilters.copy(jobType = null)
                                )
                            },
                            label = {
                                Text("Type: ${jobType.name.replace("_", " ")}")
                            },
                            trailingIcon = {
                                Icon(Icons.Default.Close, contentDescription = "Remove")
                            }
                        )
                    }

                    if (currentFilters.location.isNotBlank()) {
                        FilterChip(
                            selected = true,
                            onClick = {
                                searchViewModel.searchJobs(
                                    currentFilters.copy(location = "")
                                )
                            },
                            label = {
                                Text("Location: ${currentFilters.location}")
                            },
                            trailingIcon = {
                                Icon(Icons.Default.Close, contentDescription = "Remove")
                            }
                        )
                    }

                    if (currentFilters.minSalary != null) {
                        FilterChip(
                            selected = true,
                            onClick = {
                                searchViewModel.searchJobs(
                                    currentFilters.copy(minSalary = null)
                                )
                            },
                            label = {
                                Text("Min Salary: $${currentFilters.minSalary}")
                            },
                            trailingIcon = {
                                Icon(Icons.Default.Close, contentDescription = "Remove")
                            }
                        )
                    }

                    if (currentFilters.experienceLevel.isNotBlank()) {
                        FilterChip(
                            selected = true,
                            onClick = {
                                searchViewModel.searchJobs(
                                    currentFilters.copy(experienceLevel = "")
                                )
                            },
                            label = {
                                Text("Experience: ${currentFilters.experienceLevel}")
                            },
                            trailingIcon = {
                                Icon(Icons.Default.Close, contentDescription = "Remove")
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Search Results or Default Content
        when {
            searchState is SearchViewModel.SearchState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            searchQuery.isNotBlank() || currentFilters.hasFilters -> {
                // Show search results
                if (searchResults.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = "No results",
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No jobs found",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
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
                        item {
                            Text(
                                text = "Found ${searchResults.size} jobs",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        items(searchResults) { job ->
                            JobCard(
                                job = job,
                                onClick = {
                                    jobViewModel.selectJob(job)
                                    navController.navigate(Screen.JobDetail.route)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            else -> {
                // Show default content (recent and featured jobs)
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Featured Jobs Section
                    if (featuredJobs.isNotEmpty()) {
                        item {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Featured Jobs",
                                        style = MaterialTheme.typography.headlineSmall
                                    )

                                    TextButton(
                                        onClick = {
                                            searchViewModel.searchJobs(
                                                SearchViewModel.SearchFilters()
                                            )
                                        }
                                    ) {
                                        Text("See All")
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(featuredJobs.take(3)) { job ->
                                        JobCard(
                                            job = job,
                                            onClick = {
                                                jobViewModel.selectJob(job)
                                                navController.navigate(Screen.JobDetail.route)
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Recent Jobs Section
                    if (recentJobs.isNotEmpty()) {
                        item {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Recent Jobs",
                                        style = MaterialTheme.typography.headlineSmall
                                    )

                                    TextButton(
                                        onClick = {
                                            searchViewModel.searchJobs(
                                                SearchViewModel.SearchFilters()
                                            )
                                        }
                                    ) {
                                        Text("See All")
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(recentJobs.take(5)) { job ->
                                        JobCard(
                                            job = job,
                                            onClick = {
                                                jobViewModel.selectJob(job)
                                                navController.navigate(Screen.JobDetail.route)
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Filter Dialog - FIXED: Properly handle Double conversion
    if (showFilterDialog) {
        // Create a properly typed lambda that matches JobFilterDialog's expected signature
        val applyFiltersCallback: (Job.JobType?, Job.JobCategory?, String, String) -> Unit =
            { jobType: Job.JobType?, category: Job.JobCategory?, location: String, salary: String ->
                // Convert salary string to Double? for SearchFilters
                val minSalary: Double? = if (salary.isNotBlank()) {
                    salary.toDoubleOrNull()
                } else {
                    null
                }

                // Create new filters based on dialog parameters
                val newFilters = SearchViewModel.SearchFilters(
                    jobType = jobType,
                    category = category,
                    location = location,
                    minSalary = minSalary, // This is now Double?
                    // Note: JobFilterDialog doesn't have experienceLevel filter
                    // Use the existing experienceLevel from currentFilters
                    experienceLevel = currentFilters.experienceLevel,
                    query = currentFilters.query
                )
                searchViewModel.searchJobs(newFilters)
            }

        JobFilterDialog(
            onDismiss = { showFilterDialog = false },
            onApplyFilters = applyFiltersCallback,
            // Pass the correct initial parameters that JobFilterDialog expects
            initialJobType = currentFilters.jobType,
            initialCategory = currentFilters.category,
            initialLocation = currentFilters.location,
            initialSalary = currentFilters.minSalary?.toInt()?.toString() ?: "" // Convert Double to Int for display
        )
    }
}