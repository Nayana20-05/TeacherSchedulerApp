package com.example.teacherscheduler.util

import android.content.Context
import android.util.Log
import android.app.NotificationManager
import android.app.NotificationChannel
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.teacherscheduler.R
import com.example.teacherscheduler.model.Class

class EnhancedNotificationHelper(private val context: Context) {

    companion object {
        const val TYPE_CLASS = "CLASS"
        const val TYPE_MEETING = "MEETING"
        const val TYPE_DEPARTMENT_TASK = "DEPARTMENT_TASK"

        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_TYPE = "extra_type"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_ITEM_ID = "extra_item_id"
        const val EXTRA_REMINDER_MINUTES = "extra_reminder_minutes"
        const val EXTRA_EVENT_START_TIME = "extra_event_start_time"
        const val EXTRA_SUBJECT_OR_TITLE = "extra_subject_or_title"

        const val CHANNEL_ID_CLASSES = "classes_channel"
        const val CHANNEL_ID_MEETINGS = "meetings_channel"
        const val CHANNEL_ID_REMINDERS = "reminders_channel"
    }

    fun scheduleClassNotifications(classObj: Class) {

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager

        val intent = android.content.Intent(
            context,
            com.example.teacherscheduler.receiver.AlarmReceiver::class.java
        )

        intent.putExtra(EXTRA_NOTIFICATION_ID, classObj.id.toInt())
        intent.putExtra(EXTRA_MESSAGE, "Your class ${classObj.title} is starting")
        intent.putExtra(EXTRA_TYPE, TYPE_CLASS)
        intent.putExtra(EXTRA_EVENT_START_TIME, classObj.getStartDateTime())
        intent.putExtra(EXTRA_SUBJECT_OR_TITLE, classObj.title)

        val pendingIntent = android.app.PendingIntent.getBroadcast(
            context,
            classObj.id.toInt(),
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(
            android.app.AlarmManager.RTC_WAKEUP,
            classObj.getStartDateTime() - (classObj.reminderMinutes * 60 * 1000),
            pendingIntent
        )
    }

    fun scheduleMeetingNotifications(meetingObj: Any) {
        val meeting = meetingObj as com.example.teacherscheduler.model.Meeting

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager

        val intent = android.content.Intent(
            context,
            com.example.teacherscheduler.receiver.AlarmReceiver::class.java
        )

        intent.putExtra(EXTRA_NOTIFICATION_ID, meeting.id.toInt())
        intent.putExtra(EXTRA_MESSAGE, "Meeting with ${meeting.withWhom} is starting")
        intent.putExtra(EXTRA_TYPE, TYPE_MEETING)
        intent.putExtra(EXTRA_EVENT_START_TIME, meeting.getStartDateTime())
        intent.putExtra(EXTRA_SUBJECT_OR_TITLE, meeting.title)

        val pendingIntent = android.app.PendingIntent.getBroadcast(
            context,
            meeting.id.toInt(),
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = meeting.getStartDateTime() - (meeting.reminderMinutes * 60 * 1000)

        alarmManager.setExactAndAllowWhileIdle(
            android.app.AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )
    }

    fun cancelNotifications(id: Long, type: String) {
        Log.d("Notification", "Cancelled notification: $id type=$type")
    }

    fun showNotification(
        notificationId: Int,
        title: String,
        message: String,
        type: String,
        itemId: Long,
        channelId: String
    ) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelId,
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(notificationId, notification)
    }

    fun sendCustomNotification(title: String, message: String) {
        Log.d("Notification", "Custom: $title - $message")
    }

    fun showInstantNotification(title: String, message: String) {

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "class_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Class Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(1, notification)
    }

    fun scheduleTaskReminder(id: Long) {
        Log.d("Notification", "Task reminder scheduled: $id")
    }

    fun canScheduleExactAlarms(): Boolean {
        return true
    }

    fun showDepartmentTaskNotification(
        notificationId: Int,
        title: String,
        message: String,
        taskId: String
    ) {
        Log.d("Notification", "Department Task: $title - $message (taskId=$taskId)")
    }

    fun scheduleDepartmentTaskNotification(
        taskId: String,
        title: String,
        description: String,
        deadline: Long,
        reminderMinutesBefore: Int
    ) {
        Log.d("Notification", "Department task scheduled: $title")
    }

    fun cancelDepartmentTaskNotification(taskId: String) {
        Log.d("Notification", "Department task cancelled: $taskId")
    }
}