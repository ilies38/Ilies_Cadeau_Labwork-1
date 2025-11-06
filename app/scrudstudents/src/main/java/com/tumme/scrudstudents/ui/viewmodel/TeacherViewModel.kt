package com.tumme.scrudstudents.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tumme.scrudstudents.data.local.model.CourseEntity
import com.tumme.scrudstudents.data.local.model.LevelCourse
import com.tumme.scrudstudents.data.local.model.StudentEntity
import com.tumme.scrudstudents.data.local.model.SubscribeEntity
import com.tumme.scrudstudents.data.repository.CourseRepository
import com.tumme.scrudstudents.data.repository.StudentRepository
import com.tumme.scrudstudents.data.repository.SubscribeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ════════════════════════════════════════════════════════════════════════════
 * VIEWMODEL : TeacherViewModel
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Gère toutes les fonctionnalités côté enseignant :
 * - Déclarer les cours qu'il enseigne
 * - Voir la liste des étudiants inscrits à ses cours
 * - Entrer/Modifier les notes des étudiants
 * ════════════════════════════════════════════════════════════════════════════
 */
@HiltViewModel
class TeacherViewModel @Inject constructor(
    private val courseRepository: CourseRepository,
    private val studentRepository: StudentRepository,
    private val subscribeRepository: SubscribeRepository
) : ViewModel() {

    // ═══════════════════════════════════════════════════════════════════════
    // STATES
    // ═══════════════════════════════════════════════════════════════════════

    private val _myCourses = MutableStateFlow<List<CourseEntity>>(emptyList())
    val myCourses: StateFlow<List<CourseEntity>> = _myCourses.asStateFlow()

    private val _studentsInCourse = MutableStateFlow<List<StudentEntity>>(emptyList())
    val studentsInCourse: StateFlow<List<StudentEntity>> = _studentsInCourse.asStateFlow()

    private val _subscriptionsForCourse = MutableStateFlow<List<SubscribeEntity>>(emptyList())
    val subscriptionsForCourse: StateFlow<List<SubscribeEntity>> = _subscriptionsForCourse.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // ═══════════════════════════════════════════════════════════════════════
    // FONCTIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Charger tous les cours enseignés par ce professeur
     */
    fun loadMyCourses(teacherId: Int) = viewModelScope.launch {
        try {
            courseRepository.getCoursesByTeacher(teacherId).collect { courses ->
                _myCourses.value = courses
            }
        } catch (e: Exception) {
            _message.value = "Error loading courses: ${e.message}"
        }
    }

    /**
     * Créer un nouveau cours
     */
    fun createCourse(
        name: String,
        level: LevelCourse,
        ects: Int,
        teacherId: Int
    ) = viewModelScope.launch {
        try {
            val course = CourseEntity(
                name = name,
                level = level,
                ects = ects,
                idTeacher = teacherId
            )
            courseRepository.insertCourse(course)
            _message.value = "Course created successfully!"
            loadMyCourses(teacherId)
        } catch (e: Exception) {
            _message.value = "Error creating course: ${e.message}"
        }
    }

    /**
     * Charger les étudiants inscrits à un cours spécifique
     */
    fun loadStudentsForCourse(courseId: Int) = viewModelScope.launch {
        try {
            // Récupérer les inscriptions pour ce cours
            subscribeRepository.getSubscriptionsByCourse(courseId).collect { subscriptions ->
                _subscriptionsForCourse.value = subscriptions

                // Récupérer les infos des étudiants
                val students = mutableListOf<StudentEntity>()
                subscriptions.forEach { sub ->
                    studentRepository.getStudentById(sub.idStudent)?.let { student ->
                        students.add(student)
                    }
                }
                _studentsInCourse.value = students
            }
        } catch (e: Exception) {
            _message.value = "Error loading students: ${e.message}"
        }
    }

    /**
     * Entrer ou modifier la note d'un étudiant pour un cours
     */
    fun enterGrade(studentId: Int, courseId: Int, grade: Double) = viewModelScope.launch {
        try {
            // Valider la note (0-20)
            if (grade < 0 || grade > 20) {
                _message.value = "Grade must be between 0 and 20"
                return@launch
            }

            // Récupérer l'inscription
            val subscription = subscribeRepository.getSubscription(studentId, courseId)

            if (subscription == null) {
                _message.value = "Student not subscribed to this course"
                return@launch
            }

            // Mettre à jour la note
            val updated = subscription.copy(grade = grade)
            subscribeRepository.updateSubscribe(updated)
            _message.value = "Grade saved successfully!"

            // Recharger la liste
            loadStudentsForCourse(courseId)
        } catch (e: Exception) {
            _message.value = "Error saving grade: ${e.message}"
        }
    }

    /**
     * Supprimer un cours (si aucun étudiant inscrit)
     */
    fun deleteCourse(courseId: Int, teacherId: Int) = viewModelScope.launch {
        try {
            // Vérifier si des étudiants sont inscrits
            var hasStudents = false
            subscribeRepository.getSubscriptionsByCourse(courseId).collect { subs ->
                hasStudents = subs.isNotEmpty()
            }

            if (hasStudents) {
                _message.value = "Cannot delete: students are enrolled"
                return@launch
            }

            courseRepository.getCourseById(courseId)?.let { course ->
                courseRepository.deleteCourse(course)
                _message.value = "Course deleted successfully"
                loadMyCourses(teacherId)
            }
        } catch (e: Exception) {
            _message.value = "Error deleting course: ${e.message}"
        }
    }

    /**
     * Effacer le message
     */
    fun clearMessage() {
        _message.value = null
    }
}