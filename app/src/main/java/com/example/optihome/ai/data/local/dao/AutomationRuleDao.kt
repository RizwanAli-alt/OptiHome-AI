package com.example.optihome.ai.data.local.dao

import androidx.room.*
import com.example.optihome.ai.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AutomationRuleDao {
    @Query("SELECT * FROM automation_rules WHERE user_id = :userId ORDER BY priority ASC, rule_name ASC")
    fun getRulesByUser(userId: Long): Flow<List<AutomationRule>>

    @Query("SELECT * FROM automation_rules WHERE user_id = :userId AND is_active = 1 ORDER BY priority ASC")
    fun getActiveRules(userId: Long): Flow<List<AutomationRule>>

    @Query("SELECT * FROM automation_rules WHERE id = :ruleId")
    suspend fun getRuleById(ruleId: Long): AutomationRule?

    @Query("SELECT * FROM automation_rules WHERE target_device_id = :deviceId AND is_active = 1")
    suspend fun getRulesForDevice(deviceId: Long): List<AutomationRule>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRule(rule: AutomationRule): Long

    @Update
    suspend fun updateRule(rule: AutomationRule)

    @Delete
    suspend fun deleteRule(rule: AutomationRule)

    @Query("UPDATE automation_rules SET is_active = :isActive WHERE id = :ruleId")
    suspend fun toggleRuleStatus(ruleId: Long, isActive: Boolean)

    @Query("""
        UPDATE automation_rules 
        SET last_executed = :timestamp, execution_count = execution_count + 1 
        WHERE id = :ruleId
    """)
    suspend fun updateRuleExecution(ruleId: Long, timestamp: Long)

    @Query("SELECT COUNT(*) FROM automation_rules WHERE user_id = :userId")
    suspend fun getRuleCount(userId: Long): Int

    @Query("SELECT COUNT(*) FROM automation_rules WHERE user_id = :userId AND is_active = 1")
    suspend fun getActiveRuleCount(userId: Long): Int
}