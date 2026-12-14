package com.ft_hangouts

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import java.util.Locale

object LocaleHelper {

    private const val PREFERENCES_NAME = "ft_hangouts_prefs"
    const val KEY_LANGUAGE = "selected_language"

    private const val KEY_SYSTEM_LANGUAGE = "last_system_language"
    private const val DEFAULT_LANGUAGE = "es"

    private val supportedLanguages = setOf(
        "en", "es", "ar", "de", "fr",
        "it", "ja", "ko", "pt", "uk"
    )

    fun getLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(
            PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE)
            ?: DEFAULT_LANGUAGE
    }

    fun setLanguage(context: Context, languageCode: String) {
        val prefs = context.getSharedPreferences(
            PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putString(KEY_LANGUAGE, languageCode)
            .apply()
    }

    private fun getSystemLanguage(): String {
        val configuration = Resources.getSystem().configuration

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val locales = configuration.locales

            for (index in 0 until locales.size()) {
                val language = locales[index].language

                if (language in supportedLanguages) {
                    return language
                }
            }
        } else {
            @Suppress("DEPRECATION")
            val language = configuration.locale.language

            if (language in supportedLanguages) {
                return language
            }
        }

        return DEFAULT_LANGUAGE
    }

    fun applyLocale(context: Context): Context {
        val prefs = context.getSharedPreferences(
            PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )

        val systemLanguage = getSystemLanguage()
        val previousSystemLanguage = prefs.getString(
            KEY_SYSTEM_LANGUAGE,
            null
        )

        val languageCode = when {
            previousSystemLanguage == null -> {
                val savedLanguage = prefs.getString(KEY_LANGUAGE, null)
                    ?.takeIf { it in supportedLanguages }

                val initialLanguage = savedLanguage ?: DEFAULT_LANGUAGE

                prefs.edit()
                    .putString(KEY_LANGUAGE, initialLanguage)
                    .putString(KEY_SYSTEM_LANGUAGE, systemLanguage)
                    .apply()

                initialLanguage
            }

            previousSystemLanguage != systemLanguage -> {
                prefs.edit()
                    .putString(KEY_LANGUAGE, systemLanguage)
                    .putString(KEY_SYSTEM_LANGUAGE, systemLanguage)
                    .apply()

                systemLanguage
            }

            else -> {
                prefs.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE)
                    ?.takeIf { it in supportedLanguages }
                    ?: DEFAULT_LANGUAGE
            }
        }

        val locale = Locale.forLanguageTag(languageCode)
        Locale.setDefault(locale)

        val configuration = Configuration(context.resources.configuration)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocales(LocaleList(locale))
        } else {
            @Suppress("DEPRECATION")
            configuration.locale = locale
        }

        configuration.setLayoutDirection(locale)

        return context.createConfigurationContext(configuration)
    }
}
