package com.ft_hangouts.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Telephony
import android.util.Log
import com.ft_hangouts.SoundManager
import com.ft_hangouts.data.repository.ContactRepository
import com.ft_hangouts.data.repository.MessageRepository
import com.ft_hangouts.domain.model.Contact
import com.ft_hangouts.domain.model.Message
import com.ft_hangouts.domain.model.MessageDirection
import java.util.concurrent.Executors

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            return
        }

        val smsParts = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val firstPart = smsParts.firstOrNull() ?: return
        val sender = firstPart.originatingAddress ?: return
        val body = smsParts.joinToString("") {
            it.messageBody.orEmpty()
        }

        if (body.isBlank()) {
            return
        }

        val timestamp = firstPart.timestampMillis
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        try {
            executor.execute {
                var contacts: ContactRepository? = null
                var messages: MessageRepository? = null
                var isNewContactCreated = false

                try {
                    contacts = ContactRepository(appContext)
                    messages = MessageRepository(appContext)

                    val normalizedSender = normalizePhone(sender)
                    if (normalizedSender.isBlank()) {
                        return@execute
                    }

                    val contact = contacts.getAll().firstOrNull {
                        normalizePhone(it.phone) == normalizedSender
                    } ?: run {
                        isNewContactCreated = true
                        val newContact = Contact(
                            firstName = sender,
                            phone = sender
                        )
                        val newId = contacts.insert(newContact)
                        newContact.copy(id = newId)
                    }

                    messages.insert(
                        Message(
                            contactId = contact.id,
                            sender = sender,
                            recipient = "",
                            body = body,
                            timestamp = timestamp,
                            direction = MessageDirection.INCOMING,
                            status = "RECEIVED"
                        )
                    )

                    if (isNewContactCreated) {
                        val updateIntent = Intent(
                            ACTION_CONTACTS_UPDATED
                        ).apply {
                            setPackage(appContext.packageName)
                        }
                        appContext.sendBroadcast(updateIntent)
                    }

                    if (SoundManager.isVibrationEnabled(appContext)) {
                        triggerVibration(appContext)
                    }

                    if (isNewContactCreated) {
                        SoundManager.playContactCreated(appContext)
                    } else {
                        SoundManager.playSmsReceived(appContext)
                    }
                } catch (exception: Exception) {
                    Log.e(
                        "SmsReceiver",
                        "Could not save incoming SMS",
                        exception
                    )
                } finally {
                    try {
                        messages?.close()
                    } catch (exception: Exception) {
                        Log.e(
                            "SmsReceiver",
                            "Could not close message repository",
                            exception
                        )
                    } finally {
                        try {
                            contacts?.close()
                        } catch (exception: Exception) {
                            Log.e(
                                "SmsReceiver",
                                "Could not close contact repository",
                                exception
                            )
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }
        } catch (exception: Exception) {
            Log.e(
                "SmsReceiver",
                "Could not schedule SMS processing",
                exception
            )
            pendingResult.finish()
        }
    }

    private fun triggerVibration(context: Context) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager =
                    context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)
                        as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator != null && vibrator.hasVibrator()) {
                val pattern = longArrayOf(0, 200, 100, 300)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createWaveform(pattern, -1)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(pattern, -1)
                }
            }
        } catch (exception: Exception) {
            Log.e("SmsReceiver", "Could not trigger SMS vibration", exception)
        }
    }

    private fun normalizePhone(phone: String): String {
        return phone.filter { it.isDigit() }
    }

    companion object {
        const val ACTION_CONTACTS_UPDATED =
            "com.ft_hangouts.CONTACTS_UPDATED"

        private val executor = Executors.newSingleThreadExecutor()
    }
}
