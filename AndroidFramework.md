<p align="center">
  <img src="./imgs/banner_framework.png" alt="🤖 ANDROID FRAMEWORK & SYSTEM ARCHITECTURE — ft_hangout" width="100%">
</p>

[![Android SDK](https://img.shields.io/badge/Android%20SDK-API%2036%20%7C%20Min%2023-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Settings Popup](https://img.shields.io/badge/UI-Settings%20Modal%20%2B%20Night%20Mode-24364B?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Vibration API](https://img.shields.io/badge/Haptics-Vibrator%20Engine-E91E63?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/reference/android/os/Vibrator)
[![SoundPool API](https://img.shields.io/badge/Audio-SoundPool%20FX-FF4081?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/reference/android/media/SoundPool)
[![Telephony API](https://img.shields.io/badge/Android-SmsManager%20%26%20Receivers-00599C?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/reference/android/telephony/SmsManager)
[![i18n Support](https://img.shields.io/badge/i18n-10%20Idiomas%20%C2%B7%20Espa%C3%B1ol%20predeterminado-FF6F00?style=for-the-badge&logo=googletranslate&logoColor=white)](https://developer.android.com/guide/topics/resources/multilingual-support)

Este documento detalla la arquitectura del **Framework de Android**, el modal de Ajustes (`ic_settings.png`), la conmutación de Modo Noche, el sistema háptico, los servicios de audio con `SoundPool`, la mensajería SMS y las abstracciones del sistema operativo utilizadas en **`ft_hangouts`**.

---

## 📑 Tabla de Contenidos
- [📑 Tabla de Contenidos](#-tabla-de-contenidos)
- [1. 🎯 Visión General del Framework de Android](#1--visión-general-del-framework-de-android)
- [2. ⚙️ Ventana Modal de Ajustes (`SettingsDialogHelper.kt`)](#2-️-ventana-modal-de-ajustes-settingsdialoghelperkt)
  - [2.1 Resiliencia en Modo Horizontal / Landscape (`ScrollView`)](#21-resiliencia-en-modo-horizontal--landscape-scrollview)
  - [2.2 Fila Única para Interruptores de Sonido y Vibración](#22-fila-única-para-interruptores-de-sonido-y-vibración)
  - [2.3 Reapertura Persistente de Ajustes tras Cambio de Tema o Idioma](#23-reapertura-persistente-de-ajustes-tras-cambio-de-tema-o-idioma)
  - [2.4 Cierre Nativo por Pulsación Exterior (Sin Botón Redundante)](#24-cierre-nativo-por-pulsación-exterior-sin-botón-redundante)
- [3. 🌙 Modo Noche / Modo Normal (`KEY_THEME_MODE`)](#3--modo-noche--modo-normal-key_theme_mode)
- [4. 📳 Motor de Respuesta Háptica / Vibración (`Vibrator`)](#4--motor-de-respuesta-háptica--vibración-vibrator)
- [5. 🎵 Sistema de Efectos de Sonido (`SoundManager.kt` \& `SoundPool`)](#5--sistema-de-efectos-de-sonido-soundmanagerkt--soundpool)
- [6. 🌐 Motor de Internacionalización Multilingüe (10 Idiomas)](#6--motor-de-internacionalización-multilingüe-10-idiomas)
- [7. 📱 Sistema de Icono de Aplicación (Logotipo 42 \& Mipmap)](#7--sistema-de-icono-de-aplicación-logotipo-42--mipmap)
- [8. 🔄 Navegación e Interfaz Programática](#8--navegación-e-interfaz-programática)
- [9. 📲 Subsistema de Telefonía y Mensajería SMS](#9--subsistema-de-telefonía-y-mensajería-sms)
- [10. 🔗 Enlaces a la Documentación del Proyecto](#10--enlaces-a-la-documentación-del-proyecto)

---

## 1. 🎯 Visión General del Framework de Android

`ft_hangouts` interactúa directamente con los componentes fundamentales del Android Framework:

```mermaid
graph TD
    subgraph Sistema Operativo Android
        SMS_SYS[Servicio Telephony & SMS OS]
        VIB_SYS[Android Vibrator Subsystem]
        AUDIO_SYS[Android SoundPool & Audio Engine]
        PERM[Android Permissions Engine]
        LOCALE[Android Resources & Locale Engine]
    end

    subgraph Aplicación ft_hangouts
        APP[HangoutsApplication - Lifecycle Tracker]
        SET[SettingsDialogHelper - Ventana Modal Scrollable & 2 Filas Idiomas]
        SM[SoundManager - Gestor de Sonidos & Preferencias]
        LOC[LocaleHelper - Controlador 10 Idiomas / Default es]
        MA[MainActivity - Lista & Botón Ajustes Derecha]
        CA[ConversationActivity - Chat, Botón Volver Izquierda & Ajustes Derecha]
        REC[SmsReceiver - Interceptor Asíncrono & Vibrador]
    end

    SMS_SYS --> REC
    VIB_SYS --> REC
    AUDIO_SYS --> SM
    MA --> SET
    CA --> SET
    SET --> SM
    SET --> LOC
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

## 2. ⚙️ Ventana Modal de Ajustes (`SettingsDialogHelper.kt`)

Ubicado a la derecha de la barra de cabecera en todas las pantallas (`MainActivity` y `ConversationActivity`), el icono transparente de engranaje **`ic_settings.png`** abre una ventana emergente modal (*dialog*) para controlar los parámetros de la aplicación:

### 2.1 Resiliencia en Modo Horizontal / Landscape (`ScrollView`)
El contenedor raíz del diálogo está encapsulado dentro de un `ScrollView` vertical. Esto previene cualquier desbordamiento visual (*overflow*) o corte de opciones cuando la pantalla del dispositivo se rota horizontalmente o en teléfonos de dimensiones reducidas.

### 2.2 Fila Única para Interruptores de Sonido y Vibración
Las opciones de **Sonidos** y **Vibración** se ubican de forma limpia y paralela en una **única fila horizontal** (`LinearLayout.HORIZONTAL`), logrando una apariencia armónica y espacio optimizado.

### 2.3 Reapertura Persistente de Ajustes tras Cambio de Tema o Idioma
Al hacer clic en un nuevo idioma o cambiar entre Modo Normal y Modo Noche, la actividad se recrea al instante y el panel de Ajustes **permanece automáticamente abierto** en su nuevo estado mediante `SettingsDialogHelper.checkAndReopenIfNeeded(...)`.

### 2.4 Cierre Nativo por Pulsación Exterior (Sin Botón Redundante)
Se ha eliminado el botón pie redundante "Cerrar". El usuario puede cerrar el panel emergente de la forma nativa de Android: pulsando libremente en cualquier área fuera de la ventana modal.

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 3. 🌙 Modo Noche / Modo Normal (`KEY_THEME_MODE`)

Al cambiar al **Modo Noche**, los componentes UI adaptan dinámicamente sus paletas de color sin librerías externas:

| Elemento UI | Modo Normal (Light) | Modo Noche (Dark) |
| :--- | :--- | :--- |
| **Fondo de Pantalla** | Slate Claro `#F4F6F8` | Slate Oscuro `#121824` |
| **Cabecera Superior** | Navy Blue `#24364B` | Deep Navy `#0F172A` |
| **Tarjetas / Tarjetas de Contacto** | Blanco Puro `#FFFFFF` | Dark Card `#1E293B` |
| **Texto Principal** | Navy `#24364B` | Blanco Slate `#F8FAFC` |
| **Burbuja SMS Entrante** | Blanco `#FFFFFF` | Dark Card `#1E293B` |
| **Burbuja SMS Saliente** | Azul Claro `#DCEBFA` | Dark Blue `#1E3A8A` |

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 4. 📳 Motor de Respuesta Háptica / Vibración (`Vibrator`)

Al recibir un mensaje SMS, `SmsReceiver` consulta `SoundManager.isVibrationEnabled(appContext)`. Si está activo, ejecuta un patrón de pulso doble `[0, 200, 100, 300]`.

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 5. 🎵 Sistema de Efectos de Sonido (`SoundManager.kt` & `SoundPool`)

`ft_hangouts` incorpora 5 efectos cortos mediante `SoundPool`. Las melodías de
inicio y bienvenida usan `MediaPlayer`, que ofrece callbacks de finalización:

| Evento | Archivo de Audio | Tipo de Sonido | Frecuencias / Melodía |
| :--- | :--- | :--- | :--- |
| **Boton Ajustes** | `res/raw/sound_settings.wav` | Tono de engranaje/dial | Dual tone 600 Hz → 900 Hz |
| **Pulsación de Botón** | `res/raw/sound_click.wav` | Tap / Beep corto | 1400 Hz (20 ms) |
| **SMS Enviado** | `res/raw/sound_sms_sent.wav` | Chime ascendente | Glissando (C6 → C7) |
| **SMS Recibido** | `res/raw/sound_sms_received.wav` | Notificación estilo marimba | E6 → A5 → E6 |
| **Contacto Creado** | `res/raw/sound_contact_created.wav` | Fanfarria festiva de 5 notas | Acorde C5 → E5 → G5 → C6 → E6 |

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 6. 🌐 Motor de Internacionalización Multilingüe (10 Idiomas)

Soporta 10 idiomas con **Español (`es`)** como idioma predeterminado oficial:
🇪🇸 `es` | 🇬🇧 `en` | 🇵🇹 `pt` | 🇫🇷 `fr` | 🇩🇪 `de` | 🇮🇹 `it` | 🇺🇦 `uk` | 🇰🇷 `ko` | 🇯🇵 `ja` | 🇸🇦 `ar` (RTL)

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 7. 📱 Sistema de Icono de Aplicación (Logotipo 42 & Mipmap)

Icono PNG transparente generado en todas las densidades de pantalla (`mdpi`, `hdpi`, `xhdpi`, `xxhdpi`, `xxxhdpi`) a partir de la imagen oficial del logotipo de 42.

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 8. 🔄 Navegación e Interfaz Programática

- **Navegación de Cabecera**: Botón volver transparente `ic_back.png` a la izquierda, logotipo central e icono de Ajustes `ic_settings.png` a la derecha.

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 9. 📲 Subsistema de Telefonía y Mensajería SMS

- **`SmsManager`**: Entrega el texto al subsistema de telefonía para su envío. La
  respuesta recibida por la aplicación indica el resultado de la operación de envío;
  no demuestra por sí sola que el destinatario haya recibido el SMS.
- **`PendingIntent.getBroadcast(...)`**: Permite al sistema entregar el resultado a
  `SmsSentReceiver`, que actualiza el estado almacenado. En la implementación actual
  se utiliza `SmsManager.getDefault()`, sobrecarga que el compilador marca como
  obsoleta en el SDK empleado; cualquier migración debe probarse separadamente.

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)

---

## 10. 🔗 Enlaces a la Documentación del Proyecto

- 📖 [**README.md**](./README.md) — Visión general y arquitectura global.
- 🚀 [**HOW_TO_RUN.md**](./HOW_TO_RUN.md) — Instrucciones paso a paso para ejecutar e instalar.
- 💡 [**Kotlin.md**](./Kotlin.md) — Guía profunda de sintaxis y patrones en Kotlin 2.3.20.
- 🗄️ [**SQLite.md**](./SQLite.md) — Manual accesible de la base de datos de la aplicación.

[⬆️ Volver arriba](#-android-framework--system-architecture--ft_hangouts)
