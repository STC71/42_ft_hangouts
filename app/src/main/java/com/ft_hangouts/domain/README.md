# 🧩 CAPA DE DOMINIO — `com.ft_hangouts.domain`

[![Domain Layer](https://img.shields.io/badge/Architecture-Domain%20Layer-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)

Este paquete constituye la **Capa de Dominio** de la aplicación **`ft_hangouts`**. Contiene la lógica central de negocio y las estructuras de datos fundamentales desvinculadas por completo del framework de Android o de detalles de persistencia.

---

## 📑 Tabla de Contenidos
- [1. 📦 Estructura del Paquete](#1--estructura-del-paquete)
- [2. 👤 `Contact.kt`: Modelo de Contacto](#2--contactkt-modelo-de-contacto)
- [3. 💬 `Message.kt`: Modelo de Mensaje y Direccionalidad](#3--messagekt-modelo-de-mensaje-y-direccionalidad)
- [4. 🔗 Navegación e Interconexión](#4--navegación-e-interconexión)

---

## 1. 📦 Estructura del Paquete

```text
com/ft_hangouts/domain/
└── model/
    ├── Contact.kt # Data class que representa la entidad Contacto
    └── Message.kt # Data class y Enum MessageDirection que representan la entidad Mensaje
```

[⬆️ Volver arriba](#-capa-de-dominio--comft_hangoutsdomain)

---

## 2. 👤 `Contact.kt`: Modelo de Contacto

Representa un contacto dentro del dominio de la aplicación:

```kotlin
data class Contact(
    val id: Long = 0,
    val firstName: String,
    val lastName: String = "",
    val phone: String,
    val email: String = "",
    val address: String = "",
    val notes: String = "",
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
    val photoPath: String = ""
)
```

[⬆️ Volver arriba](#-capa-de-dominio--comft_hangoutsdomain)

---

## 3. 💬 `Message.kt`: Modelo de Mensaje y Direccionalidad

Modela un mensaje SMS intercambiado:

```kotlin
enum class MessageDirection {
    INCOMING,
    OUTGOING
}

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

[⬆️ Volver arriba](#-capa-de-dominio--comft_hangoutsdomain)

---

## 4. 🔗 Navegación e Interconexión

- 🏠 [**Volver al README Principal**](../../../../../../../README.md)
- 📐 [**Ver Detalles de Kotlin en esta Capa**](./Kotlin.md)
- 💻 [**Ir al Paquete Principal (`com/ft_hangouts`)**](../README.md)
- 🗄️ [**Ir a la Capa de Datos (`data`)**](../data/README.md)

[⬆️ Volver arriba](#-capa-de-dominio--comft_hangoutsdomain)
