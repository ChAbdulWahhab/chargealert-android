package com.smartcharge.alert.repository

import android.content.Context
import android.content.SharedPreferences
import com.smartcharge.alert.model.ChargingLog
import kotlinx.coroutines.flow.Flow

class BatteryRepository(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("smartcharge_prefs", Context.MODE_PRIVATE)
    
    private val chargingLogDao = AppDatabase.getDatabase(context).chargingLogDao()

    fun setTargetPercentage(percentage: Int) {
        sharedPreferences.edit().putInt("target_percentage", percentage).apply()
    }

    fun getTargetPercentage(): Int {
        return sharedPreferences.getInt("target_percentage", 80)
    }

    fun setRingtoneUri(uri: String) {
        sharedPreferences.edit().putString("ringtone_uri", uri).apply()
    }

    fun getRingtoneUri(): String? {
        return sharedPreferences.getString("ringtone_uri", null)
    }

    fun getAllLogs(): Flow<List<ChargingLog>> = chargingLogDao.getAllLogs()

    suspend fun insertLog(log: ChargingLog) {
        chargingLogDao.insert(log)
    }
}
