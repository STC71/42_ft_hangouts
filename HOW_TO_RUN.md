# 🚀 GUÍA COMPLETA DE EJECUCIÓN — ft_hangouts

[![Android Studio](https://img.shields.io/badge/Android%20Studio-Ladybug%20%7C%202024.2.1-3DDC84?style=for-the-badge&logo=androidstudio&logoColor=white)](https://developer.android.com/studio)
[![Gradle](https://img.shields.io/badge/Gradle-8.11.1-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org)
[![ADB](https://img.shields.io/badge/ADB-Android%20Debug%20Bridge-black?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tools/adb)

Esta guía detalla paso a paso cómo compilar, instalar, ejecutar y probar **ft_hangouts** utilizando tres métodos:
1. 🖥️ **Desde el entorno gráfico Android Studio**.
2. 💻 **Mediante la consola de terminal (CLI) y emulador de Android**.
3. 📱 **Pasando e instalando el proyecto en un dispositivo móvil físico compatible**.

---

## 📑 Tabla de Contenidos
- [1. ⚙️ Requisitos Previos del Sistema](#1-️-requisitos-previos-del-sistema)
- [2. 🖥️ Ejecución desde Android Studio (IDE)](#2-️-ejecución-desde-android-studio-ide)
- [3. 💻 Ejecución mediante Terminal CLI y Emulador](#3--ejecución-mediante-terminal-cli-y-emulador)
- [4. 📱 Despliegue en un Dispositivo Móvil Físico](#4--despliegue-en-un-dispositivo-móvil-físico)
- [5. 🧪 Pruebas de Funcionalidades y Permisos](#5--pruebas-de-funcionalidades-y-permisos)
  - [5.1 Permisos de SMS en Tiempo de Ejecución](#51-permisos-de-sms-en-tiempo-de-ejecución)
  - [5.2 Simulación de SMS Entrantes con ADB](#52-simulación-de-sms-entrantes-con-adb)
  - [5.3 Mensajería entre dos Emuladores](#53-mensajería-entre-dos-emuladores)
  - [5.4 Verificación del Ciclo de Vida y Toast](#54-verificación-del-ciclo-de-vida-y-toast)
- [6. 🔍 Inspección de la Base de Datos SQLite](#6--inspección-de-la-base-de-datos-sqlite)
- [7. 🛠️ Solución de Problemas Frecuentes](#7-️-solución-de-problemas-frecuentes)
- [8. 🔗 Enlaces a la Documentación del Proyecto](#8--enlaces-a-la-documentación-del-proyecto)

---

## 1. ⚙️ Requisitos Previos del Sistema

| Requisito | Versión Mínima | Versión Recomendada |
| :--- | :--- | :--- |
| **Sistema Operativo** | Linux (Ubuntu/Debian/Arch), macOS o Windows 10/11 | Linux / macOS |
| **JDK (Java Development Kit)** | OpenJDK 17 | JDK 17 (Temurin / JetBrains runtime) |
| **Android SDK** | API Level 23 (Android 6.0) | API Level 36 (Compile) / Target API 35 |
| **Herramientas de Plataforma** | `adb`, `fastboot`, Android Emulator | Android SDK Platform-Tools 35+ |

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 2. 🖥️ Ejecución desde Android Studio (IDE)

### Paso 1: Abrir el Proyecto
1. Inicia **Android Studio**.
2. En la pantalla de bienvenida, selecciona **Open** (o `File > Open...`).
3. Navega hasta la carpeta raíz del proyecto `/ruta/a/ft_hangouts` y haz clic en **OK**.
4. Espera a que Android Studio complete la sincronización de Gradle (*Gradle Sync*).

### Paso 2: Configurar un Dispositivo Virtual (AVD)
1. Abre el gestor de dispositivos: **Tools > Device Manager**.
2. Haz clic en **Create Device** (+).
3. Selecciona un perfil de hardware (ejemplo: **Pixel 8**).
4. Elige una imagen del sistema con **Android 14 (API 34)** o **Android 15 (API 35)** (x86_64).
5. Haz clic en **Finish**.

### Paso 3: Compilar y Ejecutar
1. En la barra superior, asegúrate de que el módulo seleccionado sea **`app`** y la variante de compilación sea **`debug`**.
2. Selecciona tu emulador creado en el desplegable de dispositivos.
3. Haz clic en el botón verde de **Run** (▶) o presiona `Shift + F10`.
4. La aplicación se compilará, se instalará en el emulador y se abrirá automáticamente.

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 3. 💻 Ejecución mediante Terminal CLI y Emulador

Si prefieres trabajar desde la terminal sin abrir la interfaz de Android Studio:

### Paso 1: Compilar la Aplicación desde la Terminal
Navega a la raíz del proyecto y dale permisos de ejecución al wrapper de Gradle:

```bash
cd /ruta/a/ft_hangouts
chmod +x gradlew

# Compilar el ejecutable APK en modo Debug
./gradlew clean assembleDebug
```
El archivo ejecutable generado estará en: `app/build/outputs/apk/debug/app-debug.apk`.

### Paso 2: Iniciar el Emulador desde la Terminal
Para listar los emuladores instalados en tu sistema:
```bash
$ANDROID_HOME/emulator/emulator -list-avds
```

Para arrancar el emulador en segundo plano:
```bash
$ANDROID_HOME/emulator/emulator -avd Nombre_De_Tu_Emulador &
```

Verifica que ADB reconoce el emulador encendido:
```bash
adb devices
```
*(Deberías ver `emulator-5554 device` en la lista).*

### Paso 3: Instalar e Iniciar la App mediante ADB
```bash
# Instalar el APK en el emulador
./gradlew installDebug

# Iniciar la actividad principal (MainActivity)
adb shell am start -n com.ft_hangouts/.MainActivity
```

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 4. 📱 Despliegue en un Dispositivo Móvil Físico

Para pasar y ejecutar **ft_hangouts** en tu smartphone Android personal:

### Paso 1: Activar las Opciones de Desarrollador en el Móvil
1. En tu teléfono móvil Android, abre **Ajustes > Acerca del teléfono**.
2. Busca la casilla **Número de compilación** y pulsa sobre ella **7 veces seguidas**.
3. Verás el mensaje: *"¡Ahora eres desarrollador!"*.

### Paso 2: Activar la Depuración por USB
1. Ve a **Ajustes > Sistema > Opciones para desarrolladores** (o *Ajustes adicionales > Opciones de desarrollador*).
2. Activa la opción **Depuración por USB** (*USB Debugging*).
3. Conecta el teléfono al ordenador mediante un cable USB.
4. En la pantalla del móvil aparecerá la ventana: *¿Permitir depuración por USB?*. Marca **Permitir siempre desde este ordenador** y pulsa **Aceptar**.

### Paso 3: Instalar la App en el Móvil
Comprueba desde la terminal que tu ordenador reconoce tu teléfono móvil:
```bash
adb devices
```
*(Debería aparecer el número de serie de tu smartphone).*

Ejecuta la instalación directa:
```bash
./gradlew installDebug
```
O de forma alternativa, instala el APK directamente mediante ADB:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Paso 4: Transferir el archivo APK manualmente al Móvil (Sin cable ADB)
Si deseas enviar la aplicación a otro dispositivo móvil mediante correo, Telegram o almacenamiento:
1. Copia el archivo `app/build/outputs/apk/debug/app-debug.apk`.
2. Envíalo al teléfono móvil.
3. En el teléfono, abre el archivo `.apk` desde el explorador de archivos.
4. Si el sistema lo solicita, autoriza a la app de archivos para *Instalar aplicaciones de fuentes desconocidas*.
5. Abre **ft_hangouts** desde el cajón de aplicaciones de tu móvil.

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 5. 🧪 Pruebas de Funcionalidades y Permisos

### 5.1 Permisos de SMS en Tiempo de Ejecución
Al abrir la aplicación por primera vez, `ft_hangouts` solicitará permisos para recibir y enviar SMS.

- **Conceder mediante la interfaz gráfica**: Pulsa en **Continuar** y luego en **Permitir**.
- **Conceder instantáneamente vía ADB**:
  ```bash
  adb shell pm grant com.ft_hangouts android.permission.RECEIVE_SMS
  adb shell pm grant com.ft_hangouts android.permission.SEND_SMS
  ```

---

### 5.2 Simulación de SMS Entrantes con ADB
Puedes simular el envío de un SMS desde cualquier número de teléfono hacia tu emulador:

```bash
adb emu sms send +34612345678 "¡Hola! Este es un mensaje SMS de prueba para ft_hangouts."
```

**Comportamiento esperado**:
1. `SmsReceiver` intercepta la señal en segundo plano.
2. Si `+34612345678` no existe en tus contactos, se crea automáticamente un nuevo contacto.
3. El mensaje se guarda en la base de datos SQLite y se muestra en la pantalla de conversación.

---

### 5.3 Mensajería entre dos Emuladores
1. Inicia dos emuladores simultáneamente (`emulator-5554` y `emulator-5556`).
2. En `emulator-5554`, crea un contacto con el número de teléfono `5556`.
3. Entra en el chat y envía un mensaje.
4. Observa cómo el mensaje llega en tiempo real a `emulator-5556`.

---

### 5.4 Verificación del Ciclo de Vida y Toast
1. Abre `ft_hangouts`.
2. Pulsa el botón **Inicio** (*Home*) del teléfono para mandar la app a segundo plano, o ejecuta:
   ```bash
   adb shell input keyevent KEYCODE_HOME
   ```
3. Espera 5 segundos.
4. Vuelve a abrir `ft_hangouts`:
   ```bash
   adb shell am start -n com.ft_hangouts/.MainActivity
   ```
5. **Resultado esperado**: Aparecerá un mensaje flotante (`Toast`) en la parte inferior notificando:
   > *"La última vez que saliste de ft_hangouts fue el DD/MM/AA HH:MM:SS."*

*(Nota: Rotar la pantalla del dispositivo no activará este mensaje gracias a la protección contra cambios de configuración).*

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 6. 🔍 Inspección de la Base de Datos SQLite

Todos los contactos y mensajes se almacenan localmente en la ruta: `/data/data/com.ft_hangouts/databases/ft_hangouts.db`.

Puedes consultar las tablas en tiempo real con `sqlite3` vía ADB:

```bash
# Abrir la consola SQLite del dispositivo
adb shell sqlite3 /data/data/com.ft_hangouts/databases/ft_hangouts.db

# Consultar contactos guardados
sqlite> SELECT id, first_name, last_name, phone, email FROM contacts;

# Consultar mensajes guardados
sqlite> SELECT id, contact_id, sender, body, direction, status FROM messages;

# Salir de SQLite
sqlite> .exit
```

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 7. 🛠️ Solución de Problemas Frecuentes

### ❓ P: Al enviar un SMS en un móvil físico me sale "Error de envío".
- **Respuesta**: Asegúrate de que tu tarjeta SIM física tiene saldo/cobertura SMS y de haber aceptado el permiso `SEND_SMS` en el diálogo de Android.

### ❓ P: El emulador no recibe los comandos `adb emu sms send`.
- **Respuesta**: Verifica que solo hay un emulador conectado ejecutando `adb devices`. Si hay varios, especifica el puerto: `adb -s emulator-5554 emu sms send +34600000000 "Test"`.

### ❓ P: ¿Cómo restablecer la aplicación y borrar la base de datos por completo?
- **Respuesta**: Ejecuta el comando de limpieza de datos de la app:
  ```bash
  adb shell pm clear com.ft_hangouts
  ```

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)

---

## 8. 🔗 Enlaces a la Documentación del Proyecto

- 📖 [**README.md**](./README.md) — Visión general del proyecto, características y arquitectura.
- 💡 [**Kotlin.md**](./Kotlin.md) — Guía detallada sobre la sintaxis de Kotlin, UI programática y ciclos de vida.
- 🗄️ [**SQLite.md**](./SQLite.md) — Manual accesible e intuitivo sobre la base de datos de la aplicación.

[⬆️ Volver arriba](#-guía-completa-de-ejecución--ft_hangouts)
