# 🎯 CONJUNTO PRINCIPAL DE FUENTES — `app/src/main`

[![Android Main SourceSet](https://img.shields.io/badge/Android-Main%20SourceSet-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Manifest & Code](https://img.shields.io/badge/Code-Java%20%2F%20Kotlin%20%2B%20Res-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)

Este subdirectorio constituye el **SourceSet Principal** (*Main SourceSet*) de la aplicación nativa **`ft_hangouts`**. Agrupa el manifiesto de Android, las clases de código fuente en Kotlin y el árbol completo de recursos multilingües y multimedia.

---

## 📑 Tabla de Contenidos
- [1. 📜 Manifiesto de la Aplicación (`AndroidManifest.xml`)](#1--manifiesto-de-la-aplicación-androidmanifestxml)
- [2. 💻 Código Fuente Kotlin (`java/com/ft_hangouts/`)](#2--código-fuente-kotlin-javacomft_hangouts)
- [3. 🌐 Recursos de la Aplicación (`res/`)](#3--recursos-de-la-aplicación-res)
- [4. 🔗 Navegación e Interconexión con la Documentación](#4--navegación-e-interconexión-con-la-documentación)

---

## 1. 📜 Manifiesto de la Aplicación (`AndroidManifest.xml`)

El manifiesto define los metadatos principales requeridos por el sistema operativo Android:
- **Icono del Lanzador**: Registrado en formato PNG transparente para todas las densidades mipmap (`android:icon="@mipmap/ic_launcher"` y `android:roundIcon="@mipmap/ic_launcher_round"`).
- **Permisos de Sistema**: `RECEIVE_SMS`, `SEND_SMS`, `CALL_PHONE` y `VIBRATE`.
- **Actividades Declaradas**: `.MainActivity` (lanzadora principal) y `.ConversationActivity` (pantalla de chat).
- **Receptores Declarados**: `.receiver.SmsReceiver` (escuchador asíncrono `SMS_RECEIVED`) y `.SmsSentReceiver`.

[⬆️ Volver arriba](#-conjunto-principal-de-fuentes--appsromain)

---

## 2. 💻 Código Fuente Kotlin (`java/com/ft_hangouts/`)

Contiene la arquitectura dividida en capas del proyecto:
- `java/com/ft_hangouts/`: Actividades de UI, `SettingsDialogHelper`, `SoundManager` y `LocaleHelper`.
- `java/com/ft_hangouts/data/`: Helper de base de datos SQLite y repositorios.
- `java/com/ft_hangouts/domain/`: Modelos de datos inmutables (`Contact`, `Message`).
- `java/com/ft_hangouts/receiver/`: Receptores asíncronos y respuesta háptica.

[⬆️ Volver arriba](#-conjunto-principal-de-fuentes--appsromain)

---

## 3. 🌐 Recursos de la Aplicación (`res/`)

Agrupa los recursos multilingües en 10 idiomas (Español predeterminado), archivos de audio WAV sintetizados, iconos transparentes de interfaz y gráficos de lanzador mipmap.

[⬆️ Volver arriba](#-conjunto-principal-de-fuentes--appsromain)

---

## 4. 🔗 Navegación e Interconexión con la Documentación

- 🏠 [**Volver al README del Módulo App**](../../README.md)
- 📖 [**Volver al README Principal**](../../../README.md)
- 🚀 [**Volver a HOW_TO_RUN.md**](../../../HOW_TO_RUN.md)
- 💡 [**Volver a Kotlin.md**](../../../Kotlin.md)
- 🗄️ [**Volver a SQLite.md**](../../../SQLite.md)
- 🤖 [**Volver a AndroidFramework.md**](../../../AndroidFramework.md)
- 💻 [**Ir a la Documentación del Código Java/Kotlin (`java/com/ft_hangouts`)**](./java/com/ft_hangouts/README.md)
- 🎨 [**Ir a la Documentación de Recursos (`res`)**](./res/README.md)

[⬆️ Volver arriba](#-conjunto-principal-de-fuentes--appsromain)
