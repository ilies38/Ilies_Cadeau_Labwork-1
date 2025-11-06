package com.tumme.scrudstudents.ui.subscribe

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tumme.scrudstudents.ui.components.TableHeader

data class SubscribeWithDetails(
    val idStudent: Int,
    val idCourse: Int,
    val studentName: String,
    val courseName: String,
    val grade: Double?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscribeListScreen(
    viewModel: SubscribeViewModel = hiltViewModel(),
    onNavigateToForm: () -> Unit = {}
) {
    val subscribes by viewModel.subscribes.collectAsState()
    val students by viewModel.students.collectAsState()
    val courses by viewModel.courses.collectAsState()

    // Combiner les données pour afficher les noms au lieu des ID
    val detailedSubscribes = subscribes.map { sub ->
        val student = students.find { it.idStudent == sub.idStudent }
        val course = courses.find { it.idCourse == sub.idCourse }
        SubscribeWithDetails(
            idStudent = sub.idStudent,
            idCourse = sub.idCourse,
            studentName = student?.let { "${it.firstName} ${it.lastName}" } ?: "Unknown",
            courseName = course?.name ?: "Unknown",
            grade = sub.grade
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Subscriptions") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToForm) {
                Icon(Icons.Default.Add, contentDescription = "Add Subscription")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            TableHeader(
                cells = listOf("Student", "Course", "Grade", "Actions"),
                weights = listOf(0.3f, 0.3f, 0.2f, 0.2f)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(detailedSubscribes) { sub ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(sub.studentName, modifier = Modifier.weight(0.3f))
                        Text(sub.courseName, modifier = Modifier.weight(0.3f))
                        Text(sub.grade?.toString() ?: "N/A", modifier = Modifier.weight(0.2f))
                        IconButton(
                            onClick = {
                                val originalSub = subscribes.find {
                                    it.idStudent == sub.idStudent && it.idCourse == sub.idCourse
                                }
                                originalSub?.let { viewModel.deleteSubscribe(it) }
                            },
                            modifier = Modifier.weight(0.2f)
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}