package com.frogobox.sdk.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Build
import android.util.Log
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import com.frogobox.sdk.R

/**
 * Created by Faisal Amir on 26/12/2020
 * Notification Source Code
 * -----------------------------------------
 * Name     : Muhammad Faisal Amir
 * E-mail   : faisalamircs@gmail.com
 * GitHub   : github.com/amirisback
 * -----------------------------------------
 * Copyright (C) 2020 FrogoBox Inc.      
 * All rights reserved
 *
 */

class FrogoNotification {

    companion object {
        const val FROGO_NOTIFICATION_ID = 0
        const val FROGO_CHANNEL_ID = "FROGO_CHANNEL_ID"
        const val FROGO_CHANNEL_NAME = "FROGO_CHANNEL_NAME"
    }

    class Inject(context: Context) : IFrogoNotification {

        val context: Context = context.applicationContext

        private val TAG = FrogoNotification::class.java.simpleName

        private val notificationManager: NotificationManager =
            this.context.getSystemService(NotificationManager::class.java)
                ?: (this.context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)

        private var notification: Notification? = null

        private var smallIcon: Int = R.drawable.ic_frogo_notif

        private var remoteInput: RemoteInput? = null
        private var notificationAction: NotificationCompat.Action? = null
        private var inboxStyle: NotificationCompat.InboxStyle? = null
        private var style: NotificationCompat.Style? = null
        private var pendingIntent: PendingIntent? = null

        private var contentTitle: CharSequence? = null
        private var contentText: CharSequence? = null
        private var contentSubText: CharSequence? = null

        private var collapsedView: RemoteViews? = null
        private var expandedView: RemoteViews? = null

        private var largeIcon: Int? = null
        private var groupKey: String? = null

        private var isAutoCancel = false
        private var isShowWhen = false
        private var isVibration = false
        private var isGroupSummary = false
        private var isCustomContentView = false
        private var isBigCustomContentView = false
        private var isPriorityHigh = false
        private var isCallCategory = false

        private var notificationID: Int = FROGO_NOTIFICATION_ID
        private var channelID: String = FROGO_CHANNEL_ID
        private var channelName: String = FROGO_CHANNEL_NAME

        init {
            Log.d(TAG, "Initialize Context and Declare Notification Manager")
        }

        override fun setChannelId(channelId: String): Inject {
            this.channelID = channelId
            Log.d(TAG, "Value of Channel_ID : $channelId")
            return this
        }

        override fun setChannelName(channelName: String): Inject {
            this.channelName = channelName
            Log.d(TAG, "Value of Channel Name : $channelName")
            return this
        }

        override fun setContentIntent(intent: PendingIntent): Inject {
            this.pendingIntent = intent
            Log.d(TAG, "Value of Intent : $intent")
            return this
        }

        override fun setSmallIcon(smallIcon: Int): Inject {
            this.smallIcon = smallIcon
            Log.d(TAG, "Value of Small Icon : $smallIcon")
            return this
        }

        override fun setLargeIcon(largeIcon: Int): Inject {
            this.largeIcon = largeIcon
            Log.d(TAG, "Value of Large Icon : $largeIcon")
            return this
        }

        override fun setContentTitle(contentTitle: CharSequence): Inject {
            this.contentTitle = contentTitle
            Log.d(TAG, "Value of Content Title : $contentTitle")
            return this
        }

        override fun setContentText(contentText: CharSequence): Inject {
            this.contentText = contentText
            Log.d(TAG, "Value of Content Text : $contentText")
            return this
        }

        override fun setSubText(contentSubText: CharSequence): Inject {
            this.contentSubText = contentSubText
            Log.d(TAG, "Value of Content Sub Text : $contentSubText")
            return this
        }

        override fun setupAutoCancel(): Inject {
            this.isAutoCancel = true
            Log.d(TAG, "Value of Auto Cancel : $isAutoCancel")
            return this
        }

        override fun setStyle(style: NotificationCompat.Style): Inject {
            this.style = style
            Log.d(TAG, "Value of Style : $style")
            return this
        }

        override fun setupShowWhen(): Inject {
            this.isShowWhen = true
            Log.d(TAG, "Value of Show When : $isShowWhen")
            return this
        }

        override fun setGroup(groupKey: String): Inject {
            this.groupKey = groupKey
            Log.d(TAG, "Value of GroupKey : $groupKey")
            return this
        }

        override fun setGroupSummary(): Inject {
            this.isGroupSummary = true
            Log.d(TAG, "Value of GroupSummary : $isGroupSummary")
            return this
        }

        override fun setupWithVibration(): Inject {
            this.isVibration = true
            Log.d(TAG, "Value of Vibration : $isVibration")
            return this
        }

        override fun setupActionRemoteInput(listener: FrogoNotifActionRemoteInputListener): Inject {
            val resultKey = listener.setRemoteInputResultKey()
            val label = listener.setRemoteInputLabel()
            val actionIcon = listener.setActionIcon()
            val actionTitle = listener.setActionTitle()
            val actionIntent = listener.setActionIntent()
            val allowGeneratedReplies = listener.setAllowGeneratedReplies()

            remoteInput = RemoteInput.Builder(resultKey)
                .setLabel(label)
                .build()

            notificationAction = NotificationCompat.Action.Builder(
                actionIcon,
                actionTitle,
                actionIntent
            )
                .addRemoteInput(remoteInput)
                .setAllowGeneratedReplies(allowGeneratedReplies)
                .build()

            Log.d(TAG, "Setup Action Remote Input")
            Log.d(TAG, "RemoteInput (Key) : $resultKey")
            Log.d(TAG, "RemoteInput (Label) : $label")
            Log.d(TAG, "Action (Icon) : $actionIcon")
            Log.d(TAG, "Action (Title) : $actionTitle")
            Log.d(TAG, "Action (Intent) : $actionIntent")
            Log.d(TAG, "Action (Generate Replies) : $allowGeneratedReplies")
            return this
        }

        override fun setupInboxStyle(listener: FrogoNotifInboxStyleListener): Inject {
            val line1 = listener.addLine1()
            val line2 = listener.addLine2()
            val bigTitle = listener.setBigContentTitle()
            val summaryText = listener.setSummaryText()

            inboxStyle = NotificationCompat.InboxStyle()
                .addLine(line1)
                .addLine(line2)
                .setBigContentTitle(bigTitle)
                .setSummaryText(summaryText)

            Log.d(TAG, "Using Inbox Style")
            Log.d(TAG, "Inbox Style (Add Line) : $line1")
            Log.d(TAG, "Inbox Style (Add Line) : $line2")
            Log.d(TAG, "Inbox Style (Big Content Title) : $bigTitle")
            Log.d(TAG, "Inbox Style (Summary Text) : $summaryText")
            return this
        }

        override fun setCustomContentView(listener: FrogoNotifCustomContentViewListener): Inject {
            isCustomContentView = true
            val customViewLayout = listener.setupCustomView()
            collapsedView = RemoteViews(context.packageName, customViewLayout)
            collapsedView?.let { listener.setupComponent(context, it) }

            Log.d(TAG, "Using Custom Content View")
            Log.d(TAG, "Custom Content View : $isCustomContentView")
            Log.d(TAG, "Layout Custom Content View : $customViewLayout")
            return this
        }

        override fun setCustomBigContentView(listener: FrogoNotifCustomContentViewListener): Inject {
            isBigCustomContentView = true
            val customViewLayout = listener.setupCustomView()
            expandedView = RemoteViews(context.packageName, customViewLayout)
            expandedView?.let { listener.setupComponent(context, it) }

            Log.d(TAG, "Using Big Custom Content View")
            Log.d(TAG, "Big Custom Content View : $isBigCustomContentView")
            Log.d(TAG, "Layout Big Custom Content View : $customViewLayout")
            return this
        }

        override fun setupWithFrogoStyle(): Inject {
            this.contentTitle =
                context.resources.getString(R.string.frogo_notification_content_title)
            this.contentText = context.resources.getString(R.string.frogo_notification_content_text)
            this.contentSubText = context.resources.getString(R.string.frogo_notification_subtext)
            this.largeIcon = R.drawable.ic_frogo_notif
            this.isAutoCancel = false

            Log.d(TAG, "Using Frogo Notification Template")
            Log.d(TAG, "Value of Content Title : $contentTitle")
            Log.d(TAG, "Value of Content Text : $contentText")
            Log.d(TAG, "Value of Sub Text : $contentSubText")
            Log.d(TAG, "Value of Large Icon : $largeIcon")
            Log.d(TAG, "Value of Auto Cancel : $isAutoCancel")
            return this
        }

        override fun setCallCategory(): Inject {
            this.isCallCategory = true
            return this
        }

        override fun setPriorityHigh(): Inject {
            this.isPriorityHigh = true
            return this
        }

        override fun build(): Inject {

            val notificationBuilder = NotificationCompat.Builder(context, channelID)
                .setSmallIcon(smallIcon)

            largeIcon?.let {
                notificationBuilder.setLargeIcon(
                    BitmapFactory.decodeResource(context.resources, it)
                )
            }

            if (!isCustomContentView) {
                if (contentTitle != null) {
                    notificationBuilder.setContentTitle(contentTitle)
                }

                if (contentText != null) {
                    notificationBuilder.setContentText(contentText)
                }

                if (contentSubText != null) {
                    notificationBuilder.setSubText(contentSubText)
                }
            }

            if (isCustomContentView) {
                notificationBuilder.setCustomContentView(collapsedView)
            }

            if (isBigCustomContentView) {
                notificationBuilder.setCustomBigContentView(expandedView)
            }

            if (pendingIntent != null) {
                notificationBuilder.setContentIntent(pendingIntent)
            }

            if (remoteInput != null && notificationAction != null) {
                notificationBuilder.addAction(notificationAction)
            }

            if (groupKey != null) {
                notificationBuilder.setGroup(groupKey)
            }

            if (inboxStyle != null) {
                notificationBuilder.setStyle(inboxStyle)
            } else if (style != null) {
                notificationBuilder.setStyle(style)
            }

            if (isGroupSummary) {
                notificationBuilder.setGroupSummary(isGroupSummary)
            }

            if (isAutoCancel) {
                notificationBuilder.setAutoCancel(isAutoCancel)
            }

            notificationBuilder.setShowWhen(isShowWhen)

            if (isPriorityHigh) {
                notificationBuilder.setPriority(NotificationCompat.PRIORITY_HIGH)
            }

            if (isCallCategory) {
                notificationBuilder.setCategory(NotificationCompat.CATEGORY_CALL)
            }

            /*
                Android oreo version need add notification channel
            */

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                /* Create or update */

                val importance = if (isPriorityHigh) {
                    NotificationManager.IMPORTANCE_HIGH
                } else {
                    NotificationManager.IMPORTANCE_DEFAULT
                }

                val channel = NotificationChannel(
                    channelID,
                    channelName,
                    importance
                )
                channel.description = channelName


                if (isVibration) {
                    channel.enableVibration(true)
                    channel.vibrationPattern = longArrayOf(1000, 1000, 1000, 1000, 1000)
                }

                notificationBuilder.setChannelId(channelID)
                notificationManager.createNotificationChannel(channel)
            }

            notification = notificationBuilder.build()

            return this
        }

        override fun launch(notificationId: Int) {
            val notif = notification
                ?: throw IllegalStateException("Must call build() before launch()")
            this.notificationID = notificationId
            Log.d(TAG, "Value of Notification_ID : $notificationId")
            Log.d(TAG, "Successfully Notify Frogo Notification")
            try {
                notificationManager.notify(notificationID, notif)
            } catch (e: SecurityException) {
                Log.e(TAG, "SecurityException: Missing POST_NOTIFICATIONS permission on Android 13+", e)
            }
        }

    }


}