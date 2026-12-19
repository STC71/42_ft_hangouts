# 🎨 ÁRBOL DE RECURSOS DE ANDROID — `app/src/main/res`

[![Android Resources](https://img.shields.io/badge/Android-Resource%20Tree-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/guide/topics/resources/providing-resources)
[![i18n Support](https://img.shields.io/badge/i18n-10%20Idiomas%20%C2%B7%20Espa%C3%B1ol%20predeterminado-FF6F00?style=for-the-badge&logo=googletranslate&logoColor=white)](https://developer.android.com)
[![SoundPool Audio](https://img.shields.io/badge/Audio-WAV%20Sound%20FX-FF4081?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)

Este subdirectorio contiene todos los **Recursos Multimedia, Gráficos, Cadenas Multilingües y Sonidos** utilizados por la aplicación nativa **`ft_hangouts`**.

---

## 📑 Tabla de Contenidos
- [1. 🌐 Internacionalización y Cadenas (`values/` y `values-*/`)](#1--internacionalización-y-cadenas-values-y-values-)
- [2. 🎵 Audio WAV (`raw/`)](#2--audio-wav-raw)
- [3. 🖼️ Recursos Gráficos (`drawable/` y `drawable-nodpi/`)](#3--recursos-gráficos-drawable-y-drawable-nodpi)
- [4. 📱 Icono de Aplicación del Lanzador (`mipmap-*/`)](#4--icono-de-aplicación-del-lanzador-mipmap-)
- [5. 🔗 Navegación e Interconexión con la Documentación](#5--navegación-e-interconexión-con-la-documentación)

---

## 1. 🌐 Internacionalización y Cadenas (`values/` y `values-*/`)

`ft_hangouts` almacena las cadenas de texto traducidas a **10 idiomas**, con **Español (`es`) como idioma predeterminado oficial**:

- `values/strings.xml`: Recurso base de respaldo de Android (English).
- `values-es/strings.xml`: **Español (Predeterminado de la app)**.
- `values-pt/strings.xml`: Português.
- `values-fr/strings.xml`: Français.
- `values-de/strings.xml`: Deutsch.
- `values-it/strings.xml`: Italiano.
- `values-uk/strings.xml`: Українська (Alfabeto Cirílico).
- `values-ko/strings.xml`: 한국어 (Alfabeto Hangul).
- `values-ja/strings.xml`: 日本語 (Alfabeto Kanji/Kana).
- `values-ar/strings.xml`: العربية (Alfabeto Árabe y direccionalidad RTL).
- `values/styles.xml`: Tema visual base de la aplicación (`AppTheme`).

[⬆️ Volver arriba](#-árbol-de-recursos-de-android--appsromainres)

---

## 2. 🎵 Audio WAV (`raw/`)

`SoundManager` carga cinco efectos cortos en `SoundPool`, apropiado para sonidos
breves que pueden reproducirse con poca latencia:
- `sound_click.wav`: Tap / Beep corto de pulsación de botón.
- `sound_sms_sent.wav`: Chime ascendente de mensaje enviado.
- `sound_sms_received.wav`: Notificación de SMS recibido estilo marimba.
- `sound_contact_created.wav`: Fanfarria al crear un contacto.
- `sound_settings.wav`: Tono mecanizado de apertura de Ajustes.

Las melodías `sound_app_start.wav` y `sound_welcome_start.wav` se reproducen con
`MediaPlayer`. `sound_welcome_chord.wav` también está en el catálogo, pero no
tiene una referencia desde el código Kotlin actual.

[⬆️ Volver arriba](#-árbol-de-recursos-de-android--appsromainres)

---

## 3. 🖼️ Recursos Gráficos (`drawable/` y `drawable-nodpi/`)

- `drawable/`: iconos `ic_back.png` y `ic_settings.png`.
- `drawable-nodpi/`: iconos de llamada, edición, borrado y salida, además de
  gráficos de bienvenida (`welcome_42_logo.png`, `welcome_42_logo_trimmed.png`
  y `welcome_app_logo.png`).

El calificador `nodpi` indica a Android que no ajuste automáticamente la escala
de estos recursos según la densidad de pantalla. Los iconos de `drawable/` sí
pueden participar en la selección habitual de recursos por densidad.

[⬆️ Volver arriba](#-árbol-de-recursos-de-android--appsromainres)

---

## 4. 📱 Icono de Aplicación del Lanzador (`mipmap-*/`)

Contiene las variantes en alta resolución PNG (`ic_launcher.png` e `ic_launcher_round.png`) del logotipo oficial de 42 generadas para los cubos de densidad de pantalla:
- `mipmap-mdpi/` (~160 dpi)
- `mipmap-hdpi/` (~240 dpi)
- `mipmap-xhdpi/` (~320 dpi)
- `mipmap-xxhdpi/` (~480 dpi)
- `mipmap-xxxhdpi/` (~640 dpi)

[⬆️ Volver arriba](#-árbol-de-recursos-de-android--appsromainres)

---

## 5. 🔗 Navegación e Interconexión con la Documentación

- 🏠 [**Volver al README de Main SourceSet**](../README.md)
- 📖 [**Volver al README Principal**](../../../../README.md)
- 🚀 [**Volver a HOW_TO_RUN.md**](../../../../HOW_TO_RUN.md)
- 🤖 [**Volver a AndroidFramework.md**](../../../../AndroidFramework.md)
- 💻 [**Ir a la Documentación de Código (`java/com/ft_hangouts`)**](../java/com/ft_hangouts/README.md)

[⬆️ Volver arriba](#-árbol-de-recursos-de-android--appsromainres)
