package com.example.teacherscheduler.util

import android.content.Context
import android.util.Log
import com.example.teacherscheduler.data.local.AppDatabase
import com.example.teacherscheduler.model.TaskStatus
import com.example.teacherscheduler.model.ToDo
import kotlinx.coroutines.flow.first

class TaskLifecycleManager(private val context: Context) {

    private val database = AppDatabase.getInstance(context)
    private val todoDao = database.todoDao()
    private val notificationHelper = EnhancedNotificationHelper(context)

    companion object {
        private const val TAG = "TaskLifecycleManager"

        @Volatile
        private var instance: TaskLifecycleManager? = null

        fun getInstance(context: Context): TaskLifecycleManager {
            return instance ?: synchronized(this) {
                instance ?: TaskLifecycleManager(context.applicationContext).also { instance = it }
            }
        }
    }

    suspend fun startTask(taskId: Long): Result<Unit> {
        return try {
            val task = todoDao.getToDoById(taskId) ?: return Result.failure(Exception("Task not found"))

            if (!task.canStartTask()) {
                return Result.failure(Exception("Invalid state"))
            }

            todoDao.startTask(taskId)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error", e)
            Result.failure(e)
        }
    }

    suspend fun completeTask(taskId: Long, notes: String = ""): Result<Unit> {
        return try {
            val task = todoDao.getToDoById(taskId) ?: return Result.failure(Exception("Task not found"))

            todoDao.completeTask(taskId, System.currentTimeMillis() )

            // ✅ FIX: use correct method
            notificationHelper.cancelNotifications(task.id, EnhancedNotificationHelper.TYPE_DEPARTMENT_TASK)

            sendCompletionNotificationToHOD(task)

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error", e)
            Result.failure(e)
        }
    }

    private fun sendOverdueNotificationToHOD(task: ToDo): Boolean {
        return try {
            notificationHelper.sendCustomNotification(
                title = "⚠️ Task Overdue",
                message = task.title
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun sendCompletionNotificationToHOD(task: ToDo) {
        notificationHelper.sendCustomNotification(
            title = "✅ Task Completed",
            message = task.title
        )
    }

    private fun cancelTaskReminders(task: ToDo) {
        // ✅ FIX
        notificationHelper.cancelNotifications(task.id, EnhancedNotificationHelper.TYPE_DEPARTMENT_TASK)
    }

    private fun scheduleReminderForTask(task: ToDo) {
        try {
            // ✅ FIX: correct function signature
            notificationHelper.scheduleTaskReminder(task.id)
        } catch (e: Exception) {
            Log.e(TAG, "Error", e)
        }
    }
}

data class LifecycleStatistics(
    val assigned: Int = 0,
    val inProgress: Int = 0,
    val completed: Int = 0,
    val overdue: Int = 0
)