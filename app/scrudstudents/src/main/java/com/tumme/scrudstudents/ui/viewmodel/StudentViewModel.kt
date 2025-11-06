package com.tumme.scrudstudents.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tumme.scrudstudents.data.local.model.CourseEntity
import com.tumme.scrudstudents.data.local.model.LevelCourse
import com.tumme.scrudstudents.data.local.model.StudentEntity
import com.tumme.scrudstudents.data.local.model.SubscribeEntity
import com.tumme.scrudstudents.data.repository.CourseRepository
import com.tumme.scrudstudents.data.repository.SubscribeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ════════════════════════════════════════════════════════════════════════════
 * VIEWMODEL : StudentViewModel
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Gère toutes les fonctionnalités côté étudiant :
 * - Voir les cours de son niveau
 * - S'inscrire aux cours
 * - Voir ses notes
 * - Calculer sa moyenne finale pondérée par ECTS
 * ════════════════════════════════════════════════════════════════════════════
 */
@HiltViewModel
class StudentViewModel @Inject constructor(
    private val courseRepository: CourseRepository,
    private val subscribeRepository: SubscribeRepository
) : ViewModel() {

    // ═══════════════════════════════════════════════════════════════════════
    // STATES
    // ═══════════════════════════════════════════════════════════════════════

    private val _coursesForLevel = MutableStateFlow<List<CourseEntity>>(emptyList())
    val coursesForLevel: StateFlow<List<CourseEntity>> = _coursesForLevel.asStateFlow()

    private val _mySubscriptions = MutableStateFlow<List<SubscribeEntity>>(emptyList())
    val mySubscriptions: StateFlow<List<SubscribeEntity>> = _mySubscriptions.asStateFlow()

    private val _myGrades = MutableStateFlow<Map<CourseEntity, Double?>>(emptyMap())
    val myGrades: StateFlow<Map<CourseEntity, Double?>> = _myGrades.asStateFlow()

    private val _finalGrade = MutableStateFlow<Double?>(null)
    val finalGrade: StateFlow<Double?> = _finalGrade.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // ═══════════════════════════════════════════════════════════════════════
    // FONCTIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Charger les cours correspondant au niveau de l'étudiant
     */
    fun loadCoursesForLevel(level: LevelCourse) = viewModelScope.launch {
        try {
            courseRepository.getCoursesByLevel(level).collect { courses ->
                _coursesForLevel.value = courses
            }
        } catch (e: Exception) {
            _message.value = "Error loading courses: ${e.message}"
        }
    }

    /**
     * Charger les inscriptions de l'étudiant
     */
    fun loadMySubscriptions(studentId: Int) = viewModelScope.launch {
        try {
            subscribeRepository.getSubscriptionsByStudent(studentId).collect { subs ->
                _mySubscriptions.value = subs
                loadGradesForSubscriptions(subs)
            }
        } catch (e: Exception) {
            _message.value = "Error loading subscriptions: ${e.message}"
        }
    }

    /**
     * Charger les notes avec les informations des cours
     */
    private fun loadGradesForSubscriptions(subscriptions: List<SubscribeEntity>) = viewModelScope.launch {
        try {
            val gradesMap = mutableMapOf<CourseEntity, Double?>()
            subscriptions.forEach { sub ->
                courseRepository.getCourseById(sub.idCourse)?.let { course ->
                    gradesMap[course] = sub.grade
                }
            }
            _myGrades.value = gradesMap
            calculateFinalGrade(subscriptions)
        } catch (e: Exception) {
            _message.value = "Error loading grades: ${e.message}"
        }
    }

    /**
     * S'inscrire à un cours
     */
    fun subscribeToaCourse(studentId: Int, courseId: Int) = viewModelScope.launch {
        try {
            // Vérifier si déjà inscrit
            val existing = subscribeRepository.getSubscription(studentId, courseId)
            if (existing != null) {
                _message.value = "Already subscribed to this course"
                return@launch
            }

            // Créer l'inscription
            val subscribe = SubscribeEntity(
                idStudent = studentId,
                idCourse = courseId,
                grade = null
            )
            subscribeRepository.insertSubscribe(subscribe)
            _message.value = "Successfully subscribed!"

            // Recharger les inscriptions
            loadMySubscriptions(studentId)
        } catch (e: Exception) {
            _message.value = "Error subscribing: ${e.message}"
        }
    }

    /**
     * Se désinscrire d'un cours
     */
    fun unsubscribeFromCourse(studentId: Int, courseId: Int) = viewModelScope.launch {
        try {
            subscribeRepository.getSubscription(studentId, courseId)?.let { sub ->
                subscribeRepository.deleteSubscribe(sub)
                _message.value = "Unsubscribed successfully"
                loadMySubscriptions(studentId)
            }
        } catch (e: Exception) {
            _message.value = "Error unsubscribing: ${e.message}"
        }
    }

    /**
     * ════════════════════════════════════════════════════════════════════════
     * CALCUL DE LA MOYENNE FINALE PONDÉRÉE PAR ECTS
     * ════════════════════════════════════════════════════════════════════════
     *
     * Formule : Moyenne = Σ(Note × ECTS) / Σ(ECTS)
     *
     * Exemple :
     * - Cours A : Note 15/20, ECTS 3 → 15 × 3 = 45
     * - Cours B : Note 12/20, ECTS 5 → 12 × 5 = 60
     * Total : (45 + 60) / (3 + 5) = 105 / 8 = 13.125
     */
    private fun calculateFinalGrade(subscriptions: List<SubscribeEntity>) = viewModelScope.launch {
        try {
            var totalPoints = 0.0
            var totalEcts = 0
            var hasAllGrades = true

            subscriptions.forEach { sub ->
                val course = courseRepository.getCourseById(sub.idCourse)
                if (course != null) {
                    if (sub.grade != null) {
                        totalPoints += sub.grade!! * course.ects
                        totalEcts += course.ects
                    } else {
                        hasAllGrades = false
                    }
                }
            }

            _finalGrade.value = if (totalEcts > 0 && hasAllGrades) {
                totalPoints / totalEcts
            } else {
                null // Pas toutes les notes encore
            }
        } catch (e: Exception) {
            _message.value = "Error calculating final grade: ${e.message}"
        }
    }

    /**
     * Effacer le message
     */
    fun clearMessage() {
        _message.value = null
    }
}