package com.tumme.scrudstudents.data.local.dao

import androidx.room.*
import com.tumme.scrudstudents.data.local.model.TeacherEntity
import kotlinx.coroutines.flow.Flow

/**
 * ════════════════════════════════════════════════════════════════════════════
 * DAO : Teacher Data Access Object
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Interface définissant toutes les opérations SQL pour la table teachers.
 * ════════════════════════════════════════════════════════════════════════════
 */
@Dao
interface TeacherDao {

    @Query("SELECT * FROM teachers")
    fun getAllTeachers(): Flow<List<TeacherEntity>>

    @Query("SELECT * FROM teachers WHERE idTeacher = :teacherId")
    suspend fun getTeacherById(teacherId: Int): TeacherEntity?

    @Query("SELECT * FROM teachers WHERE email = :email")
    suspend fun getTeacherByEmail(email: String): TeacherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: TeacherEntity)

    @Update
    suspend fun updateTeacher(teacher: TeacherEntity)

    @Delete
    suspend fun deleteTeacher(teacher: TeacherEntity)
}