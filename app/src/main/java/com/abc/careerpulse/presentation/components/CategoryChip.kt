package com.abc.careerpulse.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.abc.careerpulse.data.models.Job

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryChip(
    category: Job.JobCategory,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Use string comparison to avoid compilation errors
    val colors = when (category.name) {
        "IT", "TECHNOLOGY" -> Color(0xFF4CAF50) // Green for IT/Technology
        "MARKETING" -> Color(0xFF2196F3) // Blue for Marketing
        "FINANCE" -> Color(0xFFF44336) // Red for Finance
        "HEALTHCARE" -> Color(0xFF9C27B0) // Purple for Healthcare
        "EDUCATION" -> Color(0xFFFF9800) // Orange for Education
        "ENGINEERING" -> Color(0xFF795548) // Brown for Engineering
        "DESIGN" -> Color(0xFFE91E63) // Pink for Design
        "SALES" -> Color(0xFF00BCD4) // Cyan for Sales
        "HUMAN_RESOURCES" -> Color(0xFF009688) // Teal for HR
        else -> Color(0xFF607D8B) // Gray for Other or unknown categories
    }

    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Text(
                text = category.name.replace("_", " "),
                style = MaterialTheme.typography.labelMedium
            )
        },
        modifier = modifier.padding(4.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.copy(alpha = 0.2f),
            selectedLabelColor = colors,
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp)
    )
}