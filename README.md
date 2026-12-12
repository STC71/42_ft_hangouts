# 📱 ft_hangouts — Aplicación Nativa de Contactos y Mensajería SMS

[![Android SDK](https://img.shields.io/badge/Android%20SDK-API%2036%20%7C%20Min%2023-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![SQLite](https://img.shields.io/badge/SQLite-Database%20Engine-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://www.sqlite.org)
[![Theme Mode](https://img.shields.io/badge/Theme-Normal%20%2B%20Modo%20Noche-121824?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![SoundPool FX](https://img.shields.io/badge/Audio-SoundPool%20Audio%20FX-FF4081?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Idiomas](https://img.shields.io/badge/Idiomas-10%20Idiomas%20%C2%B7%20Espa%C3%B1ol%20predeterminado-FF6F00?style=for-the-badge&logo=googletranslate&logoColor=white)](https://developer.android.com)
[![Gradle](https://img.shields.io/badge/Gradle-8.13-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org)
[![42 Network](https://img.shields.io/badge/42%20Network-42%20Málaga-000000?style=for-the-badge&logo=42&logoColor=white)](https://42malaga.com)

```text
  ██████╗████████╗    ██╗  ██╗██████╗ ███╗   ██╗ ██████╗  ██████╗ ██╗████████╗███████╗
  ██╔════╝╚══██╔══╝    ██║  ██║██╔══██╗████╗  ██║██╔════╝ ██╔═══██╗██║╚══██╔══╝██╔════╝
  █████╗     ██║       ███████║██████╔╝██╔██╗ ██║██║  ███╗██║   ██║██║   ██║   ███████╗
  ██╔══╝     ██║       ██╔══██║██╔══██╗██║╚██╗██║██║   ██║██║   ██║██║   ██║   ╚════██║
  ██║        ██║       ██║  ██║██║  ██║██║ ╚████║╚██████╔╝╚██████╔╝██║   ██║   ███████╗
  ╚═╝        ╚═╝       ╚═╝  ╚═╝╚═╝  ╚═╝╚═╝  ╚═══╝ ╚═════╝  ╚═════╝ ╚═╝   ╚═╝   ╚══════╝
```

---

## 📑 Tabla de Contenidos
- [1. 🎯 Visión General e Historia del Proyecto](#1--visión-general-e-historia-del-proyecto)
- [2. ✨ Funcionalidades Principales](#2--funcionalidades-principales)
- [3. 🏗️ Arquitectura y Patrones de Diseño](#3--arquitectura-y-patrones-de-diseño)
- [4. 📂 Navegación por la Documentación y Estructura](#4--navegación-por-la-documentación-y-estructura)
- [5. ⚙️ Ventana Modal de Ajustes y Modo Noche](#5--ventana-modal-de-ajustes-y-modo-noche)
- [6. 🎵 Sistema de Efectos de Sonido y Háptica](#6--sistema-de-efectos-de-sonido-y-háptica)
- [7. 🌐 Motor Multilingüe (10 Idiomas · Español Predeterminado)](#7--motor-multilingüe-10-idiomas--español-predeterminado)
- [8. 🗄️ Resumen de Base de Datos SQLite](#8--resumen-de-base-de-datos-sqlite)
- [9. ⏱️ Gestión del Ciclo de Vida de la Aplicación](#9--gestión-del-ciclo-de-vida-de-la-aplicación)
- [10. 🚀 Compilación y Ejecución Rápida](#10--compilación-y-ejecución-rápida)
- [11. 📜 Licencia y Agradecimientos](#11--licencia-y-agradecimientos)

---

## 1. 🎯 Visión General e Historia del Proyecto

**ft_hangouts** es una aplicación nativa de Android desarrollada dentro del plan de estudios principal de la red **42 Network** (42 Málaga). Su propósito es implementar un cliente completo de mensajería SMS y gestión de contactos utilizando tecnologías nativas de Android sin librerías externas de terceros.

El proyecto destaca por su **interfaz de usuario 100% programática en Kotlin**, ventana emergente modal de Ajustes (`ic_settings.png`) con contenedor desplazable `ScrollView` resistente a rotaciones en modo horizontal, distribución en **2 filas de 5 idiomas**, conmutación de **Modo Normal / Modo Noche**, control de Sonidos y Vibración, efectos de sonido interactivos sintetizados con `SoundPool`, navegación con icono transparente de retorno (`ic_back.png`), icono de aplicación transparente e **internacionalización en tiempo de ejecución para 10 idiomas**, con **Español (`es`) como idioma predeterminado oficial**.

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 2. ✨ Funcionalidades Principales

| Funcionalidad | Descripción | Componentes Involucrados |
| :--- | :--- | :--- |
| **👤 Gestión de Contactos (CRUD)** | Crear, consultar, editar y eliminar contactos con nombre, apellidos, teléfono, email, dirección y notas. | `MainActivity`, `ContactRepository`, `DatabaseHelper` |
| **💬 Mensajería SMS Bidireccional** | Enviar y recibir mensajes SMS en tiempo real vinculados automáticamente a los contactos (Pruebas en emulador). | `ConversationActivity`, `SmsReceiver`, `SmsSentReceiver`, `MessageRepository` |
| **⚙️ Ventana Modal de Ajustes** | Panel emergente desplazable al pulsar `ic_settings.png` a la derecha de la cabecera en todas las pantallas. | `SettingsDialogHelper`, `MainActivity`, `ConversationActivity` |
| **🌐 Selector de 10 Idiomas en 2 Filas** | Organizados en 2 filas de 5 idiomas con **Español (`es`) predeterminado**, visualizables de un solo vistazo. | `LocaleHelper`, `SettingsDialogHelper` |
| **🌙 Conmutación de Modo Noche** | Cambio de tema en tiempo real entre Modo Normal (Claro) y Modo Noche (Oscuro `#121824`). | `SettingsDialogHelper`, `SoundManager` |
| **🎛️ Control de Audio y Vibración** | Interruptores independientes para activar/desactivar todos los sonidos y la respuesta háptica. | `SoundManager`, `SmsReceiver` |
| **🎵 Efectos de Sonido Interactivos** | 5 sonidos sintetizados (Ajustes, Pulsación de botón, SMS Enviado, SMS Recibido y Fanfarria al crear contacto). | `SoundManager`, `SoundPool`, `res/raw/*.wav` |
| **🔄 Botón Volver Transparente** | Icono transparente `ic_back.png` a la izquierda en la pantalla de conversación para regresar limpiamente. | `ConversationActivity`, `res/drawable/ic_back.png` |

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 3. 🏗️ Arquitectura y Patrones de Diseño

```mermaid
graph TD
    subgraph Capa de Presentación / UI
        MA[MainActivity - Lista de Contactos & Ajustes Derecha]
        CA[ConversationActivity - Chat, Volver Izquierda & Ajustes Derecha]
        HA[HangoutsApplication - Lifecycle Tracker & Toast Localizado]
        SET[SettingsDialogHelper - Ventana Modal Scrollable & 2 Filas Idiomas]
    end

    subgraph Capa de Audio, Háptica & Receptores
        SM[SoundManager - Gestor de Sonidos SoundPool & Opciones]
        SR[SmsReceiver - Interceptor SMS, Vibración & Sonido]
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

    MA --> SET
    CA --> SET
    SET --> SM
    SET --> LOC

    MA --> LOC
    CA --> LOC
    HA --> LOC
    MA --> SM
    CA --> SM
    SR --> SM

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
- 🤖 [**AndroidFramework.md**](./AndroidFramework.md) — Arquitectura del sistema Android, panel modal de Ajustes scrollable con 2 filas de idiomas, Modo Noche, respuesta háptica (`Vibrator`), efectos de sonido (`SoundPool`), soporte multilingüe (10 idiomas), icono PNG vinculado e interfaz programática.

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 5. ⚙️ Ventana Modal de Ajustes y Modo Noche

El icono **`ic_settings.png`** abre una ventana emergente modal con contenedor `ScrollView` y 2 filas de idiomas con los siguientes controles:
- **Sonidos**: Activado / Desactivado.
- **Vibración**: Activada / Desactivada.
- **Modo de pantalla**: Modo Normal / Modo Noche.
- **Idiomas**: Selector de 10 idiomas en 2 filas de 5 botones (🇪🇸 ES, 🇬🇧 EN, 🇵🇹 PT, 🇫🇷 FR, 🇩🇪 DE / 🇮🇹 IT, 🇺🇦 UK, 🇰🇷 KO, 🇯🇵 JA, 🇸🇦 AR).

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 6. 🎵 Sistema de Efectos de Sonido y Háptica

`ft_hangouts` incluye un gestor de sonido de baja latencia (`SoundManager`) construido sobre `SoundPool`:
- **Ajustes**: `sound_settings.wav` (Tono característico de engranaje/dial).
- **Pulsación de Botón**: `sound_click.wav` (Beep corto de 1400 Hz).
- **Mensaje Enviado**: `sound_sms_sent.wav` (Chime ascendente).
- **Mensaje Recibido**: `sound_sms_received.wav` (Doble notificación de alerta).
- **Contacto Creado**: `sound_contact_created.wav` (Fanfarria festiva de 5 notas).

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 7. 🌐 Motor Multilingüe (10 Idiomas · Español Predeterminado)

El idioma predeterminado de la aplicación es el **Español (`es`)**.
Es intercambiable dinámicamente desde el panel emergente de Ajustes:
- 🇪🇸 **Español (Predeterminado)** (`es`) | 🇬🇧 **English** (`en`) | 🇵🇹 **Português** (`pt`) | 🇫🇷 **Français** (`fr`) | 🇩🇪 **Deutsch** (`de`)
- 🇮🇹 **Italiano** (`it`) | 🇺🇦 **Українська** (`uk`) | 🇰🇷 **한국어** (`ko`) | 🇯🇵 **日本語** (`ja`) | 🇸🇦 **العربية** (`ar`)

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 8. 🗄️ Resumen de Base de Datos SQLite

El proyecto utiliza una base de datos SQLite relacional llamada **`ft_hangouts.db`**.

```sql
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

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 9. ⏱️ Gestión del Ciclo de Vida de la Aplicación

La clase `HangoutsApplication` intercepta los eventos globales de la aplicación mediante `Application.ActivityLifecycleCallbacks`.

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 10. 🚀 Compilación y Ejecución Rápida

```bash
# 1. Compilar la aplicación en modo Debug
./gradlew assembleDebug

# 2. Instalar en un emulador conectado
./gradlew installDebug

# 3. Iniciar la actividad principal vía ADB
adb shell am start -n com.ft_hangouts/.MainActivity
```

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 11. 📜 Licencia y Agradecimientos

Este proyecto ha sido desarrollado por estudiantes de **42 Málaga** como parte del plan de estudios de **42 Network**.
Quedan reservados todos los derechos según los términos académicos de la red 42.

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)
