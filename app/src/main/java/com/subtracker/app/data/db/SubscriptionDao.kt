package com.subtracker.app.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for subscription CRUD operations.
 * Returns Flow for reactive data observation in the UI.
 */
@Dao
interface SubscriptionDao {

    /** Observe all subscriptions ordered by next due date. */
    @Query("SELECT * FROM subscriptions ORDER BY nextDueDate ASC")
    fun getAllSubscriptions(): Flow<List<SubscriptionEntity>>

    /** Get a single subscription by ID. */
    @Query("SELECT * FROM subscriptions WHERE id = :id")
    suspend fun getById(id: Long): SubscriptionEntity?

    /** Get subscriptions due within the given time range (epoch millis). */
    @Query("SELECT * FROM subscriptions WHERE nextDueDate BETWEEN :from AND :to ORDER BY nextDueDate ASC")
    suspend fun getDueBetween(from: Long, to: Long): List<SubscriptionEntity>

    /** Get the count of all subscriptions. */
    @Query("SELECT COUNT(*) FROM subscriptions")
    suspend fun getCount(): Int

    /** Insert a new subscription, returning the generated ID. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SubscriptionEntity): Long

    /** Update an existing subscription. */
    @Update
    suspend fun update(entity: SubscriptionEntity)

    /** Delete a subscription. */
    @Delete
    suspend fun delete(entity: SubscriptionEntity)

    /** Delete a subscription by ID. */
    @Query("DELETE FROM subscriptions WHERE id = :id")
    suspend fun deleteById(id: Long)

    /** Delete all subscriptions. */
    @Query("DELETE FROM subscriptions")
    suspend fun deleteAll()
}
