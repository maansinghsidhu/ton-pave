package com.northfield.tonpave.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.tonpave.domain.ThemeModePreference
import com.northfield.tonpave.domain.UnitSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.tonPaveDataStore: DataStore<Preferences> by preferencesDataStore(name = "tonpave_prefs")

data class AppPreferencesState(
    val unitSystem: UnitSystem = UnitSystem.IMPERIAL,
    val useDynamicColor: Boolean = false,
    val themeMode: ThemeModePreference = ThemeModePreference.SYSTEM,
    val companyName: String = "Northfield Paving & Sealcoat",
    val companyPhone: String = "(555) 234-8910",
    val companyLicense: String = "LIC #PV-44910",
    val proPreviewEnabled: Boolean = false,
    val billingProUnlocked: Boolean = false,
) {
    val isPro: Boolean
        get() = proPreviewEnabled || billingProUnlocked
}

class TonPavePreferences(private val context: Context) {

    private object Keys {
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COMPANY_NAME = stringPreferencesKey("company_name")
        val COMPANY_PHONE = stringPreferencesKey("company_phone")
        val COMPANY_LICENSE = stringPreferencesKey("company_license")
        val PRO_PREVIEW = booleanPreferencesKey("pro_preview")
        val BILLING_PRO = booleanPreferencesKey("billing_pro")
    }

    val preferencesFlow: Flow<AppPreferencesState> = context.tonPaveDataStore.data.map { prefs ->
        AppPreferencesState(
            unitSystem = prefs[Keys.UNIT_SYSTEM]
                ?.let { runCatching { UnitSystem.valueOf(it) }.getOrNull() }
                ?: UnitSystem.IMPERIAL,
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            themeMode = prefs[Keys.THEME_MODE]
                ?.let { runCatching { ThemeModePreference.valueOf(it) }.getOrNull() }
                ?: ThemeModePreference.SYSTEM,
            companyName = prefs[Keys.COMPANY_NAME] ?: "Northfield Paving & Sealcoat",
            companyPhone = prefs[Keys.COMPANY_PHONE] ?: "(555) 234-8910",
            companyLicense = prefs[Keys.COMPANY_LICENSE] ?: "LIC #PV-44910",
            proPreviewEnabled = prefs[Keys.PRO_PREVIEW] ?: false,
            billingProUnlocked = prefs[Keys.BILLING_PRO] ?: false,
        )
    }

    suspend fun snapshot(): AppPreferencesState = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun updateUnitSystem(unitSystem: UnitSystem) {
        withContext(Dispatchers.IO) {
            context.tonPaveDataStore.edit { it[Keys.UNIT_SYSTEM] = unitSystem.name }
        }
    }

    suspend fun updateDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.tonPaveDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun updateThemeMode(mode: ThemeModePreference) {
        withContext(Dispatchers.IO) {
            context.tonPaveDataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    suspend fun updateContractorProfile(name: String, phone: String, license: String) {
        withContext(Dispatchers.IO) {
            context.tonPaveDataStore.edit {
                it[Keys.COMPANY_NAME] = name
                it[Keys.COMPANY_PHONE] = phone
                it[Keys.COMPANY_LICENSE] = license
            }
        }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.tonPaveDataStore.edit { it[Keys.PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setBillingProUnlocked(unlocked: Boolean) {
        withContext(Dispatchers.IO) {
            context.tonPaveDataStore.edit { it[Keys.BILLING_PRO] = unlocked }
        }
    }
}
