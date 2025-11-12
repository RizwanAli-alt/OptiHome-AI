package com.example.optihome.ai.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import androidx.room.ColumnInfo

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "email")
    val email: String,

    @ColumnInfo(name = "password_hash")
    val passwordHash: String, // bcrypt hashed

    @ColumnInfo(name = "display_name")
    val displayName: String,

    @ColumnInfo(name = "is_biometric_enabled")
    val isBiometricEnabled: Boolean = false,

    @ColumnInfo(name = "electricity_rate")
    val electricityRate: Float = 0.0f, // per kWh

    @ColumnInfo(name = "is_admin")
    val isAdmin: Boolean = false,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "last_login")
    val lastLogin: Long? = null,

    @ColumnInfo(name = "failed_login_attempts")
    val failedLoginAttempts: Int = 0,

    @ColumnInfo(name = "account_locked_until")
    val accountLockedUntil: Long? = null
)