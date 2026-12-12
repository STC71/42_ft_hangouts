# 🚀 GUÍA COMPLETA DE EJECUCIÓN — ft_hangouts

[![Android Studio](https://img.shields.io/badge/Android%20Studio-2026.2.2%20(Rabbit%202)-3DDC84?style=for-the-badge&logo=androidstudio&logoColor=white)](https://developer.android.com/studio)
[![Gradle](https://img.shields.io/badge/Gradle-8.13-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org)
[![ADB](https://img.shields.io/badge/ADB-Android%20Debug%20Bridge-black?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tools/adb)

Esta guía detalla paso a paso cómo compilar, instalar, ejecutar y probar **ft_hangouts** utilizando los scripts de automatización divulgativos del proyecto:
1. 🖥️ **Lanzamiento en Emulador de Android**: Mediante `./run_emulator.sh` o Android Studio.
2. 📱 **Despliegue Automático en Móvil Físico**: Mediante el script automatizado `./run_android.sh`.

---

## 📑 Tabla de Contenidos
- [1. ⚙️ Requisitos Previos del Sistema](#1-️-requisitos-previos-del-sistema)
- [2. 🖥️ Ejecución mediante `./run_emulator.sh` o Android Studio](#2-️-ejecución-mediante-run_emulatorsh-o-android-studio)
- [3. 📱 Despliegue Automático en Móvil Físico (`./run_android.sh`)](#3--despliegue-automático-en-móvil-físico-run_androidsh)
- [4. 🧪 Pruebas de Funcionalidades y Permisos](#4--pruebas-de-funcionalidades-y-permisos)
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
| **Scripts Automatizados** | Bash shell | **`./run_emulator.sh`** y **`./run_android.sh`** |

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 2. 🖥️ Ejecución mediante `./run_emulator.sh` o Android Studio

### Opción A: Mediante el Lanzador Automatizado (`./run_emulator.sh`)
```bash
# Otorgar permisos e iniciar el emulador del proyecto
chmod +x run_emulator.sh
./run_emulator.sh
```

### Opción B: Desde el entorno gráfico Android Studio
1. Inicia **Android Studio**.
2. Selecciona **Open** (o `File > Open...`), elige la carpeta del proyecto y espera al *Gradle Sync*.
3. Selecciona tu emulador creado en el gestor de dispositivos (**Device Manager**).
4. Haz clic en el botón verde de **Run** (▶) o presiona `Shift + F10`.

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 3. 📱 Despliegue Automático en Móvil Físico (`./run_android.sh`)

Para instalar e iniciar automáticamente **ft_hangouts** en tu smartphone Android personal:

### Paso 1: Preparación Rápida del Móvil
1. Ve a **Ajustes > Acerca del teléfono** y pulsa **7 veces** en `Número de compilación`.
2. En **Opciones de desarrollador**, activa la casilla **Depuración por USB**.
3. Conecta el teléfono al ordenador mediante cable USB y acepta el mensaje *"¿Permitir depuración por USB?"*.

### Paso 2: Ejecutar el Desplegador Automatizado
```bash
chmod +x run_android.sh
./run_android.sh
```

El script guiará el proceso paso a paso:
1. Localiza el SDK y ADB en tu sistema.
2. Escanea la conexión con tu smartphone físico (mostrando marca, modelo e ID).
3. Compila el ejecutable APK Debug.
4. Instala la app en tu teléfono.
5. Otorga automáticamente los permisos requeridos (`RECEIVE_SMS`, `SEND_SMS`, `VIBRATE`).
6. Inicia `MainActivity` en la pantalla de tu móvil.

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 4. 🧪 Pruebas de Funcionalidades y Permisos

### 4.1 Permisos de SMS en Tiempo de Ejecución
- **Otorgar mediante ADB directamente**:
  ```bash
  adb shell pm grant com.ft_hangouts android.permission.RECEIVE_SMS
  adb shell pm grant com.ft_hangouts android.permission.SEND_SMS
  adb shell pm grant com.ft_hangouts android.permission.VIBRATE
  ```

---

### 4.2 Simulación de SMS Entrantes con ADB
Puedes simular el envío de un SMS desde cualquier número hacia tu dispositivo o emulador:

```bash
adb emu sms send +34612345678 "¡Hola! Este es un mensaje de prueba para ft_hangouts."
```

**Comportamiento esperado**:
1. `SmsReceiver` intercepta el mensaje asíncronamente.
2. Se activa la vibración de doble pulso y la notificación sonora `sound_sms_received.wav`.
3. Si el número no existe, crea un nuevo contacto automáticamente activando la fanfarria festiva `sound_contact_created.wav`.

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

Para acceder a la base de datos relacional mediante ADB utilizando **`run-as`**:

```bash
# 1. Abrir la shell interactiva de la aplicación con run-as
adb shell "run-as com.ft_hangouts sqlite3 /data/data/com.ft_hangouts/databases/ft_hangouts.db"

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

### ❓ P: `./run_android.sh` devuelve "No se ha detectado ningún teléfono móvil físico".
- **Respuesta**: Asegúrate de que el cable USB transmite datos y de haber aceptado la ventana emergente *"¿Permitir depuración por USB?"* en la pantalla del smartphone.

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
