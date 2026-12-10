# 🤖 ANDROID FRAMEWORK & SYSTEM ARCHITECTURE — ft_hangouts

[![Android SDK](https://img.shields.io/badge/Android%20SDK-API%2036%20%7C%20Min%2023-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Telephony API](https://img.shields.io/badge/Android-SmsManager%20%26%20Receivers-00599C?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/reference/android/telephony/SmsManager)
[![i18n Support](https://img.shields.io/badge/i18n-10%20Idiomas%20%C2%B7%20Espa%C3%B1ol%20predeterminado-FF6F00?style=for-the-badge&logo=googletranslate&logoColor=white)](https://developer.android.com/guide/topics/resources/multilingual-support)

Este documento detalla la arquitectura del **Framework de Android**, los servicios del sistema, el motor de internacionalización multilingüe (10 idiomas con **Español predeterminado** y soporte para caracteres no latinos y RTL) y las abstracciones del sistema operativo utilizadas en **`ft_hangouts`**.

---

## 📑 Tabla de Contenidos
- [1. 🎯 Visión General del Framework de Android](#1--visión-general-del-framework-de-android)
- [2. 🌐 Motor de Internacionalización Multilingüe (10 Idiomas)](#2--motor-de-internacionalización-multilingüe-10-idiomas)
  - [2.1 Idiomas Soportados y Configuración Predeterminada](#21-idiomas-soportados-y-configuración-predeterminada)
  - [2.2 Tratamiento de Caracteres No Latinos y Direccionalidad RTL](#22-tratamiento-de-caracteres-no-latinos-y-direccionalidad-rtl)
  - [2.3 Cambio Dinámico de Idioma en Tiempo de Ejecución (`LocaleHelper.kt`)](#23-cambio-dinámico-de-idioma-en-tiempo-de-ejecución-localehelperkt)
- [3. 📱 Sistema de Icono de Aplicación (Logotipo 42 & Mipmap)](#3--sistema-de-icono-de-aplicación-logotipo-42--mipmap)
- [4. 🔄 Navegación y Botones "Volver Atrás" en UI](#4--navegación-y-botones-volver-atrás-en-ui)
- [5. 📲 Subsistema de Telefonía y Mensajería SMS](#5--subsistema-de-telefonía-y-mensajería-sms)
- [6. ⏱️ Monitoreo de Ciclo de Vida y Notificaciones Toast](#6--monitoreo-de-ciclo-de-vida-y-notificaciones-toast)
- [7. 🔗 Enlaces a la Documentación del Proyecto](#7--enlaces-a-la-documentación-del-proyecto)

---

## 1. 🎯 Visión General del Framework de Android

`ft_hangouts` interactúa directamente con los componentes fundamentales del Android Framework:

```mermaid
graph TD
    subgraph Sistema Operativo Android
        SMS_SYS[Servicio Telephony & SMS OS]
        PERM[Android Permissions Engine]
        LOCALE[Android Resources & Locale Engine]
    end

    subgraph Aplicación ft_hangouts
        APP[HangoutsApplication - Lifecycle Tracker]
        LOC[LocaleHelper - Controlador 10 Idiomas / Default es]
        MA[MainActivity - Lista & Selector Idiomas]
        CA[ConversationActivity - Chat & Botón Volver]
        REC[SmsReceiver - Interceptor Asíncrono]
    end

    SMS_SYS --> REC
    PERM --> MA
    PERM --> CA
    LOCALE --> LOC
    LOC --> MA
    LOC --> CA
    APP --> LOC
```

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 2. 🌐 Motor de Internacionalización Multilingüe (10 Idiomas)

### 2.1 Idiomas Soportados y Configuración Predeterminada

`ft_hangouts` incluye soporte nativo completo para **10 idiomas**. 

> 📌 **Aclaración sobre el Idioma Predeterminado**:
> - **`Español (es)`** es el **idioma predeterminado oficial de la aplicación** seleccionado por `LocaleHelper.kt` al iniciar la app sin preferencias guardadas.
> - La carpeta `res/values/strings.xml` actúa como el recurso base de respaldo (*fallback*) exigido por el sistema Android.

| Banderas | Código | Idioma | Rol / Alfabeto | Carpeta de Recursos |
| :---: | :---: | :--- | :--- | :--- |
| 🇪🇸 | `es` | **Español** | **Predeterminado de la App** (Latino) | `res/values-es/strings.xml` |
| 🇬🇧 | `en` | English | Base Fallback Android (Latino) | `res/values/strings.xml` |
| 🇵🇹 | `pt` | Português | Latino | `res/values-pt/strings.xml` |
| 🇫🇷 | `fr` | Français | Latino | `res/values-fr/strings.xml` |
| 🇩🇪 | `de` | Deutsch | Latino | `res/values-de/strings.xml` |
| 🇮🇹 | `it` | Italiano | Latino | `res/values-it/strings.xml` |
| 🇺🇦 | `uk` | Українська | Cirílico (Non-Latin) | `res/values-uk/strings.xml` |
| 🇰🇷 | `ko` | 한국어 | Hangul (Non-Latin) | `res/values-ko/strings.xml` |
| 🇯🇵 | `ja` | 日本語 | Kanji / Kana (Non-Latin) | `res/values-ja/strings.xml` |
| 🇸🇦 | `ar` | العربية | Árabe (Non-Latin & RTL) | `res/values-ar/strings.xml` |

---

### 2.2 Tratamiento de Caracteres No Latinos y Direccionalidad RTL

1. **Codificación UTF-8 Multibyte**: Todos los archivos XML de cadenas están codificados en UTF-8 estricto para renderizar glifos cirílicos, asiáticos e ideogramas sin corrupción (*mojibake*).
2. **Soporte para Lenguajes RTL (Right-To-Left)**: Al seleccionar Árabe (`ar`), el motor `LocaleHelper` activa `configuration.setLayoutDirection(locale)`, provocando que Android adapte la alineación de componentes automáticamente de derecha a izquierda.

---

### 2.3 Cambio Dinámico de Idioma en Tiempo de Ejecución (`LocaleHelper.kt`)

`LocaleHelper` administra la configuración de `LocaleList` y `Configuration`:

```kotlin
fun applyLocale(context: Context): Context {
    val languageCode = getLanguage(context) // Por defecto "es"
    val locale = Locale(languageCode)
    Locale.setDefault(locale)

    val resources = context.resources
    val configuration = Configuration(resources.configuration)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        configuration.setLocales(LocaleList(locale))
    } else {
        @Suppress("DEPRECATION")
        configuration.locale = locale
    }

    configuration.setLayoutDirection(locale)
    return context.createConfigurationContext(configuration)
}
```

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 3. 📱 Sistema de Icono de Aplicación (Logotipo 42 & Mipmap)

Tal como exigen el *subject* de 42 (páginas 4 y 6) y la hoja de evaluación oficial (página 3), el icono del lanzador representa el **logotipo oficial de 42**, generado a partir de la imagen en alta resolución `imgs/app-icon-for-android.jpg`.

Para garantizar la máxima nitidez en todas las densidades de pantalla, el icono se procesa en los cubos de densidad PNG `mipmap-*`:

| Cubo Mipmap | Densidad (DPI) | Dimensión | Archivos PNG Generados |
| :--- | :--- | :--- | :--- |
| `mipmap-mdpi` | ~160 dpi | 48x48 px | `ic_launcher.png`, `ic_launcher_round.png` |
| `mipmap-hdpi` | ~240 dpi | 72x72 px | `ic_launcher.png`, `ic_launcher_round.png` |
| `mipmap-xhdpi` | ~320 dpi | 96x96 px | `ic_launcher.png`, `ic_launcher_round.png` |
| `mipmap-xxhdpi` | ~480 dpi | 144x144 px | `ic_launcher.png`, `ic_launcher_round.png` |
| `mipmap-xxxhdpi` | ~640 dpi | 192x192 px | `ic_launcher.png`, `ic_launcher_round.png` |

En `AndroidManifest.xml`:
```xml
<application
    android:icon="@mipmap/ic_launcher"
    android:roundIcon="@mipmap/ic_launcher_round"
    ...>
```

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 4. 🔄 Navegación y Botones "Volver Atrás" en UI

Para mejorar la usabilidad, `ConversationActivity` incluye una barra superior con un **botón explícito para volver atrás** (`← Volver` / `getString(R.string.back_button)`):

```kotlin
val backButton = Button(this).apply {
    text = getString(R.string.back_button)
    textSize = 14f
    setTextColor(0xFFFFFFFF.toInt())
    setBackgroundColor(0x33FFFFFF.toInt())
    setOnClickListener { finish() }
}
```

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 5. 📲 Subsistema de Telefonía y Mensajería SMS

- **`SmsManager.getDefault()`**: Envía mensajes de texto en formato PDU estándar de telefonía móvil.
- **`PendingIntent.getBroadcast(...)`**: Vincula un intent en espera enviado a `SmsSentReceiver` para confirmar si la antena transmitió el SMS correctamente (`RESULT_OK`).

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 6. ⏱️ Monitoreo de Ciclo de Vida y Notificaciones Toast

`HangoutsApplication` intercepta `onActivityStarted` y `onActivityStopped`. Mide el tiempo de inactividad utilizando `SharedPreferences` e imprime un aviso flotante (`Toast`) localizado en el idioma activo al reanudar la aplicación.

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 7. 🔗 Enlaces a la Documentación del Proyecto

- 📖 [**README.md**](./README.md) — Visión general y arquitectura global.
- 🚀 [**HOW_TO_RUN.md**](./HOW_TO_RUN.md) — Instrucciones paso a paso para ejecutar e instalar.
- 💡 [**Kotlin.md**](./Kotlin.md) — Guía profunda de sintaxis y patrones en Kotlin 2.3.20.
- 🗄️ [**SQLite.md**](./SQLite.md) — Manual accesible de la base de datos de la aplicación.

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)
