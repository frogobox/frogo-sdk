package com.frogobox.appsdk.notification.stack

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.os.BundleCompat
import com.frogobox.BaseActivity
import com.frogobox.R
import com.frogobox.databinding.ActivityStackNotifBinding
import com.frogobox.sdk.notification.FrogoNotification

class StackNotifActivity : BaseActivity<ActivityStackNotifBinding>() {

    companion object {
        private const val GROUP_KEY_EMAILS = "group_key_emails"
        private const val NOTIFICATION_REQUEST_CODE = 200
        private const val MAX_NOTIFICATION = 2
        private const val CHANNEL_ID = "channel_01"
        private const val CHANNEL_NAME = "frogobox_channel"
        private const val SUMMARY_EMAIL = "mail@frogobox.com"
        private const val KEY_ID_NOTIFICATION = "key_id_notification"
        private const val KEY_STACK_NOTIF = "key_stack_notif"
    }

    private var idNotification = 0

    private val stackNotif = ArrayList<NotificationItem>()

    override fun setupViewBinding(): ActivityStackNotifBinding {
        return ActivityStackNotifBinding.inflate(layoutInflater)
    }

    override fun setupViewModel() {

    }

    override fun onCreateExt(savedInstanceState: Bundle?) {
        super.onCreateExt(savedInstanceState)
        if (savedInstanceState != null) {
            idNotification = savedInstanceState.getInt(KEY_ID_NOTIFICATION, 0)
            BundleCompat.getParcelableArrayList(
                savedInstanceState,
                KEY_STACK_NOTIF,
                NotificationItem::class.java
            )?.let { restored ->
                stackNotif.clear()
                stackNotif.addAll(restored)
            }
        }
        setupDetailActivity("Stack Notif")
        binding.apply {
            btnSend.setOnClickListener {
                val sender = edtSender.text.toString()
                val message = edtMessage.text.toString()
                if (sender.isEmpty() || message.isEmpty()) {
                    Toast.makeText(
                        this@StackNotifActivity,
                        R.string.error_empty_stack_notif_fields,
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    stackNotif.add(NotificationItem(idNotification, sender, message))
                    sendNotif()
                    idNotification++
                    edtSender.setText("")
                    edtMessage.setText("")

                    val methodManager =
                        getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
                    methodManager?.hideSoftInputFromWindow(edtMessage.windowToken, 0)
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_ID_NOTIFICATION, idNotification)
        outState.putParcelableArrayList(KEY_STACK_NOTIF, stackNotif)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        stackNotif.clear()
        idNotification = 0
    }

    private fun sendNotif() {
        val intent = Intent(this, StackNotifActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        val pendingIntent = PendingIntent.getActivity(
            this,
            NOTIFICATION_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val frogoNotification = FrogoNotification.Inject(this)
            .setChannelId(CHANNEL_ID)
            .setChannelName(CHANNEL_NAME)
            .setSmallIcon(com.frogobox.sdk.R.drawable.ic_frogo_email)
            .setGroup(GROUP_KEY_EMAILS)
            .setContentIntent(pendingIntent)
            .setupAutoCancel()

        // Check if NotificationID is smaller than Max Notif
        if (idNotification < MAX_NOTIFICATION) {
            val currentItem = stackNotif.getOrNull(idNotification)
            currentItem?.message?.let { message ->
                frogoNotification
                    .setContentTitle("New Email from ${currentItem.sender}")
                    .setContentText(message)
                    .setLargeIcon(com.frogobox.sdk.R.drawable.ic_frogo_notif)
            }
        } else {
            val emailCount = stackNotif.size
            val inboxStyle = NotificationCompat.InboxStyle()
                .setBigContentTitle("$emailCount new emails")
                .setSummaryText(SUMMARY_EMAIL)
            stackNotif.forEach { item ->
                inboxStyle.addLine("New Email from ${item.sender}: ${item.message.orEmpty()}")
            }

            frogoNotification
                .setContentTitle("$emailCount new emails")
                .setContentText(SUMMARY_EMAIL)
                .setGroupSummary()
                .setStyle(inboxStyle)
        }

        frogoNotification
            .build()
            .launch(idNotification)
    }

}