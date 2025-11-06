package com.tumme.scrudstudents.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tumme.scrudstudents.data.local.model.StudentEntity
import com.tumme.scrudstudents.data.local.model.TeacherEntity
import com.tumme.scrudstudents.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ════════════════════════════════════════════════════════════════════════════
 * VIEWMODEL : AuthViewModel
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Gère l'état d'authentification de l'application.
 *
 * RESPONSABILITÉS :
 * - Login/Register pour Students et Teachers
 * - Gestion de la session utilisateur actuelle
 * - Détermination du rôle (Student/Teacher)
 * - Navigation conditionnelle selon le rôle
 *
 * ÉTATS :
 * - currentStudent : Étudiant connecté (null si non connecté)
 * - currentTeacher : Enseignant connecté (null si non connecté)
 * - authEvents : Événements ponctuels (succès, erreurs)
 * ════════════════════════════════════════════════════════════════════════════
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    // ═══════════════════════════════════════════════════════════════════════
    // ÉTAT : Utilisateur actuel
    // ═══════════════════════════════════════════════════════════════════════

    private val _currentStudent = MutableStateFlow<StudentEntity?>(null)
    val currentStudent: StateFlow<StudentEntity?> = _currentStudent.asStateFlow()

    private val _currentTeacher = MutableStateFlow<TeacherEntity?>(null)
    val currentTeacher: StateFlow<TeacherEntity?> = _currentTeacher.asStateFlow()

    // ═══════════════════════════════════════════════════════════════════════
    // ÉTAT : Événements (messages de succès/erreur)
    // ═══════════════════════════════════════════════════════════════════════

    private val _authEvents = MutableStateFlow<String?>(null)
    val authEvents: StateFlow<String?> = _authEvents.asStateFlow()

    // ═══════════════════════════════════════════════════════════════════════
    // COMPUTED : Rôle de l'utilisateur
    // ═══════════════════════════════════════════════════════════════════════

    val userRole: StateFlow<UserRole> = MutableStateFlow(
        if (_currentStudent.value != null) UserRole.STUDENT
        else if (_currentTeacher.value != null) UserRole.TEACHER
        else UserRole.NONE
    )

    // ═══════════════════════════════════════════════════════════════════════
    // LOGIN STUDENT
    // ═══════════════════════════════════════════════════════════════════════

    fun loginStudent(email: String, password: String) = viewModelScope.launch {
        try {
            if (email.isBlank() || password.isBlank()) {
                _authEvents.value = "Email and password cannot be empty"
                return@launch
            }

            val student = authRepository.loginStudent(email, password)

            if (student != null) {
                _currentStudent.value = student
                _authEvents.value = "Login successful"
            } else {
                _authEvents.value = "Invalid email or password"
            }
        } catch (e: Exception) {
            _authEvents.value = "Error: ${e.message}"
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // LOGIN TEACHER
    // ═══════════════════════════════════════════════════════════════════════

    fun loginTeacher(email: String, password: String) = viewModelScope.launch {
        if (email.isBlank() || password.isBlank()) {
            _authEvents.value = "Email and password cannot be empty"
            return@launch
        }

        val teacher = authRepository.loginTeacher(email, password)
        if (teacher != null) {
            _currentTeacher.value = teacher
            _authEvents.value = "Login successful"
        } else {
            _authEvents.value = "Invalid email or password"
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // REGISTER STUDENT
    // ═══════════════════════════════════════════════════════════════════════

    fun registerStudent(student: StudentEntity) = viewModelScope.launch {
        val success = authRepository.registerStudent(student)
        if (success) {
            _authEvents.value = "Registration successful! Please login."
        } else {
            _authEvents.value = "Email already exists"
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // REGISTER TEACHER
    // ═══════════════════════════════════════════════════════════════════════

    fun registerTeacher(teacher: TeacherEntity) = viewModelScope.launch {
        val success = authRepository.registerTeacher(teacher)
        if (success) {
            _authEvents.value = "Registration successful! Please login."
        } else {
            _authEvents.value = "Email already exists"
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // LOGOUT
    // ═══════════════════════════════════════════════════════════════════════

    fun logout() {
        _currentStudent.value = null
        _currentTeacher.value = null
        _authEvents.value = "Logged out successfully"
    }

    // ═══════════════════════════════════════════════════════════════════════
    // CLEAR EVENTS
    // ═══════════════════════════════════════════════════════════════════════

    fun clearEvents() {
        _authEvents.value = null
    }
}

/**
 * Enum représentant le rôle de l'utilisateur connecté
 */
enum class UserRole {
    NONE,     // Pas connecté
    STUDENT,  // Étudiant
    TEACHER   // Enseignant
}