package com.subtracker.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.subtracker.app.data.model.BillingCycle
import com.subtracker.app.data.model.Category
import com.subtracker.app.data.model.Subscription

/**
 * Room entity representing a subscription in the database.
 * Maps to/from the clean Subscription domain model.
 */
@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val cost: Double,
    val currency: String,
    val billingCycle: String, // stored as enum name string
    val category: String,    // stored as enum name string
    val nextDueDate: Long,
    val notes: String,
    val createdAt: Long
) {
    /**
     * Convert entity to domain model.
     */
    fun toDomain(): Subscription = Subscription(
        id = id,
        name = name,
        cost = cost,
        currency = currency,
        billingCycle = try { BillingCycle.valueOf(billingCycle) } catch (_: Exception) { BillingCycle.MONTHLY },
        category = try { Category.valueOf(category) } catch (_: Exception) { Category.OTHER },
        nextDueDate = nextDueDate,
        notes = notes,
        createdAt = createdAt
    )

    companion object {
        /**
         * Convert domain model to entity for persistence.
         */
        fun fromDomain(sub: Subscription): SubscriptionEntity = SubscriptionEntity(
            id = sub.id,
            name = sub.name,
            cost = sub.cost,
            currency = sub.currency,
            billingCycle = sub.billingCycle.name,
            category = sub.category.name,
            nextDueDate = sub.nextDueDate,
            notes = sub.notes,
            createdAt = sub.createdAt
        )
    }
}
