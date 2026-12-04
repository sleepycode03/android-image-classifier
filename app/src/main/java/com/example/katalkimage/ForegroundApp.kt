package com.example.katalkimage

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class ForegroundApp : android.app.Application() {

    object ForAppSingleTone {
        val CHANNEL_ID= "foregroundservicechannel"
    }
    val CHANNEL_NAME= "Fservice channel"
    lateinit var noti_manager : NotificationManager

    override fun onCreate() {
        super.onCreate()

        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            var serviceChannel= NotificationChannel(
                ForAppSingleTone.CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            )
            serviceChannel.setSound(null, null)
            noti_manager = getSystemService(NotificationManager::class.java) as NotificationManager
            noti_manager.createNotificationChannel(serviceChannel)

        }
    }
}