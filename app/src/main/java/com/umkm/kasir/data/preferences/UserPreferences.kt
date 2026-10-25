package com.umkm.kasir.data.preferences

import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "kasir_umkm_prefs"
        private const val KEY_ACTIVE_USER_ID = "active_user_id"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_CUSTOM_DB_FOLDER = "custom_db_folder"
        private const val KEY_LAST_ACTIVE_TIMESTAMP = "last_active_timestamp"
        private const val KEY_TAX_ENABLED = "tax_enabled"
        private const val KEY_TAX_PERCENTAGE = "tax_percentage"
    }

    var activeUserId: Long
        get() = prefs.getLong(KEY_ACTIVE_USER_ID, -1L)
        set(value) = prefs.edit().putLong(KEY_ACTIVE_USER_ID, value).apply()

    var isBiometricEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, value).apply()

    var customDbFolder: String
        get() = prefs.getString(KEY_CUSTOM_DB_FOLDER, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CUSTOM_DB_FOLDER, value).apply()

    var lastActiveTimestamp: Long
        get() = prefs.getLong(KEY_LAST_ACTIVE_TIMESTAMP, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_ACTIVE_TIMESTAMP, value).apply()

    var isTaxEnabled: Boolean
        get() = prefs.getBoolean(KEY_TAX_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_TAX_ENABLED, value).apply()

    var taxPercentage: Double
        get() = prefs.getFloat(KEY_TAX_PERCENTAGE, 11.0f).toDouble()
        set(value) = prefs.edit().putFloat(KEY_TAX_PERCENTAGE, value.toFloat()).apply()

    fun clearSession() {
        activeUserId = -1L
        lastActiveTimestamp = 0L
    }
}
