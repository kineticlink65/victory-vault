package com.xevzoxe6.demgeb.data.local

import android.content.Context
import android.content.SharedPreferences

class VaultPreferences(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    var bestExtractionMs: Long
        get() = preferences.getLong(KEY_BEST_EXTRACTION, 0L)
        set(value) {
            preferences.edit().putLong(KEY_BEST_EXTRACTION, value).apply()
        }

    var bestCleanLocks: Int
        get() = preferences.getInt(KEY_BEST_CLEAN_LOCKS, 0)
        set(value) {
            preferences.edit().putInt(KEY_BEST_CLEAN_LOCKS, value).apply()
        }

    var runsCompleted: Int
        get() = preferences.getInt(KEY_RUNS_COMPLETED, 0)
        set(value) {
            preferences.edit().putInt(KEY_RUNS_COMPLETED, value).apply()
        }

    var contactMarkersEnabled: Boolean
        get() = preferences.getBoolean(KEY_CONTACT_MARKERS, true)
        set(value) {
            preferences.edit().putBoolean(KEY_CONTACT_MARKERS, value).apply()
        }

    private companion object {
        const val STORE = "victory_vault_store"
        const val KEY_BEST_EXTRACTION = "best_extraction_ms"
        const val KEY_BEST_CLEAN_LOCKS = "best_clean_locks"
        const val KEY_RUNS_COMPLETED = "runs_completed"
        const val KEY_CONTACT_MARKERS = "contact_markers_enabled"
    }
}
