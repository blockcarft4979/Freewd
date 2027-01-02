package com.freewdcmkt.bck.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.LocaleList
import androidx.annotation.StringRes
import com.freewdcmkt.bck.R
import java.util.Locale

enum class AppLanguage(
    val tag: String,
    @StringRes val labelRes: Int
) {
    SYSTEM("system", R.string.language_follow_system),
    SIMPLIFIED_CHINESE("zh-CN", R.string.language_zh_cn),
    TRADITIONAL_CHINESE("zh-TW", R.string.language_zh_tw),
    ENGLISH("en", R.string.language_en),
    JAPANESE("ja", R.string.language_ja),
    KOREAN("ko", R.string.language_ko);

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag } ?: SYSTEM
    }
}

object AppLanguageManager {
    private const val PREFS_NAME = "app_language"
    private const val KEY_LANGUAGE = "language"

    fun getLanguage(context: Context): AppLanguage {
        val tag = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, AppLanguage.SYSTEM.tag)
        return AppLanguage.fromTag(tag)
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language.tag)
            .apply()
    }

    /**
     * 在 Activity.attachBaseContext 中应用语言设置。
     * 选择“跟随系统”时不覆盖系统语言，只恢复系统默认 Locale。
     */
    fun wrapContext(context: Context): Context {
        val language = getLanguage(context)
        val baseConfiguration = context.resources.configuration

        if (language == AppLanguage.SYSTEM) {
            val systemLocales = baseConfiguration.locales
            if (!systemLocales.isEmpty) {
                Locale.setDefault(systemLocales[0])
                LocaleList.setDefault(systemLocales)
            }
            return context
        }

        val locale = Locale.forLanguageTag(language.tag)
        Locale.setDefault(locale)
        LocaleList.setDefault(LocaleList(locale))

        val configuration = Configuration(baseConfiguration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return context.createConfigurationContext(configuration)
    }
}

fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
