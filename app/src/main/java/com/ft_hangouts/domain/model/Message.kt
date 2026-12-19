package com.ft_hangouts.domain.model

/*
 * MODELO DE DOMINIO: MENSAJE
 *
 * INCOMING y OUTGOING separan la dirección del SMS sin usar texto libre.
 * El estado PENDING inicial indica que el mensaje aún no tiene confirmación
 * definitiva de la red; SmsSentReceiver puede reemplazarlo por SENT o FAILED.
 */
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
