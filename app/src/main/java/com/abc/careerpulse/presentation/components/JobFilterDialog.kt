package com.abc.careerpulse.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.abc.careerpulse.data.models.Job
import androidx.compose.foundation.layout.ExperimentalLayoutApi

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JobFilterDialog(
    onDismiss: () -> Unit,
    onApplyFilters: (Job.JobType?, Job.JobCategory?, String, String) -> Unit,
    initialJobType: Job.JobType? = null,
    initialCategory: Job.JobCategory? = null,
    initialLocation: String = "",
    initialSalary: String = ""
) {
    var selectedJobType by remember { mutableStateOf(initialJobType) }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var location by remember { mutableStateOf(initialLocation) }
    var salary by remember { mutableStateOf(initialSalary) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Filter Jobs") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Job Type Filter
                Column {
                    Text(
                        text = "Job Type",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Job.JobType.values().forEach { type ->
                            FilterChip(
                                selected = selectedJobType == type,
                                onClick = {
                                    selectedJobType = if (selectedJobType == type) null else type
                                },
                                label = { Text(type.name.replace("_", " ")) }
                            )
                        }
                    }
                }

                // Category Filter
                Column {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Job.JobCategory.values().forEach { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = {
                                    selectedCategory = if (selectedCategory == category) null else category
                                },
                                label = { Text(category.name.replace("_", " ")) }
                            )
                        }
                    }
                }

                // Location Filter
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    placeholder = { Text("e.g., New York, Remote") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Salary Filter
                OutlinedTextField(
                    value = salary,
                    onValueChange = { newValue ->
                        // Only allow numbers
                        if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                            salary = newValue
                        }
                    },
                    label = { Text("Minimum Salary") },
                    placeholder = { Text("e.g., 50000") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApplyFilters(selectedJobType, selectedCategory, location, salary)
                    onDismiss()
                }
            ) {
                Text("Apply Filters")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}