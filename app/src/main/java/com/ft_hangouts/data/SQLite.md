# 🛢️ IMPLEMENTACIÓN TÉCNICA DE SQLITE — `com.ft_hangouts.data`

[![SQLite Engine](https://img.shields.io/badge/SQLite-Technical%20Implementation-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://www.sqlite.org)

Este documento detalla la implementación interna, las sentencias DDL/DML de SQLite y el flujo de datos dentro del paquete `com.ft_hangouts.data`.

---

## 📑 Tabla de Contenidos
- [1. 📐 Esquema DDL en `DatabaseHelper.kt`](#1--esquema-ddl-en-databasehelperkt)
- [2. 🔄 Flujo de Transacción de Contactos (`ContactRepository.kt`)](#2--flujo-de-transacción-de-contactos-contactrepositorykt)
- [3. 💬 Flujo de Transacción de Mensajes (`MessageRepository.kt`)](#3--flujo-de-transacción-de-mensajes-messagerepositorykt)
- [4. 🛡️ Garantías de Integridad Referencial](#4--garantías-de-integridad-referencial)
- [5. 🔗 Navegación e Interconexión](#5--navegación-e-interconexión)

---

## 1. 📐 Esquema DDL en `DatabaseHelper.kt`

Sentencias de creación ejecutadas durante la inicialización de la base de datos:

```sql
CREATE TABLE contacts (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name TEXT NOT NULL,
    last_name TEXT NOT NULL DEFAULT '',
    phone TEXT NOT NULL,
    email TEXT NOT NULL DEFAULT '',
    address TEXT NOT NULL DEFAULT '',
    notes TEXT NOT NULL DEFAULT '',
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    photo_path TEXT NOT NULL DEFAULT ''
);

CREATE TABLE messages (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    contact_id INTEGER NOT NULL,
    sender TEXT NOT NULL,
    recipient TEXT NOT NULL,
    body TEXT NOT NULL,
    timestamp INTEGER NOT NULL,
    direction TEXT NOT NULL CHECK (direction IN ('INCOMING', 'OUTGOING')),
    status TEXT NOT NULL DEFAULT 'PENDING',
    FOREIGN KEY (contact_id) REFERENCES contacts (id) ON DELETE CASCADE
);
```

[⬆️ Volver arriba](#-implementación-técnica-de-sqlite--comft_hangoutsdata)

---

## 2. 🔄 Flujo de Transacción de Contactos (`ContactRepository.kt`)

Al insertar un contacto:
```kotlin
val now = System.currentTimeMillis()
val values = ContentValues().apply {
    put(DatabaseContract.Contacts.FIRST_NAME, contact.firstName)
    put(DatabaseContract.Contacts.LAST_NAME, contact.lastName)
    put(DatabaseContract.Contacts.PHONE, contact.phone)
    put(DatabaseContract.Contacts.EMAIL, contact.email)
    put(DatabaseContract.Contacts.ADDRESS, contact.address)
    put(DatabaseContract.Contacts.NOTES, contact.notes)
    put(DatabaseContract.Contacts.PHOTO_PATH, contact.photoPath)
    put(DatabaseContract.Contacts.CREATED_AT, now)
    put(DatabaseContract.Contacts.UPDATED_AT, now)
}
return helper.writableDatabase.insertOrThrow(
    DatabaseContract.Contacts.TABLE, null, values
)
```

[⬆️ Volver arriba](#-implementación-técnica-de-sqlite--comft_hangoutsdata)

---

## 3. 💬 Flujo de Transacción de Mensajes (`MessageRepository.kt`)

Al consultar el historial de chat de un contacto:
```kotlin
helper.readableDatabase.query(
    DatabaseContract.Messages.TABLE,
    null,
    "${DatabaseContract.Messages.CONTACT_ID} = ?",
    arrayOf(contactId.toString()),
    null, null,
    "${DatabaseContract.Messages.TIMESTAMP} ASC, ${DatabaseContract.Messages.ID} ASC"
).use { cursor ->
    // Lectura mapeada a objetos Message
}
```

[⬆️ Volver arriba](#-implementación-técnica-de-sqlite--comft_hangoutsdata)

---

## 4. 🛡️ Garantías de Integridad Referencial

- **Claves Foráneas Activas**: Habilitadas mediante `db.setForeignKeyConstraintsEnabled(true)`.
- **Borrado en Cascadas**: Al ejecutar `delete(contactId)` en `ContactRepository`, SQLite elimina la fila del contacto e **inmediatamente borra todas las filas coincidentes** en `messages`.

[⬆️ Volver arriba](#-implementación-técnica-de-sqlite--comft_hangoutsdata)

---

## 5. 🔗 Navegación e Interconexión

- 🏠 [**Volver al README de Datos**](./README.md)
- 🗄️ [**Ver la Guía de SQLite Global**](../../../../../../../SQLite.md)
- 📖 [**Volver al README Principal**](../../../../../../../README.md)

[⬆️ Volver arriba](#-implementación-técnica-de-sqlite--comft_hangoutsdata)
