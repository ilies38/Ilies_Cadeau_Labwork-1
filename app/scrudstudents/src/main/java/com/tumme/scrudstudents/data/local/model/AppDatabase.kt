package com.tumme.scrudstudents.data.local.model

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tumme.scrudstudents.data.local.dao.CourseDao
import com.tumme.scrudstudents.data.local.dao.StudentDao
import com.tumme.scrudstudents.data.local.dao.SubscribeDao
import com.tumme.scrudstudents.data.local.dao.TeacherDao
import com.tumme.scrudstudents.data.local.model.CourseEntity
import com.tumme.scrudstudents.data.local.model.StudentEntity
import com.tumme.scrudstudents.data.local.model.SubscribeEntity
import com.tumme.scrudstudents.data.local.model.TeacherEntity
import com.tumme.scrudstudents.data.local.Converters

/**
 * ════════════════════════════════════════════════════════════════════════════
 * DATABASE : AppDatabase
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Base de données Room pour l'application SCRUD Students.
 *
 * TABLES INCLUSES :
 * - StudentEntity : Étudiants avec authentification
 * - TeacherEntity : Enseignants avec authentification
 * - CourseEntity : Cours avec niveau et professeur assigné
 * - SubscribeEntity : Inscriptions (lien Student-Course avec note)
 *
 * VERSION :
 * - Version 2 : Ajout de StudentEntity et TeacherEntity
 * - exportSchema = false : Pas d'export de schéma (développement)
 *
 * TYPE CONVERTERS :
 * - Converters : Permet de convertir les enums (Gender, LevelCourse) en String
 * ════════════════════════════════════════════════════════════════════════════
 */
@Database(
    entities = [
        StudentEntity::class,
        TeacherEntity::class,
        CourseEntity::class,
        SubscribeEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // DAOs pour accéder aux tables
    abstract fun studentDao(): StudentDao
    abstract fun teacherDao(): TeacherDao
    abstract fun courseDao(): CourseDao
    abstract fun subscribeDao(): SubscribeDao
}
