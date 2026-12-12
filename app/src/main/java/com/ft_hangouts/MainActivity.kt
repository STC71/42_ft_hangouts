package com.ft_hangouts

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.app.AlertDialog
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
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

class MainActivity : Activity() {

    private lateinit var repository: ContactRepository
    private lateinit var contactList: LinearLayout
    private lateinit var contactCount: TextView
    private lateinit var emptyMessage: TextView
    private lateinit var contactsScrollView: ScrollView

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
        blue = if (isNight) 0xFF0F172A.toInt() else 0xFF24364B.toInt()
        screenBackground = if (isNight) 0xFF121824.toInt() else 0xFFF4F6F8.toInt()
        cardBackground = if (isNight) 0xFF1E293B.toInt() else 0xFFFFFFFF.toInt()
        textColor = if (isNight) 0xFFF8FAFC.toInt() else 0xFF24364B.toInt()
        gray = if (isNight) 0xFF94A3B8.toInt() else 0xFF667085.toInt()

        createScreen()
        requestSmsPermission()
    }

    override fun onResume() {
        super.onResume()
        refreshContacts()
        SettingsDialogHelper.checkAndReopenIfNeeded(this) { recreate() }
    }

    override fun onDestroy() {
        repository.close()
        super.onDestroy()
    }

    private fun requestSmsPermission() {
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

        headerContainer.addView(appIcon)
        headerContainer.addView(
            headerText,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        headerContainer.addView(settingsBtn)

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
            setColor(if (isNight) 0xFF3B82F6.toInt() else blue)
        }

        val addButton = Button(this).apply {
            text = getString(R.string.add_contact)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(white)
            background = addButtonDrawable
            setPadding(dp(16), dp(10), dp(16), dp(10))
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
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(44)
            ).apply {
                setMargins(dp(16), dp(8), dp(16), dp(12))
            }
        )

        setContentView(root)
    }

    private fun refreshContacts() {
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
            setBackgroundColor(cardBackground)
            setPadding(dp(16), dp(14), dp(16), dp(14))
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
            setColor(if (isNight) 0xFF3B82F6.toInt() else blue)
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

        AlertDialog.Builder(this)
            .setTitle(fullName)
            .setMessage(details)
            .setPositiveButton(R.string.edit_contact) { _, _ ->
                SoundManager.playClick(this)
                showContactForm(contact)
            }
            .setNeutralButton(R.string.delete_contact) { _, _ ->
                SoundManager.playClick(this)
                confirmDeleteContact(contact)
            }
            .setNegativeButton(R.string.close) { _, _ ->
                SoundManager.playClick(this)
            }
            .show()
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

                    try {
                        val updatedContact = Contact(
                            id = contact?.id ?: 0,
                            firstName = nameValue,
                            lastName = lastName.text.toString().trim(),
                            phone = phoneValue,
                            email = email.text.toString().trim(),
                            address = address.text.toString().trim(),
                            notes = notes.text.toString().trim(),
                            createdAt = contact?.createdAt ?: 0
                        )

                        if (contact == null) {
                            repository.insert(updatedContact)
                            SoundManager.playContactCreated(this)
                        } else {
                            val updated = repository.update(updatedContact)

                            if (updated == 0) {
                                throw IllegalStateException(
                                    "Contact could not be updated"
                                )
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
        private const val SMS_PERMISSION_REQUEST = 100
    }
}
