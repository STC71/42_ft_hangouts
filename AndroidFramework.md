# 🤖 ANDROID FRAMEWORK & SYSTEM ARCHITECTURE — ft_hangouts

[![Android SDK](https://img.shields.io/badge/Android%20SDK-API%2036%20%7C%20Min%2023-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![SoundPool API](https://img.shields.io/badge/Audio-SoundPool%20FX-FF4081?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/reference/android/media/SoundPool)
[![Telephony API](https://img.shields.io/badge/Android-SmsManager%20%26%20Receivers-00599C?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/reference/android/telephony/SmsManager)
[![i18n Support](https://img.shields.io/badge/i18n-10%20Idiomas%20%C2%B7%20Espa%C3%B1ol%20predeterminado-FF6F00?style=for-the-badge&logo=googletranslate&logoColor=white)](https://developer.android.com/guide/topics/resources/multilingual-support)

Este documento detalla la arquitectura del **Framework de Android**, los servicios de audio con `SoundPool`, la mensajería SMS, el motor multilingüe (10 idiomas con Español predeterminado) y las abstracciones del sistema operativo utilizadas en **`ft_hangouts`**.

---

## 📑 Tabla de Contenidos
- [1. 🎯 Visión General del Framework de Android](#1--visión-general-del-framework-de-android)
- [2. 🎵 Sistema de Efectos de Sonido (`SoundManager.kt` & `SoundPool`)](#2--sistema-de-efectos-de-sonido-soundmanagerkt--soundpool)
- [3. 🌐 Motor de Internacionalización Multilingüe (10 Idiomas)](#3--motor-de-internacionalización-multilingüe-10-idiomas)
  - [3.1 Idiomas Soportados y Configuración Predeterminada](#31-idiomas-soportados-y-configuración-predeterminada)
  - [3.2 Tratamiento de Caracteres No Latinos y Direccionalidad RTL](#32-tratamiento-de-caracteres-no-latinos-y-direccionalidad-rtl)
- [4. 📱 Sistema de Icono de Aplicación (Logotipo 42 & Mipmap)](#4--sistema-de-icono-de-aplicación-logotipo-42--mipmap)
- [5. 🔄 Navegación e Interfaz Programática](#5--navegación-e-interfaz-programática)
- [6. 📲 Subsistema de Telefonía y Mensajería SMS](#6--subsistema-de-telefonía-y-mensajería-sms)
- [7. 🔗 Enlaces a la Documentación del Proyecto](#7--enlaces-a-la-documentación-del-proyecto)

---

## 1. 🎯 Visión General del Framework de Android

`ft_hangouts` interactúa directamente con los componentes fundamentales del Android Framework:

```mermaid
graph TD
    subgraph Sistema Operativo Android
        SMS_SYS[Servicio Telephony & SMS OS]
        AUDIO_SYS[Android SoundPool & Audio Engine]
        PERM[Android Permissions Engine]
        LOCALE[Android Resources & Locale Engine]
    end

    subgraph Aplicación ft_hangouts
        APP[HangoutsApplication - Lifecycle Tracker]
        SM[SoundManager - Gestor de Sonidos]
        LOC[LocaleHelper - Controlador 10 Idiomas / Default es]
        MA[MainActivity - Lista & Selector Idiomas]
        CA[ConversationActivity - Chat & Botón Volver]
        REC[SmsReceiver - Interceptor Asíncrono]
    end

    SMS_SYS --> REC
    AUDIO_SYS --> SM
    MA --> SM
    CA --> SM
    REC --> SM
    PERM --> MA
    PERM --> CA
    LOCALE --> LOC
    LOC --> MA
    LOC --> CA
    APP --> LOC
```

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 2. 🎵 Sistema de Efectos de Sonido (`SoundManager.kt` & `SoundPool`)

Para mejorar la interactividad y experiencia de usuario (UX), `ft_hangouts` incorpora efectos de sonido sintetizados de baja latencia gestionados mediante `SoundPool`:

| Evento | Archivo de Audio | Tipo de Sonido | Frecuencias / Melodía |
| :--- | :--- | :--- | :--- |
| **Pulsación de Botón** | `res/raw/sound_click.wav` | Tap / Beep corto | 800 Hz (50 ms) |
| **SMS Enviado** | `res/raw/sound_sms_sent.wav` | Chime ascendente | C6 → G6 (1046 Hz → 1568 Hz) |
| **SMS Recibido** | `res/raw/sound_sms_received.wav` | Notificación doble | A5 → C6 (880 Hz → 1046 Hz) |
| **Contacto Creado** | `res/raw/sound_contact_created.wav` | Fanfarria festiva | 4 notas: C5 → E5 → G5 → C6 (523 Hz → 1046 Hz) |

```kotlin
object SoundManager {
    fun playClick(context: Context) { ... }
    fun playSmsSent(context: Context) { ... }
    fun playSmsReceived(context: Context) { ... }
    fun playContactCreated(context: Context) { ... }
}
```

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 3. 🌐 Motor de Internacionalización Multilingüe (10 Idiomas)

### 3.1 Idiomas Soportados y Configuración Predeterminada

`ft_hangouts` incluye soporte nativo completo para **10 idiomas**.

- **`Español (es)`** es el **idioma predeterminado oficial de la aplicación**.
- La carpeta `res/values/strings.xml` actúa como recurso de respaldo (*fallback*).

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

### 3.2 Tratamiento de Caracteres No Latinos y Direccionalidad RTL

1. **Codificación UTF-8 Multibyte**: Todos los archivos XML de cadenas están codificados en UTF-8 estricto.
2. **Soporte para Lenguajes RTL (Right-To-Left)**: Al seleccionar Árabe (`ar`), se activa `configuration.setLayoutDirection(locale)`.

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 4. 📱 Sistema de Icono de Aplicación (Logotipo 42 & Mipmap)

El icono del lanzador representa el **logotipo oficial de 42**, procesado en los cubos de densidad PNG `mipmap-*` (`mdpi`, `hdpi`, `xhdpi`, `xxhdpi`, `xxxhdpi`).

```xml
<application
    android:icon="@mipmap/ic_launcher"
    android:roundIcon="@mipmap/ic_launcher_round"
    ...>
```

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 5. 🔄 Navegación e Interfaz Programática

- **Cabecera con Insets del Sistema**: Manejo dinámico de padding de barra de estado (`setOnApplyWindowInsetsListener`).
- **Botones de Idioma Compactos**: Estilizados con `GradientDrawable` redondeado de 14dp (*Pill design*).
- **Botón "Volver Atrás"**: Ubicado en `ConversationActivity` para retornar a la pantalla principal.

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 6. 📲 Subsistema de Telefonía y Mensajería SMS

- **`SmsManager.getDefault()`**: Envía mensajes de texto en formato PDU estándar.
- **`PendingIntent.getBroadcast(...)`**: Vincula un intent enviado a `SmsSentReceiver` para confirmar la transmisión.

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 7. 🔗 Enlaces a la Documentación del Proyecto

- 📖 [**README.md**](./README.md) — Visión general y arquitectura global.
- 🚀 [**HOW_TO_RUN.md**](./HOW_TO_RUN.md) — Instrucciones paso a paso para ejecutar e instalar.
- 💡 [**Kotlin.md**](./Kotlin.md) — Guía profunda de sintaxis y patrones en Kotlin 2.3.20.
- 🗄️ [**SQLite.md**](./SQLite.md) — Manual accesible de la base de datos de la aplicación.

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)
