# 💡 KOTLIN EN EL PAQUETE PRINCIPAL — `com.ft_hangouts`

[![Kotlin Idioms](https://img.shields.io/badge/Kotlin-UI%20%26%20Lifecycle-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)

Este documento detalla los patrones avanzados de Kotlin aplicados en la capa de presentación y control de ciclo de vida dentro del paquete `com.ft_hangouts`.

---

## 📑 Tabla de Contenidos
- [1. 🎨 UI Programática en Kotlin sin XML](#1--ui-programática-en-kotlin-sin-xml)
- [2. ⏱️ Gestión del Ciclo de Vida con Delegados](#2-️-gestión-del-ciclo-de-vida-con-delegados)
- [3. 🛡️ Manejo Defensivo de Intents y Extras](#3-️-manejo-defensivo-de-intents-y-extras)
- [4. 🔗 Navegación e Interconexión](#4--navegación-e-interconexión)

---

## 1. 🎨 UI Programática en Kotlin sin XML

En lugar de utilizar el tradicional `setContentView(R.layout.activity_main)`, se instancian directamente los objetos de UI mediante expresiones `apply`:

```kotlin
private fun createInput(
    hint: String,
    inputType: Int = InputType.TYPE_CLASS_TEXT
): EditText {
    return EditText(this).apply {
        this.hint = hint
        this.inputType = inputType
        setSingleLine(true)
    }
}
```

### Ventajas Técnicas:
- **Parámetros por defecto**: `inputType` tiene asignado un valor predeterminado, reduciendo la necesidad de sobrecarga de métodos.
- **Acceso directo a la vista**: Se elimina la sobrecarga de inflado de XML y la búsqueda de vistas.

[⬆️ Volver arriba](#-kotlin-en-el-paquete-principal--comft_hangouts)

---

## 2. ⏱️ Gestión del Ciclo de Vida con Delegados

En `HangoutsApplication.kt`, las preferencias de usuario se inicializan mediante **`by lazy`**:

```kotlin
private val preferences by lazy {
    getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
}
```

Esto asegura que la lectura del archivo de preferencias solo ocurra cuando la aplicación necesite consultar o escribir por primera vez.

[⬆️ Volver arriba](#-kotlin-en-el-paquete-principal--comft_hangouts)

---

## 3. 🛡️ Manejo Defensivo de Intents y Extras

En `ConversationActivity.kt`, se utiliza el operador Elvis `?:` y la función `orEmpty()` para garantizar valores no nulos al extraer datos del `Intent`:

```kotlin
contactId = intent.getLongExtra(EXTRA_CONTACT_ID, -1)
contactName = intent.getStringExtra(EXTRA_CONTACT_NAME).orEmpty()
contactPhone = intent.getStringExtra(EXTRA_CONTACT_PHONE).orEmpty()

if (contactId <= 0 || contactPhone.isBlank()) {
    finish() // Finaliza la actividad si los datos son inválidos
    return
}
```

[⬆️ Volver arriba](#-kotlin-en-el-paquete-principal--comft_hangouts)

---

## 4. 🔗 Navegación e Interconexión

- 🏠 [**Volver al README del Paquete**](./README.md)
- 📖 [**Volver al README Principal**](../../../../../../README.md)
- 🗄️ [**Ir a la Documentación de SQLite**](../../../../../../SQLite.md)

[⬆️ Volver arriba](#-kotlin-en-el-paquete-principal--comft_hangouts)
