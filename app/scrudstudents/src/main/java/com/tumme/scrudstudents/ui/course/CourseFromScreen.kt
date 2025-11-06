package com.tumme.scrudstudents.ui.course

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tumme.scrudstudents.data.local.model.CourseEntity
import com.tumme.scrudstudents.data.local.model.LevelCourse

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseFormScreen(
    viewModel: CourseViewModel = hiltViewModel(),
    onSaved: () -> Unit = {}
) {
    var nameCourse by remember { mutableStateOf("") }
    var ectsText by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf(LevelCourse.P1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "New Course",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = nameCourse,
            onValueChange = { nameCourse = it },
            label = { Text("Course Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = ectsText,
            onValueChange = { ectsText = it },
            label = { Text("ECTS Credits") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )
        Spacer(Modifier.height(8.dp))

        Text("Level:", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            LevelCourse.entries.forEach { level ->
                FilterChip(
                    selected = selectedLevel == level,
                    onClick = { selectedLevel = level },
                    label = { Text(level.value) }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val ects = ectsText.toIntOrNull() ?: 3
                val course = CourseEntity(
                    name = nameCourse,
                    ects = ects,
                    level = selectedLevel,
                    idTeacher = 1  // TODO: Get from current teacher
                )
                viewModel.insertCourse(course)
                onSaved()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = nameCourse.isNotBlank() &&
                    ectsText.isNotBlank() &&
                    ectsText.toIntOrNull() != null
        ) {
            Text("Save Course")
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "💡 ECTS must be greater than 0",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}