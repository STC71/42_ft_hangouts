package com.ft_hangouts

/*
 * CONSTRUCTOR PROGRAMÁTICO DEL PANEL DE AJUSTES
 *
 * No utiliza un archivo layout XML: crea views, contenedores y el diálogo
 * mediante Kotlin. Cada cambio se guarda con preferencias compartidas y, si hace
 * falta reconstruir la pantalla, el callback de recreación actualiza los colores
 * o el idioma sin perder el estado técnico relevante.
 */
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

    // Los cambios de tema/idioma recrean la Activity y destruyen el diálogo.
    // Esta marca de un solo uso permite volver a mostrarlo tras recrearla.
    var autoReopenSettings = false

    fun checkAndReopenIfNeeded(activity: Activity, onThemeOrLangChanged: () -> Unit) {
        if (autoReopenSettings) {
            // Consumir la marca antes de abrir evita reaperturas repetidas.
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
        val accentColor = SoundManager.getHeaderColor(context)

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
            buttonTintList = android.content.res.ColorStateList.valueOf(accentColor)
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
            buttonTintList = android.content.res.ColorStateList.valueOf(accentColor)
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
            isNight,
            accentColor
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
            isNight,
            accentColor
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

        // Header and Action Button Color Selector
        val colorLabel = TextView(context).apply {
            text = context.getString(R.string.header_color)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(secTextColor)
            setPadding(0, dp(context, 16), 0, dp(context, 8))
        }
        root.addView(colorLabel)

        val colorContainer = createColorContainer(activity) {
            autoReopenSettings = true
            onThemeOrLangChanged()
        }
        root.addView(colorContainer)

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
        val languageContainer = createLanguageContainer(activity, isNight, accentColor) {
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

    private fun createColorContainer(
        activity: Activity,
        onChanged: () -> Unit
    ): View {
        val context = activity
        val colors = listOf(
            context.getString(R.string.color_navy) to 0xFF24364B.toInt(),
            context.getString(R.string.color_blue) to 0xFF1D4ED8.toInt(),
            context.getString(R.string.color_teal) to 0xFF0F766E.toInt(),
            context.getString(R.string.color_green) to 0xFF166534.toInt(),
            context.getString(R.string.color_purple) to 0xFF6B21A8.toInt(),
            context.getString(R.string.color_burgundy) to 0xFF881337.toInt(),
            context.getString(R.string.color_terracotta) to 0xFF9A3412.toInt()
        )

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        for ((label, color) in colors) {
            val selected = SoundManager.getHeaderColor(context) == color

            val baseCircle = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(color)
            }

            val drawable = if (selected) {
                val innerRing = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(0x00000000)
                    setStroke(dp(context, 2), 0xFFE2E8F0.toInt())
                }
                android.graphics.drawable.LayerDrawable(
                    arrayOf(baseCircle, innerRing)
                ).apply {
                    val inset = dp(context, 4)
                    setLayerInset(1, inset, inset, inset, inset)
                }
            } else {
                baseCircle
            }

            val colorButton = TextView(context).apply {
                gravity = Gravity.CENTER
                background = drawable
                contentDescription = label
                isSelected = selected
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    if (SoundManager.getHeaderColor(context) != color) {
                        SoundManager.playClick(context)
                        SoundManager.setHeaderColor(context, color)
                        onChanged()
                    }
                }
            }

            container.addView(
                colorButton,
                LinearLayout.LayoutParams(
                    dp(context, 28),
                    dp(context, 28)
                ).apply {
                    setMargins(
                        dp(context, 3),
                        dp(context, 5),
                        dp(context, 3),
                        dp(context, 5)
                    )
                }
            )
        }

        return container
    }

    private fun createThemeButton(
        context: Context,
        label: String,
        isSelected: Boolean,
        isNight: Boolean,
        accentColor: Int,
        onClick: () -> Unit
    ): Button {
        val bg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(context, 12).toFloat()
            setColor(
                if (isSelected) accentColor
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
        accentColor: Int,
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

        val row1 = createLanguageRow(activity, languages.take(5), isNight, accentColor, onChanged)
        val row2 = createLanguageRow(activity, languages.drop(5), isNight, accentColor, onChanged)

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
        accentColor: Int,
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
                    if (isSelected) accentColor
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
