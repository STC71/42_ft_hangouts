# 💻 PAQUETE PRINCIPAL — `com.ft_hangouts`

[![Android Activities](https://img.shields.io/badge/Android-Activities%20%26%20Application-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Programmatic UI](https://img.shields.io/badge/UI-100%25%20Kotlin%20Programmatic-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)

Este paquete contiene la clase personalizada de la aplicación (`HangoutsApplication`), las actividades de interfaz de usuario (`MainActivity` y `ConversationActivity`) y el receptor de estado de SMS (`SmsSentReceiver`).

---

## 📑 Tabla de Contenidos
- [1. 🚀 Componentes del Paquete](#1--componentes-del-paquete)
- [2. ⏱️ `HangoutsApplication.kt`: Control del Ciclo de Vida](#2-️-hangoutsapplicationkt-control-del-ciclo-de-vida)
- [3. 👥 `MainActivity.kt`: Gestión de Contactos](#3--mainactivitykt-gestión-de-contactos)
- [4. 💬 `ConversationActivity.kt`: Chat SMS](#4--conversationactivitykt-chat-sms)
- [5. 📡 `SmsSentReceiver.kt`: Estado de Mensajes Sent](#5--smssentreceiverkt-estado-de-mensajes-sent)
- [6. 🔗 Navegación e Interconexión](#6--navegación-e-interconexión)

---

## 1. 🚀 Componentes del Paquete

| Clase | Tipo | Responsabilidad Principal |
| :--- | :--- | :--- |
| **`HangoutsApplication`** | `Application` | Mide la salida a segundo plano mediante `ActivityLifecycleCallbacks` y muestra un `Toast` al regresar. |
| **`MainActivity`** | `Activity` | Muestra la lista de contactos, administra las acciones CRUD y solicita permiso de recepción de SMS. |
| **`ConversationActivity`** | `Activity` | Presenta la conversación SMS con un contacto, valida la longitud del mensaje y lo envía. |
| **`SmsSentReceiver`** | `BroadcastReceiver` | Escucha la confirmación del sistema sobre si un SMS fue enviado con éxito o falló. |

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)

---

## 2. ⏱️ `HangoutsApplication.kt`: Control del Ciclo de Vida

Utiliza `registerActivityLifecycleCallbacks(this)` para realizar un seguimiento del número de actividades iniciadas (`startedActivities`). Cuando `startedActivities` llega a `0` y no se trata de una rotación de pantalla (`!activity.isChangingConfigurations`), guarda la marca de tiempo `System.currentTimeMillis()` en `SharedPreferences`.

```kotlin
private fun showLastBackgroundTime() {
    val timestamp = preferences.getLong(KEY_LAST_BACKGROUND, 0L)
    if (timestamp <= 0L) return

    val formatter = DateFormat.getDateTimeInstance(
        DateFormat.SHORT, DateFormat.MEDIUM, Locale.getDefault()
    )
    val formattedDate = formatter.format(Date(timestamp))
    Toast.makeText(
        applicationContext,
        getString(R.string.last_background_message, formattedDate),
        Toast.LENGTH_LONG
    ).show()
}
```

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)

---

## 3. 👥 `MainActivity.kt`: Gestión de Contactos

Construye una interfaz gráfica totalmente en Kotlin puro sin inflar vistas XML.
- **`createScreen()`**: Crea un `LinearLayout` vertical principal con cabecera personalizada, indicador numérico de contactos, mensaje para lista vacía, `ScrollView` y botón de adición.
- **`refreshContacts()`**: Consulta `ContactRepository.getAll()` y genera las filas dinámicamente.
- **`showContactForm()`**: Muestra un `AlertDialog` modal con campos de texto para crear o editar contactos.

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)

---

## 4. 💬 `ConversationActivity.kt`: Chat SMS

- Recibe los extras `EXTRA_CONTACT_ID`, `EXTRA_CONTACT_NAME` y `EXTRA_CONTACT_PHONE` a través del `Intent`.
- Diseña burbujas de chat diferenciadas por color y alineación:
  - **Salientes (OUTGOING)**: Color azul claro (`0xFFDCEBFA`), alineación a la derecha (`Gravity.END`).
  - **Entrantes (INCOMING)**: Color blanco (`0xFFFFFFFF`), alineación a la izquierda (`Gravity.START`).
- Valida que el mensaje no exceda un solo segmento SMS mediante `SmsManager.getDefault().divideMessage(body).size > 1`.

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)

---

## 5. 📡 `SmsSentReceiver.kt`: Estado de Mensajes Sent

Escucha el broadcast `com.ft_hangouts.SMS_SENT`. Extrae el ID del mensaje y actualiza su estado en SQLite a `SENT` (si `resultCode == Activity.RESULT_OK`) o a `FAILED`.

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)

---

## 6. 🔗 Navegación e Interconexión

- 🏠 [**Volver al README Principal**](../../../../../../README.md)
- 💡 [**Ver Detalles de Kotlin en este Paquete**](./Kotlin.md)
- 🗄️ [**Ir a la Capa de Datos (`data`)**](./data/README.md)
- 🧩 [**Ir a la Capa de Dominio (`domain`)**](./domain/README.md)
- 📡 [**Ir a Receptores (`receiver`)**](./receiver/README.md)

[⬆️ Volver arriba](#-paquete-principal--comft_hangouts)
