package com.example.optihome.ai.data.local.dao

import androidx.room.*
import com.example.optihome.ai.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices WHERE user_id = :userId ORDER BY room, device_name")
    fun getDevicesByUser(userId: Long): Flow<List<Device>>

    @Query("SELECT * FROM devices WHERE id = :deviceId")
    suspend fun getDeviceById(deviceId: Long): Device?

    @Query("SELECT * FROM devices WHERE device_id = :deviceId AND user_id = :userId")
    suspend fun getDeviceByDeviceId(deviceId: String, userId: Long): Device?

    @Query("SELECT * FROM devices WHERE mac_address = :macAddress")
    suspend fun getDeviceByMacAddress(macAddress: String): Device?

    @Query("SELECT * FROM devices WHERE user_id = :userId AND room = :room")
    fun getDevicesByRoom(userId: Long, room: String): Flow<List<Device>>

    @Query("SELECT * FROM devices WHERE user_id = :userId AND is_online = 1")
    fun getOnlineDevices(userId: Long): Flow<List<Device>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: Device): Long

    @Update
    suspend fun updateDevice(device: Device)

    @Delete
    suspend fun deleteDevice(device: Device)

    @Query("UPDATE devices SET is_online = :isOnline, last_heartbeat = :timestamp WHERE id = :deviceId")
    suspend fun updateDeviceStatus(deviceId: Long, isOnline: Boolean, timestamp: Long)

    @Query("UPDATE devices SET current_state = :state, updated_at = :timestamp WHERE id = :deviceId")
    suspend fun updateDeviceState(deviceId: Long, state: String, timestamp: Long)

    @Query("UPDATE devices SET pwm_value = :value, updated_at = :timestamp WHERE id = :deviceId")
    suspend fun updateDevicePwm(deviceId: Long, value: Int, timestamp: Long)

    @Query("SELECT COUNT(*) FROM devices WHERE user_id = :userId")
    suspend fun getDeviceCount(userId: Long): Int

    @Query("SELECT COUNT(*) FROM devices WHERE user_id = :userId AND is_online = 1")
    suspend fun getOnlineDeviceCount(userId: Long): Int
}