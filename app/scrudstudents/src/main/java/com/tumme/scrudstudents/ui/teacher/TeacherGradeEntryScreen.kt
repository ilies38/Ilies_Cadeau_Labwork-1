package com.tumme.scrudstudents.ui.teacher

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tumme.scrudstudents.ui.viewmodel.TeacherViewModel

/**
 * ════════════════════════════════════════════════════════════════════════════
 * ÉCRAN : TeacherGradeEntryScreen
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Permet à l'enseignant d'entrer ou modifier la note d'un étudiant.
 * - Validation : Note entre 0 et 20
 * - Sauvegarde dans Subscribe
 * ════════════════════════════════════════════════════════════════════════════
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherGradeEntryScreen(
    studentId: Int,
    courseId: Int,
    teacherViewModel: TeacherViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    var gradeText by remember { mutableStateOf("") }
    val message by teacherViewModel.message.collectAsState()

    // Afficher les messages et retourner en arrière après succès
    LaunchedEffect(message) {
        message?.let { msg ->
            if (msg.contains("success", ignoreCase = true)) {
                kotlinx.coroutines.delay(1500)
                onBack()
            } else {
                kotlinx.coroutines.delay(3000)
                teacherViewModel.clearMessage()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Enter Grade") },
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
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
                        "Enter Grade",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "Student ID: $studentId",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Course ID: $courseId",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            OutlinedTextField(
                value = gradeText,
                onValueChange = {
                    // Accepter seulement les chiffres et le point décimal
                    if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) {
                        gradeText = it
                    }
                },
                label = { Text("Grade (0-20)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                supportingText = {
                    Text("Enter a grade between 0 and 20")
                }
            )

            Button(
                onClick = {
                    val grade = gradeText.toDoubleOrNull()
                    if (grade != null && grade in 0.0..20.0) {
                        teacherViewModel.enterGrade(studentId, courseId, grade)
                    } else {
                        // Message d'erreur sera géré par le ViewModel
                        teacherViewModel.enterGrade(studentId, courseId, -1.0)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = gradeText.isNotBlank()
            ) {
                Text("Save Grade")
            }

            // Message de feedback
            message?.let { msg ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (msg.contains("success", ignoreCase = true))
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.errorContainer
                    )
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

            Spacer(Modifier.weight(1f))

            // Boutons de notes rapides
            Text(
                "Quick Grades:",
                style = MaterialTheme.typography.titleSmall
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf(10, 12, 14, 16, 18, 20).forEach { quickGrade ->
                    OutlinedButton(
                        onClick = { gradeText = quickGrade.toString() }
                    ) {
                        Text(quickGrade.toString())
                    }
                }
            }
        }
    }
}