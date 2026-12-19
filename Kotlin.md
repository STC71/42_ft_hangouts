<p align="center">
  <img src="./imgs/banner_kotlin.png" alt="💡 KOTLIN ARCHITECTURE & TECHNICAL DEEP-DIVE — ft_hangouts" width="100%">
</p>

[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![JVM](https://img.shields.io/badge/JVM%20Target-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20Repository-00599C?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/topic/architecture)

Este documento ofrece un análisis técnico y didáctico profundo de las **características del lenguaje Kotlin (versión 2.3.20)**, los patrones de diseño, las abstracciones de Android y las decisiones arquitectónicas implementadas en **`ft_hangouts`**.

---

## 📑 Tabla de Contenidos
- [📑 Tabla de Contenidos](#-tabla-de-contenidos)
- [1. 🎯 Resumen Arquitectónico](#1--resumen-arquitectónico)
- [2. 💡 Idiomas y Funcionalidades Clave de Kotlin](#2--idiomas-y-funcionalidades-clave-de-kotlin)
  - [2.1 Null Safety y Programación Defensiva (`firstOrNull()`, `?:`, `orEmpty()`)](#21-null-safety-y-programación-defensiva-firstornull--orempty)
    - [Código de Ejemplo de `SmsReceiver.kt`:](#código-de-ejemplo-de-smsreceiverkt)
    - [Explicación Didáctica Detallada:](#explicación-didáctica-detallada)
  - [2.2 Data Classes e Inmutabilidad con `.copy()`](#22-data-classes-e-inmutabilidad-con-copy)
    - [Código de Ejemplo de `Contact.kt`:](#código-de-ejemplo-de-contactkt)
    - [Explicación Didáctica Detallada:](#explicación-didáctica-detallada-1)
  - [2.3 Funciones de Alcance / Scope Functions (`apply`, `use`, `run`)](#23-funciones-de-alcance--scope-functions-apply-use-run)
    - [Código de Ejemplo de `MainActivity.kt`:](#código-de-ejemplo-de-mainactivitykt)
    - [Explicación Didáctica Detallada:](#explicación-didáctica-detallada-2)
  - [2.4 Inicialización Perezosa (`by lazy`)](#24-inicialización-perezosa-by-lazy)
    - [Código de Ejemplo de `HangoutsApplication.kt`:](#código-de-ejemplo-de-hangoutsapplicationkt)
    - [Explicación Didáctica Detallada:](#explicación-didáctica-detallada-3)
  - [2.5 Enums y Estados de Dominio Tipados (`MessageDirection`)](#25-enums-y-estados-de-dominio-tipados-messagedirection)
    - [Código de Ejemplo de `Message.kt`:](#código-de-ejemplo-de-messagekt)
    - [Explicación Didáctica Detallada:](#explicación-didáctica-detallada-4)
  - [2.6 Objetos Singleton y Contratos (`DatabaseContract`)](#26-objetos-singleton-y-contratos-databasecontract)
    - [Código de Ejemplo de `DatabaseContract.kt`:](#código-de-ejemplo-de-databasecontractkt)
    - [Explicación Didáctica Detallada:](#explicación-didáctica-detallada-5)
  - [2.7 Companion Objects y Constantes Estáticas](#27-companion-objects-y-constantes-estáticas)
    - [Código de Ejemplo de `ConversationActivity.kt`:](#código-de-ejemplo-de-conversationactivitykt)
- [3. 🎨 Paradigma de Construcción de UI 100% Programática](#3--paradigma-de-construcción-de-ui-100-programática)
  - [3.1 Eliminando la Inflación XML](#31-eliminando-la-inflación-xml)
  - [3.2 Jerarquías de Vistas y LayoutParams Programáticos](#32-jerarquías-de-vistas-y-layoutparams-programáticos)
  - [3.3 Cálculo Dinámico de Densidad de Píxeles (`dp`)](#33-cálculo-dinámico-de-densidad-de-píxeles-dp)
- [4. 🗄️ Capa de Acceso a Datos y Cierre Automático con `.use`](#4-️-capa-de-acceso-a-datos-y-cierre-automático-con-use)
  - [4.1 Gestión de Cursors y Recursos con `.use`](#41-gestión-de-cursors-y-recursos-con-use)
    - [Código de Ejemplo de `ContactRepository.kt`:](#código-de-ejemplo-de-contactrepositorykt)
    - [Explicación Didáctica Detallada:](#explicación-didáctica-detallada-6)
- [5. ⏱️ Ciclo de Vida y Concurrencia Asíncrona](#5-️-ciclo-de-vida-y-concurrencia-asíncrona)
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

### 2.1 Null Safety y Programación Defensiva (`firstOrNull()`, `?:`, `orEmpty()`)

El sistema de tipos de Kotlin distingue explícitamente entre referencias que admiten nulos (`T?`) y referencias no nulas (`T`), eliminando por completo los errores en tiempo de ejecución de tipo `NullPointerException` (NPE).

#### Código de Ejemplo de `SmsReceiver.kt`:
```kotlin
val smsParts = Telephony.Sms.Intents.getMessagesFromIntent(intent)
val firstPart = smsParts.firstOrNull() ?: return
val sender = firstPart.originatingAddress ?: return
val body = smsParts.joinToString("") { it.messageBody.orEmpty() }

if (body.isBlank()) {
    return
}
```

#### Explicación Didáctica Detallada:
1. **`firstOrNull()`**: A diferencia del acceso directo por índice `smsParts[0]` (que lanzaría una excepción `IndexOutOfBoundsException` si el array estuviera vacío), `firstOrNull()` devuelve el primer elemento si existe, o `null` si el array está vacío de forma 100% segura.
2. **Operador Elvis `?: return`**: Funciona como una "cláusula de guarda" (*guard clause*). Evalúa la expresión de la izquierda; si el resultado es `null`, ejecuta la instrucción de la derecha (en este caso, un `return` temprano que aborta la función inmediatamente). Esto evita anidar bloques `if (x != null)` infinitos.
3. **`orEmpty()`**: Es una función de extensión aplicable a cadenas nulas (`String?`). Si la propiedad `messageBody` es `null`, `orEmpty()` devuelve una cadena vacía `""` no nula garantizada, permitiendo llamar a `joinToString("")` con total seguridad de tipos.

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

### 2.2 Data Classes e Inmutabilidad con `.copy()`

Las **Data Classes** en Kotlin son clases cuyo propósito principal es almacenar datos. Al anteponer la palabra clave `data`, el compilador genera automáticamente los métodos `equals()`, `hashCode()`, `toString()`, las funciones de desestructuración `componentN()` y el método de copia `.copy()`.

#### Código de Ejemplo de `Contact.kt`:
```kotlin
package com.ft_hangouts.domain.model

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

#### Explicación Didáctica Detallada:
1. **Campos Inmutables (`val`)**: Todas las propiedades están definidas como `val` (solo lectura). Una vez que se crea una instancia de `Contact`, sus valores no pueden ser alterados directamente, garantizando la seguridad en entornos multihilo.
2. **Valores por Defecto**: Parámetros como `lastName: String = ""` permiten instanciar contactos pasando únicamente los campos obligatorios (`firstName` y `phone`), evitando la sobrecarga manual de constructores típica de Java.
3. **Copia Inmutable con `.copy()`**: Cuando un contacto existente se guarda en la base de datos y se genera su nuevo ID autoincremental, en lugar de modificar el objeto original, creamos una nueva instancia inmutable modificando únicamente el campo `id`:
   ```kotlin
   val contactConId = newContact.copy(id = newGeneratedId)
   ```

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

### 2.3 Funciones de Alcance / Scope Functions (`apply`, `use`, `run`)

Las **Scope Functions** ejecutan un bloque de código dentro del contexto de un objeto.

#### Código de Ejemplo de `MainActivity.kt`:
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

#### Explicación Didáctica Detallada:
- **`apply`**: Pasa el objeto recién creado (`TextView`) como el receptor `this` dentro del bloque de código. Esto permite llamar consecutivamente a todos los métodos de configuración (`text = ...`, `textSize = ...`, `setBackgroundColor(...)`) sin necesidad de repetir la variable `header.text = ...`, `header.textSize = ...` en cada línea. Al finalizar el bloque, `apply` devuelve el propio objeto configurado de forma fluida.

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

### 2.4 Inicialización Perezosa (`by lazy`)

La delegación de propiedades mediante **`by lazy`** aplaza la instanciación de un objeto pesado hasta el momento preciso en que el código intenta acceder a él por primera vez.

#### Código de Ejemplo de `HangoutsApplication.kt`:
```kotlin
private val preferences by lazy {
    getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
}
```

#### Explicación Didáctica Detallada:
- En Java, la lectura de `SharedPreferences` suele realizarse inmediatamente en `onCreate()`, consumiendo memoria e I/O de disco al arrancar la aplicación.
- Con `by lazy`, la llamada a `getSharedPreferences(...)` no se ejecuta al instanciar `HangoutsApplication`, sino únicamente la primera vez que la función `showLastBackgroundTime()` necesita leer o escribir una preferencia. Además, el valor se almacena en caché y es seguro frente a múltiples hilos (*thread-safe*).

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

### 2.5 Enums y Estados de Dominio Tipados (`MessageDirection`)

Los tipos enumerados (`enum class`) definen un conjunto cerrado de constantes válidas para representar estados del dominio.

#### Código de Ejemplo de `Message.kt`:
```kotlin
enum class MessageDirection {
    INCOMING,
    OUTGOING
}
```

#### Explicación Didáctica Detallada:
- **Prevención de Errores de Cadena**: En lugar de representar la dirección de un mensaje con cadenas de texto libres como `"IN"` u `"OUT"` (propensas a errores tipográficos), se utiliza `MessageDirection`. El compilador de Kotlin verifica en tiempo de compilación que únicamente se utilicen los valores del Enum, garantizando la integridad de la lógica de negocio.

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

### 2.6 Objetos Singleton y Contratos (`DatabaseContract`)

La palabra clave **`object`** en Kotlin declara e instanciar al mismo tiempo una clase Singleton (una única instancia compartida en toda la aplicación).

#### Código de Ejemplo de `DatabaseContract.kt`:
```kotlin
object DatabaseContract {
    const val DATABASE_NAME = "ft_hangouts.db"
    const val DATABASE_VERSION = 2

    object Contacts {
        const val TABLE = "contacts"
        const val ID = "id"
        const val FIRST_NAME = "first_name"
        const val PHONE = "phone"
        // ...
    }
}
```

#### Explicación Didáctica Detallada:
- **Patrón Singleton Sin Boilerplate**: En Java, implementar un Singleton requiere un constructor privado, una variable estática privada y un método `getInstance()` con bloque sincronizado `synchronized`. En Kotlin, la palabra clave `object` crea automáticamente un Singleton inicializado de forma perezosa y seguro ante hilos.

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)

---

### 2.7 Companion Objects y Constantes Estáticas

Kotlin no dispone de la palabra clave `static`. En su lugar, los miembros que deben pertenecer a la clase en lugar de a sus instancias se agrupan dentro de un **`companion object`**.

#### Código de Ejemplo de `ConversationActivity.kt`:
```kotlin
companion object {
    const val EXTRA_CONTACT_ID = "contact_id"
    const val EXTRA_CONTACT_NAME = "contact_name"
    const val EXTRA_CONTACT_PHONE = "contact_phone"
    private const val SEND_PERMISSION_REQUEST = 101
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

## 4. 🗄️ Capa de Acceso a Datos y Cierre Automático con `.use`

### 4.1 Gestión de Cursors y Recursos con `.use`

Kotlin proporciona la función de extensión **`.use`** para todos los recursos que implementan la interfaz `Closeable` o `AutoCloseable` (como los `Cursor` de SQLite).

#### Código de Ejemplo de `ContactRepository.kt`:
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

#### Explicación Didáctica Detallada:
- En Java, para evitar fugas de memoria (*Memory Leaks*), es necesario escribir un bloque `try-finally` propenso a errores, cerrando el cursor en el bloque `finally` con comprobaciones de nulos.
- El operador **`.use`** ejecuta el bloque lambda pasando el `cursor` como parámetro y **garantiza el cierre automático del cursor al finalizar el bloque**, incluso si se produce una excepción durante la lectura.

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
- 🤖 [**AndroidFramework.md**](./AndroidFramework.md) — Arquitectura Android, 10 idiomas (Español predeterminado) e icono adaptativo.

[⬆️ Volver arriba](#-kotlin-architecture--technical-deep-dive--ft_hangouts)
