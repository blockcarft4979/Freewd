package com.freewdcmkt.bck.util


import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import com.freewdcmkt.bck.R
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

object SettingsKeys {
    val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    val PURE_BLACK_THEME = booleanPreferencesKey("pure_black_theme")
    val POST_DATE = booleanPreferencesKey("show_precise_time")
    val TITLE_FIELD = booleanPreferencesKey("show_title_field")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LAUNCH_SCREEN = booleanPreferencesKey("show_launch_screen")
}

enum class AppThemeMode(
    val storageValue: String,
    @StringRes val labelRes: Int
) {
    SYSTEM("system", R.string.setting_appearance_system),
    LIGHT("light", R.string.setting_appearance_light),
    DARK("dark", R.string.setting_appearance_dark);

    companion object {
        fun fromStorage(value: String?): AppThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
}

fun Context.themeModeFlow() = dataStore.data.map { prefs ->
    AppThemeMode.fromStorage(prefs[SettingsKeys.THEME_MODE])
}

suspend fun Context.setThemeMode(mode: AppThemeMode) {
    dataStore.edit { prefs ->
        prefs[SettingsKeys.THEME_MODE] = mode.storageValue
    }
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

// 启动图开关，默认开启
fun Context.launchScreenFlow() = dataStore.data.map { prefs ->
    prefs[SettingsKeys.LAUNCH_SCREEN] ?: true
}

suspend fun Context.setLaunchScreen(enabled: Boolean) {
    dataStore.edit { prefs ->
        prefs[SettingsKeys.LAUNCH_SCREEN] = enabled
    }
}
