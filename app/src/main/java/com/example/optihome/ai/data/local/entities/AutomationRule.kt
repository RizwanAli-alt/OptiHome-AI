package com.example.optihome.ai.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import androidx.room.ForeignKey
import androidx.room.ColumnInfo

@Entity(
    tableName = "automation_rules",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["is_active"]),
        Index(value = ["priority"])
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
data class AutomationRule(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "rule_name")
    val ruleName: String,

    @ColumnInfo(name = "description")
    val description: String? = null,

    @ColumnInfo(name = "priority")
    val priority: Int, // 1=MANUAL, 2=SAFETY, 3=AI, 4=SCHEDULED

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    @ColumnInfo(name = "condition_type")
    val conditionType: String, // TEMPERATURE, MOTION, TIME, ENERGY, AI_RECOMMENDATION

    @ColumnInfo(name = "condition_json")
    val conditionJson: String, // JSON with condition details

    @ColumnInfo(name = "action_type")
    val actionType: String, // TURN_ON, TURN_OFF, SET_PWM, SEND_NOTIFICATION

    @ColumnInfo(name = "action_json")
    val actionJson: String, // JSON with action details

    @ColumnInfo(name = "target_device_id")
    val targetDeviceId: Long? = null,

    @ColumnInfo(name = "is_ai_generated")
    val isAiGenerated: Boolean = false,

    @ColumnInfo(name = "last_executed")
    val lastExecuted: Long? = null,

    @ColumnInfo(name = "execution_count")
    val executionCount: Int = 0,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)