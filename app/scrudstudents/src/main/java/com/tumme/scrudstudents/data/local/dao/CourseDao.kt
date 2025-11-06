package com.tumme.scrudstudents.data.local.dao

import androidx.room.*
import com.tumme.scrudstudents.data.local.model.CourseEntity
import com.tumme.scrudstudents.data.local.model.LevelCourse
import kotlinx.coroutines.flow.Flow

/**
 * ════════════════════════════════════════════════════════════════════════════
 * DAO : Course Data Access Object
 * ════════════════════════════════════════════════════════════════════════════
 */
@Dao
interface CourseDao {

    @Query("SELECT * FROM courses ORDER BY name")
    fun getAllCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE idCourse = :id LIMIT 1")
    suspend fun getCourseById(id: Int): CourseEntity?

    @Query("SELECT * FROM courses WHERE level = :level ORDER BY name")
    fun getCoursesByLevel(level: LevelCourse): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE idTeacher = :teacherId ORDER BY name")
    fun getCoursesByTeacher(teacherId: Int): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    @Update
    suspend fun updateCourse(course: CourseEntity)

    @Delete
    suspend fun deleteCourse(course: CourseEntity)
}