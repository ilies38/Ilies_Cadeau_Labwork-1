package com.tumme.scrudstudents.ui.student

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tumme.scrudstudents.data.local.model.CourseEntity
import com.tumme.scrudstudents.data.local.model.SubscribeEntity
import com.tumme.scrudstudents.ui.viewmodel.AuthViewModel
import com.tumme.scrudstudents.ui.viewmodel.StudentViewModel
import com.tumme.scrudstudents.ui.course.CourseViewModel

/**
 * ════════════════════════════════════════════════════════════════════════════
 * ÉCRAN : StudentSubscribeScreen
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Gère les inscriptions de l'étudiant aux cours.
 * - Affiche les cours auxquels l'étudiant est inscrit
 * - Permet de se désinscrire d'un cours
 * ════════════════════════════════════════════════════════════════════════════
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentSubscribeScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    studentViewModel: StudentViewModel = hiltViewModel(),
    courseViewModel: CourseViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val currentStudent by authViewModel.currentStudent.collectAsState()
    val mySubscriptions by studentViewModel.mySubscriptions.collectAsState()
    val allCourses by courseViewModel.courses.collectAsState()
    val message by studentViewModel.message.collectAsState()

    // Charger les inscriptions de l'étudiant
    LaunchedEffect(currentStudent) {
        currentStudent?.let { student ->
            studentViewModel.loadMySubscriptions(student.idStudent)
        }
    }

    // Afficher les messages
    LaunchedEffect(message) {
        message?.let {
            kotlinx.coroutines.delay(3000)
            studentViewModel.clearMessage()
        }
    }

    // Mapper les inscriptions avec les infos des cours
    val subscriptionsWithCourses = remember(mySubscriptions, allCourses) {
        mySubscriptions.mapNotNull { sub ->
            val course = allCourses.find { it.idCourse == sub.idCourse }
            course?.let { sub to it }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Subscriptions") },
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

            // Liste des inscriptions
            if (subscriptionsWithCourses.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "No subscriptions yet",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            "Go to Available Courses to subscribe",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(subscriptionsWithCourses) { (subscription, course) ->
                        SubscriptionCard(
                            subscription = subscription,
                            course = course,
                            onUnsubscribe = {
                                currentStudent?.let { student ->
                                    studentViewModel.unsubscribeFromCourse(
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
private fun SubscriptionCard(
    subscription: SubscribeEntity,
    course: CourseEntity,
    onUnsubscribe: () -> Unit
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
                    text = "Level: ${course.level.value} | ECTS: ${course.ects}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                subscription.grade?.let { grade ->
                    Text(
                        text = "Grade: $grade / 20",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } ?: Text(
                    text = "Grade: Not yet assigned",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onUnsubscribe) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Unsubscribe",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}