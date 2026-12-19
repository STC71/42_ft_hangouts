<p align="center">
  <img src="./imgs/banner_sqlite.png" alt="🗄️ MANUAL DE BASE DE DATOS SQLITE — ft_hangouts" width="100%">
</p>

[![SQLite](https://img.shields.io/badge/SQLite-3.x-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://www.sqlite.org)
[![Android Storage](https://img.shields.io/badge/Android-Internal%20Storage-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/training/data-storage/sqlite)
[![Kotlin Repositories](https://img.shields.io/badge/Architecture-Repository%20Pattern-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)

Este documento explica de forma **sencilla, detallada y accesible para cualquier persona** (incluso sin conocimientos previos en bases de datos o programación) cómo funciona la persistencia de datos en **ft_hangouts** mediante **SQLite**.

---

## 📑 Tabla de Contenidos
- [� Tabla de Contenidos](#-tabla-de-contenidos)
- [1. 💡 ¿Qué es una Base de Datos y qué es SQLite? (Explicación Cotidiana)](#1--qué-es-una-base-de-datos-y-qué-es-sqlite-explicación-cotidiana)
  - [🗄️ ¿Dónde entra SQLite?](#️-dónde-entra-sqlite)
- [2. 🏛️ La Estructura de nuestra Base de Datos (`ft_hangouts.db`)](#2-️-la-estructura-de-nuestra-base-de-datos-ft_hangoutsdb)
  - [📋 Ejemplo Cotidiano de Contenido de Tablas:](#-ejemplo-cotidiano-de-contenido-de-tablas)
    - [Tabla `contacts` (Contactos)](#tabla-contacts-contactos)
    - [Tabla `messages` (Mensajes asociados)](#tabla-messages-mensajes-asociados)
- [3. 📐 El Contrato de la Base de Datos (`DatabaseContract.kt`)](#3--el-contrato-de-la-base-de-datos-databasecontractkt)
- [4. 🛠️ El Asistente de Creación (`DatabaseHelper.kt`)](#4-️-el-asistente-de-creación-databasehelperkt)
- [5. 🔗 Relaciones y Borrado en Cascadas (*ON DELETE CASCADE*)](#5--relaciones-y-borrado-en-cascadas-on-delete-cascade)
  - [💡 Ejemplo Cotidiano:](#-ejemplo-cotidiano)
  - [🎯 ¿Qué significa esto?](#-qué-significa-esto)
- [6. 🚀 Índices de Velocidad (`INDEX`)](#6--índices-de-velocidad-index)
  - [💡 Ejemplo Cotidiano:](#-ejemplo-cotidiano-1)
- [7. 🗂️ Los Repositorios: Manejando la Información](#7-️-los-repositorios-manejando-la-información)
  - [7.1 `ContactRepository.kt`: Operaciones con Contactos](#71-contactrepositorykt-operaciones-con-contactos)
    - [Ejemplo de inserción usando `ContentValues`:](#ejemplo-de-inserción-usando-contentvalues)
  - [7.2 `MessageRepository.kt`: Operaciones con Mensajes](#72-messagerepositorykt-operaciones-con-mensajes)
- [8. 🛡️ Cierre Automático de Recursos con `.use`](#8-️-cierre-automático-de-recursos-con-use)
- [9. 🔍 Cómo Inspeccionar la Base de Datos con ADB](#9--cómo-inspeccionar-la-base-de-datos-con-adb)
- [10. 🔗 Enlaces a la Documentación del Proyecto](#10--enlaces-a-la-documentación-del-proyecto)

---

## 1. 💡 ¿Qué es una Base de Datos y qué es SQLite? (Explicación Cotidiana)

Imagina que tienes una **agenda de contactos física en papel**. 
- En la primera sección de la agenda anotas el **nombre, teléfono y correo** de cada uno de tus amigos. 
- En una libreta separada guardas una **colección de cartas o notas** que te has enviado con ellos.

Si esa libreta física estuviera desorganizada, encontrar una carta de hace tres meses requeriría hojear página por página durante minutos. 

### 🗄️ ¿Dónde entra SQLite?
**SQLite** es como un **archivador digital súper inteligente y ultrarrápido** que vive dentro del propio teléfono móvil. En lugar de guardar datos en papel o en un simple texto plano:
1. Organiza la información en **Tablas** (como si fueran hojas de cálculo con filas y columnas).
2. Permite buscar, añadir, modificar o borrar información en milisegundos mediante un lenguaje llamado **SQL**.
3. **No requiere un servidor externo ni conexión a Internet**: Toda la base de datos se guarda en un único archivo dentro de la memoria privada de la aplicación (`ft_hangouts.db`).

[⬆️ Volver arriba](#-manual-de-base-de-datos-sqlite--ft_hangouts)

---

## 2. 🏛️ La Estructura de nuestra Base de Datos (`ft_hangouts.db`)

En **ft_hangouts** tenemos dos cajones principales (tablas):

```mermaid
erDiagram
    CONTACTS ||--o{ MESSAGES : "posee (1 a N)"

    CONTACTS {
        INTEGER id PK "Identificador Único"
        TEXT first_name "Nombre *"
        TEXT last_name "Apellidos"
        TEXT phone "Teléfono *"
        TEXT email "Correo Electrónico"
        TEXT address "Dirección Física"
        TEXT notes "Notas Personales"
        INTEGER created_at "Fecha Creación (ms)"
        INTEGER updated_at "Última Edición (ms)"
        TEXT photo_path "Ruta privada de la foto"
    }

    MESSAGES {
        INTEGER id PK "Identificador Único"
        INTEGER contact_id FK "ID del Contacto"
        TEXT sender "Remitente"
        TEXT recipient "Destinatario"
        TEXT body "Contenido del Mensaje"
        INTEGER timestamp "Fecha/Hora (ms)"
        TEXT direction "INCOMING o OUTGOING"
        TEXT status "PENDING, SENT, FAILED, RECEIVED"
    }
```

### 📋 Ejemplo Cotidiano de Contenido de Tablas:

#### Tabla `contacts` (Contactos)
| `id` | `first_name` | `last_name` | `phone` | `email` | `address` |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1** | Ana | García | +34611223344 | ana@42.es | Calle Larios 1 |
| **2** | Carlos | Ruiz | +34655443322 | carlos@42.es | Av. Andalucía 5 |

#### Tabla `messages` (Mensajes asociados)
| `id` | `contact_id` | `sender` | `body` | `direction` | `status` |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **101** | **1** | +34611223344 | *"¡Hola! ¿Nos vemos luego?"* | `INCOMING` | `RECEIVED` |
| **102** | **1** | ft_hangouts | *"¡Claro que sí! A las 17:00."* | `OUTGOING` | `SENT` |

[⬆️ Volver arriba](#-manual-de-base-de-datos-sqlite--ft_hangouts)

---

## 3. 📐 El Contrato de la Base de Datos (`DatabaseContract.kt`)

Para evitar cometer errores al escribir los nombres de las columnas en el código (por ejemplo, escribir accidentalmente `"first_nam"` en lugar de `"first_name"`), creamos un **Contrato**. 

El contrato es un objeto en Kotlin que centraliza todas las constantes y nombres de tablas:

```kotlin
object DatabaseContract {
    const val DATABASE_NAME = "ft_hangouts.db"
    const val DATABASE_VERSION = 2

    object Contacts {
        const val TABLE = "contacts"
        const val ID = "id"
        const val FIRST_NAME = "first_name"
        const val LAST_NAME = "last_name"
        const val PHONE = "phone"
        // ...
    }

    object Messages {
        const val TABLE = "messages"
        const val CONTACT_ID = "contact_id"
        const val BODY = "body"
        // ...
    }
}
```

[⬆️ Volver arriba](#-manual-de-base-de-datos-sqlite--ft_hangouts)

---

## 4. 🛠️ El Asistente de Creación (`DatabaseHelper.kt`)

`DatabaseHelper` hereda de `SQLiteOpenHelper`. Su función es comprobar si el archivo `ft_hangouts.db` ya existe en el móvil cuando abres la aplicación:
- **Si NO existe**: Ejecuta las instrucciones SQL para construir las tablas por primera vez (`onCreate`).
- **Si YA existe**: Abre la base de datos de forma segura para lectura y escritura.

La versión actual del esquema es **2**. Al abrir una base de datos existente de versión 1,
`onUpgrade()` añade la columna `photo_path`; una base nueva la incluye desde el `CREATE TABLE`.
La versión del esquema es independiente de `versionCode` y `versionName` de la aplicación.

```kotlin
class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DatabaseContract.DATABASE_NAME,
    null,
    DatabaseContract.DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        createContactsTable(db)
        createMessagesTable(db)
        createIndexes(db)
    }
}
```

[⬆️ Volver arriba](#-manual-de-base-de-datos-sqlite--ft_hangouts)

---

## 5. 🔗 Relaciones y Borrado en Cascadas (*ON DELETE CASCADE*)

### 💡 Ejemplo Cotidiano:
¿Qué pasa si borras a tu contacto *"Ana"* de tu agenda? ¿Deberían quedarse sus mensajes huérfanos flotando en la memoria de tu teléfono? ¡No!

En **ft_hangouts**, la tabla `messages` está enlazada con la tabla `contacts` mediante una **Clave Foránea** (*Foreign Key*) configurada con **`ON DELETE CASCADE`**:

```sql
FOREIGN KEY (contact_id) REFERENCES contacts (id) ON DELETE CASCADE
```

### 🎯 ¿Qué significa esto?
Cuando eliminas a un contacto con `id = 1`, SQLite **borra automáticamente todos los mensajes asociados a ese contacto** en una sola operación atómica. No hay peligro de dejar datos huérfanos o basura almacenada.

[⬆️ Volver arriba](#-manual-de-base-de-datos-sqlite--ft_hangouts)

---

## 6. 🚀 Índices de Velocidad (`INDEX`)

### 💡 Ejemplo Cotidiano:
Imagínate un libro de 1.000 páginas. Si buscas la palabra *"Kotlin"*, leerás hoja por hoja hasta encontrarla. Pero si vas al **Índice alfabético del final**, verás inmediatamente: *"Kotlin: página 412"*.

En nuestra base de datos creamos dos **Índices** en `DatabaseHelper`:

```sql
-- 1. Índice para buscar rápidamente mensajes de un contacto ordenados por fecha
CREATE INDEX idx_messages_contact_timestamp 
ON messages (contact_id, timestamp);

-- 2. Índice para buscar instantáneamente un contacto por su número de teléfono al recibir un SMS
CREATE INDEX idx_contacts_phone 
ON contacts (phone);
```

Gracias a estos índices, cuando llega un SMS entrante, el teléfono encuentra al dueño del número en **menos de 1 milisegundo**, incluso si tienes miles de contactos guardados.

[⬆️ Volver arriba](#-manual-de-base-de-datos-sqlite--ft_hangouts)

---

## 7. 🗂️ Los Repositorios: Manejando la Información

Las Actividades de la interfaz visual (`MainActivity` y `ConversationActivity`) no escriben comandos SQL directamente. En su lugar, utilizan **Repositorios**, que actúan como "los secretarios de la base de datos".

### 7.1 `ContactRepository.kt`: Operaciones con Contactos

Ofrece métodos claros en Kotlin:
- **`insert(contact)`**: Guarda un nuevo contacto.
- **`getAll()`**: Obtiene la lista completa de contactos ordenados alfabéticamente.
- **`update(contact)`**: Modifica los datos de un contacto existente.
- **`delete(id)`**: Elimina a un contacto (y sus mensajes en cascada).

#### Ejemplo de inserción usando `ContentValues`:
```kotlin
val values = ContentValues().apply {
    put(DatabaseContract.Contacts.FIRST_NAME, contact.firstName)
    put(DatabaseContract.Contacts.LAST_NAME, contact.lastName)
    put(DatabaseContract.Contacts.PHONE, contact.phone)
    put(DatabaseContract.Contacts.EMAIL, contact.email)
}
helper.writableDatabase.insertOrThrow("contacts", null, values)
```

---

### 7.2 `MessageRepository.kt`: Operaciones con Mensajes

- **`insert(message)`**: Guarda un mensaje (entrante o saliente).
- **`getConversation(contactId)`**: Carga el historial de chat de un contacto específico.
- **`updateStatus(id, status)`**: Actualiza si un SMS fue enviado con éxito (`SENT`) o falló (`FAILED`).

[⬆️ Volver arriba](#-manual-de-base-de-datos-sqlite--ft_hangouts)

---

## 8. 🛡️ Cierre Automático de Recursos con `.use`

Cuando la base de datos lee registros, abre una ventana temporal llamada **Cursor**. Si un programa olvida cerrar el cursor, la memoria del teléfono se llena (*Memory Leak*).

En Kotlin utilizamos el operador **`.use`**, que garantiza el **cierre automático del cursor** incluso si ocurre un fallo o error en mitad del proceso:

```kotlin
fun getAll(): List<Contact> {
    val contacts = mutableListOf<Contact>()
    
    helper.readableDatabase.query("contacts", null, null, null, null, null, "first_name ASC")
        .use { cursor ->
            while (cursor.moveToNext()) {
                // Lee cada fila y añade el contacto a la lista
            }
        } // <- ¡El cursor se cierra aquí automáticamente de forma 100% segura!
    
    return contacts
}
```

[⬆️ Volver arriba](#-manual-de-base-de-datos-sqlite--ft_hangouts)

---

## 9. 🔍 Cómo Inspeccionar la Base de Datos con ADB

Si deseas ver la base de datos "con tus propios ojos" mientras la aplicación se ejecuta en el emulador o teléfono:

```bash
# 1. Acceder al shell SQLite del teléfono
adb shell sqlite3 /data/data/com.ft_hangouts/databases/ft_hangouts.db

# 2. Ver la lista de tablas creadas
sqlite> .tables
contacts  messages

# 3. Ver todos los contactos ordenados por nombre
sqlite> SELECT * FROM contacts ORDER BY first_name ASC;

# 4. Ver los mensajes recibidos
sqlite> SELECT * FROM messages WHERE direction = 'INCOMING';

# 5. Salir del inspector
sqlite> .exit
```

[⬆️ Volver arriba](#-manual-de-base-de-datos-sqlite--ft_hangouts)

---

## 10. 🔗 Enlaces a la Documentación del Proyecto

- 📖 [**README.md**](./README.md) — Visión general y arquitectura global.
- 🚀 [**HOW_TO_RUN.md**](./HOW_TO_RUN.md) — Instrucciones paso a paso para ejecutar e instalar en emuladores y móviles físicos.
- 💡 [**Kotlin.md**](./Kotlin.md) — Explicación profunda de las características del lenguaje Kotlin utilizadas.

[⬆️ Volver arriba](#-manual-de-base-de-datos-sqlite--ft_hangouts)
