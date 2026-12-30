package com.subtracker.app.data.repository

import com.subtracker.app.data.db.SubscriptionDao
import com.subtracker.app.data.db.SubscriptionEntity
import com.subtracker.app.data.model.Subscription
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository layer bridging the Room DAO and the domain model.
 * All database operations are suspend functions running on IO dispatcher.
 */
class SubscriptionRepository(private val dao: SubscriptionDao) {

    /** Observe all subscriptions as domain models. */
    val allSubscriptions: Flow<List<Subscription>> =
        dao.getAllSubscriptions().map { entities ->
            entities.map { it.toDomain() }
        }

    /** Get a single subscription by ID. */
    suspend fun getById(id: Long): Subscription? =
        dao.getById(id)?.toDomain()

    /** Get subscriptions due between two dates (epoch millis). */
    suspend fun getDueBetween(from: Long, to: Long): List<Subscription> =
        dao.getDueBetween(from, to).map { it.toDomain() }

    /** Get count of all subscriptions (for free tier limit check). */
    suspend fun getCount(): Int = dao.getCount()

    /** Insert a new subscription, returns the generated ID. */
    suspend fun insert(subscription: Subscription): Long =
        dao.insert(SubscriptionEntity.fromDomain(subscription))

    /** Update an existing subscription. */
    suspend fun update(subscription: Subscription) =
        dao.update(SubscriptionEntity.fromDomain(subscription))

    /** Delete a subscription by ID. */
    suspend fun deleteById(id: Long) = dao.deleteById(id)

    /** Delete all subscriptions. */
    suspend fun deleteAll() = dao.deleteAll()
}
