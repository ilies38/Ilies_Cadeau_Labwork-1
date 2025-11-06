package com.tumme.scrudstudents.ui.student

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tumme.scrudstudents.data.local.model.Gender
import com.tumme.scrudstudents.data.local.model.LevelCourse
import com.tumme.scrudstudents.data.local.model.StudentEntity

/**
 * ════════════════════════════════════════════════════════════════════════════
 * ÉCRAN : StudentFormScreen
 * ════════════════════════════════════════════════════════════════════════════

 * ════════════════════════════════════════════════════════════════════════════
 */
@Composable
fun StudentFormScreen(
    viewModel: StudentListViewModel = hiltViewModel(),
    onSaved: () -> Unit = {}
) {
    var lastName by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var dobText by remember { mutableStateOf("2000-01-01") }
    var gender by remember { mutableStateOf(Gender.Male) }
    var level by remember { mutableStateOf(LevelCourse.P1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Add Student (Admin)",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(16.dp))

        TextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = { Text("Last Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        TextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = { Text("First Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        TextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        TextField(
            value = dobText,
            onValueChange = { dobText = it },
            label = { Text("Date of birth (yyyy-MM-dd)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        // Gender selector
        Text("Gender:")
        Row {
            Gender.values().forEach { g ->
                Button(
                    onClick = { gender = g },
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(g.name)
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        // Level selector
        Text("Level:")
        Row {
            LevelCourse.values().take(6).forEach { lvl ->
                Button(
                    onClick = { level = lvl },
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Text(lvl.value)
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                val student = StudentEntity(
                    firstName = firstName,
                    lastName = lastName,
                    email = email.ifBlank { "student${System.currentTimeMillis()}@test.com" },
                    password = password.ifBlank { "123" },
                    dateOfBirth = dobText,
                    gender = gender,
                    level = level
                )
                viewModel.insertStudent(student)
                onSaved()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Student")
        }
    }
}