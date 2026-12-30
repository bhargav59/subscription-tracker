package com.subtracker.app.viewmodel

import android.app.Application
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.subtracker.app.data.db.AppDatabase
import com.subtracker.app.data.model.BillingCycle
import com.subtracker.app.data.model.Category
import com.subtracker.app.data.model.Subscription
import com.subtracker.app.data.repository.SubscriptionRepository
import com.subtracker.app.worker.NotificationWorker
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

// DataStore for user preferences
private val Application.dataStore: DataStore<Preferences> by preferencesDataStore("settings")

/**
 * Main ViewModel managing all subscription and settings state.
 * Exposes reactive StateFlows for the Compose UI to observe.
 */
class SubscriptionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SubscriptionRepository
    private val dataStore = application.dataStore

    // ─── Preference Keys ────────────────────────────────
    private object PrefKeys {
        val TIER = stringPreferencesKey("tier")
        val TRIAL_START = longPreferencesKey("trial_start")
        val CURRENCY = stringPreferencesKey("currency")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    // ─── State ──────────────────────────────────────────
    val subscriptions: StateFlow<List<Subscription>>

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = SubscriptionRepository(db.subscriptionDao())

        subscriptions = repository.allSubscriptions
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Load settings from DataStore
        viewModelScope.launch {
            dataStore.data.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        tier = prefs[PrefKeys.TIER] ?: "free",
                        trialStartMillis = prefs[PrefKeys.TRIAL_START] ?: 0L,
                        currency = prefs[PrefKeys.CURRENCY] ?: "USD",
                        notificationsEnabled = prefs[PrefKeys.NOTIFICATIONS_ENABLED] ?: false
                    )
                }
            }
        }
    }

    // ─── Computed Properties ────────────────────────────
    fun isPro(): Boolean {
        val state = _uiState.value
        if (state.tier == "pro") return true
        if (state.trialStartMillis > 0) {
            val daysSinceStart = (System.currentTimeMillis() - state.trialStartMillis) /
                    (1000 * 60 * 60 * 24)
            return daysSinceStart <= 7
        }
        return false
    }

    fun getTrialDaysLeft(): Int {
        val start = _uiState.value.trialStartMillis
        if (start <= 0) return 0
        val daysPassed = (System.currentTimeMillis() - start) / (1000 * 60 * 60 * 24)
        return (7 - daysPassed).toInt().coerceAtLeast(0)
    }

    fun canAddSubscription(currentCount: Int): Boolean {
        return isPro() || currentCount < 3
    }

    fun getMonthlyTotal(subs: List<Subscription>): Double =
        subs.sumOf { it.monthlyCost }

    fun getYearlyTotal(subs: List<Subscription>): Double =
        subs.sumOf { it.yearlyCost }

    fun getUpcoming(subs: List<Subscription>, count: Int = 5): List<Subscription> {
        val now = System.currentTimeMillis()
        return subs
            .filter { it.nextDueDate >= now }
            .sortedBy { it.nextDueDate }
            .take(count)
    }

    // ─── Subscription CRUD ──────────────────────────────
    fun addSubscription(
        name: String,
        cost: Double,
        currency: String,
        billingCycle: BillingCycle,
        category: Category,
        nextDueDate: Long,
        notes: String
    ) {
        viewModelScope.launch {
            repository.insert(
                Subscription(
                    name = name,
                    cost = cost,
                    currency = currency,
                    billingCycle = billingCycle,
                    category = category,
                    nextDueDate = nextDueDate,
                    notes = notes
                )
            )
            showToast("Subscription added!")
        }
    }

    fun updateSubscription(subscription: Subscription) {
        viewModelScope.launch {
            repository.update(subscription)
            showToast("Subscription updated!")
        }
    }

    fun deleteSubscription(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
            showToast("Subscription deleted")
        }
    }

    // ─── Settings ───────────────────────────────────────
    fun updateCurrency(code: String) {
        viewModelScope.launch {
            dataStore.edit { it[PrefKeys.CURRENCY] = code }
        }
    }

    fun startTrial() {
        viewModelScope.launch {
            dataStore.edit { it[PrefKeys.TRIAL_START] = System.currentTimeMillis() }
            showToast("🎉 7-day Pro trial started!")
        }
    }

    fun upgradeToPro() {
        viewModelScope.launch {
            dataStore.edit { it[PrefKeys.TIER] = "pro" }
            showToast("🚀 Upgraded to Pro!")

            // Schedule notification worker for Pro users
            NotificationWorker.schedule(getApplication())
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { it[PrefKeys.NOTIFICATIONS_ENABLED] = enabled }
            if (enabled) {
                NotificationWorker.schedule(getApplication())
            } else {
                NotificationWorker.cancel(getApplication())
            }
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAll()
            dataStore.edit { it.clear() }
            showToast("All data cleared")
        }
    }

    // ─── Toast ──────────────────────────────────────────
    private fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}

/**
 * UI state holder for settings and transient UI state.
 */
data class UiState(
    val tier: String = "free",
    val trialStartMillis: Long = 0L,
    val currency: String = "USD",
    val notificationsEnabled: Boolean = false,
    val toastMessage: String? = null
)
