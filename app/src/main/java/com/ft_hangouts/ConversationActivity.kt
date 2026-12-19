package com.ft_hangouts

/*
 * PANTALLA DE CONVERSACIÓN
 *
 * Recibe el identificador del contacto por Intent y muestra su historial.
 * Dibuja la interfaz mediante vistas Kotlin, distingue mensajes entrantes y
 * salientes y usa SmsManager para enviar nuevos mensajes.
 *
 * El receptor de estado no crea una interfaz nueva: solicita una lectura del
 * historial para reflejar SENT o FAILED en el mismo panel de conversación.
 */
import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.telephony.SmsManager
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.ft_hangouts.data.repository.MessageRepository
import com.ft_hangouts.domain.model.Message
import com.ft_hangouts.domain.model.MessageDirection
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ConversationActivity : Activity() {

    private lateinit var messagesLayout: LinearLayout
    private lateinit var messageInput: EditText
    private var contactId: Long = -1
    private var contactName = ""
    private var contactPhone = ""

    private var isNight = false
    private var screenBackground = 0xFFF4F6F8.toInt()
    private var headerBlue = 0xFF24364B.toInt()
    private var incomingBubbleColor = 0xFFFFFFFF.toInt()
    private var outgoingBubbleColor = 0xFFDCEBFA.toInt()
    private var textColor = 0xFF202124.toInt()
    private var subTextColor = 0xFF667085.toInt()

    private var smsStatusReceiverRegistered = false

    private val smsStatusReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == SmsSentReceiver.ACTION_SMS_STATUS_UPDATED &&
                ::messagesLayout.isInitialized
            ) {
                refreshMessages()
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLocale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        contactId = intent.getLongExtra(EXTRA_CONTACT_ID, -1)
        contactName = intent.getStringExtra(EXTRA_CONTACT_NAME).orEmpty()
        contactPhone = intent.getStringExtra(EXTRA_CONTACT_PHONE).orEmpty()

        if (contactId <= 0 || contactPhone.isBlank()) {
            finish()
            return
        }
        SoundManager.init(this)

        isNight = SoundManager.getThemeMode(this) == "NIGHT"
        screenBackground = if (isNight) 0xFF121824.toInt() else 0xFFF4F6F8.toInt()
        headerBlue = SoundManager.getHeaderColor(this)
        incomingBubbleColor = if (isNight) 0xFF1E293B.toInt() else 0xFFFFFFFF.toInt()
        outgoingBubbleColor = if (isNight) 0xFF1E3A8A.toInt() else 0xFFDCEBFA.toInt()
        textColor = if (isNight) 0xFFF8FAFC.toInt() else 0xFF202124.toInt()
        subTextColor = if (isNight) 0xFF94A3B8.toInt() else 0xFF667085.toInt()

        createConversationScreen()
        refreshMessages()
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    override fun onStart() {
        super.onStart()
        if (!smsStatusReceiverRegistered) {
            val filter = IntentFilter(SmsSentReceiver.ACTION_SMS_STATUS_UPDATED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(
                    smsStatusReceiver,
                    filter,
                    Context.RECEIVER_NOT_EXPORTED
                )
            } else {
                @Suppress("DEPRECATION")
                registerReceiver(smsStatusReceiver, filter)
            }
            smsStatusReceiverRegistered = true
        }
    }

    override fun onStop() {
        if (smsStatusReceiverRegistered) {
            unregisterReceiver(smsStatusReceiver)
            smsStatusReceiverRegistered = false
        }
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        if (::messagesLayout.isInitialized) {
            refreshMessages()
        }
        SettingsDialogHelper.checkAndReopenIfNeeded(this) { recreate() }
    }

    private fun createConversationScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(screenBackground)
        }

        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(headerBlue)
            setPadding(dp(12), dp(12), dp(16), dp(12))
        }

        val backButton = ImageView(this).apply {
            setImageResource(R.drawable.ic_back)
            setColorFilter(0xFFFFFFFF.toInt())
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = null
            isClickable = true
            isFocusable = true
            setPadding(dp(4), dp(4), dp(4), dp(4))
            layoutParams = LinearLayout.LayoutParams(dp(36), dp(36)).apply {
                setMargins(0, 0, dp(8), 0)
            }
            setOnClickListener {
                SoundManager.playClick(this@ConversationActivity)
                finish()
            }
        }

        val appIcon = ImageView(this).apply {
            setImageResource(R.mipmap.ic_launcher)
            layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)).apply {
                setMargins(dp(4), 0, dp(8), 0)
            }
        }

        val title = TextView(this).apply {
            text = getString(R.string.conversation_title, contactName)
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFFFFFFFF.toInt())
        }

        val settingsBtn = ImageView(this).apply {
            setImageResource(R.drawable.ic_settings)
            setColorFilter(0xFFFFFFFF.toInt())
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = null
            isClickable = true
            isFocusable = true
            setPadding(dp(4), dp(4), dp(4), dp(4))
            layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
            setOnClickListener {
                SettingsDialogHelper.show(this@ConversationActivity) {
                    recreate()
                }
            }
        }

        headerRow.addView(backButton)
        headerRow.addView(appIcon)
        headerRow.addView(
            title,
            LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        headerRow.addView(settingsBtn)

        headerRow.setOnApplyWindowInsetsListener { view, insets ->
            val statusBarHeight = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                insets.getInsets(WindowInsets.Type.statusBars()).top
            } else {
                @Suppress("DEPRECATION")
                insets.systemWindowInsetTop
            }
            view.setPadding(dp(12), statusBarHeight + dp(8), dp(16), dp(12))
            insets
        }

        messagesLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }

        val scroll = ScrollView(this).apply {
            addView(messagesLayout)
        }

        val composer = createComposer()

        root.addView(headerRow)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
        )
        root.addView(composer)
        setContentView(root)
    }

    private fun createComposer(): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            setBackgroundColor(if (isNight) 0xFF1E293B.toInt() else 0xFFFFFFFF.toInt())
        }
        messageInput = EditText(this).apply {
            hint = getString(R.string.message_hint)
            minLines = 1
            maxLines = 3
            setTextColor(textColor)
            setHintTextColor(subTextColor)
        }

        val sendBtnDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(12).toFloat()
            setColor(headerBlue)
        }

        val sendButton = Button(this).apply {
            text = getString(R.string.send_message)
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFFFFFFFF.toInt())
            background = sendBtnDrawable
            setPadding(dp(16), dp(8), dp(16), dp(8))
            minWidth = 0
            minHeight = 0
            minimumWidth = 0
            minimumHeight = 0
            stateListAnimator = null
            setOnClickListener {
                SoundManager.playClick(this@ConversationActivity)
                requestSendPermissionIfNeeded()
            }
        }

        val sendBtnParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(40)
        ).apply {
            setMargins(dp(8), 0, 0, 0)
        }

        row.addView(
            messageInput,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        row.addView(sendButton, sendBtnParams)
        return row
    }

    private fun requestSendPermissionIfNeeded() {
        // El envío solo comienza tras comprobar el permiso; si falta, Android
        // lo solicita y el callback decidirá si reanudar la operación.
        if (checkSelfPermission(Manifest.permission.SEND_SMS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            sendCurrentMessage()
            return
        }
        requestPermissions(
            arrayOf(Manifest.permission.SEND_SMS),
            SEND_PERMISSION_REQUEST
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != SEND_PERMISSION_REQUEST) {
            return
        }
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            sendCurrentMessage()
        } else {
            Toast.makeText(
                this, R.string.sms_permission_denied, Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun sendCurrentMessage() {
        val body = messageInput.text.toString().trim()
        if (body.isEmpty()) {
            Toast.makeText(this, R.string.message_empty, Toast.LENGTH_SHORT).show()
            return
        }
        // La interfaz admite un único segmento SMS. Se valida con la misma API
        // del sistema que se usa para enviar, antes de guardar el mensaje.
        if (SmsManager.getDefault().divideMessage(body).size > 1) {
            Toast.makeText(this, R.string.sms_too_long, Toast.LENGTH_LONG).show()
            return
        }

        var messageId = -1L
        try {
            val message = Message(
                contactId = contactId,
                sender = getString(R.string.app_name),
                recipient = contactPhone,
                body = body,
                timestamp = System.currentTimeMillis(),
                direction = MessageDirection.OUTGOING,
                status = "PENDING"
            )
            // Se guarda primero como PENDING para mostrarlo enseguida; el
            // resultado asíncrono del sistema actualizará después ese estado.
            messageId = withMessageRepository { it.insert(message) }

            val sentIntent = Intent(this, SmsSentReceiver::class.java).apply {
                action = ACTION_SMS_SENT
                putExtra(EXTRA_MESSAGE_ID, messageId)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                this,
                // El ID de fila distingue los PendingIntent de mensajes distintos.
                messageId.toInt(),
                sentIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            SmsManager.getDefault().sendTextMessage(
                contactPhone, null, body, pendingIntent, null
            )
            SoundManager.playSmsSent(this)
            messageInput.text.clear()
            refreshMessages()
        } catch (exception: Exception) {
            // Los errores propagados durante la preparación o el envío se
            // reflejan como FAILED; Android informa el resultado normal mediante
            // SmsSentReceiver.
            if (messageId > 0) {
                withMessageRepository {
                    it.updateStatus(messageId, "FAILED")
                }
                refreshMessages()
            }
            Toast.makeText(this, R.string.sms_send_error, Toast.LENGTH_LONG).show()
        }
    }

    private fun refreshMessages() {
        // Rebuild from persisted state so both initial loads and send-result
        // broadcasts display the same authoritative conversation history.
        val messages = withMessageRepository { it.getConversation(contactId) }
        messagesLayout.removeAllViews()
        if (messages.isEmpty()) {
            val empty = TextView(this).apply {
                text = getString(R.string.no_messages)
                gravity = Gravity.CENTER
                setTextColor(subTextColor)
                setPadding(dp(12), dp(24), dp(12), dp(24))
            }
            messagesLayout.addView(empty)
            return
        }
        messages.forEach { addMessageBubble(it) }
    }

    private fun addMessageBubble(message: Message) {
        val outgoing = message.direction == MessageDirection.OUTGOING

        val bubbleDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(14).toFloat()
            setColor(if (outgoing) outgoingBubbleColor else incomingBubbleColor)
        }

        val bubble = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = bubbleDrawable
        }
        val body = TextView(this).apply {
            text = message.body
            textSize = 16f
            setTextColor(textColor)
        }
        val langCode = LocaleHelper.getLanguage(this)
        val currentLocale = Locale.forLanguageTag(langCode)
        val date = SimpleDateFormat(
            "dd/MM/yyyy HH:mm", currentLocale
        ).format(Date(message.timestamp))
        val status = when (message.status) {
            "SENT" -> getString(R.string.sms_status_sent)
            "FAILED" -> getString(R.string.sms_status_failed)
            "RECEIVED" -> getString(R.string.sms_received_label)
            else -> getString(R.string.sms_status_pending)
        }
        val sender = if (outgoing) {
            getString(R.string.you)
        } else {
            contactName
        }
        val recipient = if (outgoing) {
            contactName
        } else {
            getString(R.string.you)
        }
        val participants = getString(
            R.string.message_participants,
            sender,
            recipient
        )
        val metadata = TextView(this).apply {
            text = getString(
                R.string.message_metadata,
                participants,
                date,
                status
            )
            textSize = 11f
            setTextColor(subTextColor)
            gravity = Gravity.END
        }
        bubble.addView(body)
        bubble.addView(metadata)
        val params = LinearLayout.LayoutParams(
            dp(280), LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = if (outgoing) Gravity.END else Gravity.START
            setMargins(dp(4), dp(4), dp(4), dp(8))
        }
        messagesLayout.addView(bubble, params)
    }

    private fun <T> withMessageRepository(
        operation: (MessageRepository) -> T
    ): T {
        val repository = MessageRepository(this)
        return try {
            operation(repository)
        } finally {
            // Cierra la conexión incluso si falla la operación solicitada.
            repository.close()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    companion object {
        const val EXTRA_CONTACT_ID = "contact_id"
        const val EXTRA_CONTACT_NAME = "contact_name"
        const val EXTRA_CONTACT_PHONE = "contact_phone"
        private const val EXTRA_MESSAGE_ID = "message_id"
        private const val ACTION_SMS_SENT = "com.ft_hangouts.SMS_SENT"
        private const val SEND_PERMISSION_REQUEST = 101
    }
}
