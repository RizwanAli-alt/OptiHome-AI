package com.example.optihome.ai.data.local.dao

import androidx.room.*
import com.example.optihome.ai.data.local.entities.*

@Dao
interface SystemHealthDao {
    @Insert
    suspend fun insertMetrics(metrics: SystemHealthMetrics): Long

    @Query("SELECT * FROM system_health_metrics ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestMetrics(): SystemHealthMetrics?

    @Query("""
        SELECT * FROM system_health_metrics 
        WHERE timestamp >= :startTime 
        ORDER BY timestamp DESC
    """)
    suspend fun getMetricsSince(startTime: Long): List<SystemHealthMetrics>

    @Query("DELETE FROM system_health_metrics WHERE timestamp < :cutoffTime")
    suspend fun deleteOldMetrics(cutoffTime: Long)
}
