package com.tumme.scrudstudents.ui.student

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tumme.scrudstudents.data.local.model.CourseEntity
import com.tumme.scrudstudents.ui.viewmodel.AuthViewModel
import com.tumme.scrudstudents.ui.viewmodel.StudentViewModel

/**
 * ════════════════════════════════════════════════════════════════════════════
 * ÉCRAN : StudentCourseListScreen
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Affiche les cours disponibles pour le niveau de l'étudiant.
 * L'étudiant peut voir :
 * - Nom du cours
 * - Professeur
 * - ECTS (coefficient)
 * - Bouton pour s'inscrire
 * ════════════════════════════════════════════════════════════════════════════
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentCourseListScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    studentViewModel: StudentViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val currentStudent by authViewModel.currentStudent.collectAsState()
    val coursesForLevel by studentViewModel.coursesForLevel.collectAsState()
    val message by studentViewModel.message.collectAsState()

    // Charger les cours du niveau de l'étudiant
    LaunchedEffect(currentStudent) {
        currentStudent?.let { student ->
            studentViewModel.loadCoursesForLevel(student.level)
        }
    }

    // Afficher les messages
    LaunchedEffect(message) {
        message?.let {
            kotlinx.coroutines.delay(3000)
            studentViewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Available Courses - ${currentStudent?.level?.value ?: ""}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Message de feedback
            message?.let { msg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = if (msg.contains("success", ignoreCase = true))
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = msg,
                        modifier = Modifier.padding(16.dp),
                        color = if (msg.contains("success", ignoreCase = true))
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Liste des cours
            if (coursesForLevel.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No courses available for your level")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(coursesForLevel) { course ->
                        CourseCard(
                            course = course,
                            onSubscribe = {
                                currentStudent?.let { student ->
                                    studentViewModel.subscribeToaCourse(
                                        student.idStudent,
                                        course.idCourse
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseCard(
    course: CourseEntity,
    onSubscribe: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = course.name,
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Level: ${course.level.value}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "ECTS: ${course.ects}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Teacher ID: ${course.idTeacher}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onSubscribe,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Subscribe to this course")
            }
        }
    }
}