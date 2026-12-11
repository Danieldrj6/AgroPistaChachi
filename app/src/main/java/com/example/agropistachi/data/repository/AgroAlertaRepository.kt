package com.example.agropistachi.data.repository

import android.content.Context
import com.example.agropistachi.data.local.ActuatorEntity
import com.example.agropistachi.data.local.AgroAlertaDatabase
import com.example.agropistachi.data.local.AlertEntity
import com.example.agropistachi.data.local.AlertThresholdEntity
import com.example.agropistachi.data.local.EventLogEntity
import com.example.agropistachi.data.local.TelemetryEntity
import com.example.agropistachi.data.local.UserEntity
import com.example.agropistachi.data.model.Cuartel
import com.example.agropistachi.data.model.UserRole
import com.example.agropistachi.data.remote.ActuatorControlRequest
import com.example.agropistachi.data.remote.AgroAlertaApiService
import com.example.agropistachi.data.remote.RetrofitClient
import com.example.agropistachi.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.random.Random

class AgroAlertaRepository(private val context: Context) {

    private val db = AgroAlertaDatabase.getInstance(context)
    private val telemetryDao = db.telemetryDao()
    private val actuatorDao = db.actuatorDao()
    private val alertDao = db.alertDao()
    private val eventLogDao = db.eventLogDao()
    private val userDao = db.userDao()
    private val thresholdDao = db.alertThresholdDao()
    private val apiService: AgroAlertaApiService = RetrofitClient.apiService
    private val notificationHelper = NotificationHelper(context)

    val allThresholds: Flow<List<AlertThresholdEntity>> = thresholdDao.getAllThresholds()

    // Predefined cuarteles for Agrícola FRUTIS (Buin)
    val cuarteles = listOf(
        Cuartel("C1", "Cuartel 1 - Paltos Hass", "Paltos", 12.5, isCritical = true),
        Cuartel("C2", "Cuartel 2 - Cerezos Lapins", "Cerezos", 8.0, isCritical = false),
        Cuartel("C3", "Cuartel 3 - Uvas Thompson", "Uvas de Mesa", 15.2, isCritical = false),
        Cuartel("C4", "Cuartel 4 - Cítricos Lemon", "Limoneros", 10.0, isCritical = true)
    )

    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _isNotificationsEnabled = MutableStateFlow(true)
    val isNotificationsEnabled: StateFlow<Boolean> = _isNotificationsEnabled.asStateFlow()

    fun setNotificationsEnabled(enabled: Boolean) {
        _isNotificationsEnabled.value = enabled
    }

    val allTelemetry: Flow<List<TelemetryEntity>> = telemetryDao.getAllTelemetry()
    val allActuators: Flow<List<ActuatorEntity>> = actuatorDao.getAllActuators()
    val activeAlerts: Flow<List<AlertEntity>> = alertDao.getActiveAlerts()
    val allAlerts: Flow<List<AlertEntity>> = alertDao.getAllAlerts()
    val eventLogs: Flow<List<EventLogEntity>> = eventLogDao.getAllLogs()

    fun setOnlineMode(online: Boolean) {
        _isOnline.value = online
    }

    suspend fun syncWithBackend(): Result<String> = withContext(Dispatchers.IO) {
        _isSyncing.value = true
        try {
            if (!_isOnline.value) {
                _isSyncing.value = false
                return@withContext Result.failure(Exception("Modo Offline activo: mostrando datos cacheados en Room local."))
            }

            val response = apiService.getLatestTelemetryAndAlerts()
            if (response.isSuccessful && response.body() != null) {
                val data = response.body()!!

                // Save to Room cache
                val telemetryEntities = data.telemetry.map { dto ->
                    TelemetryEntity(
                        cuartelId = dto.cuartelId,
                        soilHumidityPercent = dto.soilHumidityPercent,
                        temperatureCelsius = dto.temperatureCelsius,
                        relativeHumidityPercent = dto.relativeHumidityPercent,
                        solarRadiationWM2 = dto.solarRadiationWM2,
                        tankLevelPercent = dto.tankLevelPercent,
                        flowRateLps = dto.flowRateLps,
                        lastUpdatedTimestamp = dto.timestamp
                    )
                }
                telemetryDao.insertOrUpdateAll(telemetryEntities)

                val actuatorEntities = data.actuators.map { dto ->
                    ActuatorEntity(
                        cuartelId = dto.cuartelId,
                        electrovalvulaOpen = dto.electrovalvulaOpen,
                        bombaImpulsionActive = dto.bombaImpulsionActive,
                        sistemaAntiHeladasActive = dto.sistemaAntiHeladasActive,
                        lastUpdatedTimestamp = dto.timestamp
                    )
                }
                actuatorDao.insertOrUpdateAll(actuatorEntities)

                // Save alerts
                data.alerts.forEach { alertDto ->
                    val alertEntity = AlertEntity(
                        cuartelId = alertDto.cuartelId,
                        cuartelName = alertDto.cuartelName,
                        type = alertDto.type,
                        severity = alertDto.severity,
                        message = alertDto.message,
                        timestamp = alertDto.timestamp,
                        isAcknowledged = false
                    )
                    alertDao.insertAlert(alertEntity)
                }

                logEvent(UserRole.SUPERVISOR.displayName, "Sincronización SCADA exitosa desde servidor central Santiago")
                _isSyncing.value = false
                Result.success("Sincronización completada. Datos actualizados desde SCADA.")
            } else {
                _isSyncing.value = false
                Result.failure(Exception("Error de respuesta del servidor SCADA (${response.code()})"))
            }
        } catch (e: Exception) {
            _isSyncing.value = false
            Result.failure(e)
        }
    }

    suspend fun toggleActuator(
        cuartelId: String,
        actuatorType: String,
        currentState: Boolean,
        userRole: UserRole
    ): Boolean = withContext(Dispatchers.IO) {
        val newState = !currentState
        val currentActuator = actuatorDao.getActuatorForCuartel(cuartelId) ?: ActuatorEntity(
            cuartelId = cuartelId,
            electrovalvulaOpen = false,
            bombaImpulsionActive = false,
            sistemaAntiHeladasActive = false
        )

        val updatedEntity = when (actuatorType) {
            "electrovalvula" -> currentActuator.copy(electrovalvulaOpen = newState)
            "bomba" -> currentActuator.copy(bombaImpulsionActive = newState)
            "antihelada" -> currentActuator.copy(sistemaAntiHeladasActive = newState)
            else -> currentActuator
        }

        // Save locally to Room immediately (Offline-first approach)
        actuatorDao.insertOrUpdate(updatedEntity)

        // Try API REST sync if online
        if (_isOnline.value) {
            try {
                apiService.controlActuator(
                    ActuatorControlRequest(
                        cuartelId = cuartelId,
                        actuatorType = actuatorType,
                        newState = newState,
                        userRole = userRole.displayName
                    )
                )
            } catch (_: Exception) {}
        }

        val actionDesc = "Cambio estado actuador '$actuatorType' a ${if (newState) "ACTIVADO" else "DESACTIVADO"} en $cuartelId (${if (_isOnline.value) "vía API SCADA" else "Guardado en caché local"})"
        logEvent(userRole.displayName, actionDesc, cuartelId)
        true
    }

    suspend fun acknowledgeAlert(alert: AlertEntity, userRole: UserRole) = withContext(Dispatchers.IO) {
        val updated = alert.copy(isAcknowledged = true, resolvedBy = userRole.displayName)
        alertDao.updateAlert(updated)
        logEvent(userRole.displayName, "Atendió y registró acción sobre la alerta: ${alert.message}", alert.cuartelId)

        if (_isNotificationsEnabled.value) {
            val title = "✅ Alerta Atendida: ${alert.cuartelName}"
            val msg = "La incidencia (${alert.type}) ha sido atendida y resuelta por el rol: ${userRole.displayName}."
            notificationHelper.showCriticalNotification(title, msg)
        }
    }

    suspend fun triggerSimulatedCriticalAlert(type: String, cuartelId: String, cuartelName: String) = withContext(Dispatchers.IO) {
        val (title, msg) = when (type) {
            "HELADA" -> Pair("❄️ ALERTA CRÍTICA: Helada en $cuartelName", "Temperatura cayó a -2.1°C. Se requiere activación del sistema anti-heladas inmediatamente.")
            "FUGA" -> Pair("💧 ALERTA CRÍTICA: Fuga o Falla de Riego", "Anomalía severa de flujo en $cuartelName. Caudal detectado 0.5 L/s con bomba encendida.")
            else -> Pair("⚠️ ALERTA CRÍTICA: Nivel Estanque en $cuartelName", "Nivel de agua del estanque acumulador por debajo del 10%.")
        }

        val alertEntity = AlertEntity(
            cuartelId = cuartelId,
            cuartelName = cuartelName,
            type = type,
            severity = "CRITICAL",
            message = msg,
            timestamp = System.currentTimeMillis()
        )
        alertDao.insertAlert(alertEntity)

        // Trigger system push notification
        notificationHelper.showCriticalNotification(title, msg)

        logEvent("SISTEMA TELEMETRÍA", "Evento crítico detectado y notificado: $title", cuartelId)
    }

    suspend fun logEvent(userRole: String, actionText: String, cuartelId: String = "GENERAL") = withContext(Dispatchers.IO) {
        eventLogDao.insertLog(
            EventLogEntity(
                userRole = userRole,
                actionText = actionText,
                cuartelId = cuartelId,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun seedDefaultUsersIfNeeded() = withContext(Dispatchers.IO) {
        if (userDao.getUserCount() == 0) {
            val defaultUsers = listOf(
                UserEntity("supervisor", "1234", "SUPERVISOR", "Carlos Supervisor", "carlos.supervisor@agricolafrutis.cl", "+56911111111"),
                UserEntity("tecnico", "1234", "TECNICO", "Esteban Técnico Terreno", "esteban.tecnico@agricolafrutis.cl", "+56922222222"),
                UserEntity("gerencia", "1234", "GERENCIA", "Marcela Gerente Explotación", "marcela.gerencia@agricolafrutis.cl", "+56933333333"),
                UserEntity("asti", "1234", "ASTI_TEAM", "Equipo Soporte ASTI IoT", "soporte@asti.cl", "+56944444444")
            )
            defaultUsers.forEach { userDao.insertUser(it) }
        }
    }

    suspend fun login(username: String, password: String): UserEntity? = withContext(Dispatchers.IO) {
        seedDefaultUsersIfNeeded()
        userDao.login(username.trim(), password.trim())
    }

    suspend fun updateUser(user: UserEntity) = withContext(Dispatchers.IO) {
        userDao.insertUser(user)
    }

    private var simulationJob: Job? = null
    private val _isSimulatingTelemetry = MutableStateFlow(false)
    val isSimulatingTelemetry: StateFlow<Boolean> = _isSimulatingTelemetry.asStateFlow()

    fun toggleTelemetrySimulation(enabled: Boolean) {
        _isSimulatingTelemetry.value = enabled
        if (enabled) {
            simulationJob = CoroutineScope(Dispatchers.IO).launch {
                while (_isSimulatingTelemetry.value) {
                    delay(5000)
                    try {
                        val now = System.currentTimeMillis()
                        cuarteles.forEach { cuartel ->
                            val current = telemetryDao.getTelemetryForCuartel(cuartel.id) ?: TelemetryEntity(
                                cuartelId = cuartel.id,
                                soilHumidityPercent = 20.0,
                                temperatureCelsius = 2.0,
                                relativeHumidityPercent = 80.0,
                                solarRadiationWM2 = 150.0,
                                tankLevelPercent = 50.0,
                                flowRateLps = 10.0
                            )

                            val newSoilHum = (current.soilHumidityPercent + Random.nextDouble(-0.8, 0.8)).coerceIn(15.0, 45.0)
                            val newTemp = (current.temperatureCelsius + Random.nextDouble(-0.3, 0.3)).coerceIn(-2.0, 25.0)
                            val newTank = (current.tankLevelPercent + Random.nextDouble(-1.2, 1.2)).coerceIn(30.0, 95.0)
                            val newRelHum = (current.relativeHumidityPercent + Random.nextDouble(-0.6, 0.6)).coerceIn(55.0, 95.0)
                            val newSolar = (current.solarRadiationWM2 + Random.nextDouble(-15.0, 15.0)).coerceIn(80.0, 800.0)
                            val newFlow = (current.flowRateLps + Random.nextDouble(-0.5, 0.5)).coerceIn(2.0, 25.0)

                            val updatedTelemetry = current.copy(
                                soilHumidityPercent = newSoilHum,
                                temperatureCelsius = newTemp,
                                relativeHumidityPercent = newRelHum,
                                solarRadiationWM2 = newSolar,
                                tankLevelPercent = newTank,
                                flowRateLps = newFlow,
                                lastUpdatedTimestamp = now
                            )
                            telemetryDao.insertOrUpdate(updatedTelemetry)

                            // Save telemetry to Room (updates UI in real-time)
                            telemetryDao.insertOrUpdate(updatedTelemetry)

                            // Check and trigger notifications ONLY for critical alerts
                            checkAndNotifyCriticalThresholds(cuartel.id, cuartel.name, updatedTelemetry)
                        }

                        if (_isOnline.value) {
                            try {
                                apiService.getLatestTelemetryAndAlerts()
                            } catch (_: Exception) {}
                        }
                    } catch (_: Exception) {}
                }
            }
        } else {
            simulationJob?.cancel()
            simulationJob = null
        }
    }

    suspend fun triggerSpecificCriticalAlert(type: String, cuartelId: String, cuartelName: String, detailMessage: String) = withContext(Dispatchers.IO) {
        val title = when (type) {
            "HELADA" -> "❄️ ALERTA DE HELADA: $cuartelName"
            "ESTANQUE" -> "💧 ALERTA DE ESTANQUE: $cuartelName"
            else -> "⚠️ ALERTA DE SUELO: $cuartelName"
        }

        val alertEntity = AlertEntity(
            cuartelId = cuartelId,
            cuartelName = cuartelName,
            type = type,
            severity = "CRITICAL",
            message = detailMessage,
            timestamp = System.currentTimeMillis()
        )
        alertDao.insertAlert(alertEntity)

        if (_isNotificationsEnabled.value) {
            notificationHelper.showCriticalNotification(title, detailMessage)
        }
    }

    private val notifiedProblemsMap = mutableMapOf<String, Boolean>()

    private suspend fun checkAndNotifyCriticalThresholds(
        cuartelId: String,
        cuartelName: String,
        telemetry: TelemetryEntity
    ) {
        val threshold = thresholdDao.getThresholdForCuartel(cuartelId)
        val minSoil = threshold?.minSoilHumidityPercent ?: 20.0
        val minTemp = threshold?.minTemperatureCelsius ?: 0.0
        val minTank = threshold?.minTankLevelPercent ?: 25.0

        // 1. Frost check
        val frostKey = "$cuartelId-HELADA"
        if (telemetry.temperatureCelsius <= minTemp) {
            if (notifiedProblemsMap[frostKey] != true) {
                notifiedProblemsMap[frostKey] = true
                val msg = String.format(
                    Locale.getDefault(),
                    "Temperatura crítica registrada de %.3f°C (Umbral configurable: <= %.1f°C). Se requiere activación inmediata del sistema anti-heladas en %s.",
                    telemetry.temperatureCelsius,
                    minTemp,
                    cuartelName
                )
                triggerSpecificCriticalAlert("HELADA", cuartelId, cuartelName, msg)
            }
        } else {
            if (notifiedProblemsMap[frostKey] == true) {
                notifiedProblemsMap[frostKey] = false
            }
        }

        // 2. Tank level check
        val tankKey = "$cuartelId-ESTANQUE"
        if (telemetry.tankLevelPercent < minTank) {
            if (notifiedProblemsMap[tankKey] != true) {
                notifiedProblemsMap[tankKey] = true
                val msg = String.format(
                    Locale.getDefault(),
                    "Nivel de estanque descendió a %.3f%%, por debajo del umbral mínimo configurado (< %.1f%%). Riesgo inminente de déficit hídrico en %s.",
                    telemetry.tankLevelPercent,
                    minTank,
                    cuartelName
                )
                triggerSpecificCriticalAlert("ESTANQUE", cuartelId, cuartelName, msg)
            }
        } else {
            if (notifiedProblemsMap[tankKey] == true) {
                notifiedProblemsMap[tankKey] = false
            }
        }

        // 3. Soil moisture check
        val soilKey = "$cuartelId-SUELO"
        if (telemetry.soilHumidityPercent < minSoil) {
            if (notifiedProblemsMap[soilKey] != true) {
                notifiedProblemsMap[soilKey] = true
                val msg = String.format(
                    Locale.getDefault(),
                    "Humedad de suelo deficiente detectada: %.3f%% (Umbral configurado: < %.1f%%). Se requiere apertura de electroválvulas en %s.",
                    telemetry.soilHumidityPercent,
                    minSoil,
                    cuartelName
                )
                triggerSpecificCriticalAlert("SUELO", cuartelId, cuartelName, msg)
            }
        } else {
            if (notifiedProblemsMap[soilKey] == true) {
                notifiedProblemsMap[soilKey] = false
            }
        }
    }

    suspend fun seedDefaultThresholdsIfNeeded() = withContext(Dispatchers.IO) {
        if (thresholdDao.getThresholdCount() == 0) {
            val defaults = listOf(
                AlertThresholdEntity("C1", minSoilHumidityPercent = 22.0, minTemperatureCelsius = 1.0, minTankLevelPercent = 30.0),
                AlertThresholdEntity("C2", minSoilHumidityPercent = 20.0, minTemperatureCelsius = 0.5, minTankLevelPercent = 25.0),
                AlertThresholdEntity("C3", minSoilHumidityPercent = 18.0, minTemperatureCelsius = 0.0, minTankLevelPercent = 20.0),
                AlertThresholdEntity("C4", minSoilHumidityPercent = 25.0, minTemperatureCelsius = 2.0, minTankLevelPercent = 35.0)
            )
            defaults.forEach { thresholdDao.insertOrUpdateThreshold(it) }
        }
    }

    suspend fun updateThreshold(cuartelId: String, soil: Double, temp: Double, tank: Double) = withContext(Dispatchers.IO) {
        thresholdDao.insertOrUpdateThreshold(
            AlertThresholdEntity(cuartelId, soil, temp, tank)
        )
    }
}
