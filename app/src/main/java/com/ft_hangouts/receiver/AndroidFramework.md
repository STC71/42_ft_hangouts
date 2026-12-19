# 📡 FRAMEWORK ANDROID EN RECEPTORES — `com.ft_hangouts.receiver`

[![BroadcastReceiver](https://img.shields.io/badge/Android-BroadcastReceiver-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Haptics](https://img.shields.io/badge/Haptics-Vibrator%20Engine-E91E63?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)

Este documento detalla la interacción de la capa de receptores con el Framework de Android, el procesamiento asíncrono off-UI thread, la respuesta háptica y las notificaciones sonoras.

---

## 📑 Tabla de Contenidos
- [1. 📲 Intercepción de SMS con `SmsReceiver`](#1--intercepción-de-sms-con-smsreceiver)
- [2. ⚡ Ejecución Asíncrona con `goAsync()`](#2--ejecución-asíncrona-con-goasync)
- [3. 📳 Respuesta Háptica de Vibración (`Vibrator`)](#3--respuesta-háptica-de-vibración-vibrator)
- [4. 🎵 Disparo de Notificaciones Sonoras (`SoundManager`)](#4--disparo-de-notificaciones-sonoras-soundmanager)
- [5. 🔗 Navegación e Interconexión](#5--navegación-e-interconexión)

---

## 1. 📲 Intercepción de SMS con `SmsReceiver`

Escucha la acción `android.provider.Telephony.SMS_RECEIVED`, que el código consulta
mediante `Telephony.Sms.Intents.SMS_RECEIVED_ACTION`. Android entrega las partes
del mensaje como `SmsMessage`; el receptor combina sus cuerpos para reconstruir
un SMS largo y toma la marca temporal y el remitente de la primera parte.

[⬆️ Volver arriba](#-framework-android-en-receptores--comft_hangoutsreceiver)

---

## 2. ⚡ Ejecución Asíncrona con `goAsync()`

El método `onReceive()` debe terminar rápidamente. Aquí `goAsync()` conserva
temporalmente el resultado del broadcast mientras un `SingleThreadExecutor` procesa
la base de datos fuera del hilo principal. La tarea llama a `finish()` en todos los
caminos de salida para indicar al sistema que ha terminado; no es una cola de trabajo
persistente y el procesamiento asíncrono debe ser breve.

[⬆️ Volver arriba](#-framework-android-en-receptores--comft_hangoutsreceiver)

---

## 3. 📳 Respuesta Háptica de Vibración (`Vibrator`)

Si `SoundManager.isVibrationEnabled(appContext)` está activo, `SmsReceiver` invoca el servicio de vibración del sistema con un patrón de doble pulso `[0, 200, 100, 300]`:

```kotlin
if (SoundManager.isVibrationEnabled(appContext)) {
    triggerVibration(appContext)
}
```

[⬆️ Volver arriba](#-framework-android-en-receptores--comft_hangoutsreceiver)

---

## 4. 🎵 Disparo de Notificaciones Sonoras (`SoundManager`)

- Si el mensaje proviene de un contacto existente: Reproduce `sound_sms_received.wav`.
- Si el mensaje crea automáticamente un nuevo contacto: Reproduce la fanfarria festiva `sound_contact_created.wav`.

[⬆️ Volver arriba](#-framework-android-en-receptores--comft_hangoutsreceiver)

---

## 5. 🔗 Navegación e Interconexión

- 🏠 [**Volver al README de Receptores**](./README.md)
- 🤖 [**Volver a la Guía Global de AndroidFramework.md**](../../../../../../../AndroidFramework.md)
- 📖 [**Volver al README Principal**](../../../../../../../README.md)

[⬆️ Volver arriba](#-framework-android-en-receptores--comft_hangoutsreceiver)
