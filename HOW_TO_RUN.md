# 🚀 GUÍA COMPLETA DE EJECUCIÓN — ft_hangouts

[![Android Studio](https://img.shields.io/badge/Android%20Studio-2026.2.2%20(Rabbit%202)-3DDC84?style=for-the-badge&logo=androidstudio&logoColor=white)](https://developer.android.com/studio)
[![Gradle](https://img.shields.io/badge/Gradle-8.13-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org)
[![ADB](https://img.shields.io/badge/ADB-Android%20Debug%20Bridge-black?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tools/adb)

Esta guía detalla paso a paso cómo compilar, instalar, ejecutar y probar **ft_hangouts** utilizando dos métodos basados en emulación:
1. 🖥️ **Desde el entorno gráfico Android Studio**.
2. 💻 **Mediante la consola de terminal (CLI) y emuladores de Android**.

> 💡 **Nota de Entorno de Pruebas**: Todas las pruebas de recepción y envío de mensajería SMS se realizan **exclusivamente en emuladores de Android** mediante comandos ADB de simulación o interacción entre instancias virtuales.

---

## 📑 Tabla de Contenidos
- [1. ⚙️ Requisitos Previos del Sistema](#1-️-requisitos-previos-del-sistema)
- [2. 🖥️ Ejecución desde Android Studio (IDE)](#2-️-ejecución-desde-android-studio-ide)
- [3. 💻 Ejecución mediante Terminal CLI y Emulador](#3--ejecución-mediante-terminal-cli-y-emulador)
- [4. 🧪 Pruebas de Funcionalidades y Permisos en Emulador](#4--pruebas-de-funcionalidades-y-permisos-en-emulador)
  - [4.1 Permisos de SMS en Tiempo de Ejecución](#41-permisos-de-sms-en-tiempo-de-ejecución)
  - [4.2 Simulación de SMS Entrantes con ADB](#42-simulación-de-sms-entrantes-con-adb)
  - [4.3 Mensajería Bidireccional entre dos Emuladores](#43-mensajería-bidireccional-entre-dos-emuladores)
  - [4.4 Verificación del Ciclo de Vida y Toast Localizado](#44-verificación-del-ciclo-de-vida-y-toast-localizado)
- [5. 🔍 Inspección de la Base de Datos SQLite con `run-as`](#5--inspección-de-la-base-de-datos-sqlite-con-run-as)
- [6. 🛠️ Solución de Problemas Frecuentes](#6-️-solución-de-problemas-frecuentes)
- [7. 🔗 Enlaces a la Documentación del Proyecto](#7--enlaces-a-la-documentación-del-proyecto)

---

## 1. ⚙️ Requisitos Previos del Sistema

| Requisito | Versión Mínima | Versión del Proyecto |
| :--- | :--- | :--- |
| **Sistema Operativo** | Linux, macOS o Windows | Linux / macOS |
| **JDK (Java Development Kit)** | OpenJDK 17 | JDK 17 |
| **Android SDK** | API Level 23 (Android 6.0) | API Level 36 (Compile) / Target API 35 |
| **Gradle Wrapper** | Gradle 8.13 | **Gradle 8.13** (Incluido) |
| **Kotlin Plugin** | Kotlin 2.3.20 | **Kotlin 2.3.20** |
| **Entorno Recomendado** | Android Studio | **Android Studio 2026.2.2 (Rabbit 2)** |

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 2. 🖥️ Ejecución desde Android Studio (IDE)

### Paso 1: Abrir el Proyecto
1. Inicia **Android Studio** (Versión 2026.2.2 Rabbit 2 o superior).
2. Selecciona **Open** (o `File > Open...`).
3. Navega hasta la carpeta del proyecto `/ruta/a/ft_hangouts` y pulsa **OK**.
4. Espera a que se complete la sincronización inicial de Gradle (*Gradle Sync*).

### Paso 2: Crear e Iniciar un Dispositivo Virtual (AVD)
1. Abre el gestor de dispositivos: **Tools > Device Manager**.
2. Haz clic en **Create Device** (+).
3. Selecciona un perfil de hardware (por ejemplo, **Pixel 8**).
4. Elige una imagen del sistema con **Android 14 (API 34)** o **Android 15 (API 35)** (x86_64).
5. Pulsa **Finish** y arranca el emulador.

### Paso 3: Compilar y Ejecutar
1. En la barra superior, confirma que el módulo seleccionado sea **`app`** y la variante sea **`debug`**.
2. Selecciona el emulador encendido en el desplegable de dispositivos.
3. Haz clic en el botón verde de **Run** (▶) o presiona `Shift + F10`.

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 3. 💻 Ejecución mediante Terminal CLI y Emulador

### Paso 1: Compilar la Aplicación desde la Terminal
Navega a la raíz del proyecto y asigna permisos de ejecución al wrapper de Gradle:

```bash
cd /ruta/a/ft_hangouts
chmod +x gradlew

# Compilar el ejecutable APK en modo Debug
./gradlew clean assembleDebug
```
El ejecutable generado se ubicará en: `app/build/outputs/apk/debug/app-debug.apk`.

### Paso 2: Iniciar el Emulador por Consola
Para listar las máquinas virtuales disponibles:
```bash
$ANDROID_HOME/emulator/emulator -list-avds
```

Para arrancar el emulador en segundo plano:
```bash
$ANDROID_HOME/emulator/emulator -avd Nombre_De_Tu_Emulador &
```

Comprueba que ADB reconoce el emulador:
```bash
adb devices
```

### Paso 3: Instalar e Iniciar la App mediante ADB
```bash
# Instalar el APK en el emulador
./gradlew installDebug

# Iniciar la actividad principal (MainActivity)
adb shell am start -n com.ft_hangouts/.MainActivity
```

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 4. 🧪 Pruebas de Funcionalidades y Permisos en Emulador

### 4.1 Permisos de SMS en Tiempo de Ejecución
Al abrir la aplicación, se solicitarán los permisos de SMS.

- **Otorgar mediante ADB directamente**:
  ```bash
  adb shell pm grant com.ft_hangouts android.permission.RECEIVE_SMS
  adb shell pm grant com.ft_hangouts android.permission.SEND_SMS
  ```

---

### 4.2 Simulación de SMS Entrantes con ADB
Puedes simular el envío de un SMS desde cualquier número hacia el emulador:

```bash
adb emu sms send +34612345678 "¡Hola! Este es un mensaje de prueba en emulador."
```

**Comportamiento esperado**:
1. `SmsReceiver` intercepta el mensaje asíncronamente.
2. Si el número no existe, crea un nuevo contacto automáticamente.
3. El mensaje se guarda en SQLite y aparece en la pantalla de conversación.

---

### 4.3 Mensajería Bidireccional entre dos Emuladores
1. Inicia dos emuladores simultáneamente (`emulator-5554` y `emulator-5556`).
2. En `emulator-5554`, crea un contacto con el número `5556`.
3. Entra al chat y envía un mensaje.
4. El mensaje llegará en tiempo real a la segunda instancia virtual.

---

### 4.4 Verificación del Ciclo de Vida y Toast Localizado
1. Abre `ft_hangouts`.
2. Manda la app a segundo plano con el botón **Inicio** (*Home*) o mediante ADB:
   ```bash
   adb shell input keyevent KEYCODE_HOME
   ```
3. Espera 5 segundos.
4. Reabre la app:
   ```bash
   adb shell am start -n com.ft_hangouts/.MainActivity
   ```
5. **Resultado esperado**: Se mostrará un aviso flotante (`Toast`) en el idioma activo (por defecto Español):
   > *"La última vez que saliste de ft_hangouts fue el DD/MM/AA HH:MM:SS."*

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 5. 🔍 Inspección de la Base de Datos SQLite con `run-as`

Debido a los permisos de seguridad de Android en emuladores y dispositivos sin root, la base de datos se guarda en el espacio privado de la aplicación: `/data/data/com.ft_hangouts/databases/ft_hangouts.db`.

Para acceder a ella mediante ADB utilizando **`run-as`**:

```bash
# 1. Abrir la shell interactiva de la aplicación con run-as
adb shell "run-as com.ft_hangouts sqlite3 /data/data/com.ft_hangouts/databases/ft_hangouts.db"

# O acceder paso a paso:
adb shell
run-as com.ft_hangouts
sqlite3 databases/ft_hangouts.db

# 2. Consultar la lista de contactos
sqlite> SELECT id, first_name, last_name, phone FROM contacts;

# 3. Consultar los mensajes guardados
sqlite> SELECT id, contact_id, body, direction, status FROM messages;

# 4. Salir de la shell de SQLite
sqlite> .exit
```

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 6. 🛠️ Solución de Problemas Frecuentes

### ❓ P: `run-as` devuelve "Package 'com.ft_hangouts' is not debuggable".
- **Respuesta**: Asegúrate de haber compilado la versión de depuración con `./gradlew assembleDebug` o ejecutando desde Android Studio en modo Debug.

### ❓ P: ¿Cómo restablecer la aplicación y borrar la base de datos por completo?
- **Respuesta**: Ejecuta el comando de limpieza de datos de la app:
  ```bash
  adb shell pm clear com.ft_hangouts
  ```

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 7. 🔗 Enlaces a la Documentación del Proyecto

- 📖 [**README.md**](./README.md) — Visión general del proyecto, características y arquitectura.
- 💡 [**Kotlin.md**](./Kotlin.md) — Guía detallada sobre la sintaxis de Kotlin 2.3.20.
- 🗄️ [**SQLite.md**](./SQLite.md) — Manual accesible sobre la base de datos relacional.
- 🤖 [**AndroidFramework.md**](./AndroidFramework.md) — Arquitectura Android, 10 idiomas (Español predeterminado) e icono PNG personalizado del logotipo de 42.

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)
