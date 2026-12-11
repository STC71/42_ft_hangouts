# 📱 ft_hangouts — Aplicación Nativa de Contactos y Mensajería SMS

[![Android SDK](https://img.shields.io/badge/Android%20SDK-API%2036%20%7C%20Min%2023-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![SQLite](https://img.shields.io/badge/SQLite-Database%20Engine-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://www.sqlite.org)
[![SoundPool FX](https://img.shields.io/badge/Audio-SoundPool%20Audio%20FX-FF4081?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Idiomas](https://img.shields.io/badge/Idiomas-10%20Idiomas%20%C2%B7%20Espa%C3%B1ol%20predeterminado-FF6F00?style=for-the-badge&logo=googletranslate&logoColor=white)](https://developer.android.com)
[![Gradle](https://img.shields.io/badge/Gradle-8.13-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org)
[![42 Network](https://img.shields.io/badge/42%20Network-42%20Málaga-000000?style=for-the-badge&logo=42&logoColor=white)](https://42malaga.com)

```text
  ██████╗████████╗    ██╗  ██╗██████╗ ███╗   ██╗ ██████╗  ██████╗ ██╗████████╗███████╗
  ██╔════╝╚══██╔══╝    ██║  ██║██╔══██╗████╗  ██║██╔════╝ ██╔═══██╗██║╚══██╔══╝██╔════╝
  █████╗     ██║       ███████║██████╔╝██╔██╗ ██║██║  ███╗██║   ██║██║   ██║   ███████╗
  ██╔══╝     ██║       ██╔══██║██╔══██╗██║╚██╗██║██║   ██║██║   ██║██║   ██║   ╚════██║
  ██║        ██║       ██║  ██║██║  ██║██║ ╚████║╚██████╔╝╚██████╔╝██║   ██║   ███████║
  ╚═╝        ╚═╝       ╚═╝  ╚═╝╚═╝  ╚═╝╚═╝  ╚═══╝ ╚═════╝  ╚═════╝ ╚═╝   ╚═╝   ╚══════╝
```

---

## 📑 Tabla de Contenidos
- [1. 🎯 Visión General e Historia del Proyecto](#1--visión-general-e-historia-del-proyecto)
- [2. ✨ Funcionalidades Principales](#2--funcionalidades-principales)
- [3. 🏗️ Arquitectura y Patrones de Diseño](#3--arquitectura-y-patrones-de-diseño)
- [4. 📂 Navegación por la Documentación y Estructura](#4--navegación-por-la-documentación-y-estructura)
- [5. 🎵 Sistema de Efectos de Sonido](#5--sistema-de-efectos-de-sonido)
- [6. 🌐 Motor Multilingüe (10 Idiomas · Español Predeterminado)](#6--motor-multilingüe-10-idiomas--español-predeterminado)
- [7. 🗄️ Resumen de Base de Datos SQLite](#7--resumen-de-base-de-datos-sqlite)
- [8. ⏱️ Gestión del Ciclo de Vida de la Aplicación](#8--gestión-del-ciclo-de-vida-de-la-aplicación)
- [9. 🚀 Compilación y Ejecución Rápida](#9--compilación-y-ejecución-rápida)
- [10. 📜 Licencia y Agradecimientos](#10--licencia-y-agradecimientos)

---

## 1. 🎯 Visión General e Historia del Proyecto

**ft_hangouts** es una aplicación nativa de Android desarrollada dentro del plan de estudios principal de la red **42 Network** (42 Málaga). Su propósito es implementar un cliente completo de mensajería SMS y gestión de contactos utilizando tecnologías nativas de Android sin librerías externas de terceros.

El proyecto destaca por su **interfaz de usuario 100% programática en Kotlin**, efectos de sonido interactivos sintetizados con `SoundPool`, prescindiendo de archivos XML de layout, navegación con botones de retorno, icono de aplicación personalizado con transparencia y **soporte dinámico en tiempo de ejecución para 10 idiomas**, con **Español (`es`) como idioma predeterminado oficial**.

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 2. ✨ Funcionalidades Principales

| Funcionalidad | Descripción | Componentes Involucrados |
| :--- | :--- | :--- |
| **👤 Gestión de Contactos (CRUD)** | Crear, consultar, editar y eliminar contactos con nombre, apellidos, teléfono, email, dirección y notas. | `MainActivity`, `ContactRepository`, `DatabaseHelper` |
| **💬 Mensajería SMS Bidireccional** | Enviar y recibir mensajes SMS en tiempo real vinculados automáticamente a los contactos (Pruebas en emulador). | `ConversationActivity`, `SmsReceiver`, `SmsSentReceiver`, `MessageRepository` |
| **🎵 Efectos de Sonido Interactivos** | Sonidos diferenciados para pulsación de botones, envío de SMS, recepción de SMS y fanfarria al crear contacto. | `SoundManager`, `SoundPool`, `res/raw/*.wav` |
| **🌐 Selector de 10 Idiomas** | Idioma predeterminado **Español (`es`)**, intercambiable en vivo con Inglés, Portugués, Francés, Alemán, Italiano, Ucraniano, Coreano, Japonés y Árabe. | `LocaleHelper`, selector de banderas en `MainActivity` |
| **🔄 Botón "Volver Atrás"** | Navegación intuitiva en cabeceras UI mediante botón con icono `←`. | `ConversationActivity`, `MainActivity` |
| **⏱️ Monitor de Salida a Segundo Plano** | Muestra un mensaje `Toast` en el idioma activo con la fecha/hora exacta en la que se dejó la aplicación al regresar. | `HangoutsApplication`, `ActivityLifecycleCallbacks` |
| **📱 Icono de Aplicación Personalizado** | Generado en formato PNG transparente a partir del logotipo oficial de 42 e integrado en `AndroidManifest.xml`. | `AndroidManifest.xml`, `res/mipmap-*/ic_launcher.png` |

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 3. 🏗️ Arquitectura y Patrones de Diseño

```mermaid
graph TD
    subgraph Capa de Presentación / UI
        MA[MainActivity - Lista de Contactos & Selector Idiomas]
        CA[ConversationActivity - Chat SMS & Botón Volver]
        HA[HangoutsApplication - Lifecycle Tracker & Toast Localizado]
    end

    subgraph Capa de Audio & Receptores
        SM[SoundManager - Gestor de Sonidos SoundPool]
        SR[SmsReceiver - Interceptor SMS Entrante]
        SSR[SmsSentReceiver - Confirmación de Envío]
    end

    subgraph Capa de Dominio & Idiomas
        LOC[LocaleHelper - Controlador 10 Idiomas / Default es]
        CModel[Modelo Contact]
        MModel[Modelo Message]
    end

    subgraph Capa de Datos / Persistencia
        CR[ContactRepository]
        MR[MessageRepository]
        DH[DatabaseHelper - SQLiteOpenHelper]
        DB[(Base de Datos SQLite: ft_hangouts.db)]
    end

    MA --> LOC
    CA --> LOC
    HA --> LOC
    MA --> SM
    CA --> SM
    SR --> SM

    MA --> CR
    CA --> MR
    SR --> CR
    SR --> MR
    SSR --> MR

    CR --> DH
    MR --> DH
    DH --> DB

    CR --> CModel
    MR --> MModel
```

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 4. 📂 Navegación por la Documentación y Estructura

### 📚 Documentación Principal de la Raíz:
- 📖 [**HOW_TO_RUN.md**](./HOW_TO_RUN.md) — Guía detallada para ejecutar el proyecto desde Android Studio, mediante terminal (CLI) con emuladores y acceso a SQLite con `run-as`.
- 💡 [**Kotlin.md**](./Kotlin.md) — Guía técnica completa sobre las características de Kotlin 2.3.20 utilizadas (`firstOrNull()`, `?:`, `apply`, `by lazy`, `copy()`, `.use`).
- 🗄️ [**SQLite.md**](./SQLite.md) — Manual amigable sobre SQLite en Android, explicado con analogías cotidianas, esquemas SQL, transacciones y repositorios.
- 🤖 [**AndroidFramework.md**](./AndroidFramework.md) — Arquitectura del sistema Android, efectos de sonido (`SoundPool`), soporte multilingüe (10 idiomas), icono PNG vinculado e interfaz programática.

### 📁 Documentación de Subcarpetas y Módulos:
- 📦 [**app/README.md**](./app/README.md) — Documentación del módulo principal Android y Gradle.
- 💻 [**app/src/main/java/com/ft_hangouts/README.md**](./app/src/main/java/com/ft_hangouts/README.md) — Documentación del código fuente Java/Kotlin, Actividades y Aplicación.
  - 🎨 [**app/src/main/java/com/ft_hangouts/Kotlin.md**](./app/src/main/java/com/ft_hangouts/Kotlin.md) — Detalles de implementación UI y Ciclo de vida en el paquete principal.
- 🗄️ [**app/src/main/java/com/ft_hangouts/data/README.md**](./app/src/main/java/com/ft_hangouts/data/README.md) — Descripción general de la Capa de Datos.
  - 🛢️ [**app/src/main/java/com/ft_hangouts/data/SQLite.md**](./app/src/main/java/com/ft_hangouts/data/SQLite.md) — Detalle técnico del Helper, Contract y Repositorios.
- 🧩 [**app/src/main/java/com/ft_hangouts/domain/README.md**](./app/src/main/java/com/ft_hangouts/domain/README.md) — Descripción de la Capa de Dominio.
  - 📐 [**app/src/main/java/com/ft_hangouts/domain/Kotlin.md**](./app/src/main/java/com/ft_hangouts/domain/Kotlin.md) — Explicación de los Data Classes y Enums de Dominio.
- 📡 [**app/src/main/java/com/ft_hangouts/receiver/README.md**](./app/src/main/java/com/ft_hangouts/receiver/README.md) — Documentación de Broadcast Receivers e intercepción asíncrona.

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 5. 🎵 Sistema de Efectos de Sonido

`ft_hangouts` incluye un gestor de sonido de baja latencia (`SoundManager`) construido sobre `SoundPool`:
- **Pulsación de Botón**: `sound_click.wav` (Beep corto de 800 Hz).
- **Mensaje Enviado**: `sound_sms_sent.wav` (Chime ascendente).
- **Mensaje Recibido**: `sound_sms_received.wav` (Doble notificación de alerta).
- **Contacto Creado**: `sound_contact_created.wav` (Fanfarria festiva de 4 notas).

Para más detalles, consulta [AndroidFramework.md](./AndroidFramework.md).

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 6. 🌐 Motor Multilingüe (10 Idiomas · Español Predeterminado)

El idioma predeterminado de la aplicación es el **Español (`es`)**.
Es intercambiable dinámicamente mediante la barra superior en `MainActivity`:
- 🇪🇸 **Español (Predeterminado)** (`es`) | 🇬🇧 **English** (`en`) | 🇵🇹 **Português** (`pt`) | 🇫🇷 **Français** (`fr`) | 🇩🇪 **Deutsch** (`de`)
- 🇮🇹 **Italiano** (`it`) | 🇺🇦 **Українська** (`uk`) | 🇰🇷 **한국어** (`ko`) | 🇯🇵 **日本語** (`ja`) | 🇸🇦 **العربية** (`ar`)

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 7. 🗄️ Resumen de Base de Datos SQLite

El proyecto utiliza una base de datos SQLite relacional llamada **`ft_hangouts.db`**.

```sql
-- Tabla de Contactos
CREATE TABLE contacts (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name TEXT NOT NULL,
    last_name TEXT NOT NULL DEFAULT '',
    phone TEXT NOT NULL,
    email TEXT NOT NULL DEFAULT '',
    address TEXT NOT NULL DEFAULT '',
    notes TEXT NOT NULL DEFAULT '',
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);

-- Tabla de Mensajes con Borrado en Cascadas
CREATE TABLE messages (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    contact_id INTEGER NOT NULL,
    sender TEXT NOT NULL,
    recipient TEXT NOT NULL,
    body TEXT NOT NULL,
    timestamp INTEGER NOT NULL,
    direction TEXT NOT NULL CHECK (direction IN ('INCOMING', 'OUTGOING')),
    status TEXT NOT NULL DEFAULT 'PENDING',
    FOREIGN KEY (contact_id) REFERENCES contacts (id) ON DELETE CASCADE
);
```

Para una explicación interactiva con ejemplos cotidianos e instrucciones paso a paso, consulta [SQLite.md](./SQLite.md).

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 8. ⏱️ Gestión del Ciclo de Vida de la Aplicación

La clase `HangoutsApplication` intercepta los eventos globales de la aplicación mediante `Application.ActivityLifecycleCallbacks`.

```kotlin
override fun onActivityStopped(activity: Activity) {
    startedActivities = (startedActivities - 1).coerceAtLeast(0)

    if (startedActivities == 0 && !activity.isChangingConfigurations) {
        preferences.edit()
            .putLong(KEY_LAST_BACKGROUND, System.currentTimeMillis())
            .apply()
    }
}
```

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 9. 🚀 Compilación y Ejecución Rápida

```bash
# 1. Compilar la aplicación en modo Debug
./gradlew assembleDebug

# 2. Instalar en un emulador conectado
./gradlew installDebug

# 3. Iniciar la actividad principal vía ADB
adb shell am start -n com.ft_hangouts/.MainActivity
```

Para obtener la guía paso a paso sobre cómo ejecutar desde **Android Studio GUI** o **Emulación con comandos de Terminal**, consulta [HOW_TO_RUN.md](./HOW_TO_RUN.md).

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 10. 📜 Licencia y Agradecimientos

Este proyecto ha sido desarrollado por estudiantes de **42 Málaga** como parte del plan de estudios de **42 Network**.
Quedan reservados todos los derechos según los términos académicos de la red 42.

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)
