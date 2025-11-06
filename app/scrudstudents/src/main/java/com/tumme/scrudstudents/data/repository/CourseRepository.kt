package com.tumme.scrudstudents.data.repository

import com.tumme.scrudstudents.data.local.dao.CourseDao
import com.tumme.scrudstudents.data.local.model.CourseEntity
import com.tumme.scrudstudents.data.local.model.LevelCourse
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ════════════════════════════════════════════════════════════════════════════
 * REPOSITORY : CourseRepository
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Gère l'accès aux données des cours
 * ════════════════════════════════════════════════════════════════════════════
 */
@Singleton
class CourseRepository @Inject constructor(
    private val courseDao: CourseDao
) {
    fun getAllCourses(): Flow<List<CourseEntity>> = courseDao.getAllCourses()

    fun getCoursesByLevel(level: LevelCourse): Flow<List<CourseEntity>> =
        courseDao.getCoursesByLevel(level)

    fun getCoursesByTeacher(teacherId: Int): Flow<List<CourseEntity>> =
        courseDao.getCoursesByTeacher(teacherId)

    suspend fun getCourseById(id: Int): CourseEntity? = courseDao.getCourseById(id)

    suspend fun insertCourse(course: CourseEntity) = courseDao.insertCourse(course)

    suspend fun updateCourse(course: CourseEntity) = courseDao.updateCourse(course)

    suspend fun deleteCourse(course: CourseEntity) = courseDao.deleteCourse(course)
}