package com.ft_hangouts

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
            return
        }
        val status = if (resultCode == Activity.RESULT_OK) "SENT" else "FAILED"
        val repository = MessageRepository(context.applicationContext)
        try {
            repository.updateStatus(messageId, status)
        } catch (exception: Exception) {
            Log.e("SmsSentReceiver", "Could not update SMS status", exception)
        } finally {
            repository.close()
        }
    }

    companion object {
        private const val ACTION_SMS_SENT = "com.ft_hangouts.SMS_SENT"
        private const val EXTRA_MESSAGE_ID = "message_id"
    }
}
