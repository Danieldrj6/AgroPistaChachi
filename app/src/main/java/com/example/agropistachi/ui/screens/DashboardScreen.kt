package com.example.agropistachi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agropistachi.data.local.AlertEntity
import com.example.agropistachi.data.model.UserRole
import com.example.agropistachi.ui.AgroAlertaViewModel
import com.example.agropistachi.ui.CuartelStatus
import com.example.agropistachi.ui.ExecutiveSummary
import com.example.agropistachi.ui.SensorHealth
import com.example.agropistachi.ui.components.MetricGaugeCard
import com.example.agropistachi.ui.getSensorHealthList
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: AgroAlertaViewModel,
    onSelectCuartel: (String) -> Unit
) {
    val cuartelesStatus by viewModel.cuartelesStatus.collectAsState()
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Logged In User Session Header
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Agrícola FRUTIS (Buin)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "MODO: ${userRole.displayName.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // IoT Simulation Control Card
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSimulating) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isSimulating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CellTower,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Simulador IoT SCADA",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isSimulating) "Lecturas en tiempo real activas" else "Inactivo (Pulse para simular)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isSimulating,
                            onCheckedChange = { viewModel.toggleTelemetrySimulation() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }

            // Active critical alerts banner if present (Hidden for TECNICO)
            if (activeAlerts.isNotEmpty() && userRole != UserRole.TECNICO) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AcUnit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Alertas Críticas Activas: ${activeAlerts.size}",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // RENDER ROLE-SPECIFIC VIEWS
            when (userRole) {
                UserRole.SUPERVISOR -> {
                    items(cuartelesStatus, key = { "sup_${it.cuartel.id}" }) { status ->
                        SupervisorCuartelCard(
                            status = status,
                            onToggleActuator = { type, state -> viewModel.toggleActuator(status.cuartel.id, type, state) },
                            onClick = { onSelectCuartel(status.cuartel.id) }
                        )
                    }
                }

                UserRole.TECNICO -> {
                    items(cuartelesStatus, key = { "tec_${it.cuartel.id}" }) { status ->
                        TecnicoSensorStatusCard(
                            status = status,
                            onUpdateSensorStatus = { sensorType, newStatus ->
                                viewModel.updateSensorStatus(status.cuartel.id, sensorType, newStatus)
                            },
                            onClick = { onSelectCuartel(status.cuartel.id) }
                        )
                    }
                }

                UserRole.GERENCIA -> {
                    item {
                        GerenteSummaryCard(summary = executiveSummary)
                    }
                    item {
                        Text(
                            text = "Resumen por Cuartel y Cultivo",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 2.dp)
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${status.cuartel.cropType} · ${status.cuartel.areaHectares} Has",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Detalle", tint = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.height(10.dp))

            val sensorList = status.getSensorHealthList()
            val mantenimientoCount = sensorList.count { it.status == "MANTENIMIENTO" }
            val fallandoCount = sensorList.count { it.status == "FALLANDO" }

            if (mantenimientoCount > 0 || fallandoCount > 0) {
                Surface(
                    color = if (fallandoCount > 0) Color(0xFFFFEBEE) else Color(0xFFFFF3E0),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (fallandoCount > 0) Color(0xFFD32F2F) else Color(0xFFE65100)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    val summaryText = buildString {
                        if (fallandoCount > 0) append("🚨 $fallandoCount sensor(es) fallando")
                        if (fallandoCount > 0 && mantenimientoCount > 0) append(" · ")
                        if (mantenimientoCount > 0) append("⚠️ $mantenimientoCount en mantenimiento")
                    }
                    Text(
                        text = summaryText,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = if (fallandoCount > 0) Color(0xFFD32F2F) else Color(0xFFE65100),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Text(
                text = "PARÁMETROS DE SENSORES",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricGaugeCard(
                    title = "Humedad",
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
                    title = "Estanque",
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

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "MANDOS DE ACTUADORES EN TERRENO",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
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
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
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
                        .background(if (active) MaterialTheme.colorScheme.primary else Color(0xFF78909C))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (active) "ENCENDIDO" else "APAGADO",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (active) MaterialTheme.colorScheme.primary else Color(0xFF78909C),
                    modifier = Modifier.padding(end = 8.dp)
                )
                Switch(
                    checked = active,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = if (isAlertStyle) Color(0xFFE65100) else MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
    }
}

@Composable
fun TecnicoSensorStatusCard(
    status: CuartelStatus,
    onUpdateSensorStatus: (String, String) -> Unit,
    onClick: () -> Unit
) {
    val sensorHealthList = status.getSensorHealthList()
    val mantenimientoCount = sensorHealthList.count { it.status == "MANTENIMIENTO" }
    val fallandoCount = sensorHealthList.count { it.status == "FALLANDO" }
    val okCount = sensorHealthList.count { it.status == "OK" }

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${status.cuartel.cropType} · Tocar para ver e ingresar estados",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Detalle",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = when {
                    fallandoCount > 0 -> Color(0xFFFFEBEE)
                    mantenimientoCount > 0 -> Color(0xFFFFF3E0)
                    else -> MaterialTheme.colorScheme.primaryContainer
                },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    when {
                        fallandoCount > 0 -> Color(0xFFD32F2F)
                        mantenimientoCount > 0 -> Color(0xFFE65100)
                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                val summaryText = when {
                    fallandoCount > 0 && mantenimientoCount > 0 -> "🚨 $fallandoCount Fallando · ⚠️ $mantenimientoCount En Mantenimiento"
                    fallandoCount > 0 -> "🚨 $fallandoCount Sensor(es) Fallando"
                    mantenimientoCount > 0 -> "⚠️ $mantenimientoCount Sensor(es) en Mantenimiento"
                    else -> "✅ Todos los Sensores OK ($okCount/4)"
                }
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        fallandoCount > 0 -> Color(0xFFD32F2F)
                        mantenimientoCount > 0 -> Color(0xFFE65100)
                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun GerenteSummaryCard(summary: ExecutiveSummary) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MÉTRICAS CONSOLIDADAS DEL PREDIO",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "EN VIVO",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GerenteKpiBox(
                    title = "Superficie",
                    value = String.format(Locale.getDefault(), "%.1f Has", summary.totalHectares),
                    subtitle = "4 Cuarteles",
                    accentColor = Color(0xFF2E7D32),
                    icon = Icons.Default.Agriculture,
                    modifier = Modifier.weight(1f)
                )

                GerenteKpiBox(
                    title = "Humedad Prom.",
                    value = String.format(Locale.getDefault(), "%.1f%%", summary.avgSoilHumidity),
                    subtitle = "Suelo predial",
                    accentColor = Color(0xFF0288D1),
                    icon = Icons.Default.WaterDrop,
                    modifier = Modifier.weight(1f)
                )

                GerenteKpiBox(
                    title = "Temp. Prom.",
                    value = String.format(Locale.getDefault(), "%.1f °C", summary.avgTemperature),
                    subtitle = "Ambiente",
                    accentColor = if (summary.avgTemperature < 2.0) Color(0xFFD32F2F) else Color(0xFFE65100),
                    icon = Icons.Default.Thermostat,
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
                    subtitle = "Estanques",
                    accentColor = Color(0xFF00796B),
                    icon = Icons.Default.Opacity,
                    modifier = Modifier.weight(1f)
                )

                GerenteKpiBox(
                    title = "Caudal Total",
                    value = String.format(Locale.getDefault(), "%.1f L/s", summary.totalFlowRate),
                    subtitle = "Consumo activo",
                    accentColor = Color(0xFF5D4037),
                    icon = Icons.Default.Speed,
                    modifier = Modifier.weight(1f)
                )

                GerenteKpiBox(
                    title = "Actuadores",
                    value = "${summary.totalActuatorsActive} Act.",
                    subtitle = "Bombas / Riego",
                    accentColor = Color(0xFFE65100),
                    icon = Icons.Default.Tune,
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
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        color = accentColor.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${status.cuartel.cropType} · ${status.cuartel.areaHectares} Has",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = if (status.activeAlertsCount > 0) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (status.activeAlertsCount > 0) "ALERTA" else "ÓPTIMO",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = if (status.activeAlertsCount > 0) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "HUMEDAD", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f%%", telemetry?.soilHumidityPercent ?: 0.0),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text(text = "TEMP", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f°C", telemetry?.temperatureCelsius ?: 0.0),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text(text = "ESTANQUE", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f%%", telemetry?.tankLevelPercent ?: 0.0),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text(text = "ESTADO", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = if (actuator?.electrovalvulaOpen == true) "REGANDO" else "REPOSO",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = if (actuator?.electrovalvulaOpen == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
