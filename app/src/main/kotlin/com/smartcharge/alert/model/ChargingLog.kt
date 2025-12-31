package com.smartcharge.alert.model

import androidx.room.*
import java.util.*

@Entity(tableName = "charging_logs")
class ChargingLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val level: Int,
    val action: String // "STARTED", "STOPPED", "TARGET_REACHED"
)
