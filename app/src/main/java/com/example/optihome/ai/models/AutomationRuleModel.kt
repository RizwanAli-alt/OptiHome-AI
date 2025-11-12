package com.example.optihome.ai.models

data class AutomationRuleModel(
    val id: Long,
    val name: String,
    val description: String,
    val isActive: Boolean,
    val priority: Int,
    val conditionSummary: String,
    val actionSummary: String,
    val lastExecuted: Long?,
    val executionCount: Int
)
