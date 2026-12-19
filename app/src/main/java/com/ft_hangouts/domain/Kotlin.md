# 📐 KOTLIN EN LA CAPA DE DOMINIO — `com.ft_hangouts.domain`

[![Kotlin Domain](https://img.shields.io/badge/Kotlin-Pure%20Domain-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)

Este documento analiza las características de sintaxis de Kotlin empleadas para modelar las entidades de negocio puras en el subpaquete `domain`.

---

## 📑 Tabla de Contenidos
- [1. 🛡️ Inmutabilidad por Diseño](#1-️-inmutabilidad-por-diseño)
- [2. ⚙️ Valores por Defecto y Flexibilidad](#2-️-valores-por-defecto-y-flexibilidad)
- [3. 🎯 Enumeraciones Tipadas (`Enum Class`)](#3--enumeraciones-tipadas-enum-class)
- [4. 🔗 Navegación e Interconexión](#4--navegación-e-interconexión)

---

## 1. 🛡️ Inmutabilidad por Diseño

Todas las propiedades de los modelos de dominio (`Contact` y `Message`) se declaran utilizando la palabra clave **`val`**:

```kotlin
data class Message(
    val id: Long = 0,
    val contactId: Long,
    val sender: String,
    val recipient: String,
    val body: String,
    val timestamp: Long,
    val direction: MessageDirection,
    val status: String = "PENDING"
)
```

### Beneficios:
- **Menos cambios accidentales**: al usar `val`, no se reasignan las propiedades de una instancia después de construirla.
- **Nota sobre concurrencia**: esta inmutabilidad ayuda a compartir estos modelos, pero no garantiza por sí sola que cualquier objeto sea seguro entre hilos; también importan los tipos contenidos y cómo se usan.

[⬆️ Volver arriba](#-kotlin-en-la-capa-de-dominio--comft_hangoutsdomain)

---

## 2. ⚙️ Valores por Defecto y Flexibilidad

Las clases de datos incluyen valores por defecto para campos opcionales (`lastName = ""`, `email = ""`, `photoPath = ""`, `status = "PENDING"`). Por ejemplo, al crear un contacto sin foto, no hay que proporcionar una ruta vacía manualmente; se mantiene un constructor principal claro.

[⬆️ Volver arriba](#-kotlin-en-la-capa-de-dominio--comft_hangoutsdomain)

---

## 3. 🎯 Enumeraciones Tipadas (`Enum Class`)

El uso del enum `MessageDirection` encapsula la dirección del flujo de comunicación (`INCOMING` o `OUTGOING`), evitando el *String Typing* en la lógica de negocio.

[⬆️ Volver arriba](#-kotlin-en-la-capa-de-dominio--comft_hangoutsdomain)

---

## 4. 🔗 Navegación e Interconexión

- 🏠 [**Volver al README de Dominio**](./README.md)
- 💡 [**Volver a la Guía Global de Kotlin.md**](../../../../../../../Kotlin.md)
- 📖 [**Volver al README Principal**](../../../../../../../README.md)

[⬆️ Volver arriba](#-kotlin-en-la-capa-de-dominio--comft_hangoutsdomain)
