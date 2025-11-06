package com.tumme.scrudstudents.ui.teacher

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
import com.tumme.scrudstudents.data.local.model.StudentEntity
import com.tumme.scrudstudents.data.local.model.SubscribeEntity
import com.tumme.scrudstudents.ui.viewmodel.AuthViewModel
import com.tumme.scrudstudents.ui.viewmodel.TeacherViewModel

/**
 * ════════════════════════════════════════════════════════════════════════════
 * ÉCRAN : TeacherStudentListScreen
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Affiche les étudiants inscrits à un cours spécifique.
 * - Sélection d'un cours
 * - Liste des étudiants avec leurs notes
 * ════════════════════════════════════════════════════════════════════════════
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherStudentListScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    teacherViewModel: TeacherViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onNavigateToGradeEntry: (Int, Int) -> Unit = { _, _ -> } // studentId, courseId
) {
    val currentTeacher by authViewModel.currentTeacher.collectAsState()
    val myCourses by teacherViewModel.myCourses.collectAsState()
    val studentsInCourse by teacherViewModel.studentsInCourse.collectAsState()
    val subscriptionsForCourse by teacherViewModel.subscriptionsForCourse.collectAsState()

    var selectedCourse by remember { mutableStateOf<CourseEntity?>(null) }
    var expandedCourse by remember { mutableStateOf(false) }

    // Charger les cours du professeur
    LaunchedEffect(currentTeacher) {
        currentTeacher?.let { teacher ->
            teacherViewModel.loadMyCourses(teacher.idTeacher)
        }
    }

    // Charger les étudiants quand un cours est sélectionné
    LaunchedEffect(selectedCourse) {
        selectedCourse?.let { course ->
            teacherViewModel.loadStudentsForCourse(course.idCourse)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Enrolled Students") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sélection du cours
            Text(
                "Select a course to view students:",
                style = MaterialTheme.typography.titleMedium
            )

            ExposedDropdownMenuBox(
                expanded = expandedCourse,
                onExpandedChange = { expandedCourse = it }
            ) {
                OutlinedTextField(
                    value = selectedCourse?.name ?: "Select a course",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Course") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCourse)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedCourse,
                    onDismissRequest = { expandedCourse = false }
                ) {
                    myCourses.forEach { course ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(course.name)
                                    Text(
                                        "Level: ${course.level.value} | ECTS: ${course.ects}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                selectedCourse = course
                                expandedCourse = false
                            }
                        )
                    }
                }
            }

            Divider()

            // Liste des étudiants
            selectedCourse?.let { course ->
                if (studentsInCourse.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No students enrolled in this course yet",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        "${studentsInCourse.size} student(s) enrolled",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(studentsInCourse) { student ->
                            val subscription = subscriptionsForCourse.find {
                                it.idStudent == student.idStudent
                            }
                            StudentInCourseCard(
                                student = student,
                                subscription = subscription,
                                onEditGrade = {
                                    onNavigateToGradeEntry(student.idStudent, course.idCourse)
                                }
                            )
                        }
                    }
                }
            } ?: Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Please select a course to view students",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StudentInCourseCard(
    student: StudentEntity,
    subscription: SubscribeEntity?,
    onEditGrade: () -> Unit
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
                    text = "${student.firstName} ${student.lastName}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Email: ${student.email}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Level: ${student.level.value}",
                    style = MaterialTheme.typography.bodySmall
                )

                subscription?.grade?.let { grade ->
                    Text(
                        text = "Grade: $grade / 20",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } ?: Text(
                    text = "Grade: Not assigned",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(onClick = onEditGrade) {
                Text("Edit Grade")
            }
        }
    }
}