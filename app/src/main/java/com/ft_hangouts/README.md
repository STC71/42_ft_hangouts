# 💻 PAQUETE PRINCIPAL — `com.ft_hangouts`

[![Android Activities](https://img.shields.io/badge/Android-Activities%20%26%20Application-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Programmatic UI](https://img.shields.io/badge/UI-100%25%20Kotlin%20Programmatic-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)

Este paquete contiene la clase personalizada de la aplicación (`HangoutsApplication`), las actividades de interfaz de usuario (`MainActivity` y `ConversationActivity`), el helper de la ventana modal de Ajustes (`SettingsDialogHelper`), el gestor de audio y opciones (`SoundManager`), el controlador de idiomas (`LocaleHelper`) y el receptor de estado de SMS (`SmsSentReceiver`).

---

## 📑 Tabla de Contenidos
- [1. 🚀 Componentes del Paquete](#1--componentes-del-paquete)
- [2. ⚙️ `SettingsDialogHelper.kt`: Panel Emergente de Ajustes](#2-️-settingsdialoghelperkt-panel-emergente-de-ajustes)
- [3. 🎵 `SoundManager.kt`: Gestor de Efectos de Audio y Opciones](#3--soundmanagerkt-gestor-de-efectos-de-audio-y-opciones)
- [4. ⏱️ `HangoutsApplication.kt`: Control del Ciclo de Vida](#4-️-hangoutsapplicationkt-control-del-ciclo-de-vida)
- [5. 👥 `MainActivity.kt`: Gestión de Contactos](#5--mainactivitykt-gestión-de-contactos)
- [6. 💬 `ConversationActivity.kt`: Chat SMS](#6--conversationactivitykt-chat-sms)
- [7. 🔗 Navegación e Interconexión](#7--navegación-e-interconexión)

---

## 1. 🚀 Componentes del Paquete

| Clase | Tipo | Responsabilidad Principal |
| :--- | :--- | :--- |
| **`HangoutsApplication`** | `Application` | Mide la salida a segundo plano mediante `ActivityLifecycleCallbacks`, inicializa `SoundManager` y muestra un `Toast` localizado al regresar. |
| **`MainActivity`** | `Activity` | Muestra la lista de contactos, administra las acciones CRUD, botón de Ajustes e interfaz programática. |
| **`ConversationActivity`** | `Activity` | Presenta la conversación SMS, botón volver transparente, botón de Ajustes y burbujas adaptadas a Modo Noche. |
| **`SettingsDialogHelper`** | `Object` | Genera la ventana emergente desplazable (`ScrollView`) con control de sonidos, vibración, Modo Noche y 10 idiomas en 2 filas. |
| **`SoundManager`** | `Object` | Inicializa y reutiliza `SoundPool` para cinco efectos cortos; usa `MediaPlayer` para melodías y persiste preferencias de sonido y apariencia. |
| **`LocaleHelper`** | `Object` | Aplica la configuración de idioma dinámicamente en tiempo de ejecución (Español predeterminado). |
| **`SmsSentReceiver`** | `BroadcastReceiver` | Escucha la confirmación del sistema sobre si un SMS fue enviado con éxito o falló. |

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)

---

## 2. ⚙️ `SettingsDialogHelper.kt`: Panel Emergente de Ajustes

Construye una ventana modal emergente accesible desde el icono `ic_settings.png` situado a la derecha de la cabecera en todas las pantallas.
- **Scrollable**: Envuelto en un `ScrollView` vertical para evitar cortes en orientación horizontal (*Landscape*).
- **Controles**:
  - Fila única de casillas para **Sonidos** y **Vibración**.
  - Selector de modo de pantalla (**Modo Normal** vs **Modo Noche** `#121824`).
  - Selector de 10 idiomas organizado en **2 filas de 5 botones**.
- **Cierre Nativo**: Se cierra de forma natural al pulsar fuera de la ventana.

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)

---

## 3. 🎵 `SoundManager.kt`: Gestor de Efectos de Audio y Opciones

Inicializa `SoundPool` una sola vez y lo reutiliza para cinco efectos cortos:
- `playSettings()`: Sonido de dial de ajustes (`sound_settings.wav`).
- `playClick()`: Sonido de pulsación de botón (`sound_click.wav`).
- `playSmsSent()`: Chime de SMS enviado (`sound_sms_sent.wav`).
- `playSmsReceived()`: Notificación de SMS recibido (`sound_sms_received.wav`).
- `playContactCreated()`: Fanfarria de contacto creado (`sound_contact_created.wav`).

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)

---

## 4. ⏱️ `HangoutsApplication.kt`: Control del Ciclo de Vida

Utiliza `registerActivityLifecycleCallbacks(this)` para detectar cuándo todas las
actividades han pasado a segundo plano y guardar esa marca temporal. Al regresar,
muestra un `Toast` localizado si existe una salida anterior registrada.

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)

---

## 5. 👥 `MainActivity.kt`: Gestión de Contactos

Construye una interfaz gráfica totalmente en Kotlin puro sin inflar vistas XML, adaptándose al Modo Noche y posicionando el icono de Ajustes a la derecha.

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)

---

## 6. 💬 `ConversationActivity.kt`: Chat SMS

Organiza la barra superior de cabecera con:
- **Izquierda**: Botón volver transparente `ic_back.png` (`imgs/volver.png`).
- **Centro**: Logotipo de 42 + Título de la conversación.
- **Derecha**: Botón de Ajustes `ic_settings.png`.

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)

---

## 7. 🔗 Navegación e Interconexión

- 🏠 [**Volver al README Principal**](../../../../../../README.md)
- 💡 [**Ver Detalles de Kotlin en este Paquete**](./Kotlin.md)
- 🗄️ [**Ir a la Capa de Datos (`data`)**](./data/README.md)
- 🧩 [**Ir a la Capa de Dominio (`domain`)**](./domain/README.md)
- 📡 [**Ir a Receptores (`receiver`)**](./receiver/README.md)

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)
