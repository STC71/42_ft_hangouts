package com.ft_hangouts

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

object SettingsDialogHelper {

    var autoReopenSettings = false

    fun checkAndReopenIfNeeded(activity: Activity, onThemeOrLangChanged: () -> Unit) {
        if (autoReopenSettings) {
            autoReopenSettings = false
            show(activity, onThemeOrLangChanged)
        }
    }

    fun show(activity: Activity, onThemeOrLangChanged: () -> Unit) {
        SoundManager.playSettings(activity)

        val context = activity
        val isNight = SoundManager.getThemeMode(context) == "NIGHT"
        val bgColor = if (isNight) 0xFF1E293B.toInt() else 0xFFFFFFFF.toInt()
        val textColor = if (isNight) 0xFFF8FAFC.toInt() else 0xFF24364B.toInt()
        val secTextColor = if (isNight) 0xFF94A3B8.toInt() else 0xFF667085.toInt()

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 20), dp(context, 16), dp(context, 20), dp(context, 16))
            setBackgroundColor(bgColor)
        }

        val scrollRoot = ScrollView(context).apply {
            isFillViewport = true
            addView(root)
        }

        // Title
        val title = TextView(context).apply {
            text = context.getString(R.string.settings)
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(textColor)
            setPadding(0, 0, 0, dp(context, 16))
        }
        root.addView(title)

        // Single Row for Sound and Vibration Toggles side-by-side
        val togglesRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(context, 8))
        }

        val soundCheck = CheckBox(context).apply {
            text = context.getString(R.string.sound_toggle)
            textSize = 15f
            setTextColor(textColor)
            isChecked = SoundManager.isSoundEnabled(context)
            setOnCheckedChangeListener { _, isChecked ->
                SoundManager.setSoundEnabled(context, isChecked)
                SoundManager.playClick(context)
            }
        }

        val vibCheck = CheckBox(context).apply {
            text = context.getString(R.string.vibration_toggle)
            textSize = 15f
            setTextColor(textColor)
            isChecked = SoundManager.isVibrationEnabled(context)
            setOnCheckedChangeListener { _, isChecked ->
                SoundManager.setVibrationEnabled(context, isChecked)
                SoundManager.playClick(context)
            }
        }

        togglesRow.addView(
            soundCheck,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        togglesRow.addView(
            vibCheck,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        root.addView(togglesRow)

        // Theme Mode Selector Header
        val themeLabel = TextView(context).apply {
            text = context.getString(R.string.theme_mode)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(secTextColor)
            setPadding(0, dp(context, 12), 0, dp(context, 8))
        }
        root.addView(themeLabel)

        // Theme Buttons (Normal vs Night)
        val themeRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val btnNormal = createThemeButton(
            context,
            context.getString(R.string.theme_normal),
            !isNight,
            isNight
        ) {
            if (isNight) {
                SoundManager.setThemeMode(context, "NORMAL")
                SoundManager.playClick(context)
                autoReopenSettings = true
                onThemeOrLangChanged()
            }
        }

        val btnNight = createThemeButton(
            context,
            context.getString(R.string.theme_night),
            isNight,
            isNight
        ) {
            if (!isNight) {
                SoundManager.setThemeMode(context, "NIGHT")
                SoundManager.playClick(context)
                autoReopenSettings = true
                onThemeOrLangChanged()
            }
        }

        themeRow.addView(btnNormal, LinearLayout.LayoutParams(0, dp(context, 36), 1f).apply {
            setMargins(0, 0, dp(context, 6), 0)
        })
        themeRow.addView(btnNight, LinearLayout.LayoutParams(0, dp(context, 36), 1f).apply {
            setMargins(dp(context, 6), 0, 0, 0)
        })
        root.addView(themeRow)

        // Language Selector Header
        val langLabel = TextView(context).apply {
            text = context.getString(R.string.select_language)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(secTextColor)
            setPadding(0, dp(context, 16), 0, dp(context, 8))
        }
        root.addView(langLabel)

        // Language Selector Bar (2 rows of 5 languages)
        val languageContainer = createLanguageContainer(activity, isNight) {
            autoReopenSettings = true
            onThemeOrLangChanged()
        }
        root.addView(languageContainer)

        // Created dialog without redundant bottom Close button (dismisses on touch outside)
        val dialog = AlertDialog.Builder(context)
            .setView(scrollRoot)
            .create()

        dialog.show()
    }

    private fun createThemeButton(
        context: Context,
        label: String,
        isSelected: Boolean,
        isNight: Boolean,
        onClick: () -> Unit
    ): Button {
        val bg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(context, 12).toFloat()
            setColor(
                if (isSelected) (if (isNight) 0xFF3B82F6.toInt() else 0xFF24364B.toInt())
                else (if (isNight) 0xFF0F172A.toInt() else 0xFFF1F5F9.toInt())
            )
        }

        return Button(context).apply {
            text = label
            textSize = 12f
            background = bg
            setTextColor(
                if (isSelected) 0xFFFFFFFF.toInt()
                else (if (isNight) 0xFF94A3B8.toInt() else 0xFF475569.toInt())
            )
            minWidth = 0
            minHeight = 0
            stateListAnimator = null
            setOnClickListener { onClick() }
        }
    }

    private fun createLanguageContainer(
        activity: Activity,
        isNight: Boolean,
        onChanged: () -> Unit
    ): View {
        val context = activity
        val languages = listOf(
            "es" to "🇪🇸 ES",
            "en" to "🇬🇧 EN",
            "pt" to "🇵🇹 PT",
            "fr" to "🇫🇷 FR",
            "de" to "🇩🇪 DE",
            "it" to "🇮🇹 IT",
            "uk" to "🇺🇦 UK",
            "ko" to "🇰🇷 KO",
            "ja" to "🇯🇵 JA",
            "ar" to "🇸🇦 AR"
        )

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 6), dp(context, 6), dp(context, 6), dp(context, 6))
            setBackgroundColor(if (isNight) 0xFF0F172A.toInt() else 0xFFE2E8F0.toInt())
        }

        val row1 = createLanguageRow(activity, languages.take(5), isNight, onChanged)
        val row2 = createLanguageRow(activity, languages.drop(5), isNight, onChanged)

        container.addView(row1)
        container.addView(row2, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, dp(context, 6), 0, 0)
        })

        return container
    }

    private fun createLanguageRow(
        activity: Activity,
        langSubset: List<Pair<String, String>>,
        isNight: Boolean,
        onChanged: () -> Unit
    ): View {
        val context = activity
        val currentLang = LocaleHelper.getLanguage(context)

        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        for ((code, label) in langSubset) {
            val isSelected = code == currentLang

            val buttonDrawable = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(context, 10).toFloat()
                setColor(
                    if (isSelected) (if (isNight) 0xFF3B82F6.toInt() else 0xFF24364B.toInt())
                    else (if (isNight) 0xFF1E293B.toInt() else 0xFFFFFFFF.toInt())
                )
            }

            val btn = Button(context).apply {
                text = label
                textSize = 11f
                background = buttonDrawable
                setPadding(dp(context, 4), dp(context, 4), dp(context, 4), dp(context, 4))
                setTextColor(
                    if (isSelected) 0xFFFFFFFF.toInt()
                    else (if (isNight) 0xFF94A3B8.toInt() else 0xFF24364B.toInt())
                )
                minWidth = 0
                minHeight = 0
                minimumWidth = 0
                minimumHeight = 0
                stateListAnimator = null
                setOnClickListener {
                    SoundManager.playClick(context)
                    if (code != currentLang) {
                        LocaleHelper.setLanguage(context, code)
                        onChanged()
                    }
                }
            }
            val params = LinearLayout.LayoutParams(
                0,
                dp(context, 28),
                1f
            ).apply {
                setMargins(dp(context, 2), 0, dp(context, 2), 0)
            }
            row.addView(btn, params)
        }

        return HorizontalScrollView(context).apply {
            isFillViewport = true
            addView(row)
        }
    }

    private fun dp(context: Context, value: Int): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }
}
