package com.example.agropistachi.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agropistachi.data.model.UserRole
import com.example.agropistachi.ui.AgroAlertaViewModel
import com.example.agropistachi.ui.SensorHealth
import com.example.agropistachi.ui.components.RoleBadge
import com.example.agropistachi.ui.getSensorHealthList
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelemetryDetailScreen(
    cuartelId: String,
    viewModel: AgroAlertaViewModel,
    onBack: () -> Unit
) {
    val cuartelesStatus by viewModel.cuartelesStatus.collectAsState()
    val status = cuartelesStatus.find { it.cuartel.id == cuartelId }
    val userRole by viewModel.currentUserRole.collectAsState()

    if (status == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Cuartel no encontrado")
        }
        return
    }

    val telemetry = status.telemetry
    val actuator = status.actuator

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(status.cuartel.name, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    RoleBadge(role = userRole)
                    Spacer(modifier = Modifier.width(12.dp))
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Info Card
            item {
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Cultivo: ${status.cuartel.cropType}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Superficie: ${status.cuartel.areaHectares} Hectáreas · Agrícola FRUTIS (Buin)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // ROLE SPECIFIC VIEW DETAILS
            when (userRole) {
                UserRole.SUPERVISOR, UserRole.ASTI_TEAM -> {
                    // Full Sensor Parameters Grid
                    item {
                        Text(
                            text = "Parámetros de Sensores en Terreno",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SensorMetricCard(
                                title = "Humedad Suelo",
                                value = "${String.format(Locale.getDefault(), "%.3f", telemetry?.soilHumidityPercent ?: 0.0)}%",
                                icon = Icons.Default.WaterDrop,
                                color = Color(0xFF0288D1),
                                modifier = Modifier.weight(1f)
                            )
                            SensorMetricCard(
                                title = "Temperatura",
                                value = "${String.format(Locale.getDefault(), "%.3f", telemetry?.temperatureCelsius ?: 0.0)} °C",
                                icon = Icons.Default.Thermostat,
                                color = if ((telemetry?.temperatureCelsius ?: 0.0) <= 0) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SensorMetricCard(
                                title = "Humedad Relativa",
                                value = "${String.format(Locale.getDefault(), "%.3f", telemetry?.relativeHumidityPercent ?: 0.0)}%",
                                icon = Icons.Default.Opacity,
                                color = Color(0xFF1976D2),
                                modifier = Modifier.weight(1f)
                            )
                            SensorMetricCard(
                                title = "Radiación Solar",
                                value = "${String.format(Locale.getDefault(), "%.3f", telemetry?.solarRadiationWM2 ?: 0.0)} W/m²",
                                icon = Icons.Default.LightMode,
                                color = Color(0xFFF57C00),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SensorMetricCard(
                                title = "Nivel Estanque",
                                value = "${String.format(Locale.getDefault(), "%.1f", telemetry?.tankLevelPercent ?: 0.0)}%",
                                icon = Icons.Default.Water,
                                color = Color(0xFF00796B),
                                modifier = Modifier.weight(1f)
                            )
                            SensorMetricCard(
                                title = "Caudal de Riego",
                                value = "${String.format(Locale.getDefault(), "%.1f", telemetry?.flowRateLps ?: 0.0)} L/s",
                                icon = Icons.Default.Speed,
                                color = Color(0xFF5D4037),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Read-only Sensor Status section for Supervisor
                    item {
                        Text(
                            text = "Estado de Salud de Sensores (Supervisión)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                val healthList = status.getSensorHealthList()
                                healthList.forEach { health ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(
                                                imageVector = if (health.isOk) Icons.Default.CheckCircle else Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = when (health.status) {
                                                    "MANTENIMIENTO" -> Color(0xFFE65100)
                                                    "FALLANDO" -> Color(0xFFD32F2F)
                                                    else -> Color(0xFF2E7D32)
                                                },
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(text = health.sensorName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(text = health.statusText, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Surface(
                                            color = when (health.status) {
                                                "MANTENIMIENTO" -> Color(0xFFFFF3E0)
                                                "FALLANDO" -> Color(0xFFFFEBEE)
                                                else -> Color(0xFFE8F5E9)
                                            },
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                when (health.status) {
                                                    "MANTENIMIENTO" -> Color(0xFFE65100)
                                                    "FALLANDO" -> Color(0xFFD32F2F)
                                                    else -> Color(0xFF2E7D32)
                                                }
                                            )
                                        ) {
                                            Text(
                                                text = health.status,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when (health.status) {
                                                    "MANTENIMIENTO" -> Color(0xFFE65100)
                                                    "FALLANDO" -> Color(0xFFD32F2F)
                                                    else -> Color(0xFF2E7D32)
                                                },
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Actuators Control Switches
                    item {
                        Text(
                            text = "Control Directo de Actuadores",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {
                        ActuatorControlCard(
                            title = "Electroválvulas de Riego",
                            description = "Apertura / cierre de válvulas del $cuartelId",
                            active = actuator?.electrovalvulaOpen == true,
                            onToggle = {
                                viewModel.toggleActuator(cuartelId, "electrovalvula", actuator?.electrovalvulaOpen == true)
                            }
                        )
                    }

                    item {
                        ActuatorControlCard(
                            title = "Bomba de Impulsión",
                            description = "Motor de impulsión de matriz de agua",
                            active = actuator?.bombaImpulsionActive == true,
                            onToggle = {
                                viewModel.toggleActuator(cuartelId, "bomba", actuator?.bombaImpulsionActive == true)
                            }
                        )
                    }

                    item {
                        ActuatorControlCard(
                            title = "Sistema Anti-Heladas",
                            description = "Aspersores de protección contra congelamiento",
                            active = actuator?.sistemaAntiHeladasActive == true,
                            isAlertStyle = true,
                            onToggle = {
                                viewModel.toggleActuator(cuartelId, "antihelada", actuator?.sistemaAntiHeladasActive == true)
                            }
                        )
                    }
                }

                UserRole.TECNICO -> {
                    // Technician diagnostic & status configuration view
                    item {
                        Text(
                            text = "Diagnóstico y Control de Estado de Sensores",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                val healthList = status.getSensorHealthList()
                                healthList.forEach { health ->
                                    TecnicoSensorControlRow(
                                        health = health,
                                        onStatusChange = { newStatus ->
                                            viewModel.updateSensorStatus(cuartelId, health.sensorType, newStatus)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Estado Técnico de Actuadores",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {
                        ActuatorControlCard(
                            title = "Electroválvulas de Riego",
                            description = "Permiso Técnico: Conmutación de prueba de solenoides",
                            active = actuator?.electrovalvulaOpen == true,
                            onToggle = {
                                viewModel.toggleActuator(cuartelId, "electrovalvula", actuator?.electrovalvulaOpen == true)
                            }
                        )
                    }

                    item {
                        ActuatorControlCard(
                            title = "Bomba de Impulsión",
                            description = "Prueba técnica de arranque de motor",
                            active = actuator?.bombaImpulsionActive == true,
                            onToggle = {
                                viewModel.toggleActuator(cuartelId, "bomba", actuator?.bombaImpulsionActive == true)
                            }
                        )
                    }

                    item {
                        ActuatorControlCard(
                            title = "Sistema Anti-Heladas",
                            description = "Prueba de presión y aspersores",
                            active = actuator?.sistemaAntiHeladasActive == true,
                            isAlertStyle = true,
                            onToggle = {
                                viewModel.toggleActuator(cuartelId, "antihelada", actuator?.sistemaAntiHeladasActive == true)
                            }
                        )
                    }
                }

                UserRole.GERENCIA -> {
                    // Manager executive summary view of cuartel
                    item {
                        Text(
                            text = "Resumen de Datos del Cuartel",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "PROMEDIOS Y MÉTRICAS CLAVE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(text = "Humedad Suelo", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(text = String.format(Locale.getDefault(), "%.1f%%", telemetry?.soilHumidityPercent ?: 0.0), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                    Column {
                                        Text(text = "Temperatura", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(text = String.format(Locale.getDefault(), "%.1f °C", telemetry?.temperatureCelsius ?: 0.0), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                    Column {
                                        Text(text = "Estanque Agua", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(text = String.format(Locale.getDefault(), "%.1f%%", telemetry?.tankLevelPercent ?: 0.0), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(text = "Caudal Actual", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(text = String.format(Locale.getDefault(), "%.1f L/s", telemetry?.flowRateLps ?: 0.0), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                    Column {
                                        Text(text = "Estado Riego", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = if (actuator?.electrovalvulaOpen == true) "REGANDO" else "REPOSO",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = if (actuator?.electrovalvulaOpen == true) Color(0xFF0288D1) else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Column {
                                        Text(text = "Anti-Helada", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = if (actuator?.sistemaAntiHeladasActive == true) "ACTIVO" else "INACTIVO",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = if (actuator?.sistemaAntiHeladasActive == true) Color(0xFFE65100) else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SensorMetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = value, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = color)
            }
        }
    }
}

@Composable
fun ActuatorControlCard(
    title: String,
    description: String,
    active: Boolean,
    isAlertStyle: Boolean = false,
    onToggle: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (active && isAlertStyle) Color(0xFFFFF3E0) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text(text = description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = if (active) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (active) "ESTADO: ACTIVADO" else "ESTADO: DESACTIVADO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color(0xFF2E7D32) else Color(0xFFC62828),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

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

@Composable
fun TecnicoSensorControlRow(
    health: SensorHealth,
    onStatusChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            when (health.status) {
                                "MANTENIMIENTO" -> Color(0xFFE65100)
                                "FALLANDO" -> Color(0xFFD32F2F)
                                else -> Color(0xFF2E7D32)
                            }
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = health.sensorName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = health.statusText,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = when (health.status) {
                            "MANTENIMIENTO" -> Color(0xFFE65100)
                            "FALLANDO" -> Color(0xFFD32F2F)
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                }
            }
            Text(
                text = health.valueText,
                style = MaterialTheme.typography.labelLarge,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatusChipButton(
                label = "OK",
                isSelected = health.status == "OK",
                color = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f),
                onClick = { onStatusChange("OK") }
            )
            StatusChipButton(
                label = "MANTENIMIENTO",
                isSelected = health.status == "MANTENIMIENTO",
                color = Color(0xFFE65100),
                modifier = Modifier.weight(1.3f),
                onClick = { onStatusChange("MANTENIMIENTO") }
            )
            StatusChipButton(
                label = "FALLANDO",
                isSelected = health.status == "FALLANDO",
                color = Color(0xFFD32F2F),
                modifier = Modifier.weight(1f),
                onClick = { onStatusChange("FALLANDO") }
            )
        }
    }
}

@Composable
fun StatusChipButton(
    label: String,
    isSelected: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isSelected) color else MaterialTheme.colorScheme.surface,
        contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (isSelected) color else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = modifier
            .height(30.dp)
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
