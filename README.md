# 📱 ft_hangouts — Aplicación Nativa de Contactos y Mensajería SMS

[![Android SDK](https://img.shields.io/badge/Android%20SDK-API%2036%20%7C%20Min%2023-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![SQLite](https://img.shields.io/badge/SQLite-Database%20Engine-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://www.sqlite.org)
[![Gradle](https://img.shields.io/badge/Gradle-8.11.1-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org)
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
- [5. 🗄️ Resumen de Base de Datos SQLite](#5--resumen-de-base-de-datos-sqlite)
- [6. ⏱️ Gestión del Ciclo de Vida de la Aplicación](#6--gestión-del-ciclo-de-vida-de-la-aplicación)
- [7. 📲 Sistema de Mensajería SMS](#7--sistema-de-mensajería-sms)
- [8. 🚀 Compilación y Ejecución Rápida](#8--compilación-y-ejecución-rápida)
- [9. 📜 Licencia y Agradecimientos](#9--licencia-y-agradecimientos)

---

## 1. 🎯 Visión General e Historia del Proyecto

**ft_hangouts** es una aplicación nativa de Android desarrollada dentro del plan de estudios principal de la red **42 Network** (42 Málaga). Su propósito es implementar un cliente completo de mensajería SMS y gestión de contactos utilizando tecnologías nativas de Android sin librerías externas de terceros.

El proyecto destaca por su **interfaz de usuario 100% programática en Kotlin**, prescindiendo de archivos XML de layout. Cada vista, botón, lista e input se construye y posiciona dinámicamente en código, lo que garantiza un control absoluto sobre el árbol de vistas, menor huella de memoria y compilación optimizada.

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 2. ✨ Funcionalidades Principales

| Funcionalidad | Descripción | Componentes Involucrados |
| :--- | :--- | :--- |
| **👤 Gestión de Contactos (CRUD)** | Crear, consultar, editar y eliminar contactos con nombre, apellidos, teléfono, email, dirección y notas. | `MainActivity`, `ContactRepository`, `DatabaseHelper` |
| **💬 Mensajería SMS Bidireccional** | Enviar y recibir mensajes SMS en tiempo real vinculados automáticamente a los contactos. | `ConversationActivity`, `SmsReceiver`, `SmsSentReceiver`, `MessageRepository` |
| **⏱️ Monitor de Salida a Segundo Plano** | Muestra un mensaje `Toast` con la fecha/hora exacta en la que se dejó la aplicación al regresar a ella. | `HangoutsApplication`, `Application.ActivityLifecycleCallbacks` |
| **🎨 Interfaz 100% Programática** | Diseño UI construido completamente en Kotlin puro sin archivos XML de layout. | `LinearLayout`, `TextView`, `EditText`, `ScrollView`, `Button` |
| **🌐 Soporte Multilingüe** | Internacionalización nativa con soporte para Español e Inglés. | `res/values/strings.xml`, `res/values-es/strings.xml` |
| **🗄️ Persistencia Relacional** | Base de datos SQLite con claves foráneas, borrado en cascada e índices optimizados. | `ft_hangouts.db`, `DatabaseContract` |

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 3. 🏗️ Arquitectura y Patrones de Diseño

El proyecto aplica una **Arquitectura en Capas Limpias** (*Clean Layered Architecture*):

```mermaid
graph TD
    subgraph Capa de Presentación / UI
        MA[MainActivity - Lista de Contactos]
        CA[ConversationActivity - Chat SMS]
        HA[HangoutsApplication - Lifecycle Tracker]
    end

    subgraph Capa de Receptores de Sistema
        SR[SmsReceiver - Interceptor SMS Entrante]
        SSR[SmsSentReceiver - Confirmación de Envío]
    end

    subgraph Capa de Dominio
        CModel[Modelo Contact]
        MModel[Modelo Message]
    end

    subgraph Capa de Datos / Persistencia
        CR[ContactRepository]
        MR[MessageRepository]
        DH[DatabaseHelper - SQLiteOpenHelper]
        DB[(Base de Datos SQLite: ft_hangouts.db)]
    end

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

Toda la documentación del proyecto sigue una línea estética, estructural y pedagógica uniforme. Puedes profundizar en cada aspecto del proyecto mediante los siguientes documentos:

### 📚 Documentación Principal de la Raíz:
- 📖 [**HOW_TO_RUN.md**](./HOW_TO_RUN.md) — Guía detallada paso a paso para ejecutar el proyecto desde Android Studio, mediante línea de comandos (CLI) con emulador y para desplegarlo en un móvil físico.
- 💡 [**Kotlin.md**](./Kotlin.md) — Guía técnica completa sobre los patrones y características de Kotlin utilizados (Null Safety, Data Classes, Scope Functions, Concurrencia, UI Programática).
- 🗄️ [**SQLite.md**](./SQLite.md) — Manual amigable sobre SQLite en Android, explicado con analogías cotidianas, esquemas SQL, transacciones y repositorios.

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

## 5. 🗄️ Resumen de Base de Datos SQLite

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

## 6. ⏱️ Gestión del Ciclo de Vida de la Aplicación

La clase `HangoutsApplication` intercepta los eventos globales de la aplicación mediante `Application.ActivityLifecycleCallbacks`.

```kotlin
override fun onActivityStopped(activity: Activity) {
    startedActivities = (startedActivities - 1).coerceAtLeast(0)

    // Si no quedan actividades iniciadas y NO es una rotación de pantalla
    if (startedActivities == 0 && !activity.isChangingConfigurations) {
        preferences.edit()
            .putLong(KEY_LAST_BACKGROUND, System.currentTimeMillis())
            .apply()
    }
}
```

Al volver a entrar a la aplicación, se calcula el tiempo guardado y se muestra un aviso flotante (`Toast`) informando al usuario la fecha y hora exacta en la que se envió la app a segundo plano.

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 7. 📲 Sistema de Mensajería SMS

1. **Recepción Asíncrona**: `SmsReceiver` intercepta la acción `android.provider.Telephony.SMS_RECEIVED`. Utiliza `goAsync()` para delegar las operaciones de base de datos a un hilo secundario sin bloquear la interfaz.
2. **Emparejamiento de Contactos**: Si llega un SMS de un número no guardado, se crea automáticamente un nuevo contacto con dicho número.
3. **Estado de Envío**: `SmsSentReceiver` recibe las confirmaciones del sistema operativo y actualiza el estado del mensaje a `SENT` o `FAILED`.

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 8. 🚀 Compilación y Ejecución Rápida

```bash
# 1. Compilar la aplicación en modo Debug
./gradlew assembleDebug

# 2. Instalar en un emulador o dispositivo conectado
./gradlew installDebug

# 3. Iniciar la actividad principal vía ADB
adb shell am start -n com.ft_hangouts/.MainActivity
```

Para obtener la guía paso a paso sobre cómo ejecutar desde **Android Studio GUI**, **Emulación con comandos de Terminal** o **Pasar el proyecto a un móvil físico**, consulta [HOW_TO_RUN.md](./HOW_TO_RUN.md).

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)

---

## 9. 📜 Licencia y Agradecimientos

Este proyecto ha sido desarrollado por estudiantes de **42 Málaga** como parte del plan de estudios de **42 Network**.
Quedan reservados todos los derechos según los términos académicos de la red 42.

[⬆️ Volver arriba](#-ft_hangouts--aplicación-nativa-de-contactos-y-mensajería-sms)
