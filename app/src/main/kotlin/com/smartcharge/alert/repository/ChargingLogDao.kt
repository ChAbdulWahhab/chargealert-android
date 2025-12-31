package com.smartcharge.alert.repository

import androidx.room.*
import com.smartcharge.alert.model.ChargingLog
import kotlinx.coroutines.flow.Flow

@Dao
interface ChargingLogDao {
    @Query("SELECT * FROM charging_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<ChargingLog>>

    @Insert
    suspend fun insert(log: ChargingLog)

    @Query("DELETE FROM charging_logs")
    suspend fun deleteAll()
}
