package com.tumme.scrudstudents.data.local.dao

import androidx.room.*
import com.tumme.scrudstudents.data.local.model.SubscribeEntity
import kotlinx.coroutines.flow.Flow

/**
 * ════════════════════════════════════════════════════════════════════════════
 * DAO : Subscribe Data Access Object
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Interface définissant toutes les opérations SQL pour la table subscribes.
 * ════════════════════════════════════════════════════════════════════════════
 */
@Dao
interface SubscribeDao {

    @Query("SELECT * FROM subscribes")
    fun getAllSubscribes(): Flow<List<SubscribeEntity>>

    @Query("SELECT * FROM subscribes WHERE idStudent = :studentId")
    fun getSubscriptionsByStudent(studentId: Int): Flow<List<SubscribeEntity>>

    @Query("SELECT * FROM subscribes WHERE idCourse = :courseId")
    fun getSubscriptionsByCourse(courseId: Int): Flow<List<SubscribeEntity>>

    @Query("SELECT * FROM subscribes WHERE idStudent = :studentId AND idCourse = :courseId LIMIT 1")
    suspend fun getSubscription(studentId: Int, courseId: Int): SubscribeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscribe(subscribe: SubscribeEntity)

    @Update
    suspend fun updateSubscribe(subscribe: SubscribeEntity)

    @Delete
    suspend fun deleteSubscribe(subscribe: SubscribeEntity)
}