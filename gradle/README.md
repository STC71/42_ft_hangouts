# 🐘 SISTEMA DE COMPILACIÓN GRADLE WRAPPER — `gradle/`

[![Gradle 8.13](https://img.shields.io/badge/Gradle%20Wrapper-8.13-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org)

Este subdirectorio contiene la configuración y ejecutables del **Gradle Wrapper** (versión 8.13) para el proyecto **`ft_hangouts`**.

---

## 📑 Tabla de Contenidos
- [1. ⚙️ ¿Qué es el Gradle Wrapper?](#1-️-qué-es-el-gradle-wrapper)
- [2. 📂 Archivos Contenidos](#2--archivos-contenidos)
- [3. 🚀 Ejecución sin Instalación Previa](#3--ejecución-sin-instalación-previa)
- [4. 🔗 Navegación e Interconexión con la Documentación](#4--navegación-e-interconexión-con-la-documentación)

---

## 1. ⚙️ ¿Qué es el Gradle Wrapper?

El Gradle Wrapper es la forma recomendada de ejecutar construcciones en proyectos Gradle. Garantiza que **cualquier desarrollador o sistema de integración continua (CI) utilice exactamente la misma versión de Gradle (8.13)** sin necesidad de instalar Gradle globalmente en el sistema operativo.

[⬆️ Volver arriba](#-sistema-de-compilación-gradle-wrapper--gradle)

---

## 2. 📂 Archivos Contenidos

```text
gradle/
└── wrapper/
    ├── gradle-wrapper.jar        # Ejecutable Java binario del Wrapper
    └── gradle-wrapper.properties # Configuración de versión (gradle-8.13-bin.zip)
```

- **`gradle-wrapper.properties`**: Declara la URL oficial de descarga de Gradle 8.13 y la suma de verificación SHA-256 (`20f1b11762...`).

[⬆️ Volver arriba](#-sistema-de-compilación-gradle-wrapper--gradle)

---

## 3. 🚀 Ejecución sin Instalación Previa

Desde la raíz del proyecto, el script ejecutable `./gradlew` (o `gradlew.bat` en Windows) utiliza automáticamente esta configuración:

```bash
# Compilar el proyecto en modo Debug
./gradlew assembleDebug

# Instalar en un emulador o teléfono conectado
./gradlew installDebug
```

[⬆️ Volver arriba](#-sistema-de-compilación-gradle-wrapper--gradle)

---

## 4. 🔗 Navegación e Interconexión con la Documentación

- 🏠 [**Volver al README Principal**](../README.md)
- 🚀 [**Volver a HOW_TO_RUN.md**](../HOW_TO_RUN.md)
- 📦 [**Ir al Módulo App (`app`)**](../app/README.md)

[⬆️ Volver arriba](#-sistema-de-compilación-gradle-wrapper--gradle)
