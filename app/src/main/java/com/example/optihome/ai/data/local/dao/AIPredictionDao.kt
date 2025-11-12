package com.example.optihome.ai.data.local.dao

import androidx.room.*
import com.example.optihome.ai.data.local.entities.*

@Dao
interface AIPredictionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPredictions(predictions: List<AIPrediction>)

    @Query("""
        SELECT * FROM ai_predictions 
        WHERE user_id = :userId 
        AND prediction_timestamp >= :startTime 
        AND prediction_timestamp <= :endTime 
        ORDER BY prediction_timestamp ASC
    """)
    suspend fun getPredictions(userId: Long, startTime: Long, endTime: Long): List<AIPrediction>

    @Query("""
        SELECT * FROM ai_predictions 
        WHERE user_id = :userId 
        AND prediction_timestamp >= :startTime 
        AND is_peak_hour = 1
        ORDER BY prediction_timestamp ASC
    """)
    suspend fun getPeakHourPredictions(userId: Long, startTime: Long): List<AIPrediction>

    @Query("DELETE FROM ai_predictions WHERE created_at < :cutoffTime")
    suspend fun deleteOldPredictions(cutoffTime: Long)
}