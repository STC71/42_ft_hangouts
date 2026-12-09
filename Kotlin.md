# 💡 KOTLIN ARCHITECTURE & TECHNICAL DEEP-DIVE — ft_hangouts

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![JVM](https://img.shields.io/badge/JVM%20Target-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20Repository-00599C?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/topic/architecture)

Este documento ofrece un análisis técnico profundo de las **características del lenguaje Kotlin**, los patrones de diseño, las abstracciones de Android y las decisiones arquitectónicas implementadas en **`ft_hangouts`**.

---

## 📑 Tabla de Contenidos
- [1. 🎯 Resumen Arquitectónico](#1--resumen-arquitectónico)
- [2. 💡 Idiomas y Funcionalidades Clave de Kotlin](#2--idiomas-y-funcionalidades-clave-de-kotlin)
  - [2.1 Null Safety y Programación Defensiva (`?`, `?:`, `orEmpty()`)](#21-null-safety-y-programación-defensiva---orempty)
  - [2.2 Data Classes e Inmutabilidad (`Contact`, `Message`)](#22-data-classes-e-inmutabilidad-contact-message)
  - [2.3 Funciones de Alcance / Scope Functions (`apply`, `use`, `run`)](#23-funciones-de-alcance--scope-functions-apply-use-run)
  - [2.4 Inicialización Perezosa (`by lazy`)](#24-inicialización-perezosa-by-lazy)
  - [2.5 Enums y Estados de Dominio Tipados (`MessageDirection`)](#25-enums-y-estados-de-dominio-tipados-messagedirection)
  - [2.6 Objetos Singleton y Contratos (`DatabaseContract`)](#26-objetos-singleton-y-contratos-databasecontract)
  - [2.7 Companion Objects y Constantes Estáticas](#27-companion-objects-y-constantes-estáticas)
- [3. 🎨 Paradigma de Construcción de UI 100% Programática](#3--paradigma-de-construcción-de-ui-100-programática)
  - [3.1 Eliminando la Inflación XML](#31-eliminando-la-inflación-xml)
  - [3.2 Jerarquías de Vistas y LayoutParams Programáticos](#32-jerarquías-de-vistas-y-layoutparams-programáticos)
  - [3.3 Cálculo Dinámico de Densidad de Píxeles (`dp`)](#33-cálculo-dinámico-de-densidad-de-píxeles-dp)
- [4. 🗄️ Capa de Acceso a Datos y Repositorios](#4--capa-de-acceso-a-datos-y-repositorios)
  - [4.1 Gestión de Cursors y Recursos con `.use`](#41-gestión-de-cursors-y-recursos-con-use)
- [5. ⏱️ Ciclo de Vida y Concurrencia Asíncrona](#5--ciclo-de-vida-y-concurrencia-asíncrona)
  - [5.1 Callback Global de Ciclo de Vida (`ActivityLifecycleCallbacks`)](#51-callback-global-de-ciclo-de-vida-activitylifecyclecallbacks)
  - [5.2 Receptores no Bloqueantes con `goAsync()`](#52-receptores-no-bloqueantes-con-goasync)
  - [5.3 Algoritmo de Normalización Numérica](#53-algoritmo-de-normalización-numérica)
- [6. 📊 Análisis Comparativo: Kotlin vs Java Legacy](#6--análisis-comparativo-kotlin-vs-java-legacy)
- [7. 🔗 Enlaces a la Documentación del Proyecto](#7--enlaces-a-la-documentación-del-proyecto)

---

## 1. 🎯 Resumen Arquitectónico

`ft_hangouts` está estructurado bajo los principios de separación de responsabilidades:

1. **Capa de Presentación**: `MainActivity`, `ConversationActivity`. Construidas 100% programáticamente en Kotlin sin árboles de vistas XML.
2. **Capa de Dominio**: Modelos de datos inmutables (`Contact`, `Message`) y Enums (`MessageDirection`). Totalmente desvinculados del framework de Android.
3. **Capa de Datos**: `ContactRepository`, `MessageRepository`, `DatabaseHelper`, `DatabaseContract`. Maneja la persistencia relacional SQLite.
4. **Capa de Receptores e Interceptores**: `HangoutsApplication`, `SmsReceiver`, `SmsSentReceiver`.

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

## 2. 💡 Idiomas y Funcionalidades Clave de Kotlin

### 2.1 Null Safety y Programación Defensiva (`?`, `?:`, `orEmpty()`)

El sistema de tipos de Kotlin distingue tipos que admiten nulos (`T?`) de los que no (`T`), eliminando excepciones en tiempo de ejecución tipo `NullPointerException`.

```kotlin
val smsParts = Telephony.Sms.Intents.getMessagesFromIntent(intent)
val firstPart = smsParts.firstOrNull() ?: return
val sender = firstPart.originatingAddress ?: return
val body = smsParts.joinToString("") { it.messageBody.orEmpty() }
```

- `firstOrNull()` retorna el primer elemento o `null` sin lanzar excepción.
- `?: return` (operador Elvis) realiza un retorno temprano seguro.
- `orEmpty()` convierte `String?` a un `String` no nulo garantizado (`""` en caso de nulo).

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

### 2.2 Data Classes e Inmutabilidad (`Contact`, `Message`)

Las *Data Classes* generan automáticamente métodos estructurales (`equals()`, `hashCode()`, `toString()`, `copy()`):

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
    val updatedAt: Long = 0
)
```

- Propiedades declaradas con `val` (referencias de solo lectura inmutables).
- La función `copy()` permite crear variaciones inmutables:
  ```kotlin
  val contactConId = newContact.copy(id = generatedId)
  ```

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

### 2.3 Funciones de Alcance / Scope Functions (`apply`, `use`, `run`)

#### Configuración de Objetos con `apply`:
```kotlin
val header = TextView(this).apply {
    text = getString(R.string.app_name)
    textSize = 24f
    setTextColor(white)
    setTypeface(null, android.graphics.Typeface.BOLD)
    gravity = Gravity.CENTER_VERTICAL
    setPadding(dp(20), dp(20), dp(20), dp(20))
    setBackgroundColor(blue)
}
```

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

### 2.4 Inicialización Perezosa (`by lazy`)

Retarda la instanciación de un recurso hasta su primer uso real:

```kotlin
private val preferences by lazy {
    getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
}
```

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

### 2.5 Enums y Estados de Dominio Tipados (`MessageDirection`)

```kotlin
enum class MessageDirection {
    INCOMING,
    OUTGOING
}
```

Garantiza la seguridad de tipos eliminando el uso de strings arbitrarias en la lógica del negocio.

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

### 2.6 Objetos Singleton y Contratos (`DatabaseContract`)

El uso de `object` crea un Singleton seguro frente a hilos sin requerir sincronización manual:

```kotlin
object DatabaseContract {
    const val DATABASE_NAME = "ft_hangouts.db"
    const val DATABASE_VERSION = 1
    // ...
}
```

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

### 2.7 Companion Objects y Constantes Estáticas

```kotlin
companion object {
    const val EXTRA_CONTACT_ID = "contact_id"
    const val EXTRA_CONTACT_NAME = "contact_name"
    const val EXTRA_CONTACT_PHONE = "contact_phone"
}
```

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

## 3. 🎨 Paradigma de Construcción de UI 100% Programática

### 3.1 Eliminando la Inflación XML

Ventajas del diseño UI en Kotlin puro:
1. **Cero Overhead de Inflación**: Evita el análisis de archivos XML (`XmlPullParser`) en tiempo de ejecución.
2. **Seguridad en Tiempo de Compilación**: Todas las vistas, IDs y dimensiones son validadas por el compilador de Kotlin.
3. **Sin Código Boilerplate de Binding**: Acceso directo a las instancias sin requerir `findViewById` ni ViewBinding.

---

### 3.2 Jerarquías de Vistas y LayoutParams Programáticos

```kotlin
val root = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setBackgroundColor(screenBackground)
}

root.addView(header)
root.addView(contactCount)
root.addView(scroll, LinearLayout.LayoutParams(
    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
))
setContentView(root)
```

---

### 3.3 Cálculo Dinámico de Densidad de Píxeles (`dp`)

```kotlin
private fun dp(value: Int): Int {
    return (value * resources.displayMetrics.density).toInt()
}
```

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

## 4. 🗄️ Capa de Acceso a Datos y Repositorios

### 4.1 Gestión de Cursors y Recursos con `.use`

El operador `.use` implementa el patrón *Try-with-resources*, garantizando que los cursores de base de datos se cierren automáticamente:

```kotlin
fun getAll(): List<Contact> {
    val contacts = mutableListOf<Contact>()
    val db = helper.readableDatabase

    db.query("contacts", null, null, null, null, null, "first_name ASC")
        .use { cursor ->
            while (cursor.moveToNext()) {
                contacts.add(
                    Contact(
                        id = cursor.getLong(0),
                        firstName = cursor.getString(1),
                        lastName = cursor.getString(2),
                        phone = cursor.getString(3),
                        email = cursor.getString(4),
                        address = cursor.getString(5),
                        notes = cursor.getString(6),
                        createdAt = cursor.getLong(7),
                        updatedAt = cursor.getLong(8)
                    )
                )
            }
        }
    return contacts
}
```

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

## 5. ⏱️ Ciclo de Vida y Concurrencia Asíncrona

### 5.1 Callback Global de Ciclo de Vida (`ActivityLifecycleCallbacks`)

```kotlin
override fun onActivityStopped(activity: Activity) {
    startedActivities = (startedActivities - 1).coerceAtLeast(0)

    if (startedActivities == 0 && !activity.isChangingConfigurations) {
        preferences.edit()
            .putLong(KEY_LAST_BACKGROUND, System.currentTimeMillis())
            .apply()
    }
}
```

---

### 5.2 Receptores no Bloqueantes con `goAsync()`

```kotlin
override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

    val pendingResult = goAsync()
    val appContext = context.applicationContext

    executor.execute {
        try {
            // Operaciones en SQLite fuera del hilo principal
        } finally {
            pendingResult.finish()
        }
    }
}
```

---

### 5.3 Algoritmo de Normalización Numérica

```kotlin
private fun normalizePhone(phone: String): String {
    return phone.filter { it.isDigit() }
}
```

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

## 6. 📊 Análisis Comparativo: Kotlin vs Java Legacy

| Característica | Java Legacy | Kotlin Nativo (`ft_hangouts`) |
| :--- | :--- | :--- |
| **Null Safety** | Chequeos `if (x != null)` manuales. | Tipado estricto `T` vs `T?` en compilación. |
| **Data Classes** | ~50 líneas de getters/setters/equals. | Una línea: `data class Contact(...)`. |
| **Singletons** | Implementación estática verbosa. | Declaración con `object DatabaseContract`. |
| **Cierre de Recursos** | Bloque `try-finally` propenso a fallos. | Operador directo `.use { ... }`. |
| **UI Programática** | Verbosidad excesiva y casts. | Sintaxis limpia con scope functions (`apply`). |

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

## 7. 🔗 Enlaces a la Documentación del Proyecto

- 📖 [**README.md**](./README.md) — Visión general y resumen ejecutivo.
- 🚀 [**HOW_TO_RUN.md**](./HOW_TO_RUN.md) — Guía completa de instalación y ejecución.
- 🗄️ [**SQLite.md**](./SQLite.md) — Explicación intuitiva de la base de datos con analogías de la vida real.

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)
