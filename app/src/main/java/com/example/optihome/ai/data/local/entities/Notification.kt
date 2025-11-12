package com.example.optihome.ai.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import androidx.room.ForeignKey
import androidx.room.ColumnInfo

@Entity(
    tableName = "notifications",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["timestamp"]),
        Index(value = ["priority"]),
        Index(value = ["is_read"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Notification(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "message")
    val message: String,

    @ColumnInfo(name = "priority")
    val priority: String, // CRITICAL, HIGH, MEDIUM, LOW

    @ColumnInfo(name = "category")
    val category: String, // ANOMALY, DEVICE_STATUS, AI_RECOMMENDATION, SYSTEM

    @ColumnInfo(name = "is_read")
    val isRead: Boolean = false,

    @ColumnInfo(name = "is_actionable")
    val isActionable: Boolean = false,

    @ColumnInfo(name = "action_json")
    val actionJson: String? = null, // JSON with action buttons

    @ColumnInfo(name = "related_device_id")
    val relatedDeviceId: Long? = null,

    @ColumnInfo(name = "related_rule_id")
    val relatedRuleId: Long? = null
)