package com.tumme.scrudstudents.data.local.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * ════════════════════════════════════════════════════════════════════════════
 * ENTITY : Course (Cours)
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Représente un cours dans le système universitaire.
 *
 * ATTRIBUTS :
 * - idCourse : Identifiant unique auto-généré
 * - name : Nom du cours (ex: "Mathematics", "Computer Science")
 * - ects : Crédits ECTS (coefficient du cours)
 * - level : Niveau du cours (P1, P2, P3, B1, B2, B3, A1, A2, A3, MS, PhD)
 * - idTeacher : ID de l'enseignant qui enseigne ce cours (clé étrangère)
 *
 * RELATIONS :
 * - ForeignKey vers TeacherEntity : Si le prof est supprimé, idTeacher devient null
 *
 * USAGE :
 * - Filtrage des cours par niveau pour les étudiants
 * - Attribution d'un enseignant à un cours
 * - Calcul de la moyenne pondérée (via ects)
 * ════════════════════════════════════════════════════════════════════════════
 */
@Entity(
    tableName = "courses",
    foreignKeys = [
        ForeignKey(
            entity = TeacherEntity::class,
            parentColumns = ["idTeacher"],
            childColumns = ["idTeacher"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class CourseEntity(
    @PrimaryKey(autoGenerate = true)
    val idCourse: Int = 0,

    val name: String,
    val ects: Int,
    val level: LevelCourse,
    val idTeacher: Int
)