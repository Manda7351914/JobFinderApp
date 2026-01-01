package com.abc.careerpulse.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.abc.careerpulse.data.models.Application
import com.abc.careerpulse.data.models.ApplicationStatus

@OptIn(ExperimentalMaterial3Api::class)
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
                    if (application.jobTitle.isNotEmpty()) {
                        Text(
                            text = application.jobTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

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

                StatusBadge(status = application.status)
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