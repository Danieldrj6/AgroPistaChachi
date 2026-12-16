package com.example.agropistachi.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agropistachi.data.local.ActuatorEntity
import com.example.agropistachi.data.local.AlertEntity
import com.example.agropistachi.data.local.AlertThresholdEntity
import com.example.agropistachi.data.local.EventLogEntity
import com.example.agropistachi.data.local.TelemetryEntity
import com.example.agropistachi.data.local.UserEntity
import com.example.agropistachi.data.model.Cuartel
import com.example.agropistachi.data.model.UserRole
import com.example.agropistachi.data.repository.AgroAlertaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

data class CuartelStatus(
    val cuartel: Cuartel,
    val telemetry: TelemetryEntity?,
    val actuator: ActuatorEntity?,
    val sensorStatuses: Map<String, String> = emptyMap(),
    val activeAlertsCount: Int
)

data class ExecutiveSummary(
    val totalCuarteles: Int = 0,
    val totalHectares: Double = 0.0,
    val avgSoilHumidity: Double = 0.0,
    val avgTemperature: Double = 0.0,
    val avgTankLevel: Double = 0.0,
    val totalFlowRate: Double = 0.0,
    val activeAlertsCount: Int = 0,
    val totalActuatorsActive: Int = 0
)

data class SensorHealth(
    val sensorType: String,
    val sensorName: String,
    val isOk: Boolean,
    val status: String,
    val statusText: String,
    val valueText: String
)

fun CuartelStatus.getSensorHealthList(): List<SensorHealth> {
    val t = telemetry
    val items = listOf(
        Triple("HUMEDAD", "Humedad de Suelo", if (t != null) String.format(Locale.getDefault(), "%.1f%%", t.soilHumidityPercent) else "--"),
        Triple("TEMPERATURA", "Termómetro de Terreno", if (t != null) String.format(Locale.getDefault(), "%.1f °C", t.temperatureCelsius) else "--"),
        Triple("ESTANQUE", "Nivel Estanque Agua", if (t != null) String.format(Locale.getDefault(), "%.1f%%", t.tankLevelPercent) else "--"),
        Triple("CAUDAL", "Caudalímetro Riego", if (t != null) String.format(Locale.getDefault(), "%.1f L/s", t.flowRateLps) else "--")
    )

    return items.map { (type, name, valText) ->
        val currentStatus = sensorStatuses[type] ?: "OK"
        val isOk = when (currentStatus) {
            "MANTENIMIENTO", "FALLANDO" -> false
            else -> when (type) {
                "HUMEDAD" -> t != null && t.soilHumidityPercent >= 15.0
                "TEMPERATURA" -> t != null && t.temperatureCelsius > 0.0
                "ESTANQUE" -> t != null && t.tankLevelPercent >= 20.0
                "CAUDAL" -> t != null && (actuator?.bombaImpulsionActive != true || t.flowRateLps > 1.0)
                else -> true
            }
        }

        val statusText = when (currentStatus) {
            "MANTENIMIENTO" -> "⚠️ En Mantenimiento Técnico"
            "FALLANDO" -> "🚨 Falla en Sensor / Error"
            else -> when (type) {
                "HUMEDAD" -> if (t == null) "Sin Lectura" else if (t.soilHumidityPercent < 15.0) "Alerta: Suelo Seco" else "Operativo · En Rango"
                "TEMPERATURA" -> if (t == null) "Sin Lectura" else if (t.temperatureCelsius <= 0.0) "Alerta: Riesgo Helada" else "Operativo · Temp OK"
                "ESTANQUE" -> if (t == null) "Sin Lectura" else if (t.tankLevelPercent < 20.0) "Alerta: Nivel Crítico < 20%" else "Operativo · Reserva Estanque"
                "CAUDAL" -> if (t == null) "Sin Lectura" else if (actuator?.bombaImpulsionActive == true && t.flowRateLps <= 1.0) "Error: Posible Fuga / Obstrucción" else "Operativo · Caudal Estable"
                else -> "Operativo"
            }
        }

        SensorHealth(
            sensorType = type,
            sensorName = name,
            isOk = isOk,
            status = currentStatus,
            statusText = statusText,
            valueText = valText
        )
    }
}

class AgroAlertaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AgroAlertaRepository(application)

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _currentUserRole = MutableStateFlow(UserRole.SUPERVISOR)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    private val _selectedCuartelId = MutableStateFlow<String?>(null)
    val selectedCuartelId: StateFlow<String?> = _selectedCuartelId.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    val isOnline: StateFlow<Boolean> = repository.isOnline
    val isSyncing: StateFlow<Boolean> = repository.isSyncing
    val isSimulatingTelemetry: StateFlow<Boolean> = repository.isSimulatingTelemetry
    val isNotificationsEnabled: StateFlow<Boolean> = repository.isNotificationsEnabled
    val allThresholds: StateFlow<List<AlertThresholdEntity>> = repository.allThresholds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val activeAlerts: StateFlow<List<AlertEntity>> = repository.activeAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allAlerts: StateFlow<List<AlertEntity>> = repository.allAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val eventLogs: StateFlow<List<EventLogEntity>> = repository.eventLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allSensorStatuses = repository.allSensorStatuses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cuartelesStatus: StateFlow<List<CuartelStatus>> = combine(
        repository.allTelemetry,
        repository.allActuators,
        repository.allSensorStatuses,
        repository.activeAlerts
    ) { telemetries, actuators, sensors, alerts ->
        val telemetryMap = telemetries.associateBy { it.cuartelId }
        val actuatorMap = actuators.associateBy { it.cuartelId }
        val sensorMap = sensors.groupBy { it.cuartelId }
            .mapValues { entry -> entry.value.associate { it.sensorType to it.status } }
        val alertCountMap = alerts.groupBy { it.cuartelId }.mapValues { it.value.size }

        repository.cuarteles.map { cuartel ->
            CuartelStatus(
                cuartel = cuartel,
                telemetry = telemetryMap[cuartel.id],
                actuator = actuatorMap[cuartel.id],
                sensorStatuses = sensorMap[cuartel.id] ?: emptyMap(),
                activeAlertsCount = alertCountMap[cuartel.id] ?: 0
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val executiveSummary: StateFlow<ExecutiveSummary> = combine(
        cuartelesStatus,
        activeAlerts
    ) { statusList, alerts ->
        if (statusList.isEmpty()) {
            ExecutiveSummary()
        } else {
            val count = statusList.size
            val hectares = statusList.map { it.cuartel.areaHectares }.sum()
            val telemetries = statusList.mapNotNull { it.telemetry }
            val avgHum = if (telemetries.isNotEmpty()) telemetries.map { it.soilHumidityPercent }.average() else 0.0
            val avgTemp = if (telemetries.isNotEmpty()) telemetries.map { it.temperatureCelsius }.average() else 0.0
            val avgTank = if (telemetries.isNotEmpty()) telemetries.map { it.tankLevelPercent }.average() else 0.0
            val totalFlow = telemetries.map { it.flowRateLps }.sum()
            val totalActuators = statusList.sumOf { s ->
                (if (s.actuator?.electrovalvulaOpen == true) 1 else 0) +
                (if (s.actuator?.bombaImpulsionActive == true) 1 else 0) +
                (if (s.actuator?.sistemaAntiHeladasActive == true) 1 else 0)
            }
            ExecutiveSummary(
                totalCuarteles = count,
                totalHectares = hectares,
                avgSoilHumidity = avgHum,
                avgTemperature = avgTemp,
                avgTankLevel = avgTank,
                totalFlowRate = totalFlow,
                activeAlertsCount = alerts.size,
                totalActuatorsActive = totalActuators
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExecutiveSummary())

    init {
        viewModelScope.launch {
            repository.seedDefaultUsersIfNeeded()
            repository.seedDefaultThresholdsIfNeeded()
            val savedUser = repository.getSavedUser()
            if (savedUser != null) {
                _currentUser.value = savedUser
                try {
                    _currentUserRole.value = UserRole.valueOf(savedUser.roleName)
                } catch (_: Exception) {}
            }
        }
        syncData()
    }

    fun updateThreshold(cuartelId: String, soil: Double, temp: Double, tank: Double) {
        viewModelScope.launch {
            repository.updateThreshold(cuartelId, soil, temp, tank)
            _userMessage.value = "Umbrales actualizados para $cuartelId"
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        repository.setNotificationsEnabled(enabled)
        _userMessage.value = if (enabled) "🔔 Notificaciones push activadas" else "🔕 Notificaciones push desactivadas"
    }

    fun login(username: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val user = repository.login(username, password)
            if (user != null) {
                _currentUser.value = user
                val role = try {
                    UserRole.valueOf(user.roleName)
                } catch (_: Exception) {
                    UserRole.SUPERVISOR
                }
                _currentUserRole.value = role
                repository.logEvent(role.displayName, "Usuario ${user.fullName} (${user.username}) inició sesión")
                onResult(true, null)
            } else {
                onResult(false, "Credenciales incorrectas. Pruebe usuario y contraseña válidos.")
            }
        }
    }

    fun logout() {
        val user = _currentUser.value
        viewModelScope.launch {
            if (user != null) {
                repository.logEvent(user.fullName, "Cerró sesión")
            }
            repository.logout()
            _currentUser.value = null
            _userMessage.value = "Sesión cerrada correctamente"
        }
    }

    fun updateProfile(fullName: String, email: String, phone: String) {
        val current = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = current.copy(fullName = fullName, email = email, phone = phone)
            repository.updateUser(updated)
            _currentUser.value = updated
            _userMessage.value = "Perfil actualizado en Cloud Firestore"
        }
    }

    fun setRole(role: UserRole) {
        _currentUserRole.value = role
        viewModelScope.launch {
            repository.logEvent(role.displayName, "Cambió perfil de usuario a ${role.displayName}")
        }
    }

    fun setOnlineMode(online: Boolean) {
        repository.setOnlineMode(online)
        _userMessage.value = if (online) "Conectado a Red (Online)" else "Modo Terreno Intermitente (Offline)"
    }

    fun toggleTelemetrySimulation() {
        val newState = !isSimulatingTelemetry.value
        repository.toggleTelemetrySimulation(newState)
        _userMessage.value = if (newState) "📡 Simulador IoT activado (Retrofit ↔ Firestore)" else "Simulador IoT detenido"
    }

    fun selectCuartel(cuartelId: String?) {
        _selectedCuartelId.value = cuartelId
    }

    fun syncData() {
        viewModelScope.launch {
            val result = repository.syncWithBackend()
            result.onSuccess { msg ->
                _userMessage.value = msg
            }.onFailure { err ->
                _userMessage.value = err.message ?: "Error de sincronización"
            }
        }
    }

    fun toggleActuator(cuartelId: String, actuatorType: String, currentState: Boolean) {
        viewModelScope.launch {
            repository.toggleActuator(cuartelId, actuatorType, currentState, _currentUserRole.value)
            _userMessage.value = "Actuador $actuatorType actualizado"
        }
    }

    fun acknowledgeAlert(alert: AlertEntity) {
        viewModelScope.launch {
            repository.acknowledgeAlert(alert, _currentUserRole.value)
            _userMessage.value = "Alerta atendida por ${_currentUserRole.value.displayName}"
        }
    }

    fun simulateCriticalAlert(type: String, cuartelId: String, cuartelName: String) {
        viewModelScope.launch {
            repository.triggerSimulatedCriticalAlert(type, cuartelId, cuartelName)
            _userMessage.value = "¡Alerta Crítica simulada e impulsada al sistema!"
        }
    }

    fun updateSensorStatus(cuartelId: String, sensorType: String, status: String) {
        viewModelScope.launch {
            repository.updateSensorStatus(cuartelId, sensorType, status, _currentUserRole.value)
            val statusLabel = when (status) {
                "MANTENIMIENTO" -> "En Mantenimiento"
                "FALLANDO" -> "Fallando"
                else -> "OK"
            }
            _userMessage.value = "Estado del sensor '$sensorType' en $cuartelId cambiado a $statusLabel"
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }
}
