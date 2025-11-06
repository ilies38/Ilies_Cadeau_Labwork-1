package com.tumme.scrudstudents.ui.student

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
 * ÉCRAN : StudentHomeScreen
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Dashboard principal de l'étudiant avec accès à :
 * - Mes cours (filtrés par niveau)
 * - Mes inscriptions
 * - Mes notes
 * - Ma moyenne finale
 * ════════════════════════════════════════════════════════════════════════════
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentHomeScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    onNavigateToCourses: () -> Unit = {},
    onNavigateToSubscriptions: () -> Unit = {},
    onNavigateToGrades: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val currentStudent by authViewModel.currentStudent.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Welcome, ${currentStudent?.firstName ?: "Student"}")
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
            // Info étudiant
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
                        text = "Student Information",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    currentStudent?.let { student ->
                        Text("Name: ${student.firstName} ${student.lastName}")
                        Text("Email: ${student.email}")
                        Text("Level: ${student.level.value}")
                        Text("Gender: ${student.gender.value}")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Boutons de navigation
            Text(
                text = "Quick Access",
                style = MaterialTheme.typography.headlineSmall
            )

            // Bouton Cours disponibles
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
                                "Available Courses",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "Browse courses for your level",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }

            // Bouton Mes inscriptions
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = onNavigateToSubscriptions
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
                            Icons.Default.Assignment,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                "My Subscriptions",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "Manage course enrollments",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }

            // Bouton Mes notes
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
                                "My Grades",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "View grades and final average",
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