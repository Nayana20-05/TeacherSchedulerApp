package com.example.teacherscheduler.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.example.teacherscheduler.util.EnhancedNotificationHelper
import java.util.Date

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "AlarmReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Alarm received with action: ${intent.action}")
        Log.d("ALARM_TEST", "Alarm triggered")
        when (intent.action) {
            "SNOOZE" -> {
                handleSnoozeAction(context, intent)
                return
            }
            "MARK_DONE" -> {
                handleMarkDoneAction(context, intent)
                return
            }
            "MARK_TASK_COMPLETE" -> {
                handleMarkTaskCompleteAction(context, intent)
                return
            }
        }

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "TeacherScheduler:AlarmWakeLock"
        )

        try {
            wakeLock.acquire(60000)

            val notificationId = intent.getIntExtra(EnhancedNotificationHelper.EXTRA_NOTIFICATION_ID, 0)
            val message = intent.getStringExtra(EnhancedNotificationHelper.EXTRA_MESSAGE) ?: ""
            val type = intent.getStringExtra(EnhancedNotificationHelper.EXTRA_TYPE)
                ?: EnhancedNotificationHelper.TYPE_CLASS

            // ✅ FIXED PART
            if (type == EnhancedNotificationHelper.TYPE_DEPARTMENT_TASK) {
                val title = intent.getStringExtra(EnhancedNotificationHelper.EXTRA_TITLE)
                    ?: "Task Reminder"

                val helper = EnhancedNotificationHelper(context)

                helper.showNotification(
                    notificationId = notificationId,
                    title = title,
                    message = message,
                    type = EnhancedNotificationHelper.TYPE_DEPARTMENT_TASK,
                    itemId = 0L,
                    channelId = EnhancedNotificationHelper.CHANNEL_ID_REMINDERS
                )
                return
            }

            val itemId = intent.getLongExtra(EnhancedNotificationHelper.EXTRA_ITEM_ID, 0L)
            val reminderMinutes = intent.getIntExtra(EnhancedNotificationHelper.EXTRA_REMINDER_MINUTES, 0)
            val eventStartTime = intent.getLongExtra(EnhancedNotificationHelper.EXTRA_EVENT_START_TIME, 0L)
            Log.d(TAG, "eventStartTime value: $eventStartTime")
            val subjectOrTitle = intent.getStringExtra(EnhancedNotificationHelper.EXTRA_SUBJECT_OR_TITLE)
                ?: "Event"

            val now = System.currentTimeMillis()
            val millisRemaining = eventStartTime - now
            val actualMinutesRemaining = (millisRemaining / (1000 * 60)).toInt()
            val secondsRemainder = ((millisRemaining % (1000 * 60)) / 1000).toInt()

            Log.d(TAG, "Event time: ${Date(eventStartTime)}, Current time: ${Date(now)}")
            Log.d(TAG, "Time remaining: $actualMinutesRemaining min, $secondsRemainder sec")

            if (actualMinutesRemaining < -5) {
                Log.d(TAG, "Skipping notification as event started more than 5 minutes ago")
                return
            }

            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.cancel(notificationId)

            val title = when {
                actualMinutesRemaining == 0 && secondsRemainder <= 30 -> {
                    if (type == EnhancedNotificationHelper.TYPE_CLASS)
                        "🔔 CLASS STARTING NOW: $subjectOrTitle"
                    else
                        "🔔 MEETING STARTING NOW: $subjectOrTitle"
                }
                actualMinutesRemaining == 0 -> {
                    if (type == EnhancedNotificationHelper.TYPE_CLASS)
                        "⏰ Class in less than 1 minute: $subjectOrTitle"
                    else
                        "⏰ Meeting in less than 1 minute: $subjectOrTitle"
                }
                actualMinutesRemaining == 1 -> {
                    if (type == EnhancedNotificationHelper.TYPE_CLASS)
                        "⏰ Class in 1 minute: $subjectOrTitle"
                    else
                        "⏰ Meeting in 1 minute: $subjectOrTitle"
                }
                actualMinutesRemaining == 2 -> {
                    if (type == EnhancedNotificationHelper.TYPE_CLASS)
                        "⏰ Class in 2 minutes: $subjectOrTitle"
                    else
                        "⏰ Meeting in 2 minutes: $subjectOrTitle"
                }
                actualMinutesRemaining == 5 -> {
                    if (type == EnhancedNotificationHelper.TYPE_CLASS)
                        "⏰ Class in 5 minutes: $subjectOrTitle"
                    else
                        "⏰ Meeting in 5 minutes: $subjectOrTitle"
                }
                else -> {
                    if (type == EnhancedNotificationHelper.TYPE_CLASS)
                        "⏰ Class in $actualMinutesRemaining minutes: $subjectOrTitle"
                    else
                        "⏰ Meeting in $actualMinutesRemaining minutes: $subjectOrTitle"
                }
            }

            val helper = EnhancedNotificationHelper(context)

            val channelId = if (type == EnhancedNotificationHelper.TYPE_CLASS) {
                EnhancedNotificationHelper.CHANNEL_ID_CLASSES
            } else {
                EnhancedNotificationHelper.CHANNEL_ID_MEETINGS
            }

            helper.showNotification(
                notificationId = notificationId,
                title = title,
                message = message,
                type = type,
                itemId = itemId,
                channelId = channelId
            )

        } catch (e: Exception) {
            Log.e(TAG, "Error handling alarm: ${e.message}", e)
        } finally {
            if (wakeLock.isHeld) {
                wakeLock.release()
            }
        }
    }

    private fun handleSnoozeAction(context: Context, intent: Intent) {
        val itemId = intent.getLongExtra(EnhancedNotificationHelper.EXTRA_ITEM_ID, 0L)
        val type = intent.getStringExtra(EnhancedNotificationHelper.EXTRA_TYPE)
            ?: EnhancedNotificationHelper.TYPE_CLASS

        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.cancel(itemId.toInt())

        val helper = EnhancedNotificationHelper(context)

        helper.showNotification(
            notificationId = (itemId + 50000).toInt(),
            title = "Snoozed Reminder",
            message = "Your snoozed reminder is ready!",
            type = type,
            itemId = itemId,
            channelId = EnhancedNotificationHelper.CHANNEL_ID_REMINDERS
        )
    }

    private fun handleMarkDoneAction(context: Context, intent: Intent) {
        val itemId = intent.getLongExtra(EnhancedNotificationHelper.EXTRA_ITEM_ID, 0L)

        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.cancel(itemId.toInt())
    }

    private fun handleMarkTaskCompleteAction(context: Context, intent: Intent) {
        val notificationId = intent.getIntExtra(EnhancedNotificationHelper.EXTRA_NOTIFICATION_ID, 0)

        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.cancel(notificationId)
    }
}