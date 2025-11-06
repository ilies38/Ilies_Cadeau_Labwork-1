package com.tumme.scrudstudents.data.local

import androidx.room.TypeConverter
import com.tumme.scrudstudents.data.local.model.Gender
import com.tumme.scrudstudents.data.local.model.LevelCourse

/**
 * ════════════════════════════════════════════════════════════════════════════
 * TYPE CONVERTERS pour Room
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Permet à Room de stocker des types personnalisés (enums) dans SQLite.
 * SQLite ne supporte que les types primitifs, donc on convertit :
 * - Gender → String (pour stockage)
 * - String → Gender (pour lecture)
 * - LevelCourse → String (pour stockage)
 * - String → LevelCourse (pour lecture)
 * ════════════════════════════════════════════════════════════════════════════
 */
class Converters {

    // ═══════════════════════════════════════════════════════════════════════
    // GENDER CONVERTERS
    // ═══════════════════════════════════════════════════════════════════════

    @TypeConverter
    fun fromGender(value: String?): Gender? = value?.let { Gender.from(it) }

    @TypeConverter
    fun genderToString(gender: Gender?): String? = gender?.value

    // ═══════════════════════════════════════════════════════════════════════
    // LEVELCOURSE CONVERTERS
    // ═══════════════════════════════════════════════════════════════════════

    @TypeConverter
    fun fromLevel(value: String?): LevelCourse? = value?.let { LevelCourse.from(it) }

    @TypeConverter
    fun levelToString(level: LevelCourse?): String? = level?.value
}