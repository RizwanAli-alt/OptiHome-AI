package com.example.optihome.ai.repository

import com.example.optihome.ai.data.local.dao.AuditLogDao
import com.example.optihome.ai.data.local.dao.AutomationRuleDao
import com.example.optihome.ai.data.local.entities.AuditLog
import com.example.optihome.ai.data.local.entities.AutomationRule
import com.example.optihome.ai.models.NetworkResult
import com.example.optihome.ai.utils.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutomationRepository @Inject constructor(
    private val automationRuleDao: AutomationRuleDao,
    private val auditLogDao: AuditLogDao,
    private val deviceRepository: DeviceRepository
) {

    /**
     * Get all rules for user
     */
    fun getRulesByUser(userId: Long): Flow<List<AutomationRule>> {
        return automationRuleDao.getRulesByUser(userId)
    }

    /**
     * Get active rules only
     */
    fun getActiveRules(userId: Long): Flow<List<AutomationRule>> {
        return automationRuleDao.getActiveRules(userId)
    }

    /**
     * Get rule by ID
     */
    suspend fun getRuleById(ruleId: Long): AutomationRule? {
        return automationRuleDao.getRuleById(ruleId)
    }

    /**
     * Create automation rule
     */
    suspend fun createRule(rule: AutomationRule): NetworkResult<Long> {
        return try {
            // Validate rule count
            val currentCount = automationRuleDao.getRuleCount(rule.userId)
            if (currentCount >= Constants.MAX_AUTOMATION_RULES_PER_USER) {
                return NetworkResult.Error("Maximum rule limit reached (${Constants.MAX_AUTOMATION_RULES_PER_USER})")
            }

            val ruleId = automationRuleDao.insertRule(rule)

            // Log audit
            auditLogDao.insertLog(
                AuditLog(
                    userId = rule.userId,
                    actionType = "RULE_CREATED",
                    actionDescription = "Created automation rule: ${rule.ruleName}",
                    affectedEntityType = "RULE",
                    affectedEntityId = ruleId,
                    outcome = "SUCCESS"
                )
            )

            Timber.d("Rule created: ${rule.ruleName}")
            NetworkResult.Success(ruleId)

        } catch (e: Exception) {
            Timber.e(e, "Failed to create rule")
            NetworkResult.Error("Failed to create rule: ${e.message}")
        }
    }

    /**
     * Update rule
     */
    suspend fun updateRule(rule: AutomationRule): NetworkResult<Unit> {
        return try {
            automationRuleDao.updateRule(rule)

            auditLogDao.insertLog(
                AuditLog(
                    userId = rule.userId,
                    actionType = "RULE_UPDATED",
                    actionDescription = "Updated automation rule: ${rule.ruleName}",
                    affectedEntityType = "RULE",
                    affectedEntityId = rule.id,
                    outcome = "SUCCESS"
                )
            )

            NetworkResult.Success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to update rule")
            NetworkResult.Error("Failed to update rule: ${e.message}")
        }
    }

    /**
     * Delete rule
     */
    suspend fun deleteRule(rule: AutomationRule): NetworkResult<Unit> {
        return try {
            automationRuleDao.deleteRule(rule)

            auditLogDao.insertLog(
                AuditLog(
                    userId = rule.userId,
                    actionType = "RULE_DELETED",
                    actionDescription = "Deleted automation rule: ${rule.ruleName}",
                    affectedEntityType = "RULE",
                    affectedEntityId = rule.id,
                    outcome = "SUCCESS"
                )
            )

            NetworkResult.Success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to delete rule")
            NetworkResult.Error("Failed to delete rule: ${e.message}")
        }
    }

    /**
     * Toggle rule status
     */
    suspend fun toggleRule(ruleId: Long, isActive: Boolean): NetworkResult<Unit> {
        return try {
            automationRuleDao.toggleRuleStatus(ruleId, isActive)
            Timber.d("Rule toggled: $ruleId -> $isActive")
            NetworkResult.Success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to toggle rule")
            NetworkResult.Error("Failed to toggle rule: ${e.message}")
        }
    }

    /**
     * Execute automation rule
     */
    suspend fun executeRule(rule: AutomationRule): NetworkResult<Unit> {
        return try {
            // Parse action JSON and execute
            val actionJson = Json.parseToJsonElement(rule.actionJson)
            val actionType = actionJson.jsonObject["type"]?.jsonPrimitive?.content

            when (actionType) {
                "TURN_ON" -> {
                    rule.targetDeviceId?.let {
                        deviceRepository.sendCommand(it, "ON")
                    }
                }
                "TURN_OFF" -> {
                    rule.targetDeviceId?.let {
                        deviceRepository.sendCommand(it, "OFF")
                    }
                }
                "SET_PWM" -> {
                    val value = actionJson.jsonObject["value"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0
                    rule.targetDeviceId?.let {
                        deviceRepository.sendPwmCommand(it, value)
                    }
                }
            }

            // Update execution count
            automationRuleDao.updateRuleExecution(rule.id, System.currentTimeMillis())

            Timber.d("Rule executed: ${rule.ruleName}")
            NetworkResult.Success(Unit)

        } catch (e: Exception) {
            Timber.e(e, "Failed to execute rule")
            NetworkResult.Error("Failed to execute rule: ${e.message}")
        }
    }

    /**
     * Resolve conflicting rules based on priority - SRS AUTO-FR-01
     */
    suspend fun resolveConflicts(rules: List<AutomationRule>): AutomationRule? {
        return rules.minByOrNull { it.priority }
    }
}