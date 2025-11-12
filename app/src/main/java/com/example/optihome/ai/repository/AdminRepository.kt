package com.example.optihome.ai.repository

import com.example.optihome.ai.data.local.dao.DeviceDao
import com.example.optihome.ai.data.local.dao.AuditLogDao
import com.example.optihome.ai.data.local.entities.Device
import com.example.optihome.ai.data.local.entities.AuditLog
import com.example.optihome.ai.models.NetworkResult
import com.example.optihome.ai.remote.mqtt.MqttManager
import com.example.optihome.ai.remote.mdns.DeviceDiscoveryManager
import com.example.optihome.ai.utils.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeout
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AdminRepository {
}