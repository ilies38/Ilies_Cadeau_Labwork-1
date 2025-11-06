package com.tumme.scrudstudents.ui.subscribe

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tumme.scrudstudents.data.local.model.SubscribeEntity
import com.tumme.scrudstudents.data.local.model.StudentEntity
import com.tumme.scrudstudents.data.local.model.CourseEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscribeFormScreen(
    viewModel: SubscribeViewModel = hiltViewModel(),
    onSaved: () -> Unit = {}
) {
    val students by viewModel.students.collectAsState()
    val courses by viewModel.courses.collectAsState()

    var selectedStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var selectedCourse by remember { mutableStateOf<CourseEntity?>(null) }
    var scoreText by remember { mutableStateOf("") }

    var expandedStudent by remember { mutableStateOf(false) }
    var expandedCourse by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "New Subscription",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(16.dp))

        // DROPDOWN STUDENT
        ExposedDropdownMenuBox(
            expanded = expandedStudent,
            onExpandedChange = { expandedStudent = it }
        ) {
            OutlinedTextField(
                value = selectedStudent?.let { "${it.firstName} ${it.lastName}" } ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Student") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStudent) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
            )
            ExposedDropdownMenu(
                expanded = expandedStudent,
                onDismissRequest = { expandedStudent = false }
            ) {
                students.forEach { student ->
                    DropdownMenuItem(
                        text = { Text("${student.firstName} ${student.lastName}") },
                        onClick = {
                            selectedStudent = student
                            expandedStudent = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // DROPDOWN COURSE
        ExposedDropdownMenuBox(
            expanded = expandedCourse,
            onExpandedChange = { expandedCourse = it }
        ) {
            OutlinedTextField(
                value = selectedCourse?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Course") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCourse) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
            )
            ExposedDropdownMenu(
                expanded = expandedCourse,
                onDismissRequest = { expandedCourse = false }
            ) {
                courses.forEach { course ->
                    DropdownMenuItem(
                        text = { Text(course.name) },
                        onClick = {
                            selectedCourse = course
                            expandedCourse = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // SCORE INPUT
        OutlinedTextField(
            value = scoreText,
            onValueChange = { scoreText = it },
            label = { Text("Grade (0-20)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val grade = scoreText.toDoubleOrNull()
                val student = selectedStudent
                val course = selectedCourse

                if (student != null && course != null && grade != null) {
                    val subscribe = SubscribeEntity(
                        idStudent = student.idStudent,
                        idCourse = course.idCourse,
                        grade = grade
                    )
                    viewModel.insertSubscribe(subscribe)
                    onSaved()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = selectedStudent != null && selectedCourse != null &&
                    scoreText.isNotBlank() && scoreText.toDoubleOrNull() != null
        ) {
            Text("Save Subscription")
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "💡 Grade must be between 0 and 20",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}