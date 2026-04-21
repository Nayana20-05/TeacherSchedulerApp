package com.example.teacherscheduler.util

import android.content.Context
import android.util.Log


object ErrorHandler {
    object ErrorHandler {

        fun initialize(context: Context) {
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                Log.e("ErrorHandler", "Uncaught exception", throwable)
            }
        }
    }

    
    fun initialize(context: Context) {

        
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e("ErrorHandler", "Uncaught exception", throwable)

        }
    }
    
    fun logError(tag: String, message: String, throwable: Throwable? = null) {
        Log.e(tag, message, throwable)
    }
    
    fun logWarning(tag: String, message: String) {
        Log.w(tag, message)
    }
    


}
