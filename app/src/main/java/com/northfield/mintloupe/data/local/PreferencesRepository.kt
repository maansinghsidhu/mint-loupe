package com.northfield.mintloupe.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.mintLoupeDataStore: DataStore<Preferences> by preferencesDataStore(name = "mint_loupe_prefs")

data class StudioPreferences(
    val useDynamicColor: Boolean = false,
    val debugProPreview: Boolean = false,
    val selectedSeriesId: String = "morgan_dollar",
    val silverSpotUsd: Double = 31.50,
    val goldSpotUsd: Double = 2650.00,
    val copperSpotUsd: Double = 0.28,
    val lastCloudSyncEpochMs: Long = 0L,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val SELECTED_SERIES_ID = stringPreferencesKey("selected_series_id")
        val SILVER_SPOT = doublePreferencesKey("silver_spot_usd")
        val GOLD_SPOT = doublePreferencesKey("gold_spot_usd")
        val COPPER_SPOT = doublePreferencesKey("copper_spot_usd")
        val LAST_CLOUD_SYNC = longPreferencesKey("last_cloud_sync_epoch_ms")
    }

    val preferencesFlow: Flow<StudioPreferences> = context.mintLoupeDataStore.data.map { prefs ->
        StudioPreferences(
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
            selectedSeriesId = prefs[Keys.SELECTED_SERIES_ID] ?: "morgan_dollar",
            silverSpotUsd = prefs[Keys.SILVER_SPOT] ?: 31.50,
            goldSpotUsd = prefs[Keys.GOLD_SPOT] ?: 2650.00,
            copperSpotUsd = prefs[Keys.COPPER_SPOT] ?: 0.28,
            lastCloudSyncEpochMs = prefs[Keys.LAST_CLOUD_SYNC] ?: 0L,
        )
    }

    suspend fun current(): StudioPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.mintLoupeDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.mintLoupeDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setSelectedSeriesId(seriesId: String) {
        withContext(Dispatchers.IO) {
            context.mintLoupeDataStore.edit { it[Keys.SELECTED_SERIES_ID] = seriesId }
        }
    }

    suspend fun setLastCloudSync(epochMs: Long) {
        withContext(Dispatchers.IO) {
            context.mintLoupeDataStore.edit { it[Keys.LAST_CLOUD_SYNC] = epochMs }
        }
    }
}
