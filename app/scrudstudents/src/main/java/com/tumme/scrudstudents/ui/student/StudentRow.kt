package com.tumme.scrudstudents.ui.student

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tumme.scrudstudents.data.local.model.StudentEntity

/**
 * ════════════════════════════════════════════════════════════════════════════
 * COMPOSANT : StudentRow
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Affiche une ligne d'étudiant dans la liste.
 * ════════════════════════════════════════════════════════════════════════════
 */
@Composable
fun StudentRow(
    student: StudentEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onView: () -> Unit,
    onShare: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Date of Birth
        Text(
            text = student.dateOfBirth,
            modifier = Modifier.weight(0.25f)
        )

        // Last Name
        Text(
            text = student.lastName,
            modifier = Modifier.weight(0.25f)
        )

        // First Name
        Text(
            text = student.firstName,
            modifier = Modifier.weight(0.25f)
        )

        // Gender
        Text(
            text = student.gender.value,
            modifier = Modifier.weight(0.15f)
        )

        // Actions
        Row(
            modifier = Modifier.weight(0.10f),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = onView) {
                Icon(Icons.Default.Info, contentDescription = "View")
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
            IconButton(onClick = onShare) {
                Icon(Icons.Default.Share, contentDescription = "Share")
            }
        }
    }
    HorizontalDivider()
}