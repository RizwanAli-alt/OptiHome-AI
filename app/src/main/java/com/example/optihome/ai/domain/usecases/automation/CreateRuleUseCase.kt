package com.example.optihome.ai.domain.usecases.automation

import com.example.optihome.ai.data.local.entities.AutomationRule
import com.example.optihome.ai.models.NetworkResult
import com.example.optihome.ai.repository.AutomationRepository
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

/**
 * Use case for creating automation rules
 * SRS: AUTO-FR-01
 */
class CreateRuleUseCase @Inject constructor(
    private val automationRepository: AutomationRepository
) {

    suspend operator fun invoke(
        userId: Long,
        name: String,
        conditions: Map<String, Any>,
        actions: Map<String, Any>,
        priority: Int = 3, // Default: AI priority
        isEnabled: Boolean = true
    ): NetworkResult<Long> {
        return try {
            // Validate rule
            val validationResult = validateRule(name, conditions, actions)
            if (validationResult != null) {
                return NetworkResult.Error(validationResult)
            }

            // Create rule entity
            val rule = AutomationRule(
                userId = userId,
                ruleName = name,
                description = "User-created automation rule",
                priority = priority,
                isActive = isEnabled,
                conditionType = conditions.keys.firstOrNull() ?: "custom",
                conditionJson = Json.encodeToString(conditions),
                actionType = actions.keys.firstOrNull() ?: "custom",
                actionJson = Json.encodeToString(actions),
                targetDeviceId = null, // Will be set when rule is executed
                isAiGenerated = false,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            val result = automationRepository.createRule(rule)
            return when (result) {
                is NetworkResult.Success -> NetworkResult.Success(result.data)
                is NetworkResult.Error -> NetworkResult.Error(result.message)
                is NetworkResult.Loading -> NetworkResult.Error("Unexpected loading state")
            }

        } catch (e: Exception) {
            NetworkResult.Error("Failed to create rule: ${e.message}")
        }
    }

    private fun validateRule(
        name: String,
        conditions: Map<String, Any>,
        actions: Map<String, Any>
    ): String? {
        if (name.isBlank()) return "Rule name cannot be empty"
        if (name.length > 100) return "Rule name too long (max 100 characters)"

        if (conditions.isEmpty()) return "At least one condition required"
        if (actions.isEmpty()) return "At least one action required"

        // Validate condition types
        val validConditions = setOf("temperature", "motion", "time", "power", "device_state")
        conditions.keys.forEach { conditionType ->
            if (conditionType !in validConditions) {
                return "Invalid condition type: $conditionType"
            }
        }

        // Validate action types
        val validActions = setOf("turn_on", "turn_off", "set_brightness", "set_speed", "notification")
        actions.keys.forEach { actionType ->
            if (actionType !in validActions) {
                return "Invalid action type: $actionType"
            }
        }

        return null // Valid
    }
}