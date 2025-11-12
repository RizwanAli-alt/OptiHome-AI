package com.example.optihome.ai.data.local.dao

import androidx.room.*
import com.example.optihome.ai.data.local.entities.*

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Long): User?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Query("UPDATE users SET failed_login_attempts = :attempts, account_locked_until = :lockUntil WHERE id = :userId")
    suspend fun updateLoginAttempts(userId: Long, attempts: Int, lockUntil: Long?)

    @Query("UPDATE users SET last_login = :timestamp WHERE id = :userId")
    suspend fun updateLastLogin(userId: Long, timestamp: Long)

    @Query("UPDATE users SET is_biometric_enabled = :enabled WHERE id = :userId")
    suspend fun updateBiometricStatus(userId: Long, enabled: Boolean)

    @Query("UPDATE users SET electricity_rate = :rate WHERE id = :userId")
    suspend fun updateElectricityRate(userId: Long, rate: Float)
}