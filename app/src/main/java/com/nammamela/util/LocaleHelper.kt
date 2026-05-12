package com.nammamela.util

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Helper to change app locale at runtime.
 * Supports: English, Hindi, Kannada, Tamil, Telugu, Malayalam.
 */
object LocaleHelper {

    private const val PREF_LANGUAGE = "pref_language"

    val supportedLanguages = linkedMapOf(
        "en" to "English",
        "hi" to "हिंदी (Hindi)",
        "kn" to "ಕನ್ನಡ (Kannada)",
        "ta" to "தமிழ் (Tamil)",
        "te" to "తెలుగు (Telugu)",
        "ml" to "മലയാളം (Malayalam)"
    )

    fun setLocale(context: Context, languageCode: String) {
        val prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(PREF_LANGUAGE, languageCode).apply()
        updateResources(context, languageCode)
    }

    fun getLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(PREF_LANGUAGE, "en") ?: "en"
    }

    fun applyLocale(context: Context): Context {
        val lang = getLanguage(context)
        return updateResources(context, lang)
    }

    private fun updateResources(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    fun restartActivity(activity: Activity) {
        activity.recreate()
    }
}
