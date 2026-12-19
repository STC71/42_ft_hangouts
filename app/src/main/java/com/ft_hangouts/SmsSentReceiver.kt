
package com.ft_hangouts

/*
 * RECEPTOR DEL RESULTADO DE ENVÍO SMS
 *
 * Android entrega aquí el resultado de cada envío iniciado desde
 * ConversationActivity. El receptor transforma el código del sistema en el estado
 * "SENT" o "FAILED", actualiza SQLite y avisa a las pantallas abiertas.
 */
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.ft_hangouts.data.repository.MessageRepository

class SmsSentReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_SMS_SENT) {
            return
        }

        val messageId = intent.getLongExtra(EXTRA_MESSAGE_ID, -1)
        if (messageId <= 0) {
            Log.w(TAG, "SMS result received with invalid message ID")
            return
        }

        // Este resultado refleja el intento local de envío; no confirma que el
        // dispositivo destinatario haya recibido el mensaje.
        val status = if (resultCode == Activity.RESULT_OK) {
            "SENT"
        } else {
            "FAILED"
        }

        Log.d(
            TAG,
            "SMS result received: messageId=$messageId, " +
                    "resultCode=$resultCode, status=$status"
        )

        val repository = MessageRepository(context.applicationContext)

        try {
            val updatedRows = repository.updateStatus(messageId, status)

            Log.d(
                TAG,
                "Database update completed: messageId=$messageId, " +
                        "status=$status, updatedRows=$updatedRows"
            )

            if (updatedRows > 0) {
                // La señal queda limitada a esta app; las conversaciones abiertas
                // pueden volver a leer desde SQLite el estado actualizado.
                val updateIntent = Intent(ACTION_SMS_STATUS_UPDATED).apply {
                    setPackage(context.packageName)
                    putExtra(EXTRA_MESSAGE_ID, messageId)
                    putExtra(EXTRA_STATUS, status)
                }

                context.sendBroadcast(updateIntent)
            }
        } catch (exception: Exception) {
            Log.e(TAG, "Could not update SMS status", exception)
        } finally {
            repository.close()
        }
    }

    companion object {
        const val ACTION_SMS_STATUS_UPDATED =
            "com.ft_hangouts.SMS_STATUS_UPDATED"

        private const val ACTION_SMS_SENT = "com.ft_hangouts.SMS_SENT"
        private const val EXTRA_MESSAGE_ID = "message_id"
        private const val EXTRA_STATUS = "message_status"
        private const val TAG = "SmsSentReceiver"
    }
}
