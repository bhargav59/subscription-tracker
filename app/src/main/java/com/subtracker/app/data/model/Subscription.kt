package com.subtracker.app.data.model

/**
 * Domain model for a Subscription.
 * This is the clean model used by the UI layer.
 */
data class Subscription(
    val id: Long = 0,
    val name: String,
    val cost: Double,
    val currency: String = "USD",
    val billingCycle: BillingCycle = BillingCycle.MONTHLY,
    val category: Category = Category.OTHER,
    val nextDueDate: Long, // epoch millis
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Get cost converted to monthly equivalent.
     */
    val monthlyCost: Double
        get() = billingCycle.toMonthly(cost)

    /**
     * Get cost converted to yearly equivalent.
     */
    val yearlyCost: Double
        get() = billingCycle.toYearly(cost)
}
