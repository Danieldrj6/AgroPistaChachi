package com.example.agropistachi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agropistachi.data.local.AlertEntity
import com.example.agropistachi.data.model.UserRole
import com.example.agropistachi.ui.AgroAlertaViewModel
import com.example.agropistachi.ui.CuartelStatus
import com.example.agropistachi.ui.ExecutiveSummary
import com.example.agropistachi.ui.components.MetricGaugeCard
import com.example.agropistachi.ui.components.RoleBadge
import com.example.agropistachi.ui.getSensorHealthList
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: AgroAlertaViewModel,
    onSelectCuartel: (String) -> Unit
) {
    val cuartelesStatus by viewModel.cuartelesStatus.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val userRole by viewModel.currentUserRole.collectAsState()
    val activeAlerts by viewModel.activeAlerts.collectAsState()
    val executiveSummary by viewModel.executiveSummary.collectAsState()
    val isSimulating by viewModel.isSimulatingTelemetry.collectAsState()
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(500)) + slideInVertically(animationSpec = tween(500), initialOffsetY = { 80 })
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Logged In User Session Header (Strictly derived from logged-in user)
            item {
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Agrícola FRUTIS (Buin)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Usuario conectado: ${currentUser?.fullName ?: "Usuario"} (@${currentUser?.username ?: ""})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            RoleBadge(role = userRole)
                        }
                    }
                }
            }

            // IoT Simulation Control Card
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSimulating) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CellTower,
                                contentDescription = null,
                                tint = if (isSimulating) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Simulador IoT SCADA",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isSimulating) Color(0xFF1B5E20) else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isSimulating) "Generando lecturas en tiempo real" else "Inactivo (Pulse para simular telemetría)",
                                    fontSize = 11.sp,
                                    color = if (isSimulating) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isSimulating,
                            onCheckedChange = { viewModel.toggleTelemetrySimulation() }
                        )
                    }
                }
            }

            // Active critical alerts banner if present
            if (activeAlerts.isNotEmpty()) {
                item {
                    Surface(
                        color = Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF5350)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AcUnit,
                                contentDescription = null,
                                tint = Color(0xFFD32F2F),
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "⚠️ Alertas Críticas Activas (${activeAlerts.size})",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB71C1C),
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = activeAlerts.firstOrNull()?.message ?: "Revisar panel de alertas",
                                    fontSize = 11.sp,
                                    color = Color(0xFFC62828)
                                )
                            }
                        }
                    }
                }
            }

            // RENDER EXCLUSIVELY THE VIEW FOR THE LOGGED-IN ROLE
            when (userRole) {
                UserRole.SUPERVISOR -> {
                    item {
                        SupervisorHeaderBanner()
                    }
                    items(cuartelesStatus, key = { "sup_${it.cuartel.id}" }) { status ->
                        SupervisorCuartelCard(
                            status = status,
                            onToggleActuator = { type, state -> viewModel.toggleActuator(status.cuartel.id, type, state) },
                            onClick = { onSelectCuartel(status.cuartel.id) }
                        )
                    }
                }

                UserRole.TECNICO -> {
                    item {
                        TecnicoHeaderBanner(activeAlertsCount = activeAlerts.size)
                    }
                    item {
                        TecnicoErrorsCard(alerts = activeAlerts, onAcknowledge = { viewModel.acknowledgeAlert(it) })
                    }
                    items(cuartelesStatus, key = { "tec_${it.cuartel.id}" }) { status ->
                        TecnicoSensorStatusCard(
                            status = status,
                            onClick = { onSelectCuartel(status.cuartel.id) }
                        )
                    }
                }

                UserRole.GERENCIA -> {
                    item {
                        GerenteHeaderBanner()
                    }
                    item {
                        GerenteSummaryCard(summary = executiveSummary)
                    }
                    item {
                        Text(
                            text = "Resumen por Cuartel y Cultivo",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(cuartelesStatus, key = { "ger_${it.cuartel.id}" }) { status ->
                        GerenteCuartelSummaryCard(
                            status = status,
                            onClick = { onSelectCuartel(status.cuartel.id) }
                        )
                    }
                }

                UserRole.ASTI_TEAM -> {
                    item {
                        SupervisorHeaderBanner()
                    }
                    item {
                        GerenteSummaryCard(summary = executiveSummary)
                    }
                    items(cuartelesStatus, key = { "asti_${it.cuartel.id}" }) { status ->
                        SupervisorCuartelCard(
                            status = status,
                            onToggleActuator = { type, state -> viewModel.toggleActuator(status.cuartel.id, type, state) },
                            onClick = { onSelectCuartel(status.cuartel.id) }
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------
// SUPERVISOR VIEW COMPONENTS: Focus on Sensor Parameters & Actuators
// -----------------------------------------------------------------------
@Composable
fun SupervisorHeaderBanner() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = null,
                tint = Color(0xFF1B5E20),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Vista Exclusiva Supervisor · Parámetros y Actuadores",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1B5E20)
                )
                Text(
                    text = "Solo parámetros de sensores (humedad, temperatura, estanque, caudal) y control de actuadores.",
                    fontSize = 11.sp,
                    color = Color(0xFF2E7D32)
                )
            }
        }
    }
}

@Composable
fun SupervisorCuartelCard(
    status: CuartelStatus,
    onToggleActuator: (String, Boolean) -> Unit,
    onClick: () -> Unit
) {
    val telemetry = status.telemetry
    val actuator = status.actuator
    val temp = telemetry?.temperatureCelsius ?: 0.0

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = status.cuartel.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${status.cuartel.cropType} · ${status.cuartel.areaHectares} Has",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Detalle")
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Section: Sensor Parameters Gauges
            Text(
                text = "PARÁMETROS DE SENSORES",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricGaugeCard(
                    title = "Humedad Suelo",
                    valueString = String.format(Locale.getDefault(), "%.1f", telemetry?.soilHumidityPercent ?: 0.0),
                    progress = ((telemetry?.soilHumidityPercent ?: 0.0) / 100.0).toFloat(),
                    unit = "%",
                    barColor = Color(0xFF0288D1),
                    modifier = Modifier.weight(1f)
                )

                MetricGaugeCard(
                    title = "Temperatura",
                    valueString = String.format(Locale.getDefault(), "%.1f", temp),
                    progress = (((temp + 5) / 40.0)).toFloat(),
                    unit = "°C",
                    barColor = if (temp <= 0) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                )

                MetricGaugeCard(
                    title = "Estanque Agua",
                    valueString = String.format(Locale.getDefault(), "%.1f", telemetry?.tankLevelPercent ?: 0.0),
                    progress = ((telemetry?.tankLevelPercent ?: 0.0) / 100.0).toFloat(),
                    unit = "%",
                    barColor = if ((telemetry?.tankLevelPercent ?: 0.0) < 20) Color(0xFFE65100) else Color(0xFF00796B),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricGaugeCard(
                    title = "Caudal Riego",
                    valueString = String.format(Locale.getDefault(), "%.1f", telemetry?.flowRateLps ?: 0.0),
                    progress = ((telemetry?.flowRateLps ?: 0.0) / 30.0).toFloat(),
                    unit = "L/s",
                    barColor = Color(0xFF5D4037),
                    modifier = Modifier.weight(1f)
                )

                MetricGaugeCard(
                    title = "Rad. Solar",
                    valueString = String.format(Locale.getDefault(), "%.0f", telemetry?.solarRadiationWM2 ?: 0.0),
                    progress = ((telemetry?.solarRadiationWM2 ?: 0.0) / 1000.0).toFloat(),
                    unit = "W/m²",
                    barColor = Color(0xFFF57C00),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Section: Actuator Control Switches
            Text(
                text = "MANDOS DE ACTUADORES EN TERRENO",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ActuatorToggleRow(
                    label = "Electroválvula de Riego",
                    active = actuator?.electrovalvulaOpen == true,
                    onToggle = { onToggleActuator("electrovalvula", actuator?.electrovalvulaOpen == true) }
                )
                ActuatorToggleRow(
                    label = "Bomba de Impulsión",
                    active = actuator?.bombaImpulsionActive == true,
                    onToggle = { onToggleActuator("bomba", actuator?.bombaImpulsionActive == true) }
                )
                ActuatorToggleRow(
                    label = "Sistema Anti-Heladas",
                    active = actuator?.sistemaAntiHeladasActive == true,
                    isAlertStyle = true,
                    onToggle = { onToggleActuator("antihelada", actuator?.sistemaAntiHeladasActive == true) }
                )
            }
        }
    }
}

@Composable
fun ActuatorToggleRow(
    label: String,
    active: Boolean,
    isAlertStyle: Boolean = false,
    onToggle: () -> Unit
) {
    Surface(
        color = if (active) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (active) Color(0xFF2E7D32) else Color(0xFF78909C))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (active) "ENCENDIDO" else "APAGADO",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (active) Color(0xFF2E7D32) else Color(0xFF78909C),
                    modifier = Modifier.padding(end = 8.dp)
                )
                Switch(
                    checked = active,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = if (isAlertStyle) Color(0xFFE65100) else Color(0xFF2E7D32)
                    )
                )
            }
        }
    }
}

// -----------------------------------------------------------------------
// TECNICO VIEW COMPONENTS: Focus on Sensor Status, Errors & Diagnostics
// -----------------------------------------------------------------------
@Composable
fun TecnicoHeaderBanner(activeAlertsCount: Int) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Build,
                contentDescription = null,
                tint = Color(0xFFE65100),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Vista Exclusiva Técnico · Estado de Sensores y Errores",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFFE65100)
                )
                Text(
                    text = if (activeAlertsCount > 0)
                        "Atención: $activeAlertsCount error(es) de sensores o terreno pendiente(s)."
                    else
                        "Solo estado de los sensores, diagnóstico de hardware e incidencias y errores.",
                    fontSize = 11.sp,
                    color = Color(0xFFEF6C00)
                )
            }
        }
    }
}

@Composable
fun TecnicoErrorsCard(
    alerts: List<AlertEntity>,
    onAcknowledge: (AlertEntity) -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD32F2F))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Registro de Errores y Alertas Técnicas (${alerts.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (alerts.isEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Todos los sensores e instrumental operan sin errores detectados.",
                        fontSize = 12.sp,
                        color = Color(0xFF2E7D32)
                    )
                }
            } else {
                alerts.take(3).forEach { alert ->
                    Surface(
                        color = Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = alert.cuartelName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFFB71C1C)
                                )
                                Text(
                                    text = alert.type,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD32F2F)
                                )
                            }
                            Text(text = alert.message, fontSize = 11.sp, color = Color(0xFFC62828))
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { onAcknowledge(alert) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Registrar Solución Técnica", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TecnicoSensorStatusCard(
    status: CuartelStatus,
    onClick: () -> Unit
) {
    val sensorHealthList = status.getSensorHealthList()
    val hasError = sensorHealthList.any { !it.isOk }

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = status.cuartel.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Nodo IoT SCADA · Frecuencia: 5s",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = if (hasError) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (hasError) "REQUIERE ATENCIÓN" else "SENSORES OK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (hasError) Color(0xFFC62828) else Color(0xFF2E7D32),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "DIAGNÓSTICO DE SENSORES EN TERRENO",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))

            sensorHealthList.forEach { health ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (health.isOk) Color(0xFF2E7D32) else Color(0xFFD32F2F))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = health.sensorName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = health.statusText,
                                fontSize = 10.sp,
                                color = if (health.isOk) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                        }
                    }

                    Text(
                        text = health.valueText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------
// GERENTE VIEW COMPONENTS: Focus on Data Summary & Executive KPIs
// -----------------------------------------------------------------------
@Composable
fun GerenteHeaderBanner() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.BarChart,
                contentDescription = null,
                tint = Color(0xFF1565C0),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Vista Exclusiva Gerente · Resumen de los Datos",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1565C0)
                )
                Text(
                    text = "Resumen de los datos y métricas consolidadas del predio.",
                    fontSize = 11.sp,
                    color = Color(0xFF1976D2)
                )
            }
        }
    }
}

@Composable
fun GerenteSummaryCard(summary: ExecutiveSummary) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "MÉTRICAS CONSOLIDADAS DEL PREDIO",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GerenteKpiBox(
                    title = "Superficie",
                    value = String.format(Locale.getDefault(), "%.1f Has", summary.totalHectares),
                    subtitle = "4 Cuarteles",
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                )

                GerenteKpiBox(
                    title = "Humedad Prom.",
                    value = String.format(Locale.getDefault(), "%.1f%%", summary.avgSoilHumidity),
                    subtitle = "Suelo predial",
                    color = Color(0xFF0288D1),
                    modifier = Modifier.weight(1f)
                )

                GerenteKpiBox(
                    title = "Temp. Prom.",
                    value = String.format(Locale.getDefault(), "%.1f °C", summary.avgTemperature),
                    subtitle = "T° ambiente",
                    color = if (summary.avgTemperature < 2.0) Color(0xFFD32F2F) else Color(0xFF1565C0),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GerenteKpiBox(
                    title = "Reserva Agua",
                    value = String.format(Locale.getDefault(), "%.1f%%", summary.avgTankLevel),
                    subtitle = "Estanques globales",
                    color = Color(0xFF00796B),
                    modifier = Modifier.weight(1f)
                )

                GerenteKpiBox(
                    title = "Caudal Total",
                    value = String.format(Locale.getDefault(), "%.1f L/s", summary.totalFlowRate),
                    subtitle = "Consumo activo",
                    color = Color(0xFF5D4037),
                    modifier = Modifier.weight(1f)
                )

                GerenteKpiBox(
                    title = "Actuadores",
                    value = "${summary.totalActuatorsActive} Activos",
                    subtitle = "Bombas / Riego",
                    color = Color(0xFFE65100),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun GerenteKpiBox(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = title, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = subtitle, fontSize = 9.sp, color = color.copy(alpha = 0.8f))
        }
    }
}

@Composable
fun GerenteCuartelSummaryCard(
    status: CuartelStatus,
    onClick: () -> Unit
) {
    val telemetry = status.telemetry
    val actuator = status.actuator

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = status.cuartel.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Cultivo: ${status.cuartel.cropType} · Superficie: ${status.cuartel.areaHectares} Has",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = if (status.activeAlertsCount > 0) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (status.activeAlertsCount > 0) "ALERTA (${status.activeAlertsCount})" else "ÓPTIMO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (status.activeAlertsCount > 0) Color(0xFFC62828) else Color(0xFF2E7D32),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Humedad Suelo", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f%%", telemetry?.soilHumidityPercent ?: 0.0),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Column {
                    Text(text = "Temperatura", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f °C", telemetry?.temperatureCelsius ?: 0.0),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Column {
                    Text(text = "Estanque", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f%%", telemetry?.tankLevelPercent ?: 0.0),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Column {
                    Text(text = "Estado Riego", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = if (actuator?.electrovalvulaOpen == true) "REGANDO" else "REPOSO",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (actuator?.electrovalvulaOpen == true) Color(0xFF0288D1) else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
