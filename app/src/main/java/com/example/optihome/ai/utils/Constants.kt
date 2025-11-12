package com.example.optihome.ai.utils

/**
 * Application-wide constants based on SRS requirements
 */
object Constants {

    // App Info
    const val APP_NAME = "OptiHome AI"
    const val APP_VERSION = "1.0.0"

    // Database
    const val DATABASE_NAME = "optihome_db"
    const val DATABASE_VERSION = 1
    const val ENCRYPTED_PREFS = "encrypted_prefs"

    // Data Retention (SRS Section 4.9)
    const val RAW_DATA_RETENTION_DAYS = 30
    const val AGGREGATED_DATA_RETENTION_YEARS = 2

    // Authentication (SRS Section 4.1)
    const val JWT_EXPIRY_MINUTES = 30
    const val SESSION_TIMEOUT_MINUTES = 30
    const val MAX_LOGIN_ATTEMPTS = 5
    const val ACCOUNT_LOCK_DURATION_MINUTES = 15
    const val PASSWORD_MIN_LENGTH = 8
    const val BIOMETRIC_MAX_ATTEMPTS = 3

    // MQTT Configuration (SRS Section 4.2)
    const val MQTT_PROTOCOL_VERSION = "3.1.1"
    const val MQTT_QOS_LEVEL = 1 // At least once delivery
    const val MQTT_KEEPALIVE_SECONDS = 60
    const val MQTT_RECONNECT_DELAY_INITIAL_MS = 1000L
    const val MQTT_RECONNECT_DELAY_MAX_MS = 30000L
    const val MQTT_CONNECTION_TIMEOUT_SECONDS = 30
    const val MQTT_TOPIC_PREFIX = "home"
    const val MQTT_CONTROL_TOPIC = "$MQTT_TOPIC_PREFIX/control/{room}/{device}"
    const val MQTT_STATUS_TOPIC = "$MQTT_TOPIC_PREFIX/status/{room}/{device}"
    const val MQTT_SENSOR_TOPIC = "$MQTT_TOPIC_PREFIX/sensor/{room}/{device}"

    // Device Discovery (SRS Section 4.2)
    const val MDNS_SERVICE_TYPE = "_optihome._tcp.local."
    const val DISCOVERY_TIMEOUT_SECONDS = 10
    const val MAX_DISCOVERED_DEVICES = 10

    // Device Management (SRS Section 4.2)
    const val DEVICE_HEARTBEAT_INTERVAL_SECONDS = 30
    const val DEVICE_OFFLINE_THRESHOLD_SECONDS = 90 // 3 missed heartbeats
    const val MAX_DEVICES_PER_HUB = 10
    const val MAX_ESP32_CLIENTS = 15

    // Energy Monitoring (SRS Section 4.3, 6.1)
    const val SENSOR_SAMPLING_INTERVAL_SECONDS = 5
    const val ENERGY_DATA_UPDATE_LATENCY_MS = 500L
    const val INA219_CURRENT_ACCURACY_PERCENT = 1.5f
    const val INA219_VOLTAGE_ACCURACY_PERCENT = 0.4f
    const val CURRENT_MAX_THRESHOLD_AMPS = 10.0f
    const val VOLTAGE_MIN_THRESHOLD_VOLTS = 4.0f
    const val VOLTAGE_MAX_THRESHOLD_VOLTS = 6.0f

    // Anomaly Detection (SRS Section 4.3)
    const val ANOMALY_DEVIATION_THRESHOLD_PERCENT = 30.0f
    const val ANOMALY_BASELINE_DAYS = 7
    const val ANOMALY_MIN_DATA_POINTS = 7 * 24 * 12 // 7 days of 5-min samples

    // AI/ML Configuration (SRS Section 4.4, Table 15, 16)
    const val AI_MIN_HISTORICAL_DAYS = 7
    const val AI_PREDICTION_HOURS = 24
    const val AI_INFERENCE_MAX_LATENCY_MS = 100L
    const val AI_MODEL_ACCURACY_TARGET_PERCENT = 70.0f
    const val AI_PREDICTION_MARGIN_PERCENT = 10.0f
    const val AI_DAILY_UPDATE_HOUR = 6 // 6 AM
    const val MIN_BATTERY_FOR_AI_PERCENT = 20

    // LSTM Model
    const val LSTM_INPUT_WINDOW_HOURS = 168 // 7 days
    const val LSTM_UNITS = 64
    const val LSTM_LAYERS = 2
    const val LSTM_DROPOUT = 0.2f
    const val LSTM_MODEL_SIZE_MB = 1.1f

    // Peak Hour Detection
    const val PEAK_PROBABILITY_THRESHOLD = 0.7f
    const val TYPICAL_PEAK_START_HOUR = 17 // 5 PM
    const val TYPICAL_PEAK_END_HOUR = 21 // 9 PM
    const val OFF_PEAK_START_HOUR = 23 // 11 PM
    const val OFF_PEAK_END_HOUR = 6 // 6 AM

    // Automation (SRS Section 4.5, Table 17)
    const val MAX_AUTOMATION_RULES_PER_USER = 20
    const val AUTOMATION_EXECUTION_TIMEOUT_MS = 2000L
    const val MANUAL_OVERRIDE_DURATION_MINUTES = 30
    const val PWM_MIN_VALUE = 0
    const val PWM_MAX_VALUE = 100

    // Rule Priorities
    const val PRIORITY_MANUAL = 1
    const val PRIORITY_SAFETY = 2
    const val PRIORITY_AI = 3
    const val PRIORITY_SCHEDULED = 4

    // Notifications (SRS Section 4.6)
    const val NOTIFICATION_CHANNEL_ID = "optihome_notifications"
    const val NOTIFICATION_CHANNEL_NAME = "OptiHome Alerts"
    const val NOTIFICATION_QUIET_START_HOUR = 23 // 11 PM
    const val NOTIFICATION_QUIET_END_HOUR = 7 // 7 AM
    const val NOTIFICATION_GROUPING_MAX_PER_HOUR = 10
    const val NOTIFICATION_RETENTION_DAYS = 30
    const val WEEKLY_SUMMARY_DAY = 7 // Sunday
    const val WEEKLY_SUMMARY_HOUR = 8 // 8 AM

    // Notification Priorities
    const val NOTIFICATION_PRIORITY_CRITICAL = "CRITICAL"
    const val NOTIFICATION_PRIORITY_HIGH = "HIGH"
    const val NOTIFICATION_PRIORITY_MEDIUM = "MEDIUM"
    const val NOTIFICATION_PRIORITY_LOW = "LOW"

    // Security (SRS Section 4.8)
    const val ENCRYPTION_ALGORITHM = "AES-256"
    const val PASSWORD_HASH_ROUNDS = 12
    const val KEY_ROTATION_DAYS = 90
    const val AUDIT_LOG_RETENTION_DAYS = 365
    const val RATE_LIMIT_COMMANDS_PER_MINUTE = 10

    // Admin (SRS Section 4.7)
    const val ADMIN_DASHBOARD_UPDATE_INTERVAL_SECONDS = 10
    const val ERROR_LOG_RETENTION_DAYS = 30
    const val MQTT_MESSAGE_THROUGHPUT_THRESHOLD = 50 // messages per second

    // Performance (SRS Section 6.1)
    const val APP_LAUNCH_MAX_TIME_MS = 3000L
    const val DASHBOARD_LOAD_MAX_TIME_MS = 3000L
    const val DB_QUERY_MAX_TIME_MS = 2000L
    const val AUTOMATION_END_TO_END_MAX_MS = 2000L
    const val DEVICE_COMMAND_ACK_TIMEOUT_MS = 2000L
    const val DEVICE_COMMAND_MAX_RETRIES = 2

    // Reliability (SRS Section 6.3)
    const val SYSTEM_UPTIME_TARGET_PERCENT = 99.0f
    const val NETWORK_RECONNECT_MAX_TIME_SECONDS = 30
    const val SENSOR_BUFFER_MAX_READINGS = 100

    // Scalability (SRS Section 6.5)
    const val DATABASE_MAX_SIZE_MB = 50
    const val SIMULTANEOUS_RULES_MAX = 20
    const val RULE_PROCESSING_MAX_TIME_MS = 100L

    // UI/UX (SRS Section 6.2)
    const val MIN_TOUCH_TARGET_DP = 48
    const val SUS_SCORE_TARGET = 70.0f
    const val ONBOARDING_MAX_TIME_MINUTES = 10

    // Data Export (SRS Table 8)
    const val EXPORT_MAX_YEARS = 2
    const val EXPORT_FORMAT_CSV = "csv"
    const val EXPORT_FORMAT_JSON = "json"

    // Power Consumption (SRS Section 2.2)
    const val DEVICE_POWER_SUPPLY_VOLTAGE = 5.0f
    const val DEVICE_POWER_SUPPLY_CURRENT = 10.0f
    const val TOTAL_SYSTEM_POWER_WATTS = 40.0f
    const val MAX_CURRENT_PER_CHANNEL_AMPS = 5.0f

    // WiFi Configuration
    const val WIFI_FREQUENCY_GHZ = 2.4f
    const val WIFI_REQUIRED_FOR_OPERATION = true

    // ESP32/ESP8266 Specifications
    const val ESP32_CLOCK_MHZ = 240
    const val ESP8266_CLOCK_MHZ = 80
    const val ESP8266_RAM_KB = 80

    // App Battery Usage Target (SRS Section 6.8)
    const val BATTERY_USAGE_MAX_PERCENT_PER_HOUR = 5.0f

    // Validation Regex
    val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")
    val PASSWORD_REGEX = Regex("^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#\$%^&*]).{8,}\$")

    // Time Formats
    const val DATE_FORMAT_DISPLAY = "MMM dd, yyyy"
    const val TIME_FORMAT_DISPLAY = "hh:mm a"
    const val DATETIME_FORMAT_FULL = "yyyy-MM-dd HH:mm:ss"
    const val DATETIME_FORMAT_ISO = "yyyy-MM-dd'T'HH:mm:ss'Z'"

    // Chart Configuration
    const val CHART_DAILY_DATA_POINTS = 24 * 12 // Every 5 minutes
    const val CHART_WEEKLY_DATA_POINTS = 7 * 24
    const val CHART_MONTHLY_DATA_POINTS = 30 * 24

    // Error Messages
    const val ERROR_NETWORK_UNAVAILABLE = "Network connection unavailable"
    const val ERROR_DEVICE_OFFLINE = "Device is offline"
    const val ERROR_AUTHENTICATION_FAILED = "Authentication failed"
    const val ERROR_INSUFFICIENT_DATA = "Insufficient data for analysis"
    const val ERROR_AI_INFERENCE_FAILED = "AI prediction failed"
    const val ERROR_DATABASE_ERROR = "Database operation failed"

    // Success Messages
    const val SUCCESS_LOGIN = "Login successful"
    const val SUCCESS_DEVICE_ADDED = "Device added successfully"
    const val SUCCESS_RULE_CREATED = "Automation rule created"
    const val SUCCESS_DATA_EXPORTED = "Data exported successfully"
}