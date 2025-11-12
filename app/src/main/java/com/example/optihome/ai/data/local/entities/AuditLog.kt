package com.example.optihome.ai.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import androidx.room.ForeignKey
import androidx.room.ColumnInfo

@Entity(
    tableName = "audit_logs",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["timestamp"]),
        Index(value = ["action_type"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class AuditLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "user_id")
    val userId: Long? = null,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "action_type")
    val actionType: String, // LOGIN, DEVICE_CONTROL, CONFIG_CHANGE, etc.

    @ColumnInfo(name = "action_description")
    val actionDescription: String,

    @ColumnInfo(name = "affected_entity_type")
    val affectedEntityType: String? = null, // DEVICE, RULE, USER

    @ColumnInfo(name = "affected_entity_id")
    val affectedEntityId: Long? = null,

    @ColumnInfo(name = "outcome")
    val outcome: String, // SUCCESS, FAILURE

    @ColumnInfo(name = "error_message")
    val errorMessage: String? = null,

    @ColumnInfo(name = "ip_address")
    val ipAddress: String? = null,

    @ColumnInfo(name = "device_info")
    val deviceInfo: String? = null // Device model, Android version
)