package com.smartcharge.alert.service

import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.*
import android.util.Log
import androidx.core.app.NotificationCompat
import com.smartcharge.alert.ui.MainActivity
import com.smartcharge.alert.utils.AlertManager
import com.smartcharge.alert.repository.BatteryRepository

class BatteryMonitorService : Service() {

    companion object {
        var isAlerting = false
            private set
        var isRunning = false
            private set
    }

    private val CHANNEL_ID = "BatteryMonitorChannel"
    private val NOTIFICATION_ID = 1
    private var targetPercentage = 80 // Default target
    private lateinit var alertManager: AlertManager
    private lateinit var repository: BatteryRepository

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val batteryPct = (level * 100 / scale.toFloat()).toInt()
            
            updateNotification(batteryPct)

            if (batteryPct >= targetPercentage) {
                triggerAlert()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        alertManager = AlertManager(this)
        repository = BatteryRepository(this)
        createNotificationChannel()
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        targetPercentage = intent?.getIntExtra("TARGET_PERCENTAGE", 80) ?: 80
        
        val notification = createNotification(0) // Initial
        startForeground(NOTIFICATION_ID, notification)
        
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        isRunning = false
        isAlerting = false
        unregisterReceiver(batteryReceiver)
        alertManager.stopAlert()
        super.onDestroy()
    }

    private fun createNotification(currentPct: Int): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Smart Battery Monitor")
            .setContentText("Monitoring: $currentPct% → $targetPercentage%")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(currentPct: Int) {
        val notification = createNotification(currentPct)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Battery Monitor Service Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    private fun triggerAlert() {
        if (!isAlerting) {
            Log.d("BatteryMonitorService", "Target reached! Triggering alert.")
            isAlerting = true
            val ringtoneUri = repository.getRingtoneUri()
            alertManager.startAlert(ringtoneUri)
        }
    }
}
