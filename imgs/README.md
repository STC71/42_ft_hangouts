# 🖼️ RECURSOS GRÁFICOS Y ASSETS DE ORIGEN — `imgs/`

[![Image Assets](https://img.shields.io/badge/Graphics-Image%20Assets-FF6F00?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)

Este subdirectorio contiene las **Imágenes, Logotipos e Iconos de Origen** del proyecto **`ft_hangouts`**.

---

## 📑 Tabla de Contenidos
- [1. 🖼️ Inventario de Archivos Gráficos](#1-️-inventario-de-archivos-gráficos)
- [2. ⚙️ Procesamiento e Integración en la App](#2-️-procesamiento-e-integración-en-la-app)
- [3. 🔗 Navegación e Interconexión con la Documentación](#3--navegación-e-interconexión-con-la-documentación)

---

## 1. 🖼️ Inventario de Archivos Gráficos

| Nombre de Archivo | Formato | Dimensión | Descripción y Uso en el Proyecto |
| :--- | :--- | :--- | :--- |
| **`app-icon-for-android.jpg`** | JPG | 1024x1024 px | Imagen de origen de alta definición del **logotipo oficial de 42**. Utilizada para generar los PNGs del lanzador en `res/mipmap-*/`. |
| **`icono.gif`** | GIF | 483x457 px | Logotipo de 42 con transparencia de fondo. |
| **`icono.jpg`** | JPG | 483x457 px | Gráfico alternativo del logotipo de 42. |
| **`icono_42_fT.jpg`** | JPG | 400x400 px | Logotipo cuadrado alternativo de 42. |
| **`volver.png`** | PNG | 512x512 px (RGBA) | Icono de flecha de retorno transparente. Procesado e integrado en `res/drawable/ic_back.png`. |
| **`ajustes.png`** | PNG | 512x512 px (RGBA) | Icono de engranaje de ajustes transparente. Procesado e integrado en `res/drawable/ic_settings.png`. |
| **`llamada.png`, `editar.png`, `borrar.png`, `salida.png`** | PNG | Variable | Gráficos de acciones incluidos entre los materiales fuente; las versiones usadas por la app están en `res/drawable-nodpi/`. |
| **`welcome_42_logo.png`, `welcome_app_logo.png`** | PNG | Variable | Logotipos fuente de las pantallas de bienvenida; los recursos de ejecución están en `res/drawable-nodpi/`. |
| **`contacto_prueba*.png`, `contacto_prueba_varios.png`** | PNG | Variable | Imágenes de muestra para probar la selección y visualización de fotos de contactos; no son recursos que Android cargue automáticamente desde `res/`. |
| **`iconos_varios.png`** | PNG | Variable | Hoja de gráficos fuente; no se registra como recurso individual de Android. |

[⬆️ Volver arriba](#-recursos-gráficos-y-assets-de-origen--imgs)

---

## 2. ⚙️ Procesamiento e Integración en la App

1. **Icono del Lanzador**: `app-icon-for-android.jpg` se ha procesado con un algoritmo de inundación (*floodfill*) para recortar las esquinas exteriores con transparencia Alfa, conservando el bocadillo blanco sólido del logotipo de 42 y generando `ic_launcher.png` e `ic_launcher_round.png` en `mipmap-mdpi`, `hdpi`, `xhdpi`, `xxhdpi` y `xxxhdpi`.
2. **Icono de Retorno**: `volver.png` se ha redimensionado e integrado en `res/drawable/ic_back.png` para la navegación de la cabecera.
3. **Icono de Ajustes**: `ajustes.png` se ha redimensionado e integrado en `res/drawable/ic_settings.png` para abrir la ventana modal de Ajustes.

Los demás archivos de `imgs/` son originales, recursos de prueba o láminas de
referencia. Android no los empaqueta automáticamente: solo los archivos copiados
a `app/src/main/res/` quedan disponibles como recursos de la aplicación.

[⬆️ Volver arriba](#-recursos-gráficos-y-assets-de-origen--imgs)

---

## 3. 🔗 Navegación e Interconexión con la Documentación

- 🏠 [**Volver al README Principal**](../README.md)
- 🚀 [**Volver a HOW_TO_RUN.md**](../HOW_TO_RUN.md)
- 🤖 [**Volver a AndroidFramework.md**](../AndroidFramework.md)
- 💻 [**Ir al Módulo Principal de Código (`app/src/main`)**](../app/src/main/README.md)

[⬆️ Volver arriba](#-recursos-gráficos-y-assets-de-origen--imgs)
