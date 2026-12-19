# 🗄️ CAPA DE DATOS — `com.ft_hangouts.data`

[![Data Layer](https://img.shields.io/badge/Architecture-Data%20Layer-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://developer.android.com)
[![Repository Pattern](https://img.shields.io/badge/Pattern-Repository-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)

Este paquete representa la **Capa de Datos** de la aplicación **`ft_hangouts`**. Es el encargado de administrar el almacenamiento local permanente mediante la base de datos relacional **SQLite** (`ft_hangouts.db`).

---

## 📑 Tabla de Contenidos
- [1. 🧱 Subpaquetes y Componentes](#1--subpaquetes-y-componentes)
- [2. 📐 `database/`: Estructura y Esquema](#2--database-estructura-y-esquema)
- [3. 🗂️ `repository/`: Repositorios de Acceso](#3-️-repository-repositorios-de-acceso)
- [4. 🔗 Navegación e Interconexión](#4--navegación-e-interconexión)

---

## 1. 🧱 Subpaquetes y Componentes

```text
com/ft_hangouts/data/
├── database/
│   ├── DatabaseContract.kt # Constantes del esquema (Tablas y Columnas)
│   └── DatabaseHelper.kt   # SQLiteOpenHelper, creación de tablas e índices
└── repository/
    ├── ContactRepository.kt# Operaciones CRUD sobre la tabla contacts
    └── MessageRepository.kt# Operaciones CRUD sobre la tabla messages
```

[⬆️ Volver arriba](#-capa-de-datos--comft_hangoutsdata)

---

## 2. 📐 `database/`: Estructura y Esquema

- **`DatabaseContract.kt`**: Objeto Singleton en Kotlin que centraliza el nombre de la base de datos (`ft_hangouts.db`), la versión (`2`) y todas las cadenas de texto correspondientes a las tablas e identificadores de columna, incluida la ruta privada `photo_path` de cada contacto.
- **`DatabaseHelper.kt`**: Hereda de `SQLiteOpenHelper`. Habilita las restricciones de clave foránea mediante `db.setForeignKeyConstraintsEnabled(true)`, crea las tablas `contacts` y `messages`, e instala índices de búsqueda rápida (`idx_messages_contact_timestamp` y `idx_contacts_phone`).

[⬆️ Volver arriba](#-capa-de-datos--comft_hangoutsdata)

---

## 3. 🗂️ `repository/`: Repositorios de Acceso

Abstraen el acceso directo a la base de datos ofreciendo una interfaz limpia orientada a objetos:
- **`ContactRepository`**: Proporciona las funciones `insert()`, `getAll()`, `getById()`, `update()`, `delete()` y `close()`.
- **`MessageRepository`**: Proporciona las funciones `insert()`, `getConversation()`, `updateStatus()`, `deleteConversation()` y `close()`.

[⬆️ Volver arriba](#-capa-de-datos--comft_hangoutsdata)

---

## 4. 🔗 Navegación e Interconexión

- 🏠 [**Volver al README Principal**](../../../../../../../README.md)
- 🛢️ [**Ver Detalles Completos de SQLite en este Paquete**](./SQLite.md)
- 📖 [**Consultar la Guía Global de SQLite.md**](../../../../../../../SQLite.md)
- 💻 [**Ir al Paquete Principal (`com/ft_hangouts`)**](../README.md)

[⬆️ Volver arriba](#-capa-de-datos--comft_hangoutsdata)
