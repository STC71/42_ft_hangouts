package com.ft_hangouts.domain.model

/*
 * MODELO DE DOMINIO: CONTACTO
 *
 * Describe qué datos representa conceptualmente un contacto, sin depender de
 * Android ni de SQL. Es un contenedor de datos inmutable: cambiarlo crea una
 * nueva instancia, mientras que SQLite sigue siendo responsable de persistirla.
 */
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
