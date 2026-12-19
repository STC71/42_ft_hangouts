# 📦 MÓDULO APLICACIÓN — `app` (`ft_hangouts`)

[![Android Module](https://img.shields.io/badge/Android-App%20Module-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Gradle KTS](https://img.shields.io/badge/Gradle%20KTS-build.gradle.kts-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org)
[![Min SDK 23](https://img.shields.io/badge/Min%20SDK-23%20(Android%206.0)-blue?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)

Este subdirectorio contiene todo el código fuente, la configuración del manifiesto de Android (`AndroidManifest.xml`), los recursos multilingües (10 idiomas con Español predeterminado), los efectos de sonido WAV, los recursos de dibujo (iconos transparentes) y las reglas de compilación de Gradle para la aplicación nativa **`ft_hangouts`**.

---

## 📑 Tabla de Contenidos
- [1. ⚙️ Configuración de Compilación (`build.gradle.kts`)](#1-️-configuración-de-compilación-buildgradlekts)
- [2. 📜 Manifiesto de Android (`AndroidManifest.xml`)](#2--manifiesto-de-android-androidmanifestxml)
- [3. 📂 Estructura de Paquetes Internos](#3--estructura-de-paquetes-internos)
- [4. 🌐 Recursos, Sonidos e Internacionalización (`res/`)](#4--recursos-sonidos-e-internacionalización-res)
- [5. 🔗 Navegación e Interconexión con la Documentación](#5--navegación-e-interconexión-con-la-documentación)

---

## 1. ⚙️ Configuración de Compilación (`build.gradle.kts`)

El archivo `app/build.gradle.kts` define los parámetros del compilador Android y Kotlin 2.3.20:

```kotlin
android {
    namespace = "com.ft_hangouts"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ft_hangouts"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
```

- **`minSdk = 23`**: Garantiza compatibilidad con dispositivos Android 6.0 en adelante.
- **`compileSdk = 36`**: Compila contra las APIs de Android API 36 (Android 16); no determina por sí solo la versión mínima ni la versión objetivo de instalación.
- **`JavaVersion.VERSION_17`**: Establece Java 17 como nivel de compatibilidad del código Java y del bytecode generado, en coordinación con el objetivo JVM de Kotlin.

[⬆️ Volver arriba](#-módulo-aplicación--app-ft_hangouts)

---

## 2. 📜 Manifiesto de Android (`AndroidManifest.xml`)

Declara la clase personalizada de la aplicación, las actividades principales, los permisos requeridos, el icono adaptativo y los receptores de broadcasts:

- **Permisos requeridos**:
  - `android.permission.RECEIVE_SMS`: Necesario para escuchar mensajes entrantes.
  - `android.permission.SEND_SMS`: Necesario para enviar mensajes salientes.
  - `android.permission.CALL_PHONE`: Necesario para iniciar llamadas directas.
  - `android.permission.VIBRATE`: Necesario para la respuesta háptica.
- **Icono del Lanzador**:
  - `android:icon="@mipmap/ic_launcher"`
  - `android:roundIcon="@mipmap/ic_launcher_round"`
- **Actividades y Receptores**:
  - `.MainActivity` (Lanzadora principal con categoría `LAUNCHER`).
  - `.ConversationActivity` (Pantalla de chat con botón de retorno e icono de Ajustes).
  - `.receiver.SmsReceiver` (Escucha `SMS_RECEIVED`).
  - `.SmsSentReceiver` (Recibe mediante un `PendingIntent` el resultado del envío y actualiza el estado del mensaje).

[⬆️ Volver arriba](#-módulo-aplicación--app-ft_hangouts)

---

## 3. 📂 Estructura de Paquetes Internos

```text
app/src/main/java/com/ft_hangouts/
├── HangoutsApplication.kt # Punto de entrada, monitor de ciclo de vida e inicializador de audio
├── MainActivity.kt        # Lista de contactos, diálogos CRUD e icono de Ajustes
├── ConversationActivity.kt# Vista de chat SMS, botón volver e icono de Ajustes
├── SettingsDialogHelper.kt# Ventana modal emergente de Ajustes (Sonido, Vibración, Modo Noche, 10 Idiomas)
├── SoundManager.kt        # Gestor de efectos de sonido SoundPool y preferencias de audio/vibración/tema
├── LocaleHelper.kt         # Controlador de idiomas en tiempo de ejecución (Español predeterminado)
├── SmsSentReceiver.kt     # Receptor de confirmación de estado de SMS enviado
├── data/                  # Capa de datos (DatabaseHelper, Repositorios)
├── domain/                # Capa de dominio (Contact, Message, MessageDirection)
└── receiver/              # Receptor asíncrono para SMS entrantes (SmsReceiver)
```

[⬆️ Volver arriba](#-módulo-aplicación--app-ft_hangouts)

---

## 4. 🌐 Recursos, Sonidos e Internacionalización (`res/`)

- `res/raw/`: Efectos de sonido sintetizados (`sound_click.wav`, `sound_sms_sent.wav`, `sound_sms_received.wav`, `sound_contact_created.wav`, `sound_settings.wav`).
- `res/drawable/`: Iconos transparentes (`ic_back.png`, `ic_settings.png`).
- `res/mipmap-*/`: Iconos del lanzador del logotipo de 42 (`ic_launcher.png`, `ic_launcher_round.png`).
- `res/values-*/strings.xml`: 10 carpetas de cadenas traducidas (Español predeterminado, Inglés, Portugués, Francés, Alemán, Italiano, Ucraniano, Coreano, Japonés, Árabe RTL).

[⬆️ Volver arriba](#-módulo-aplicación--app-ft_hangouts)

---

## 5. 🔗 Navegación e Interconexión con la Documentación

- 🏠 [**Volver al README Principal**](../README.md)
- 🚀 [**Volver a HOW_TO_RUN.md**](../HOW_TO_RUN.md)
- 💡 [**Volver a Kotlin.md**](../Kotlin.md)
- 🗄️ [**Volver a SQLite.md**](../SQLite.md)
- 🤖 [**Volver a AndroidFramework.md**](../AndroidFramework.md)
- 💻 [**Ir a la Documentación del Paquete Principal (`com/ft_hangouts`)**](./src/main/java/com/ft_hangouts/README.md)

[⬆️ Volver arriba](#-módulo-aplicación--app-ft_hangouts)
