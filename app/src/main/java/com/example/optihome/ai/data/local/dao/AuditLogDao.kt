package com.example.optihome.ai.data.local.dao

import androidx.room.*
import com.example.optihome.ai.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditLogDao {
    @Insert
    suspend fun insertLog(log: AuditLog): Long

    @Query("""
        SELECT * FROM audit_logs 
        WHERE user_id = :userId 
        ORDER BY timestamp DESC 
        LIMIT :limit
    """)
    fun getRecentLogsForUser(userId: Long, limit: Int = 100): Flow<List<AuditLog>>

    @Query("""
        SELECT * FROM audit_logs 
        WHERE timestamp >= :startTime 
        AND timestamp <= :endTime 
        ORDER BY timestamp DESC
    """)
    suspend fun getLogsByTimeRange(startTime: Long, endTime: Long): List<AuditLog>

    @Query("""
        SELECT * FROM audit_logs 
        WHERE action_type = :actionType 
        AND timestamp >= :since 
        ORDER BY timestamp DESC
    """)
    suspend fun getLogsByActionType(actionType: String, since: Long): List<AuditLog>

    @Query("DELETE FROM audit_logs WHERE timestamp < :cutoffTime")
    suspend fun deleteOldLogs(cutoffTime: Long)

    @Query("SELECT COUNT(*) FROM audit_logs WHERE outcome = 'FAILURE' AND timestamp >= :since")
    suspend fun getErrorCount(since: Long): Int
}