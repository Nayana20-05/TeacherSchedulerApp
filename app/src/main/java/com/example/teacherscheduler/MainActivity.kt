package com.example.teacherscheduler

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.teacherscheduler.ui.compose.MainNavigationScreen
import com.example.teacherscheduler.ui.EnhancedProfileActivity
import com.example.teacherscheduler.ui.OnboardingActivity
import com.example.teacherscheduler.ui.theme.TeacherSchedulerTheme
import com.example.teacherscheduler.viewmodel.UserViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val userViewModel: UserViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                1
            )
        }
        val manager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        val channelId = "test_channel"

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                "Test Channel",
                android.app.NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val notification = androidx.core.app.NotificationCompat.Builder(this, channelId)
            .setContentTitle("TEST")
            .setContentText("If you see this → notifications work")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()

        manager.notify(999, notification)
        if (OnboardingActivity.shouldShowOnboarding(this)) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }
        
        setContent {
            TeacherSchedulerTheme {
                MainNavigationScreen(
                    onProfileClick = {
                        startActivity(Intent(this, EnhancedProfileActivity::class.java))
                    }
                )
            }
        }
    }
}
