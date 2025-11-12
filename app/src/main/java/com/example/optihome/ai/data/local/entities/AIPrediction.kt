package com.example.optihome.ai.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import androidx.room.ForeignKey
import androidx.room.ColumnInfo

@Entity(
    tableName = "ai_predictions",
    indices = [
        Index(value = ["user_id", "prediction_timestamp"]),
        Index(value = ["created_at"])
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
data class AIPrediction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "prediction_timestamp")
    val predictionTimestamp: Long, // When this prediction is for

    @ColumnInfo(name = "predicted_consumption")
    val predictedConsumption: Float, // Watts

    @ColumnInfo(name = "confidence_score")
    val confidenceScore: Float, // 0.0 - 1.0

    @ColumnInfo(name = "is_peak_hour")
    val isPeakHour: Boolean = false,

    @ColumnInfo(name = "peak_probability")
    val peakProbability: Float = 0.0f,

    @ColumnInfo(name = "model_version")
    val modelVersion: String,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)