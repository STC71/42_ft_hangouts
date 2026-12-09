# 📦 MÓDULO APLICACIÓN — `app` (`ft_hangouts`)

[![Android Module](https://img.shields.io/badge/Android-App%20Module-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Gradle KTS](https://img.shields.io/badge/Gradle%20KTS-build.gradle.kts-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org)
[![Min SDK 23](https://img.shields.io/badge/Min%20SDK-23%20(Android%206.0)-blue?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)

Este subdirectorio contiene todo el código fuente, la configuración del manifiesto de Android (`AndroidManifest.xml`), los recursos multilingües y las reglas de compilación de Gradle para la aplicación nativa **`ft_hangouts`**.

---

## 📑 Tabla de Contenidos
- [1. ⚙️ Configuración de Compilación (`build.gradle.kts`)](#1-️-configuración-de-compilación-buildgradlekts)
- [2. 📜 Manifiesto de Android (`AndroidManifest.xml`)](#2--manifiesto-de-android-androidmanifestxml)
- [3. 📂 Estructura de Paquetes Internos](#3--estructura-de-paquetes-internos)
- [4. 🌐 Recursos e Internacionalización (`res/`)](#4--recursos-e-internacionalización-res)
- [5. 🔗 Navegación e Interconexión con la Documentación](#5--navegación-e-interconexión-con-la-documentación)

---

## 1. ⚙️ Configuración de Compilación (`build.gradle.kts`)

El archivo `app/build.gradle.kts` define los parámetros del compilador Android y Kotlin:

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
- **`compileSdk = 36`**: Utiliza las APIs y herramientas de compilación de Android 15.
- **`JavaVersion.VERSION_17`**: Utiliza la versión 17 de Java para un rendimiento optimizado del bytecode en la máquina virtual ART.

[⬆️ Volver arriba](#-módulo-aplicación--app-ft_hangouts)

---

## 2. 📜 Manifiesto de Android (`AndroidManifest.xml`)

Declara la clase personalizada de la aplicación, las dos actividades principales, los permisos requeridos y los receptores de broadcasts SMS:

- **Permisos requeridos**:
  - `android.permission.RECEIVE_SMS`: Necesario para escuchar mensajes entrantes.
  - `android.permission.SEND_SMS`: Necesario para enviar mensajes salientes.
- **Actividades declaradas**:
  - `.MainActivity` (Lanzadora principal con categoría `LAUNCHER`).
  - `.ConversationActivity` (Pantalla de chat para un contacto).
- **Receptores declarados**:
  - `.receiver.SmsReceiver` (Escucha `SMS_RECEIVED`).
  - `.SmsSentReceiver` (Escucha `com.ft_hangouts.SMS_SENT`).

[⬆️ Volver arriba](#-módulo-aplicación--app-ft_hangouts)

---

## 3. 📂 Estructura de Paquetes Internos

```text
app/src/main/java/com/ft_hangouts/
├── HangoutsApplication.kt # Punto de entrada y monitor de ciclo de vida
├── MainActivity.kt        # Lista de contactos y diálogos CRUD (UI Programática)
├── ConversationActivity.kt# Vista de chat SMS e insumos de texto
├── SmsSentReceiver.kt     # Receptor de confirmación de estado de SMS enviado
├── data/                  # Capa de datos (DatabaseHelper, Repositorios)
├── domain/                # Capa de dominio (Contact, Message, MessageDirection)
└── receiver/              # Receptor asíncrono para SMS entrantes (SmsReceiver)
```

[⬆️ Volver arriba](#-módulo-aplicación--app-ft_hangouts)

---

## 4. 🌐 Recursos e Internacionalización (`res/`)

- `res/values/strings.xml`: Textos y mensajes en **Inglés**.
- `res/values-es/strings.xml`: Textos y mensajes en **Español**.
- `res/values/styles.xml`: Definición del tema base `AppTheme`.

[⬆️ Volver arriba](#-módulo-aplicación--app-ft_hangouts)

---

## 5. 🔗 Navegación e Interconexión con la Documentación

- 🏠 [**Volver al README Principal**](../README.md)
- 🚀 [**Volver a HOW_TO_RUN.md**](../HOW_TO_RUN.md)
- 💡 [**Volver a Kotlin.md**](../Kotlin.md)
- 🗄️ [**Volver a SQLite.md**](../SQLite.md)
- 💻 [**Ir a la Documentación del Paquete Principal (`com/ft_hangouts`)**](./src/main/java/com/ft_hangouts/README.md)

[⬆️ Volver arriba](#-módulo-aplicación--app-ft_hangouts)
