package com.example.optihome.ai.data.local.dao

import androidx.room.*
import com.example.optihome.ai.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EnergyDataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnergyData(energyData: EnergyData): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnergyDataBatch(energyDataList: List<EnergyData>)

    @Query("""
        SELECT * FROM energy_data 
        WHERE device_id = :deviceId 
        AND timestamp >= :startTime 
        AND timestamp <= :endTime 
        ORDER BY timestamp DESC
    """)
    fun getEnergyDataForDevice(
        deviceId: Long,
        startTime: Long,
        endTime: Long
    ): Flow<List<EnergyData>>

    @Query("""
        SELECT * FROM energy_data 
        WHERE device_id IN (:deviceIds) 
        AND timestamp >= :startTime 
        AND timestamp <= :endTime 
        ORDER BY timestamp DESC
    """)
    suspend fun getEnergyDataForDevices(
        deviceIds: List<Long>,
        startTime: Long,
        endTime: Long
    ): List<EnergyData>

    @Query("SELECT * FROM energy_data WHERE device_id = :deviceId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestEnergyData(deviceId: Long): EnergyData?

    @Query("""
        SELECT AVG(power) 
        FROM energy_data 
        WHERE device_id = :deviceId 
        AND timestamp >= :startTime 
        AND timestamp <= :endTime
    """)
    suspend fun getAveragePower(deviceId: Long, startTime: Long, endTime: Long): Float?

    @Query("""
        SELECT SUM(power) / (COUNT(*) * 12.0)
        FROM energy_data 
        WHERE device_id = :deviceId 
        AND timestamp >= :startTime 
        AND timestamp <= :endTime
    """)
    suspend fun getTotalEnergy(deviceId: Long, startTime: Long, endTime: Long): Float?

    @Query("DELETE FROM energy_data WHERE timestamp < :cutoffTime AND is_aggregated = 0")
    suspend fun deleteOldRawData(cutoffTime: Long)

    @Query("DELETE FROM energy_data WHERE device_id = :deviceId")
    suspend fun deleteDeviceEnergyData(deviceId: Long)

    @Query("""
        SELECT 
            datetime(timestamp/1000, 'unixepoch', 'localtime') as hour,
            AVG(power) as avg_power,
            AVG(voltage) as avg_voltage,
            AVG(`current`) as avg_current
        FROM energy_data
        WHERE device_id = :deviceId
        AND timestamp >= :startTime
        AND timestamp <= :endTime
        GROUP BY hour
        ORDER BY hour
    """)
    suspend fun getHourlyAggregates(deviceId: Long, startTime: Long, endTime: Long): List<HourlyAggregate>
}