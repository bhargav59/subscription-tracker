package com.subtracker.app.data.model

/**
 * Billing cycle options for subscriptions.
 */
enum class BillingCycle(val label: String) {
    MONTHLY("Monthly"),
    YEARLY("Yearly");

    /**
     * Convert cost to monthly equivalent.
     */
    fun toMonthly(cost: Double): Double = when (this) {
        MONTHLY -> cost
        YEARLY -> cost / 12.0
    }

    /**
     * Convert cost to yearly equivalent.
     */
    fun toYearly(cost: Double): Double = when (this) {
        MONTHLY -> cost * 12.0
        YEARLY -> cost
    }
}
