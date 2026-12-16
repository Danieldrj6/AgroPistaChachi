package com.example.agropistachi.data.local

data class TelemetryEntity(
    val cuartelId: String,
    val soilHumidityPercent: Double,
    val temperatureCelsius: Double,
    val relativeHumidityPercent: Double,
    val solarRadiationWM2: Double,
    val tankLevelPercent: Double,
    val flowRateLps: Double,
    val lastUpdatedTimestamp: Long = System.currentTimeMillis()
)

data class ActuatorEntity(
    val cuartelId: String,
    val electrovalvulaOpen: Boolean,
    val bombaImpulsionActive: Boolean,
    val sistemaAntiHeladasActive: Boolean,
    val lastUpdatedTimestamp: Long = System.currentTimeMillis()
)

data class AlertEntity(
    val id: Long = System.currentTimeMillis(),
    val cuartelId: String,
    val cuartelName: String,
    val type: String,
    val severity: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isAcknowledged: Boolean = false,
    val resolvedBy: String? = null
)

data class EventLogEntity(
    val id: Long = System.currentTimeMillis(),
    val userRole: String,
    val actionText: String,
    val cuartelId: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class UserEntity(
    val username: String,
    val password: String,
    val roleName: String,
    val fullName: String,
    val email: String,
    val phone: String
)

data class AlertThresholdEntity(
    val cuartelId: String,
    val minSoilHumidityPercent: Double,
    val minTemperatureCelsius: Double,
    val minTankLevelPercent: Double
)

enum class SensorStatus(val displayName: String, val code: String) {
    OK("OK", "OK"),
    MANTENIMIENTO("En Mantenimiento", "MANTENIMIENTO"),
    FALLANDO("Fallando / Error", "FALLANDO")
}

data class SensorStatusEntity(
    val cuartelId: String,
    val sensorType: String,
    val status: String = SensorStatus.OK.code,
    val lastUpdatedTimestamp: Long = System.currentTimeMillis(),
    val updatedBy: String? = null
)

