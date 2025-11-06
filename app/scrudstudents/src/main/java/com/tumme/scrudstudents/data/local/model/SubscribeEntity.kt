package com.tumme.scrudstudents.data.local.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * ════════════════════════════════════════════════════════════════════════════
 * ENTITY : Subscribe (Inscription)
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Représente l'inscription d'un étudiant à un cours avec sa note.
 *
 * ATTRIBUTS :
 * - idStudent : ID de l'étudiant inscrit
 * - idCourse : ID du cours
 * - grade : Note de l'étudiant (0-20, nullable si pas encore attribuée)
 *
 * CLÉ PRIMAIRE COMPOSÉE :
 * - (idStudent, idCourse) : Un étudiant ne peut s'inscrire qu'une fois à un cours
 *
 * RELATIONS :
 * - ForeignKey vers StudentEntity : Si l'étudiant est supprimé, l'inscription est supprimée
 * - ForeignKey vers CourseEntity : Si le cours est supprimé, l'inscription est supprimée
 *
 * USAGE :
 * - Gérer les inscriptions des étudiants aux cours
 * - Stocker les notes
 * - Calculer la moyenne finale pondérée par ECTS
 * ════════════════════════════════════════════════════════════════════════════
 */
@Entity(
    tableName = "subscribes",
    primaryKeys = ["idStudent", "idCourse"],
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["idStudent"],
            childColumns = ["idStudent"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CourseEntity::class,
            parentColumns = ["idCourse"],
            childColumns = ["idCourse"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("idStudent"),
        Index("idCourse")
    ]
)
data class SubscribeEntity(
    val idStudent: Int,
    val idCourse: Int,
    val grade: Double? = null  // Note sur 20, null si pas encore attribuée
)