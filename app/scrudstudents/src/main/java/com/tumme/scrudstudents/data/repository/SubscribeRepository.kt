package com.tumme.scrudstudents.data.repository

import com.tumme.scrudstudents.data.local.dao.SubscribeDao
import com.tumme.scrudstudents.data.local.model.SubscribeEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ════════════════════════════════════════════════════════════════════════════
 * REPOSITORY : SubscribeRepository
 * ════════════════════════════════════════════════════════════════════════════
 *
 * Gère l'accès aux données des inscriptions (Subscribe)
 * ════════════════════════════════════════════════════════════════════════════
 */
@Singleton
class SubscribeRepository @Inject constructor(
    private val subscribeDao: SubscribeDao
) {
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