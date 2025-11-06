package com.tumme.scrudstudents.data.repository

import com.tumme.scrudstudents.data.local.model.StudentEntity
import com.tumme.scrudstudents.data.local.model.TeacherEntity
import javax.inject.Inject

/**
 * ════════════════════════════════════════════════════════════════════════════
 * REPOSITORY : AuthRepository
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Gère l'authentification des utilisateurs (Students et Teachers).
 *
 * RESPONSABILITÉS :
 * - Login étudiant/enseignant (vérification email + password)
 * - Register étudiant/enseignant (création de compte)
 * - Retourne l'entité complète si succès, null si échec
 * ════════════════════════════════════════════════════════════════════════════
 */
class AuthRepository @Inject constructor(
    private val scrudRepository: SCRUDRepository
) {

    /**
     * ═══════════════════════════════════════════════════════════════════════
     * LOGIN ÉTUDIANT
     * ═══════════════════════════════════════════════════════════════════════
     *
     * Vérifie si un étudiant existe avec cet email et password.
     *
     * @param email Email de l'étudiant
     * @param password Mot de passe (en clair)
     * @return StudentEntity si succès, null si échec
     */
    suspend fun loginStudent(email: String, password: String): StudentEntity? {
        val student = scrudRepository.getStudentByEmail(email)
        return if (student != null && student.password == password) {
            student
        } else {
            null
        }
    }

    /**
     * ═══════════════════════════════════════════════════════════════════════
     * LOGIN ENSEIGNANT
     * ═══════════════════════════════════════════════════════════════════════
     *
     * Vérifie si un enseignant existe avec cet email et password.
     *
     * @param email Email de l'enseignant
     * @param password Mot de passe (en clair)
     * @return TeacherEntity si succès, null si échec
     */
    suspend fun loginTeacher(email: String, password: String): TeacherEntity? {
        val teacher = scrudRepository.getTeacherByEmail(email)
        return if (teacher != null && teacher.password == password) {
            teacher
        } else {
            null
        }
    }

    /**
     * ═══════════════════════════════════════════════════════════════════════
     * REGISTER ÉTUDIANT
     * ═══════════════════════════════════════════════════════════════════════
     *
     * Crée un nouveau compte étudiant.
     *
     * @param student Entité étudiant à créer
     * @return true si succès, false si email existe déjà
     */
    suspend fun registerStudent(student: StudentEntity): Boolean {
        return try {
            // Vérifier si l'email existe déjà
            val existing = scrudRepository.getStudentByEmail(student.email)
            if (existing != null) {
                false // Email déjà utilisé
            } else {
                scrudRepository.insertStudent(student)
                true
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * ═══════════════════════════════════════════════════════════════════════
     * REGISTER ENSEIGNANT
     * ═══════════════════════════════════════════════════════════════════════
     *
     * Crée un nouveau compte enseignant.
     *
     * @param teacher Entité enseignant à créer
     * @return true si succès, false si email existe déjà
     */
    suspend fun registerTeacher(teacher: TeacherEntity): Boolean {
        return try {
            // Vérifier si l'email existe déjà
            val existing = scrudRepository.getTeacherByEmail(teacher.email)
            if (existing != null) {
                false // Email déjà utilisé
            } else {
                scrudRepository.insertTeacher(teacher)
                true
            }
        } catch (e: Exception) {
            false
        }
    }
}
