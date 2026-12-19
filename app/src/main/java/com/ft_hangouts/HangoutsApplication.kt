package com.ft_hangouts

/*
 * PUNTO DE ARRANQUE GLOBAL DE LA APLICACIÓN
 *
 * Android crea una instancia de esta clase antes de iniciar actividades o
 * receptores. Actúa como "panel de control" común al proceso: configura la
 * representación del idioma, los sonidos y el seguimiento de si la app sigue
 * visible o ha pasado a segundo plano.
 *
 * Application.ActivityLifecycleCallbacks permite observar el ciclo de vida de
 * todas las actividades desde un único lugar, como un conserje que cuenta cuántas
 * habitaciones están abiertas sin tener que instalar una alarma en cada puerta.
 */
import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import java.text.DateFormat
import java.util.Date
import java.util.Locale

class HangoutsApplication : Application(), Application.ActivityLifecycleCallbacks {

    private var startedActivities = 0
    private var ignoreNextBackgroundTransition = false

    private val preferences by lazy {
        getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
    }

    override fun attachBaseContext(base: Context) {
        // El idioma se aplica antes de que las Activities resuelvan sus recursos.
        super.attachBaseContext(LocaleHelper.applyLocale(base))
    }

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)
        SoundManager.init(this)
    }

    fun ignoreNextBackgroundTransition() {
        // Se usa al abrir el selector externo de archivos para no registrar esa
        // transición temporal como una salida voluntaria de la aplicación.
        ignoreNextBackgroundTransition = true
    }

    fun clearIgnoredBackgroundTransition() {
        ignoreNextBackgroundTransition = false
    }

    override fun onActivityStarted(activity: Activity) {
        // El contador cubre todas las Activities: solo el paso de cero a una
        // indica que la aplicación vuelve a primer plano.
        if (startedActivities == 0) {
            showLastBackgroundTime()
        }

        startedActivities++
    }

    override fun onActivityStopped(activity: Activity) {
        startedActivities = (startedActivities - 1).coerceAtLeast(0)

        // Una rotación detiene y recrea una Activity, pero no es una salida real.
        if (startedActivities == 0 && !activity.isChangingConfigurations) {
            if (ignoreNextBackgroundTransition) {
                ignoreNextBackgroundTransition = false
            } else {
                preferences.edit()
                    .putLong(KEY_LAST_BACKGROUND, System.currentTimeMillis())
                    .apply()
            }
        }
    }

    private fun showLastBackgroundTime() {
        val timestamp = preferences.getLong(KEY_LAST_BACKGROUND, 0L)

        if (timestamp <= 0L) {
            return
        }

        val langCode = LocaleHelper.getLanguage(this)
        val currentLocale = Locale.forLanguageTag(langCode)

        val formatter = DateFormat.getDateTimeInstance(
            DateFormat.SHORT,
            DateFormat.MEDIUM,
            currentLocale
        )

        val formattedDate = formatter.format(Date(timestamp))

        val localizedContext = LocaleHelper.applyLocale(this)
        val message = localizedContext.getString(
            R.string.last_background_message,
            formattedDate
        )

        Toast.makeText(
            applicationContext,
            message,
            Toast.LENGTH_LONG
        ).show()

        // La marca se consume para que el mismo regreso no vuelva a anunciarse.
        preferences.edit()
            .remove(KEY_LAST_BACKGROUND)
            .apply()
    }

    override fun onActivityCreated(
        activity: Activity,
        savedInstanceState: Bundle?
    ) = Unit

    override fun onActivityResumed(activity: Activity) = Unit

    override fun onActivityPaused(activity: Activity) = Unit

    override fun onActivitySaveInstanceState(
        activity: Activity,
        outState: Bundle
    ) = Unit

    override fun onActivityDestroyed(activity: Activity) = Unit

    companion object {
        private const val PREFERENCES_NAME = "ft_hangouts_lifecycle"
        private const val KEY_LAST_BACKGROUND = "last_background_timestamp"
    }
}
