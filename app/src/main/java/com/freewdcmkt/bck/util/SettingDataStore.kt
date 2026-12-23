package com.freewdcmkt.bck.util


import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

object SettingsKeys {
    val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    val PURE_BLACK_THEME = booleanPreferencesKey("pure_black_theme")
    val POST_DATE = booleanPreferencesKey("show_precise_time")
    val TITLE_FIELD = booleanPreferencesKey("show_title_field")
}

// 读取：默认开启动态取色
fun Context.dynamicColorFlow() = dataStore.data.map { prefs ->
    prefs[SettingsKeys.DYNAMIC_COLOR] ?: true
}

// 写入
suspend fun Context.setDynamicColor(enabled: Boolean) {
    dataStore.edit { prefs ->
        prefs[SettingsKeys.DYNAMIC_COLOR] = enabled
    }
}

fun Context.pureBlackTheme() = dataStore.data.map { prefs ->
    prefs[SettingsKeys.PURE_BLACK_THEME] ?: false
}

suspend fun Context.setPureBlackTheme(enabled: Boolean) {
    dataStore.edit { prefs ->
        prefs[SettingsKeys.PURE_BLACK_THEME] = enabled
    }
}
fun Context.showPreciseDate() = dataStore.data.map { prefs ->
    prefs[SettingsKeys.POST_DATE] ?: false
}

suspend fun Context.setShowPreciseTime(enabled: Boolean) {
    dataStore.edit { prefs ->
        prefs[SettingsKeys.POST_DATE] = enabled
    }
}
fun Context.showTitleField() = dataStore.data.map { prefs ->
    prefs[SettingsKeys.TITLE_FIELD] ?: false
}

suspend fun Context.setShowTitleField(enabled: Boolean) {
    dataStore.edit { prefs ->
        prefs[SettingsKeys.TITLE_FIELD] = enabled
    }
}