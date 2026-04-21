package com.example.teacherscheduler

import android.app.Application
import android.util.Log
import com.example.teacherscheduler.util.AnalyticsTracker
import com.example.teacherscheduler.util.ErrorHandler
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TeacherSchedulerApp : Application() {

    override fun onCreate() {
        super.onCreate()

        FirebaseApp.initializeApp(this)   // ✅ correct

        try {
            val googleApiAvailability = GoogleApiAvailability.getInstance()
           val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(this)

            if (resultCode == ConnectionResult.SUCCESS) {
             try {
                    AnalyticsTracker.initialize(this)
                } catch (e: Exception) {
                   // Log.w("TeacherSchedulerApp", "Analytics init failed")
                }
            } else {
                 Log.w("TeacherSchedulerApp", "Google Play Services not available")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }}