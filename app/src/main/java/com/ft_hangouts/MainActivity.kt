package com.ft_hangouts

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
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

    private val blue = 0xFF24364B.toInt()
    private val screenBackground = 0xFFF4F6F8.toInt()
    private val white = 0xFFFFFFFF.toInt()
    private val gray = 0xFF667085.toInt()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLocale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = ContactRepository(this)
        createScreen()
        requestSmsPermission()
    }

    override fun onResume() {
        super.onResume()
        refreshContacts()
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
                    requestPermissions(
                        arrayOf(Manifest.permission.RECEIVE_SMS),
                        SMS_PERMISSION_REQUEST
                    )
                }
                .setNegativeButton(R.string.cancel, null)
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

        val header = TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 24f
            setTextColor(white)
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(16), dp(20), dp(16))
            setBackgroundColor(blue)
        }

        val languageBar = createLanguageBar()

        contactCount = TextView(this).apply {
            textSize = 16f
            setTextColor(blue)
            setPadding(dp(20), dp(12), dp(20), dp(8))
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

        val scroll = ScrollView(this).apply {
            addView(contactList)
        }

        val addButton = Button(this).apply {
            text = getString(R.string.add_contact)
            setOnClickListener { showContactForm() }
        }

        root.addView(header)
        root.addView(languageBar)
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
            scroll,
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
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(dp(16), dp(8), dp(16), dp(12))
            }
        )

        setContentView(root)
    }

    private fun createLanguageBar(): View {
        val currentLang = LocaleHelper.getLanguage(this)

        val languages = listOf(
            "es" to "🇪🇸 ES",
            "en" to "🇬🇧 EN",
            "pt" to "🇵🇹 PT",
            "fr" to "🇫🇷 FR",
            "de" to "🇩🇪 DE",
            "it" to "🇮🇹 IT",
            "uk" to "🇺🇦 UK",
            "ko" to "🇰🇷 KO",
            "ja" to "🇯🇵 JA",
            "ar" to "🇸🇦 AR"
        )

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(0xFFE2E8F0.toInt())
        }

        for ((code, label) in languages) {
            val isSelected = code == currentLang
            val btn = Button(this).apply {
                text = label
                textSize = 12f
                setPadding(dp(8), dp(4), dp(8), dp(4))
                setBackgroundColor(
                    if (isSelected) 0xFF24364B.toInt() else 0xFFFFFFFF.toInt()
                )
                setTextColor(
                    if (isSelected) 0xFFFFFFFF.toInt() else 0xFF24364B.toInt()
                )
                setOnClickListener {
                    if (code != currentLang) {
                        LocaleHelper.setLanguage(this@MainActivity, code)
                        recreate()
                    }
                }
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
            row.addView(btn, params)
        }

        return HorizontalScrollView(this).apply {
            isFillViewport = true
            addView(row)
        }
    }

    private fun refreshContacts() {
        val contacts = repository.getAll()

        contactCount.text = getString(
            R.string.contact_count,
            contacts.size
        )

        contactList.removeAllViews()
        emptyMessage.visibility =
            if (contacts.isEmpty()) View.VISIBLE else View.GONE

        for (contact in contacts) {
            contactList.addView(createContactRow(contact))
        }
    }

    private fun createContactRow(contact: Contact): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(white)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }

        val name = TextView(this).apply {
            text = "${contact.firstName} ${contact.lastName}".trim()
            textSize = 18f
            setTextColor(blue)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val phone = TextView(this).apply {
            text = contact.phone
            textSize = 15f
            setTextColor(gray)
            setPadding(0, dp(5), 0, 0)
        }

        row.addView(name)
        row.addView(phone)

        if (contact.email.isNotBlank()) {
            val email = TextView(this).apply {
                text = contact.email
                textSize = 14f
                setTextColor(gray)
                setPadding(0, dp(3), 0, 0)
            }
            row.addView(email)
        }

        val messagesButton = Button(this).apply {
            text = getString(R.string.open_messages)
            setOnClickListener {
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
        row.addView(messagesButton)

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
                showContactForm(contact)
            }
            .setNeutralButton(R.string.delete_contact) { _, _ ->
                confirmDeleteContact(contact)
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun confirmDeleteContact(contact: Contact) {
        val fullName = "${contact.firstName} ${contact.lastName}".trim()

        AlertDialog.Builder(this)
            .setTitle(R.string.confirm_delete_title)
            .setMessage(
                getString(R.string.confirm_delete_message, fullName)
            )
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete_contact) { _, _ ->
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
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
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
