package com.tumme.scrudstudents.data.repository

import com.tumme.scrudstudents.data.local.dao.CourseDao
import com.tumme.scrudstudents.data.local.dao.StudentDao
import com.tumme.scrudstudents.data.local.dao.SubscribeDao
import com.tumme.scrudstudents.data.local.dao.TeacherDao
import com.tumme.scrudstudents.data.local.model.CourseEntity
import com.tumme.scrudstudents.data.local.model.LevelCourse
import com.tumme.scrudstudents.data.local.model.StudentEntity
import com.tumme.scrudstudents.data.local.model.SubscribeEntity
import com.tumme.scrudstudents.data.local.model.TeacherEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * ════════════════════════════════════════════════════════════════════════════
 * REPOSITORY : SCRUDRepository (ANCIEN SYSTÈME)
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Repository principal qui combine tous les DAOs.
 * Note : Ce repository est conservé pour la compatibilité avec l'ancien code.
 * Les nouveaux écrans utilisent les repositories spécialisés.
 * ════════════════════════════════════════════════════════════════════════════
 */
class SCRUDRepository @Inject constructor(
    private val studentDao: StudentDao,
    private val teacherDao: TeacherDao,
    private val courseDao: CourseDao,
    private val subscribeDao: SubscribeDao
) {
    // ═══════════════════════════════════════════════════════════════════════
    // STUDENT OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    fun getAllStudents(): Flow<List<StudentEntity>> = studentDao.getAllStudents()

    fun getStudentsByLevel(level: LevelCourse): Flow<List<StudentEntity>> =
        studentDao.getStudentsByLevel(level)

    suspend fun getStudentById(id: Int): StudentEntity? = studentDao.getStudentById(id)

    suspend fun getStudentByEmail(email: String): StudentEntity? =
        studentDao.getStudentByEmail(email)

    suspend fun insertStudent(student: StudentEntity) = studentDao.insertStudent(student)

    suspend fun updateStudent(student: StudentEntity) = studentDao.updateStudent(student)

    suspend fun deleteStudent(student: StudentEntity) = studentDao.deleteStudent(student)

    // ═══════════════════════════════════════════════════════════════════════
    // TEACHER OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    fun getAllTeachers(): Flow<List<TeacherEntity>> = teacherDao.getAllTeachers()

    suspend fun getTeacherById(id: Int): TeacherEntity? = teacherDao.getTeacherById(id)

    suspend fun getTeacherByEmail(email: String): TeacherEntity? =
        teacherDao.getTeacherByEmail(email)

    suspend fun insertTeacher(teacher: TeacherEntity) = teacherDao.insertTeacher(teacher)

    suspend fun updateTeacher(teacher: TeacherEntity) = teacherDao.updateTeacher(teacher)

    suspend fun deleteTeacher(teacher: TeacherEntity) = teacherDao.deleteTeacher(teacher)

    // ═══════════════════════════════════════════════════════════════════════
    // COURSE OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    fun getAllCourses(): Flow<List<CourseEntity>> = courseDao.getAllCourses()

    fun getCoursesByLevel(level: LevelCourse): Flow<List<CourseEntity>> =
        courseDao.getCoursesByLevel(level)

    fun getCoursesByTeacher(teacherId: Int): Flow<List<CourseEntity>> =
        courseDao.getCoursesByTeacher(teacherId)

    suspend fun getCourseById(id: Int): CourseEntity? = courseDao.getCourseById(id)

    suspend fun insertCourse(course: CourseEntity) = courseDao.insertCourse(course)

    suspend fun updateCourse(course: CourseEntity) = courseDao.updateCourse(course)

    suspend fun deleteCourse(course: CourseEntity) = courseDao.deleteCourse(course)

    // ═══════════════════════════════════════════════════════════════════════
    // SUBSCRIBE OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════

    fun getAllSubscribes(): Flow<List<SubscribeEntity>> = subscribeDao.getAllSubscribes()

    fun getSubscriptionsByStudent(studentId: Int): Flow<List<SubscribeEntity>> =
        subscribeDao.getSubscriptionsByStudent(studentId)

    fun getSubscriptionsByCourse(courseId: Int): Flow<List<SubscribeEntity>> =
        subscribeDao.getSubscriptionsByCourse(courseId)

    suspend fun getSubscription(studentId: Int, courseId: Int): SubscribeEntity? =
        subscribeDao.getSubscription(studentId, courseId)

    suspend fun insertSubscribe(subscribe: SubscribeEntity) =
        subscribeDao.insertSubscribe(subscribe)

    suspend fun updateSubscribe(subscribe: SubscribeEntity) =
        subscribeDao.updateSubscribe(subscribe)

    suspend fun deleteSubscribe(subscribe: SubscribeEntity) =
        subscribeDao.deleteSubscribe(subscribe)
}