# 📡 RECEPTORES DE BROADCAST — `com.ft_hangouts.receiver`

[![BroadcastReceiver](https://img.shields.io/badge/Android-BroadcastReceiver-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Async Processing](https://img.shields.io/badge/Async-goAsync()%20%2B%20Executors-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)

Este paquete contiene los componentes interceptores de eventos del sistema Android, específicamente el receptor asíncrono para mensajes SMS entrantes **`SmsReceiver`**.

---

## 📑 Tabla de Contenidos
- [1. 📲 `SmsReceiver.kt`: Interceptor de SMS Entrantes](#1--smsreceiverkt-interceptor-de-sms-entrantes)
- [2. ⚡ Procesamiento Asíncrono con `goAsync()`](#2--procesamiento-asíncrono-con-goasync)
- [3. 👤 Algoritmo de Emparejamiento Automático de Contactos](#3--algoritmo-de-emparejamiento-automático-de-contactos)
- [4. 🔗 Navegación e Interconexión](#4--navegación-e-interconexión)

---

## 1. 📲 `SmsReceiver.kt`: Interceptor de SMS Entrantes

Escucha la intención broadcast `android.provider.Telephony.SMS_RECEIVED`. 
Cuando el sistema operativo recibe un SMS, activa el método `onReceive(context, intent)` de esta clase.

```kotlin
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        
        val smsParts = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        // ...
    }
}
```

[⬆️ Volver arriba](#-receptores-de-broadcast--comft_hangoutsreceiver)

---

## 2. ⚡ Procesamiento Asíncrono con `goAsync()`

Los receptores de broadcast predeterminados se ejecutan en el **hilo principal de UI**. Para evitar bloqueos o un error ANR (*Application Not Responding*) al consultar la base de datos SQLite, `SmsReceiver` utiliza **`goAsync()`**:

```kotlin
val pendingResult = goAsync()
val appContext = context.applicationContext

executor.execute {
    try {
        // Consultas y escrituras en SQLite en hilo secundario
    } finally {
        pendingResult.finish() // Informa al SO que la tarea asíncrona concluyó
    }
}
```

- **`executor`**: Un `SingleThreadExecutor` estático que procesa los mensajes entrantes de forma secuencial y ordenada en un hilo de fondo.

[⬆️ Volver arriba](#-receptores-de-broadcast--comft_hangoutsreceiver)

---

## 3. 👤 Algoritmo de Emparejamiento Automático de Contactos

1. Normaliza el número de teléfono del remitente conservando únicamente dígitos (`normalizePhone`).
2. Busca en la base de datos si existe algún contacto coincidente con ese número normalizado.
3. **Si el contacto existe**: Registra el mensaje entrante bajo su `contact_id`.
4. **Si el contacto NO existe**: Inserta automáticamente un nuevo contacto cuyo nombre y teléfono corresponden al número remitente, y luego vincula el mensaje.

[⬆️ Volver arriba](#-receptores-de-broadcast--comft_hangoutsreceiver)

---

## 4. 🔗 Navegación e Interconexión

- 🏠 [**Volver al README Principal**](../../../../../../../README.md)
- 💻 [**Ir al Paquete Principal (`com/ft_hangouts`)**](../README.md)
- 🗄️ [**Ir a la Capa de Datos (`data`)**](../data/README.md)
- 🧩 [**Ir a la Capa de Dominio (`domain`)**](../domain/README.md)

[⬆️ Volver arriba](#-receptores-de-broadcast--comft_hangoutsreceiver)
