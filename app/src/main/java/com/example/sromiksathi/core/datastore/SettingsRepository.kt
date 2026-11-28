package com.example.sromiksathi.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.sromiksathi.core.localization.AppLanguage
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sromik_sathi_prefs")

data class AppSettings(
    val language: AppLanguage = AppLanguage.BN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dailyOtReminderEnabled: Boolean = false,
    val salaryReminderEnabled: Boolean = true,
    val shopDueReminderEnabled: Boolean = true,
    val loanDueReminderEnabled: Boolean = true,
    val showAmountsOnLockScreen: Boolean = false,
    val appLockPinHash: String = ""
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DAILY_OT_REMINDER = booleanPreferencesKey("daily_ot_reminder")
        val SALARY_REMINDER = booleanPreferencesKey("salary_reminder")
        val SHOP_DUE_REMINDER = booleanPreferencesKey("shop_due_reminder")
        val LOAN_DUE_REMINDER = booleanPreferencesKey("loan_due_reminder")
        val SHOW_AMOUNTS_LOCK_SCREEN = booleanPreferencesKey("show_amounts_lock_screen")
        val APP_LOCK_PIN_HASH = stringPreferencesKey("app_lock_pin_hash")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val lang = AppLanguage.entries.firstOrNull { it.name == prefs[Keys.LANGUAGE] } ?: AppLanguage.BN
        val theme = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] } ?: ThemeMode.SYSTEM
        AppSettings(
            language = lang,
            themeMode = theme,
            dailyOtReminderEnabled = prefs[Keys.DAILY_OT_REMINDER] ?: false,
            salaryReminderEnabled = prefs[Keys.SALARY_REMINDER] ?: true,
            shopDueReminderEnabled = prefs[Keys.SHOP_DUE_REMINDER] ?: true,
            loanDueReminderEnabled = prefs[Keys.LOAN_DUE_REMINDER] ?: true,
            showAmountsOnLockScreen = prefs[Keys.SHOW_AMOUNTS_LOCK_SCREEN] ?: false,
            appLockPinHash = prefs[Keys.APP_LOCK_PIN_HASH] ?: ""
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateReminderSettings(
        dailyOt: Boolean,
        salary: Boolean,
        shopDue: Boolean,
        loanDue: Boolean,
        showAmountsOnLockScreen: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_OT_REMINDER] = dailyOt
            prefs[Keys.SALARY_REMINDER] = salary
            prefs[Keys.SHOP_DUE_REMINDER] = shopDue
            prefs[Keys.LOAN_DUE_REMINDER] = loanDue
            prefs[Keys.SHOW_AMOUNTS_LOCK_SCREEN] = showAmountsOnLockScreen
        }
    }

    suspend fun setAppLockPin(pin: String) {
        val trimmed = pin.trim()
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_PIN_HASH] = if (trimmed.isEmpty()) "" else hashPin(trimmed)
        }
    }

    companion object {
        private const val PIN_SALT = "sromik_sathi_pin_v1:"

        fun hashPin(pin: String): String {
            val bytes = java.security.MessageDigest.getInstance("SHA-256")
                .digest((PIN_SALT + pin.trim()).toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }

        fun verifyPin(pin: String, storedHash: String): Boolean {
            if (storedHash.isBlank() || pin.isBlank()) return false
            return hashPin(pin) == storedHash
        }
    }
}
