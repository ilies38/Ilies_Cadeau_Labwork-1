package com.tumme.scrudstudents.ui.teacher

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tumme.scrudstudents.ui.viewmodel.AuthViewModel

/**
 * ════════════════════════════════════════════════════════════════════════════
 * ÉCRAN : TeacherHomeScreen
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Dashboard principal de l'enseignant avec accès à :
 * - Mes cours (déclarer/gérer)
 * - Étudiants inscrits
 * - Entrer des notes
 * ════════════════════════════════════════════════════════════════════════════
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherHomeScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    onNavigateToCourses: () -> Unit = {},
    onNavigateToStudents: () -> Unit = {},
    onNavigateToGrades: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val currentTeacher by authViewModel.currentTeacher.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Welcome, Prof. ${currentTeacher?.lastName ?: "Teacher"}")
                },
                actions = {
                    IconButton(onClick = {
                        authViewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Info enseignant
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Teacher Information",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    currentTeacher?.let { teacher ->
                        Text("Name: ${teacher.firstName} ${teacher.lastName}")
                        Text("Email: ${teacher.email}")
                        Text("Specialization: ${teacher.specialization}")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Boutons de navigation
            Text(
                text = "Quick Access",
                style = MaterialTheme.typography.headlineSmall
            )

            // Bouton Mes cours
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = onNavigateToCourses
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Book,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                "My Courses",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "Manage courses you teach",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }

            // Bouton Étudiants inscrits
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = onNavigateToStudents
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.People,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                "Enrolled Students",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "View students by course",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }

            // Bouton Entrer des notes
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = onNavigateToGrades
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Grade,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                "Enter Grades",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "Assign grades to students",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }
        }
    }
}