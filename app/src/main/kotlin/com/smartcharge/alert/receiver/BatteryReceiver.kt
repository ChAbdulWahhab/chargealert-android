package com.smartcharge.alert.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.util.Log
import com.smartcharge.alert.service.BatteryMonitorService

class BatteryReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        Log.d("BatteryReceiver", "Received action: $action")

        when (action) {
            Intent.ACTION_BATTERY_CHANGED -> {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val batteryPct = level * 100 / scale.toFloat()
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                                status == BatteryManager.BATTERY_STATUS_FULL

                Log.d("BatteryReceiver", "Battery Level: $batteryPct%, Charging: $isCharging")
                
                // Broadcast to Service or UI if needed, but the service usually observes this directly
                // or we can start the service if it's not running and we are charging.
            }
            Intent.ACTION_POWER_CONNECTED -> {
                Log.d("BatteryReceiver", "Power Connected")
                // Start monitoring service when plugged in
                val serviceIntent = Intent(context, BatteryMonitorService::class.java)
                context.startService(serviceIntent)
            }
            Intent.ACTION_POWER_DISCONNECTED -> {
                Log.d("BatteryReceiver", "Power Disconnected")
                // Optionally stop monitoring or keep it running based on settings
            }
            Intent.ACTION_BOOT_COMPLETED -> {
                Log.d("BatteryReceiver", "Boot Completed")
                // Check if we should auto-start monitoring
            }
        }
    }
}
