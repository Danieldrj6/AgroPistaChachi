package com.example.agropistachi.data.repository

import android.content.Context
import com.example.agropistachi.data.local.ActuatorEntity
import com.example.agropistachi.data.local.AlertEntity
import com.example.agropistachi.data.local.AlertThresholdEntity
import com.example.agropistachi.data.local.EventLogEntity
import com.example.agropistachi.data.local.SensorStatusEntity
import com.example.agropistachi.data.local.TelemetryEntity
import com.example.agropistachi.data.local.UserEntity
import com.example.agropistachi.data.model.Cuartel
import com.example.agropistachi.data.model.UserRole
import com.example.agropistachi.data.remote.AgroAlertaApiService
import com.example.agropistachi.data.remote.RetrofitClient
import com.example.agropistachi.notification.NotificationHelper
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.Firebase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class AgroAlertaRepository(private val context: Context) {

    private val apiService: AgroAlertaApiService = RetrofitClient.apiService
    private val notificationHelper = NotificationHelper(context)
    private val firestore = Firebase.firestore
    private val prefs = context.getSharedPreferences("agropistachi_prefs", Context.MODE_PRIVATE)

    private var telemetryListener: ListenerRegistration? = null
    private var actuatorListener: ListenerRegistration? = null
    private var alertListener: ListenerRegistration? = null
    private var sensorListener: ListenerRegistration? = null

    init {
        try {
            val settings = firestoreSettings {
                isPersistenceEnabled = true
            }
            firestore.firestoreSettings = settings
        } catch (_: Exception) {}

        // Seed users/thresholds/sensors and start real-time Firestore listeners
        CoroutineScope(Dispatchers.IO).launch {
            seedDefaultUsersIfNeeded()
            seedDefaultThresholdsIfNeeded()
            seedDefaultSensorsIfNeeded()
            startRealtimeListeners()
        }
    }

    private fun startRealtimeListeners() {
        // 1. Telemetry real-time listener
        telemetryListener?.remove()
        telemetryListener = firestore.collection("telemetry")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val cloudTelemetry = snapshot.documents.mapNotNull { doc ->
                    val cuartelId = doc.getString("cuartelId") ?: return@mapNotNull null
                    TelemetryEntity(
                        cuartelId = cuartelId,
                        soilHumidityPercent = doc.getDouble("soilHumidityPercent") ?: 20.0,
                        temperatureCelsius = doc.getDouble("temperatureCelsius") ?: 2.0,
                        relativeHumidityPercent = doc.getDouble("relativeHumidityPercent") ?: 80.0,
                        solarRadiationWM2 = doc.getDouble("solarRadiationWM2") ?: 150.0,
                        tankLevelPercent = doc.getDouble("tankLevelPercent") ?: 50.0,
                        flowRateLps = doc.getDouble("flowRateLps") ?: 10.0,
                        lastUpdatedTimestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    )
                }
                if (cloudTelemetry.isNotEmpty()) {
                    _allTelemetry.value = cloudTelemetry
                }
            }

        // 2. Actuators real-time listener
        actuatorListener?.remove()
        actuatorListener = firestore.collection("actuators")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val cloudActuators = snapshot.documents.mapNotNull { doc ->
                    val cuartelId = doc.getString("cuartelId") ?: return@mapNotNull null
                    ActuatorEntity(
                        cuartelId = cuartelId,
                        electrovalvulaOpen = doc.getBoolean("electrovalvulaOpen") ?: false,
                        bombaImpulsionActive = doc.getBoolean("bombaImpulsionActive") ?: false,
                        sistemaAntiHeladasActive = doc.getBoolean("sistemaAntiHeladasActive") ?: false,
                        lastUpdatedTimestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    )
                }
                if (cloudActuators.isNotEmpty()) {
                    _allActuators.value = cloudActuators
                }
            }

        // 3. Alerts real-time listener
        alertListener?.remove()
        alertListener = firestore.collection("alerts")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val cloudAlerts = snapshot.documents.mapNotNull { doc ->
                    val cuartelId = doc.getString("cuartelId") ?: return@mapNotNull null
                    AlertEntity(
                        id = doc.getLong("id") ?: System.currentTimeMillis(),
                        cuartelId = cuartelId,
                        cuartelName = doc.getString("cuartelName") ?: "Cuartel",
                        type = doc.getString("type") ?: "HELADA",
                        severity = doc.getString("severity") ?: "CRITICAL",
                        message = doc.getString("message") ?: "",
                        timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                        isAcknowledged = doc.getBoolean("isAcknowledged") ?: false,
                        resolvedBy = doc.getString("resolvedBy")
                    )
                }
                if (cloudAlerts.isNotEmpty()) {
                    _allAlerts.value = cloudAlerts
                    _activeAlerts.value = cloudAlerts.filter { !it.isAcknowledged }
                }
            }

        // 4. Sensors real-time listener
        sensorListener?.remove()
        sensorListener = firestore.collection("sensors")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val cloudSensors = snapshot.documents.mapNotNull { doc ->
                    val cuartelId = doc.getString("cuartelId") ?: return@mapNotNull null
                    val sensorType = doc.getString("sensorType") ?: return@mapNotNull null
                    SensorStatusEntity(
                        cuartelId = cuartelId,
                        sensorType = sensorType,
                        status = doc.getString("status") ?: "OK",
                        lastUpdatedTimestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                        updatedBy = doc.getString("updatedBy")
                    )
                }
                if (cloudSensors.isNotEmpty()) {
                    _allSensorStatuses.value = cloudSensors
                }
            }
    }

    // In-memory StateFlows
    private val _allTelemetry = MutableStateFlow<List<TelemetryEntity>>(emptyList())
    val allTelemetry: Flow<List<TelemetryEntity>> = _allTelemetry.asStateFlow()

    private val _allActuators = MutableStateFlow<List<ActuatorEntity>>(emptyList())
    val allActuators: Flow<List<ActuatorEntity>> = _allActuators.asStateFlow()

    private val _allAlerts = MutableStateFlow<List<AlertEntity>>(emptyList())
    val allAlerts: Flow<List<AlertEntity>> = _allAlerts.asStateFlow()

    private val _activeAlerts = MutableStateFlow<List<AlertEntity>>(emptyList())
    val activeAlerts: Flow<List<AlertEntity>> = _activeAlerts.asStateFlow()

    private val _eventLogs = MutableStateFlow<List<EventLogEntity>>(emptyList())
    val eventLogs: Flow<List<EventLogEntity>> = _eventLogs.asStateFlow()

    private val _allThresholds = MutableStateFlow<List<AlertThresholdEntity>>(emptyList())
    val allThresholds: Flow<List<AlertThresholdEntity>> = _allThresholds.asStateFlow()

    private val _allSensorStatuses = MutableStateFlow<List<SensorStatusEntity>>(emptyList())
    val allSensorStatuses: Flow<List<SensorStatusEntity>> = _allSensorStatuses.asStateFlow()

    private val usersList = mutableListOf<UserEntity>()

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

    fun setOnlineMode(online: Boolean) {
        _isOnline.value = online
    }

    suspend fun syncWithBackend(): Result<String> = withContext(Dispatchers.IO) {
        _isSyncing.value = true
        try {
            // Force refresh from Firestore
            startRealtimeListeners()
            _isSyncing.value = false
            Result.success("Sincronización en tiempo real con Firestore activa.")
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
        val currentActuators = _allActuators.value.toMutableList()
        val existing = currentActuators.find { it.cuartelId == cuartelId } ?: ActuatorEntity(
            cuartelId = cuartelId,
            electrovalvulaOpen = false,
            bombaImpulsionActive = false,
            sistemaAntiHeladasActive = false
        )

        val updated = when (actuatorType) {
            "electrovalvula" -> existing.copy(electrovalvulaOpen = newState)
            "bomba" -> existing.copy(bombaImpulsionActive = newState)
            "antihelada" -> existing.copy(sistemaAntiHeladasActive = newState)
            else -> existing
        }

        currentActuators.removeAll { it.cuartelId == cuartelId }
        currentActuators.add(updated)
        _allActuators.value = currentActuators

        try {
            firestore.collection("actuators").document(cuartelId).set(
                mapOf(
                    "cuartelId" to cuartelId,
                    "electrovalvulaOpen" to updated.electrovalvulaOpen,
                    "bombaImpulsionActive" to updated.bombaImpulsionActive,
                    "sistemaAntiHeladasActive" to updated.sistemaAntiHeladasActive,
                    "timestamp" to System.currentTimeMillis()
                )
            ).await()
        } catch (_: Exception) {}

        logEvent(userRole.displayName, "Cambio estado actuador '$actuatorType' a ${if (newState) "ACTIVADO" else "DESACTIVADO"} en $cuartelId", cuartelId)
        true
    }

    suspend fun acknowledgeAlert(alert: AlertEntity, userRole: UserRole) = withContext(Dispatchers.IO) {
        val updated = alert.copy(isAcknowledged = true, resolvedBy = userRole.displayName)
        val list = _allAlerts.value.map { if (it.id == alert.id) updated else it }
        _allAlerts.value = list
        _activeAlerts.value = list.filter { !it.isAcknowledged }

        try {
            firestore.collection("alerts").document(alert.id.toString()).set(
                mapOf(
                    "id" to updated.id,
                    "cuartelId" to updated.cuartelId,
                    "cuartelName" to updated.cuartelName,
                    "type" to updated.type,
                    "severity" to updated.severity,
                    "message" to updated.message,
                    "timestamp" to updated.timestamp,
                    "isAcknowledged" to true,
                    "resolvedBy" to userRole.displayName
                )
            ).await()
        } catch (_: Exception) {}

        logEvent(userRole.displayName, "Atendió y registró acción sobre la alerta: ${alert.message}", alert.cuartelId)

        if (_isNotificationsEnabled.value) {
            val title = "✅ Alerta Atendida: ${alert.cuartelName}"
            val msg = "La incidencia (${alert.type}) ha sido atendida y resuelta por: ${userRole.displayName}."
            notificationHelper.showCriticalNotification(title, msg)
        }
    }

    suspend fun triggerSimulatedCriticalAlert(type: String, cuartelId: String, cuartelName: String) = withContext(Dispatchers.IO) {
        val (title, msg) = when (type) {
            "HELADA" -> Pair("❄️ ALERTA CRÍTICA: Helada en $cuartelName", "Temperatura cayó a -2.1°C. Se requiere activación anti-heladas.")
            "FUGA" -> Pair("💧 ALERTA CRÍTICA: Fuga de Riego", "Anomalía severa de caudal en $cuartelName.")
            else -> Pair("⚠️ ALERTA CRÍTICA: Nivel Estanque en $cuartelName", "Nivel de agua bajo 10%.")
        }

        val alertEntity = AlertEntity(
            cuartelId = cuartelId,
            cuartelName = cuartelName,
            type = type,
            severity = "CRITICAL",
            message = msg,
            timestamp = System.currentTimeMillis()
        )
        val list = listOf(alertEntity) + _allAlerts.value
        _allAlerts.value = list
        _activeAlerts.value = list.filter { !it.isAcknowledged }

        try {
            firestore.collection("alerts").document(alertEntity.id.toString()).set(
                mapOf(
                    "id" to alertEntity.id,
                    "cuartelId" to alertEntity.cuartelId,
                    "cuartelName" to alertEntity.cuartelName,
                    "type" to alertEntity.type,
                    "severity" to alertEntity.severity,
                    "message" to alertEntity.message,
                    "timestamp" to alertEntity.timestamp,
                    "isAcknowledged" to alertEntity.isAcknowledged
                )
            ).await()
        } catch (_: Exception) {}

        notificationHelper.showCriticalNotification(title, msg)
        logEvent("SISTEMA TELEMETRÍA", "Evento crítico detectado: $title", cuartelId)
    }

    suspend fun logEvent(userRole: String, actionText: String, cuartelId: String = "GENERAL") = withContext(Dispatchers.IO) {
        val log = EventLogEntity(
            userRole = userRole,
            actionText = actionText,
            cuartelId = cuartelId,
            timestamp = System.currentTimeMillis()
        )
        _eventLogs.value = listOf(log) + _eventLogs.value

        try {
            firestore.collection("event_logs").add(
                mapOf(
                    "userRole" to userRole,
                    "actionText" to actionText,
                    "cuartelId" to cuartelId,
                    "timestamp" to System.currentTimeMillis()
                )
            ).await()
        } catch (_: Exception) {}
    }

    suspend fun seedDefaultUsersIfNeeded() = withContext(Dispatchers.IO) {
        if (usersList.isEmpty()) {
            try {
                val snapshot = firestore.collection("users").get().await()
                if (!snapshot.isEmpty) {
                    val cloudUsers = snapshot.documents.mapNotNull { doc ->
                        val username = doc.getString("username") ?: return@mapNotNull null
                        UserEntity(
                            username = username,
                            password = doc.getString("password") ?: "1234",
                            roleName = doc.getString("roleName") ?: "SUPERVISOR",
                            fullName = doc.getString("fullName") ?: "",
                            email = doc.getString("email") ?: "",
                            phone = doc.getString("phone") ?: ""
                        )
                    }
                    if (cloudUsers.isNotEmpty()) {
                        usersList.addAll(cloudUsers)
                        return@withContext
                    }
                }
            } catch (_: Exception) {}

            val defaults = listOf(
                UserEntity("supervisor", "1234", "SUPERVISOR", "Carlos Supervisor", "carlos.supervisor@agricolafrutis.cl", "+56911111111"),
                UserEntity("tecnico", "1234", "TECNICO", "Esteban Técnico Terreno", "esteban.tecnico@agricolafrutis.cl", "+56922222222"),
                UserEntity("gerencia", "1234", "GERENCIA", "Marcela Gerente Explotación", "marcela.gerencia@agricolafrutis.cl", "+56933333333"),
                UserEntity("asti", "1234", "ASTI_TEAM", "Equipo Soporte ASTI IoT", "soporte@asti.cl", "+56944444444")
            )
            usersList.addAll(defaults)

            try {
                defaults.forEach { user ->
                    firestore.collection("users").document(user.username).set(
                        mapOf(
                            "username" to user.username,
                            "password" to user.password,
                            "roleName" to user.roleName,
                            "fullName" to user.fullName,
                            "email" to user.email,
                            "phone" to user.phone
                        )
                    ).await()
                }
            } catch (_: Exception) {}
        }
    }

    suspend fun login(username: String, password: String): UserEntity? = withContext(Dispatchers.IO) {
        seedDefaultUsersIfNeeded()
        val user = usersList.find { it.username.equals(username.trim(), true) && it.password == password.trim() }
        if (user != null) {
            prefs.edit().putString("active_username", user.username).apply()
        }
        user
    }

    suspend fun getSavedUser(): UserEntity? = withContext(Dispatchers.IO) {
        seedDefaultUsersIfNeeded()
        val savedUsername = prefs.getString("active_username", null) ?: return@withContext null
        usersList.find { it.username.equals(savedUsername, true) }
    }

    suspend fun logout() {
        prefs.edit().remove("active_username").apply()
    }

    suspend fun updateUser(user: UserEntity) = withContext(Dispatchers.IO) {
        usersList.removeAll { it.username == user.username }
        usersList.add(user)

        try {
            firestore.collection("users").document(user.username).set(
                mapOf(
                    "username" to user.username,
                    "password" to user.password,
                    "roleName" to user.roleName,
                    "fullName" to user.fullName,
                    "email" to user.email,
                    "phone" to user.phone
                )
            ).await()
        } catch (_: Exception) {}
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
                        val currentList = _allTelemetry.value.toMutableList()

                        cuarteles.forEach { cuartel ->
                            val current = currentList.find { it.cuartelId == cuartel.id } ?: TelemetryEntity(
                                cuartelId = cuartel.id,
                                soilHumidityPercent = 20.0,
                                temperatureCelsius = 2.0,
                                relativeHumidityPercent = 80.0,
                                solarRadiationWM2 = 150.0,
                                tankLevelPercent = 50.0,
                                flowRateLps = 10.0
                            )

                            val newSoil = (current.soilHumidityPercent + Random.nextDouble(-0.8, 0.8)).coerceIn(15.0, 45.0)
                            val newTemp = (current.temperatureCelsius + Random.nextDouble(-0.3, 0.3)).coerceIn(-2.0, 25.0)
                            val newTank = (current.tankLevelPercent + Random.nextDouble(-1.2, 1.2)).coerceIn(30.0, 95.0)
                            val newRel = (current.relativeHumidityPercent + Random.nextDouble(-0.6, 0.6)).coerceIn(55.0, 95.0)
                            val newSolar = (current.solarRadiationWM2 + Random.nextDouble(-15.0, 15.0)).coerceIn(80.0, 800.0)
                            val newFlow = (current.flowRateLps + Random.nextDouble(-0.5, 0.5)).coerceIn(2.0, 25.0)

                            val updated = current.copy(
                                soilHumidityPercent = newSoil,
                                temperatureCelsius = newTemp,
                                relativeHumidityPercent = newRel,
                                solarRadiationWM2 = newSolar,
                                tankLevelPercent = newTank,
                                flowRateLps = newFlow,
                                lastUpdatedTimestamp = now
                            )

                            currentList.removeAll { it.cuartelId == cuartel.id }
                            currentList.add(updated)

                            try {
                                firestore.collection("telemetry").document(cuartel.id).set(
                                    mapOf(
                                        "cuartelId" to cuartel.id,
                                        "soilHumidityPercent" to updated.soilHumidityPercent,
                                        "temperatureCelsius" to updated.temperatureCelsius,
                                        "relativeHumidityPercent" to updated.relativeHumidityPercent,
                                        "solarRadiationWM2" to updated.solarRadiationWM2,
                                        "tankLevelPercent" to updated.tankLevelPercent,
                                        "flowRateLps" to updated.flowRateLps,
                                        "timestamp" to now
                                    )
                                ).await()
                            } catch (_: Exception) {}
                        }
                        _allTelemetry.value = currentList
                    } catch (_: Exception) {}
                }
            }
        } else {
            simulationJob?.cancel()
            simulationJob = null
        }
    }

    suspend fun seedDefaultThresholdsIfNeeded() = withContext(Dispatchers.IO) {
        if (_allThresholds.value.isEmpty()) {
            try {
                val snapshot = firestore.collection("thresholds").get().await()
                if (!snapshot.isEmpty) {
                    val cloudThresholds = snapshot.documents.mapNotNull { doc ->
                        val cuartelId = doc.getString("cuartelId") ?: return@mapNotNull null
                        AlertThresholdEntity(
                            cuartelId = cuartelId,
                            minSoilHumidityPercent = doc.getDouble("minSoilHumidityPercent") ?: 20.0,
                            minTemperatureCelsius = doc.getDouble("minTemperatureCelsius") ?: 1.0,
                            minTankLevelPercent = doc.getDouble("minTankLevelPercent") ?: 25.0
                        )
                    }
                    if (cloudThresholds.isNotEmpty()) {
                        _allThresholds.value = cloudThresholds
                        return@withContext
                    }
                }
            } catch (_: Exception) {}

            val defaults = listOf(
                AlertThresholdEntity("C1", minSoilHumidityPercent = 22.0, minTemperatureCelsius = 1.0, minTankLevelPercent = 30.0),
                AlertThresholdEntity("C2", minSoilHumidityPercent = 20.0, minTemperatureCelsius = 0.5, minTankLevelPercent = 25.0),
                AlertThresholdEntity("C3", minSoilHumidityPercent = 18.0, minTemperatureCelsius = 0.0, minTankLevelPercent = 20.0),
                AlertThresholdEntity("C4", minSoilHumidityPercent = 25.0, minTemperatureCelsius = 2.0, minTankLevelPercent = 35.0)
            )
            _allThresholds.value = defaults

            try {
                defaults.forEach { t ->
                    firestore.collection("thresholds").document(t.cuartelId).set(
                        mapOf(
                            "cuartelId" to t.cuartelId,
                            "minSoilHumidityPercent" to t.minSoilHumidityPercent,
                            "minTemperatureCelsius" to t.minTemperatureCelsius,
                            "minTankLevelPercent" to t.minTankLevelPercent
                        )
                    ).await()
                }
            } catch (_: Exception) {}
        }
    }

    suspend fun updateThreshold(cuartelId: String, soil: Double, temp: Double, tank: Double) = withContext(Dispatchers.IO) {
        val list = _allThresholds.value.toMutableList()
        list.removeAll { it.cuartelId == cuartelId }
        val newThresh = AlertThresholdEntity(cuartelId, soil, temp, tank)
        list.add(newThresh)
        _allThresholds.value = list

        try {
            firestore.collection("thresholds").document(cuartelId).set(
                mapOf(
                    "cuartelId" to cuartelId,
                    "minSoilHumidityPercent" to soil,
                    "minTemperatureCelsius" to temp,
                    "minTankLevelPercent" to tank
                )
            ).await()
        } catch (_: Exception) {}
    }

    suspend fun updateSensorStatus(
        cuartelId: String,
        sensorType: String,
        status: String,
        userRole: UserRole
    ) = withContext(Dispatchers.IO) {
        val list = _allSensorStatuses.value.toMutableList()
        list.removeAll { it.cuartelId == cuartelId && it.sensorType == sensorType }
        val updated = SensorStatusEntity(
            cuartelId = cuartelId,
            sensorType = sensorType,
            status = status,
            lastUpdatedTimestamp = System.currentTimeMillis(),
            updatedBy = userRole.displayName
        )
        list.add(updated)
        _allSensorStatuses.value = list

        val docId = "${cuartelId}_${sensorType}"
        try {
            firestore.collection("sensors").document(docId).set(
                mapOf(
                    "cuartelId" to cuartelId,
                    "sensorType" to sensorType,
                    "status" to status,
                    "timestamp" to updated.lastUpdatedTimestamp,
                    "updatedBy" to userRole.displayName
                )
            ).await()
        } catch (_: Exception) {}

        logEvent(
            userRole.displayName,
            "Cambio de estado sensor '$sensorType' en $cuartelId a '$status'",
            cuartelId
        )
    }

    suspend fun seedDefaultSensorsIfNeeded() = withContext(Dispatchers.IO) {
        if (_allSensorStatuses.value.isEmpty()) {
            try {
                val snapshot = firestore.collection("sensors").get().await()
                if (!snapshot.isEmpty) {
                    val cloudSensors = snapshot.documents.mapNotNull { doc ->
                        val cuartelId = doc.getString("cuartelId") ?: return@mapNotNull null
                        val sensorType = doc.getString("sensorType") ?: return@mapNotNull null
                        SensorStatusEntity(
                            cuartelId = cuartelId,
                            sensorType = sensorType,
                            status = doc.getString("status") ?: "OK",
                            lastUpdatedTimestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                            updatedBy = doc.getString("updatedBy")
                        )
                    }
                    if (cloudSensors.isNotEmpty()) {
                        _allSensorStatuses.value = cloudSensors
                        return@withContext
                    }
                }
            } catch (_: Exception) {}

            val sensorTypes = listOf("HUMEDAD", "TEMPERATURA", "ESTANQUE", "CAUDAL")
            val defaults = mutableListOf<SensorStatusEntity>()
            cuarteles.forEach { cuartel ->
                sensorTypes.forEach { st ->
                    defaults.add(SensorStatusEntity(cuartelId = cuartel.id, sensorType = st, status = "OK"))
                }
            }
            _allSensorStatuses.value = defaults

            try {
                defaults.forEach { s ->
                    val docId = "${s.cuartelId}_${s.sensorType}"
                    firestore.collection("sensors").document(docId).set(
                        mapOf(
                            "cuartelId" to s.cuartelId,
                            "sensorType" to s.sensorType,
                            "status" to s.status,
                            "timestamp" to s.lastUpdatedTimestamp,
                            "updatedBy" to "SISTEMA"
                        )
                    ).await()
                }
            } catch (_: Exception) {}
        }
    }
}

