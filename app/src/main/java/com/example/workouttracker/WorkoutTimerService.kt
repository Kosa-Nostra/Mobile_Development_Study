package com.example.workouttracker

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.NotificationCompat
import java.util.Timer
import java.util.TimerTask

class WorkoutTimerService : Service() {

    //BOUND SERVICE
    inner class LocalBinder : Binder() {
        fun getService(): WorkoutTimerService = this@WorkoutTimerService
    }
    private val binder = LocalBinder()

    //переменная для Compose
    var timeSeconds = mutableStateOf(0)
        private set

    private var timer: Timer? = null
    private val CHANNEL_ID = "WorkoutTimerChannel"

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    //FOREGROUND SERVICE
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(1, createNotification())
        startTimer()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    //ФОНОВАЯ ЗАДАЧА
    private fun startTimer() {
        timer = Timer()
        timer?.schedule(object : TimerTask() {
            override fun run() {
                timeSeconds.value++ // Тикаем каждую секунду
                updateNotification() // И обновляем цифры в шторке
            }
        }, 0, 1000)
    }

    private fun createNotification(): Notification {
        val minutes = timeSeconds.value / 60
        val seconds = timeSeconds.value % 60
        val timeString = String.format("%02d:%02d", minutes, seconds)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Тренировка идет")
            .setContentText("Время: $timeString")
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1, createNotification())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Workout Timer",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}