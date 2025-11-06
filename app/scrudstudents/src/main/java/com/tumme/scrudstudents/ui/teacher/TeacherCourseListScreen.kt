package com.tumme.scrudstudents.ui.teacher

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
import androidx.hilt.navigation.compose.hiltViewModel
import com.tumme.scrudstudents.data.local.model.CourseEntity
import com.tumme.scrudstudents.data.local.model.LevelCourse
import com.tumme.scrudstudents.ui.viewmodel.AuthViewModel
import com.tumme.scrudstudents.ui.viewmodel.TeacherViewModel

/**
 * ════════════════════════════════════════════════════════════════════════════
 * ÉCRAN : TeacherCourseListScreen
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Affiche et gère les cours de l'enseignant :
 * - Liste des cours qu'il enseigne
 * - Formulaire pour créer un nouveau cours
 * - Supprimer un cours (si aucun étudiant inscrit)
 * ════════════════════════════════════════════════════════════════════════════
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherCourseListScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    teacherViewModel: TeacherViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val currentTeacher by authViewModel.currentTeacher.collectAsState()
    val myCourses by teacherViewModel.myCourses.collectAsState()
    val message by teacherViewModel.message.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }

    // Charger les cours du professeur
    LaunchedEffect(currentTeacher) {
        currentTeacher?.let { teacher ->
            teacherViewModel.loadMyCourses(teacher.idTeacher)
        }
    }

    // Afficher les messages
    LaunchedEffect(message) {
        message?.let {
            kotlinx.coroutines.delay(3000)
            teacherViewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Courses") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Course")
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
            if (myCourses.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "No courses yet",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Button(onClick = { showCreateDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Create your first course")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(myCourses) { course ->
                        TeacherCourseCard(
                            course = course,
                            onDelete = {
                                currentTeacher?.let { teacher ->
                                    teacherViewModel.deleteCourse(course.idCourse, teacher.idTeacher)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Dialog pour créer un cours
    if (showCreateDialog) {
        CreateCourseDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, level, ects ->
                currentTeacher?.let { teacher ->
                    teacherViewModel.createCourse(name, level, ects, teacher.idTeacher)
                    showCreateDialog = false
                }
            }
        )
    }
}

@Composable
private fun TeacherCourseCard(
    course: CourseEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = course.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Level: ${course.level.value}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "ECTS: ${course.ects}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateCourseDialog(
    onDismiss: () -> Unit,
    onCreate: (String, LevelCourse, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf(LevelCourse.P1) }
    var ects by remember { mutableStateOf("3") }
    var expandedLevel by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Course") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Course Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                ExposedDropdownMenuBox(
                    expanded = expandedLevel,
                    onExpandedChange = { expandedLevel = it }
                ) {
                    OutlinedTextField(
                        value = selectedLevel.value,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Level") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLevel) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedLevel,
                        onDismissRequest = { expandedLevel = false }
                    ) {
                        LevelCourse.values().forEach { level ->
                            DropdownMenuItem(
                                text = { Text(level.value) },
                                onClick = {
                                    selectedLevel = level
                                    expandedLevel = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = ects,
                    onValueChange = { if (it.all { char -> char.isDigit() }) ects = it },
                    label = { Text("ECTS Credits") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && ects.isNotBlank()) {
                        onCreate(name, selectedLevel, ects.toIntOrNull() ?: 3)
                    }
                },
                enabled = name.isNotBlank() && ects.isNotBlank()
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}