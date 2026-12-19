package com.ft_hangouts

/*
 * PANTALLA PRINCIPAL
 *
 * Es la puerta de entrada visible de ft_hangouts. Construye la interfaz
 * completamente en Kotlin, obtiene los contactos mediante ContactRepository,
 * presenta el saludo inicial y muestra el listado, edición, eliminación, llamada
 * y preferencias.
 *
 * onCreate() decide qué vista inicial mostrar; los métodos privados crean cada
 * bloque visual. onStart()/onStop() controlan el receptor de actualizaciones para
 * evitar escuchar eventos mientras la pantalla no está visible.
 */
import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.res.Configuration
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.app.AlertDialog
import android.graphics.Typeface
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.net.Uri
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.ft_hangouts.data.repository.ContactRepository
import com.ft_hangouts.domain.model.Contact
import com.ft_hangouts.receiver.SmsReceiver

class MainActivity : Activity() {

    private lateinit var repository: ContactRepository
    private lateinit var contactList: LinearLayout
    private lateinit var contactCount: TextView
    private lateinit var emptyMessage: TextView
    private lateinit var contactsScrollView: ScrollView
    private var contactUpdatesReceiverRegistered = false
    private var selectedPhotoUri: Uri? = null
    private var removeContactPhoto = false
    private var pendingCallPhone = ""
    private var photoPreview: ImageView? = null
    private var removePhotoButton: Button? = null
    private val contactPhotoRequestCode = 4201
    private var showingWelcome = true

    private val contactUpdatesReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == SmsReceiver.ACTION_CONTACTS_UPDATED &&
                !showingWelcome
            ) {
                refreshContacts()
            }
        }
    }

    private var isNight = false
    private var blue = 0xFF24364B.toInt()
    private var screenBackground = 0xFFF4F6F8.toInt()
    private var cardBackground = 0xFFFFFFFF.toInt()
    private var white = 0xFFFFFFFF.toInt()
    private var textColor = 0xFF24364B.toInt()
    private var gray = 0xFF667085.toInt()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLocale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = ContactRepository(this)
        SoundManager.init(this)

        isNight = SoundManager.getThemeMode(this) == "NIGHT"
        blue = SoundManager.getHeaderColor(this)
        screenBackground = if (isNight) 0xFF121824.toInt() else 0xFFF4F6F8.toInt()
        cardBackground = if (isNight) 0xFF1E293B.toInt() else 0xFFFFFFFF.toInt()
        textColor = if (isNight) 0xFFF8FAFC.toInt() else 0xFF24364B.toInt()
        gray = if (isNight) 0xFF94A3B8.toInt() else 0xFF667085.toInt()

        showingWelcome = savedInstanceState?.getBoolean(
            STATE_SHOWING_WELCOME, true
        ) ?: true

        if (showingWelcome) {
            showWelcomeScreen()
        } else {
            createScreen()
            requestSmsPermission()
        }

        if (savedInstanceState == null && showingWelcome) {
            SoundManager.playAppStart(this)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(STATE_SHOWING_WELCOME, showingWelcome)
        super.onSaveInstanceState(outState)
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (!showingWelcome) {
            showWelcomeScreen()
        } else {
            super.onBackPressed()
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        (application as? HangoutsApplication)
            ?.clearIgnoredBackgroundTransition()

        if (requestCode != contactPhotoRequestCode || resultCode != RESULT_OK) {
            return
        }

        val uri = data?.data ?: return
        // The returned URI is opened by ContentResolver; decoding at preview
        // size avoids loading the original image at full resolution.
        val bitmap = ContactPhotoManager(this).loadPhoto(uri, dp(160))

        if (bitmap == null) {
            Toast.makeText(this, R.string.photo_error, Toast.LENGTH_LONG).show()
            return
        }

        selectedPhotoUri = uri
        removeContactPhoto = false
        photoPreview?.setImageBitmap(bitmap)
        removePhotoButton?.visibility = View.VISIBLE
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    override fun onStart() {
        super.onStart()

        val filter = IntentFilter(SmsReceiver.ACTION_CONTACTS_UPDATED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(
                contactUpdatesReceiver,
                filter,
                Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(contactUpdatesReceiver, filter)
        }
        contactUpdatesReceiverRegistered = true
    }

    override fun onStop() {
        if (contactUpdatesReceiverRegistered) {
            unregisterReceiver(contactUpdatesReceiver)
            contactUpdatesReceiverRegistered = false
        }
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        if (!showingWelcome && ::contactList.isInitialized) {
            refreshContacts()
        }
        SettingsDialogHelper.checkAndReopenIfNeeded(this) { recreate() }
    }

    override fun onDestroy() {
        repository.close()
        super.onDestroy()
    }

    private fun requestSmsPermission() {
        // RECEIVE_SMS también requiere consentimiento en tiempo de ejecución en
        // las versiones actuales de Android; declararlo en el manifiesto no
        // sustituye esta comprobación.
        if (checkSelfPermission(Manifest.permission.RECEIVE_SMS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        if (shouldShowRequestPermissionRationale(
                Manifest.permission.RECEIVE_SMS
            )
        ) {
            AlertDialog.Builder(this)
                .setTitle(R.string.sms_permission_title)
                .setMessage(R.string.sms_permission_message)
                .setPositiveButton(R.string.sms_permission_continue) { _, _ ->
                    SoundManager.playClick(this)
                    requestPermissions(
                        arrayOf(Manifest.permission.RECEIVE_SMS),
                        SMS_PERMISSION_REQUEST
                    )
                }
                .setNegativeButton(R.string.cancel) { _, _ ->
                    SoundManager.playClick(this)
                }
                .show()
        } else {
            requestPermissions(
                arrayOf(Manifest.permission.RECEIVE_SMS),
                SMS_PERMISSION_REQUEST
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        // El código de solicitud distingue entre los permisos independientes
        // de llamada y recepción de SMS.
        if (requestCode == CALL_PERMISSION_REQUEST) {
            val granted = grantResults.firstOrNull() ==
                PackageManager.PERMISSION_GRANTED
            val phone = pendingCallPhone
            pendingCallPhone = ""

            if (granted && phone.isNotBlank()) {
                startPhoneCall(phone)
            } else {
                Toast.makeText(
                    this,
                    R.string.call_permission_denied,
                    Toast.LENGTH_LONG
                ).show()
            }
            return
        }

        if (requestCode == SMS_PERMISSION_REQUEST &&
            grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(
                this,
                R.string.sms_permission_granted,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showWelcomeScreen() {
        showingWelcome = true

        val isLandscape =
            resources.configuration.orientation ==
                Configuration.ORIENTATION_LANDSCAPE

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(blue)
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(
                dp(if (isLandscape) 28 else 24),
                dp(20),
                dp(if (isLandscape) 28 else 24),
                dp(20)
            )
            setBackgroundColor(blue)
        }

        fun createLogo(
            resource: Int,
            description: String,
            width: Int,
            height: Int
        ): ImageView {
            return ImageView(this).apply {
                setImageResource(resource)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = description
                adjustViewBounds = true
                layoutParams = LinearLayout.LayoutParams(
                    dp(width),
                    dp(height)
                )
            }
        }

        val appLogo = createLogo(
            R.drawable.welcome_app_logo,
            getString(R.string.app_name),
            if (isLandscape) 126 else 164,
            if (isLandscape) 126 else 164
        )

        val academyLogo = createLogo(
            R.drawable.welcome_42_logo,
            "42 Málaga",
            if (isLandscape) 184 else 176,
            if (isLandscape) 81 else 77
        )

        if (isLandscape) {
            val logosRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            logosRow.addView(
                appLogo,
                LinearLayout.LayoutParams(dp(126), dp(126)).apply {
                    marginEnd = dp(22)
                }
            )

            logosRow.addView(
                academyLogo,
                LinearLayout.LayoutParams(dp(184), dp(81)).apply {
                    marginStart = dp(22)
                }
            )

            root.addView(
                logosRow,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        } else {
            root.addView(
                appLogo,
                LinearLayout.LayoutParams(dp(164), dp(164))
            )

            val title = TextView(this).apply {
                text = getString(R.string.app_name)
                textSize = 29f
                setTextColor(white)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
            }

            root.addView(
                title,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(8)
                }
            )
        }

        val attribution = TextView(this).apply {
            text = "sternero  ·  Diciembre 2026"
            textSize = 12f
            setTextColor(white)
            gravity = Gravity.CENTER
        }

        root.addView(
            attribution,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(if (isLandscape) 20 else 14)
            }
        )

        if (!isLandscape) {
            root.addView(
                academyLogo,
                LinearLayout.LayoutParams(dp(176), dp(77)).apply {
                    topMargin = dp(22)
                }
            )
        }

        val startButton = Button(this).apply {
            text = getString(R.string.welcome_start)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setAllCaps(false)
            setTextColor(blue)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(14).toFloat()
                setColor(0xFFFFFFFF.toInt())
            }
            setPadding(dp(28), dp(8), dp(28), dp(8))
            minWidth = 0
            minHeight = 0
            minimumWidth = 0
            minimumHeight = 0
            stateListAnimator = null

            setOnClickListener {
                isEnabled = false

                // La melodía termina de forma asíncrona; vuelve al hilo UI antes
                // de navegar y comprueba que la actividad siga viva.
                SoundManager.playWelcomeStart(this@MainActivity) {
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed && showingWelcome) {
                            openConsole()
                        }
                    }
                }
            }
        }

        root.addView(
            startButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(48)
            ).apply {
                topMargin = dp(if (isLandscape) 18 else 28)
            }
        )

        scrollView.addView(
            root,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        setContentView(scrollView)
    }

    private fun openConsole() {
        showingWelcome = false
        createScreen()
        requestSmsPermission()
        refreshContacts()
    }

    private fun createScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(screenBackground)
        }

        val headerContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(blue)
        }

        val appIcon = ImageView(this).apply {
            setImageResource(R.mipmap.ic_launcher)
            layoutParams = LinearLayout.LayoutParams(dp(36), dp(36)).apply {
                setMargins(0, 0, dp(12), 0)
            }
        }

        val headerText = TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 22f
            setTextColor(white)
            setTypeface(null, Typeface.BOLD)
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
                SettingsDialogHelper.show(this@MainActivity) {
                    recreate()
                }
            }
        }

        val exitBtn = ImageView(this).apply {
            setImageResource(R.drawable.ic_exit)
            setColorFilter(0xFFFFFFFF.toInt())
            contentDescription = getString(R.string.exit_app)
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = null
            isClickable = true
            isFocusable = true
            setPadding(dp(4), dp(4), dp(4), dp(4))
            layoutParams = LinearLayout.LayoutParams(dp(36), dp(36)).apply {
                marginStart = dp(8)
            }
            setOnClickListener {
                SoundManager.playClick(this@MainActivity)
                AlertDialog.Builder(this@MainActivity)
                    .setTitle(R.string.exit_app_title)
                    .setMessage(R.string.exit_app_message)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.exit_app) { _, _ ->
                        finish()
                    }
                    .show()
            }
        }

        headerContainer.addView(appIcon)
        headerContainer.addView(
            headerText,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        headerContainer.addView(settingsBtn)
        headerContainer.addView(exitBtn)

        headerContainer.setOnApplyWindowInsetsListener { view, insets ->
            val statusBarHeight = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                insets.getInsets(WindowInsets.Type.statusBars()).top
            } else {
                @Suppress("DEPRECATION")
                insets.systemWindowInsetTop
            }
            view.setPadding(dp(16), statusBarHeight + dp(12), dp(16), dp(12))
            insets
        }

        contactCount = TextView(this).apply {
            textSize = 16f
            setTextColor(textColor)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(20), dp(16), dp(20), dp(8))
        }

        emptyMessage = TextView(this).apply {
            text = getString(R.string.empty_contacts)
            textSize = 16f
            setTextColor(gray)
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }

        contactList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(16))
        }

        contactsScrollView = ScrollView(this).apply {
            addView(contactList)
        }

        val addButtonDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(14).toFloat()
            setColor(blue)
        }

        val addButton = Button(this).apply {
            text = getString(R.string.add_contact)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setAllCaps(false)
            setTextColor(white)
            background = addButtonDrawable
            setPadding(dp(20), dp(6), dp(20), dp(6))
            minWidth = 0
            minHeight = 0
            minimumWidth = 0
            minimumHeight = 0
            stateListAnimator = null
            setOnClickListener {
                SoundManager.playClick(this@MainActivity)
                showContactForm()
            }
        }

        root.addView(headerContainer)
        root.addView(contactCount)
        root.addView(
            emptyMessage,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
        root.addView(
            contactsScrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
        root.addView(
            addButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(44)
            ).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                setMargins(dp(16), dp(8), dp(16), dp(12))
            }
        )

        setContentView(root)
    }

    private fun refreshContacts() {
        // La bienvenida no crea la lista. Estas comprobaciones evitan acceder a
        // propiedades lateinit antes de que createScreen() las inicialice.
        if (showingWelcome || !::contactList.isInitialized ||
            !::contactCount.isInitialized ||
            !::emptyMessage.isInitialized ||
            !::contactsScrollView.isInitialized
        ) {
            return
        }
        val contacts = repository.getAll()

        contactCount.text = getString(
            R.string.contact_count,
            contacts.size
        )

        contactList.removeAllViews()
        if (contacts.isEmpty()) {
            emptyMessage.visibility = View.VISIBLE
            contactsScrollView.visibility = View.GONE
        } else {
            emptyMessage.visibility = View.GONE
            contactsScrollView.visibility = View.VISIBLE
            for (contact in contacts) {
                contactList.addView(createContactRow(contact))
            }
        }
    }

    private fun createContactRow(contact: Contact): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(12).toFloat()
                setColor(cardBackground)
            }
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }

        if (contact.photoPath.isNotBlank()) {
            val bitmap = ContactPhotoManager(this).loadPhoto(
                contact.photoPath,
                dp(64)
            )

            if (bitmap != null) {
                val photo = ImageView(this).apply {
                    setImageBitmap(bitmap)
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dp(8).toFloat()
                        setColor(cardBackground)
                    }
                    clipToOutline = true
                }
                row.addView(
                    photo,
                    LinearLayout.LayoutParams(dp(64), dp(64)).apply {
                        bottomMargin = dp(8)
                    }
                )
            }
        }

        val name = TextView(this).apply {
            text = "${contact.firstName} ${contact.lastName}".trim()
            textSize = 18f
            setTextColor(textColor)
            setTypeface(null, Typeface.BOLD)
        }

        val phone = TextView(this).apply {
            text = contact.phone
            textSize = 15f
            setTextColor(gray)
            setPadding(0, dp(4), 0, 0)
        }

        row.addView(name)
        row.addView(phone)

        if (contact.email.isNotBlank()) {
            val email = TextView(this).apply {
                text = contact.email
                textSize = 14f
                setTextColor(gray)
                setPadding(0, dp(2), 0, 0)
            }
            row.addView(email)
        }

        val msgBtnDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(10).toFloat()
            setColor(blue)
        }

        val messagesButton = Button(this).apply {
            text = getString(R.string.open_messages)
            textSize = 13f
            setTextColor(white)
            background = msgBtnDrawable
            setPadding(dp(14), dp(6), dp(14), dp(6))
            minWidth = 0
            minHeight = 0
            minimumWidth = 0
            minimumHeight = 0
            stateListAnimator = null
            setOnClickListener {
                SoundManager.playClick(this@MainActivity)
                val intent = android.content.Intent(
                    this@MainActivity,
                    ConversationActivity::class.java
                ).apply {
                    putExtra(ConversationActivity.EXTRA_CONTACT_ID, contact.id)
                    putExtra(
                        ConversationActivity.EXTRA_CONTACT_NAME,
                        "${contact.firstName} ${contact.lastName}".trim()
                    )
                    putExtra(ConversationActivity.EXTRA_CONTACT_PHONE, contact.phone)
                }
                startActivity(intent)
            }
        }

        val msgBtnParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(36)
        ).apply {
            setMargins(0, dp(8), 0, 0)
        }

        row.addView(messagesButton, msgBtnParams)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, 0, 0, dp(10))
        }

        row.layoutParams = params
        row.isClickable = true
        row.isFocusable = true
        row.setOnClickListener {
            SoundManager.playClick(this@MainActivity)
            showContactDetails(contact)
        }
        return row
    }

    private fun showContactDetails(contact: Contact) {
        val fullName = "${contact.firstName} ${contact.lastName}".trim()

        val details = buildString {
            append("${getString(R.string.phone)}: ${contact.phone}")
            append("\n${getString(R.string.email)}: ${contact.email}")
            append("\n${getString(R.string.address)}: ${contact.address}")
            append("\n${getString(R.string.notes)}: ${contact.notes}")
        }

        val detailsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), dp(8))
        }

        if (contact.photoPath.isNotBlank()) {
            val bitmap = ContactPhotoManager(this).loadPhoto(
                contact.photoPath,
                dp(180)
            )

            if (bitmap != null) {
                val photo = ImageView(this).apply {
                    setImageBitmap(bitmap)
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dp(8).toFloat()
                        setColor(cardBackground)
                    }
                    clipToOutline = true
                }
                detailsLayout.addView(
                    photo,
                    LinearLayout.LayoutParams(dp(120), dp(120)).apply {
                        bottomMargin = dp(12)
                    }
                )
            }
        }

        detailsLayout.addView(TextView(this).apply {
            text = details
            textSize = 16f
            setTextColor(textColor)
        })

        val detailsDialog = AlertDialog.Builder(this)
            .setTitle(fullName)
            .setView(detailsLayout)
            .create()

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        actionRow.addView(
            createContactAction(
                R.drawable.ic_call,
                R.string.call_contact
            ) {
                val phone = contact.phone.trim()
                if (phone.count { it.isDigit() } < 3) {
                    Toast.makeText(
                        this@MainActivity,
                        R.string.call_invalid_number,
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    requestCallPermission(phone)
                }
            },
            LinearLayout.LayoutParams(dp(40), dp(36)).apply {
                marginEnd = dp(8)
            }
        )

        actionRow.addView(
            createContactAction(
                R.drawable.ic_edit,
                R.string.edit_contact
            ) {
                detailsDialog.dismiss()
                showContactForm(contact)
            },
            LinearLayout.LayoutParams(dp(40), dp(36)).apply {
                marginEnd = dp(8)
            }
        )

        actionRow.addView(
            createContactAction(
                R.drawable.ic_delete,
                R.string.delete_contact
            ) {
                detailsDialog.dismiss()
                confirmDeleteContact(contact)
            },
            LinearLayout.LayoutParams(dp(40), dp(36)).apply {
                marginEnd = dp(8)
            }
        )

        actionRow.addView(
            createContactAction(
                R.drawable.ic_exit,
                R.string.close
            ) {
                detailsDialog.dismiss()
            },
            LinearLayout.LayoutParams(dp(40), dp(36))
        )

        detailsLayout.addView(
            actionRow,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(16)
            }
        )

        detailsDialog.show()
    }

    private fun createContactAction(
        iconRes: Int,
        descriptionRes: Int,
        action: () -> Unit
    ): ImageView {
        return ImageView(this).apply {
            setImageResource(iconRes)
            setColorFilter(0xFFFFFFFF.toInt())
            contentDescription = getString(descriptionRes)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(12).toFloat()
                setColor(SoundManager.getHeaderColor(this@MainActivity))
            }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                SoundManager.playClick(this@MainActivity)
                action()
            }
        }
    }

    private fun requestCallPermission(phone: String) {
        if (checkSelfPermission(Manifest.permission.CALL_PHONE) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            startPhoneCall(phone)
            return
        }

        pendingCallPhone = phone

        if (shouldShowRequestPermissionRationale(
                Manifest.permission.CALL_PHONE
            )
        ) {
            AlertDialog.Builder(this)
                .setTitle(R.string.call_permission_title)
                .setMessage(R.string.call_permission_message)
                .setPositiveButton(R.string.call_permission_continue) { _, _ ->
                    requestPermissions(
                        arrayOf(Manifest.permission.CALL_PHONE),
                        CALL_PERMISSION_REQUEST
                    )
                }
                .setNegativeButton(R.string.close) { _, _ ->
                    pendingCallPhone = ""
                }
                .show()
        } else {
            requestPermissions(
                arrayOf(Manifest.permission.CALL_PHONE),
                CALL_PERMISSION_REQUEST
            )
        }
    }

    private fun startPhoneCall(phone: String) {
        try {
            val intent = Intent(
                Intent.ACTION_CALL,
                Uri.parse("tel:${Uri.encode(phone)}")
            )
            startActivity(intent)
        } catch (exception: Exception) {
            Toast.makeText(
                this,
                R.string.call_unavailable,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun confirmDeleteContact(contact: Contact) {
        val fullName = "${contact.firstName} ${contact.lastName}".trim()

        AlertDialog.Builder(this)
            .setTitle(R.string.confirm_delete_title)
            .setMessage(
                getString(R.string.confirm_delete_message, fullName)
            )
            .setNegativeButton(R.string.cancel) { _, _ ->
                SoundManager.playClick(this)
            }
            .setPositiveButton(R.string.delete_contact) { _, _ ->
                SoundManager.playClick(this)
                try {
                    val deleted = repository.delete(contact.id)

                    if (deleted > 0) {
                        // SQLite cascades the related messages. The image is a
                        // separate private file, so remove it after row deletion.
                        runCatching {
                            ContactPhotoManager(this).deletePhoto(contact.photoPath)
                        }
                        refreshContacts()
                        Toast.makeText(
                            this,
                            R.string.contact_deleted,
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this,
                            R.string.operation_error,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } catch (exception: Exception) {
                    Toast.makeText(
                        this,
                        R.string.operation_error,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .show()
    }

    private fun showContactForm(contact: Contact? = null) {
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), dp(8))
        }

        val firstName = createInput(
            getString(R.string.first_name)
        )
        val lastName = createInput(
            getString(R.string.last_name)
        )
        val phone = createInput(
            getString(R.string.phone),
            InputType.TYPE_CLASS_PHONE
        )
        val email = createInput(
            getString(R.string.email),
            InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        )
        val address = createInput(
            getString(R.string.address)
        )
        val notes = createInput(
            getString(R.string.notes)
        )

        firstName.setText(contact?.firstName.orEmpty())
        lastName.setText(contact?.lastName.orEmpty())
        phone.setText(contact?.phone.orEmpty())
        email.setText(contact?.email.orEmpty())
        address.setText(contact?.address.orEmpty())
        notes.setText(contact?.notes.orEmpty())

        selectedPhotoUri = null
        removeContactPhoto = false

        val photoLabel = TextView(this).apply {
            text = getString(R.string.contact_photo)
            textSize = 15f
            setTextColor(textColor)
            setPadding(0, dp(12), 0, dp(6))
        }

        val preview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(8).toFloat()
                setColor(cardBackground)
            }
            clipToOutline = true
        }
        photoPreview = preview

        contact?.photoPath
            ?.takeIf { it.isNotBlank() }
            ?.let { photoPath ->
                val bitmap = ContactPhotoManager(this).loadPhoto(
                    photoPath,
                    dp(160)
                )

                if (bitmap != null) {
                    preview.setImageBitmap(bitmap)
                }
            }

        val photoButtons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val choosePhotoButton = createPhotoActionButton(
            R.string.choose_photo
        ).apply {
            setOnClickListener {
                SoundManager.playClick(this@MainActivity)
                // Se solicita una URI al proveedor del sistema. Al guardar, la
                // app copia los bytes a su almacenamiento privado.
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "image/*"
                }
                (application as? HangoutsApplication)
                    ?.ignoreNextBackgroundTransition()
                startActivityForResult(intent, contactPhotoRequestCode)
            }
        }

        val removeButton = createPhotoActionButton(
            R.string.remove_photo
        ).apply {
            visibility = if (contact?.photoPath.isNullOrBlank()) {
                View.GONE
            } else {
                View.VISIBLE
            }
            setOnClickListener {
                SoundManager.playClick(this@MainActivity)
                selectedPhotoUri = null
                removeContactPhoto = true
                preview.setImageDrawable(null)
                visibility = View.GONE
            }
        }
        removePhotoButton = removeButton

        val photoTextPaint = Paint().apply {
            textSize = 13f * resources.displayMetrics.scaledDensity
        }
        val photoButtonWidth = (
            maxOf(
                photoTextPaint.measureText(getString(R.string.choose_photo)),
                photoTextPaint.measureText(getString(R.string.remove_photo))
            ) + dp(28)
        ).toInt()

        photoButtons.gravity = Gravity.CENTER_HORIZONTAL
        photoButtons.addView(
            choosePhotoButton,
            LinearLayout.LayoutParams(photoButtonWidth, dp(40)).apply {
                marginEnd = dp(8)
            }
        )
        photoButtons.addView(
            removeButton,
            LinearLayout.LayoutParams(photoButtonWidth, dp(40))
        )

        form.addView(photoLabel)
        form.addView(
            preview,
            LinearLayout.LayoutParams(dp(112), dp(112)).apply {
                bottomMargin = dp(14)
            }
        )
        form.addView(photoButtons)

        form.addView(firstName)
        form.addView(lastName)
        form.addView(phone)
        form.addView(email)
        form.addView(address)
        form.addView(notes)

        val dialog = AlertDialog.Builder(this)
            .setTitle(
                if (contact == null) {
                    R.string.new_contact
                } else {
                    R.string.edit_contact
                }
            )
            .setView(form)
            .setNegativeButton(R.string.cancel) { _, _ ->
                SoundManager.playClick(this)
            }
            .setPositiveButton(R.string.save, null)
            .create()

        dialog.setOnDismissListener {
            // Si se cierra sin guardar, descarta el estado temporal para que no
            // se reutilice accidentalmente al abrir otro formulario.
            photoPreview = null
            removePhotoButton = null
            selectedPhotoUri = null
            removeContactPhoto = false
        }

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
                    SoundManager.playClick(this)
                    val nameValue = firstName.text.toString().trim()
                    val phoneValue = phone.text.toString().trim()

                    if (nameValue.isEmpty() || phoneValue.isEmpty()) {
                        Toast.makeText(
                            this,
                            R.string.required_fields,
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    var newlyCopiedPhotoPath = ""

                    try {
                        val photoManager = ContactPhotoManager(this)

                        // Una imagen elegida reemplaza la actual; quitarla guarda
                        // una ruta vacía y no tocar el selector conserva la foto.
                        val photoPath = selectedPhotoUri?.let { uri ->
                            photoManager.copyPhoto(uri).also {
                                newlyCopiedPhotoPath = it
                            }
                        } ?: if (removeContactPhoto) {
                            ""
                        } else {
                            contact?.photoPath.orEmpty()
                        }

                        val updatedContact = Contact(
                            id = contact?.id ?: 0,
                            firstName = nameValue,
                            lastName = lastName.text.toString().trim(),
                            phone = phoneValue,
                            email = email.text.toString().trim(),
                            address = address.text.toString().trim(),
                            notes = notes.text.toString().trim(),
                            createdAt = contact?.createdAt ?: 0,
                            photoPath = photoPath
                        )

                        if (contact == null) {
                            val insertedId = repository.insert(updatedContact)

                            if (insertedId <= 0) {
                                throw IllegalStateException(
                                    "Contact could not be inserted"
                                )
                            }

                            SoundManager.playContactCreated(this)
                        } else {
                            val updated = repository.update(updatedContact)

                            if (updated == 0) {
                                throw IllegalStateException(
                                    "Contact could not be updated"
                                )
                            }
                        }

                        val oldPhotoPath = contact?.photoPath.orEmpty()
                        // La fila ya se guardó correctamente: la foto nueva queda
                        // asociada al contacto y entonces se puede retirar la vieja.
                        newlyCopiedPhotoPath = ""

                        if (oldPhotoPath.isNotBlank() &&
                            oldPhotoPath != photoPath
                        ) {
                            // The contact now points to the new path (or none),
                            // so the superseded private file is no longer needed.
                            runCatching {
                                photoManager.deletePhoto(oldPhotoPath)
                            }
                        }

                        refreshContacts()
                        dialog.dismiss()
                        Toast.makeText(
                            this,
                            if (contact == null) {
                                R.string.contact_saved
                            } else {
                                R.string.contact_updated
                            },
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (exception: Exception) {
                        // Si falla el guardado, elimina solo la copia de este
                        // intento y conserva la foto anterior del contacto.
                        if (newlyCopiedPhotoPath.isNotBlank()) {
                            runCatching {
                                ContactPhotoManager(this).deletePhoto(
                                    newlyCopiedPhotoPath
                                )
                            }
                        }

                        Toast.makeText(
                            this,
                            R.string.save_error,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        dialog.show()
    }

    private fun createPhotoActionButton(textRes: Int): Button {
        return Button(this).apply {
            text = getString(textRes)
            textSize = 13f
            setAllCaps(false)
            setTextColor(white)
            backgroundTintList = null
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(10).toFloat()
                setColor(blue)
            }
            setPadding(dp(4), dp(4), dp(4), dp(4))
            minWidth = 0
            minHeight = 0
            minimumWidth = 0
            minimumHeight = 0
            stateListAnimator = null
        }
    }

    private fun createInput(
        hint: String,
        inputType: Int = InputType.TYPE_CLASS_TEXT
    ): EditText {
        return EditText(this).apply {
            this.hint = hint
            this.inputType = inputType
            setSingleLine(true)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    companion object {
        private const val STATE_SHOWING_WELCOME = "showing_welcome"
        private const val SMS_PERMISSION_REQUEST = 100
        private const val CALL_PERMISSION_REQUEST = 101
    }
}
