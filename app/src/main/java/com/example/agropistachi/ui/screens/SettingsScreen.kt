package com.example.agropistachi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agropistachi.ui.AgroAlertaViewModel
import com.example.agropistachi.ui.components.RoleBadge

@Composable
fun SettingsScreen(viewModel: AgroAlertaViewModel) {
    val isOnline by viewModel.isOnline.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val isNotificationsEnabled by viewModel.isNotificationsEnabled.collectAsState()
    val thresholds by viewModel.allThresholds.collectAsState()

    var selectedCuartelId by remember { mutableStateOf("C1") }
    val currentThreshold = thresholds.find { it.cuartelId == selectedCuartelId }

    var soilInput by remember(currentThreshold) { mutableStateOf(currentThreshold?.minSoilHumidityPercent?.toString() ?: "20.0") }
    var tempInput by remember(currentThreshold) { mutableStateOf(currentThreshold?.minTemperatureCelsius?.toString() ?: "0.0") }
    var tankInput by remember(currentThreshold) { mutableStateOf(currentThreshold?.minTankLevelPercent?.toString() ?: "25.0") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Threshold Configuration by Location
        item {
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Umbrales de Alertas por Ubicación (Cuartel)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("C1", "C2", "C3", "C4").forEach { id ->
                            OutlinedButton(
                                onClick = {
                                    selectedCuartelId = id
                                    thresholds.find { it.cuartelId == id }?.let { t ->
                                        soilInput = t.minSoilHumidityPercent.toString()
                                        tempInput = t.minTemperatureCelsius.toString()
                                        tankInput = t.minTankLevelPercent.toString()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = if (selectedCuartelId == id) ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFF1B5E20), contentColor = Color.White) else ButtonDefaults.outlinedButtonColors()
                            ) {
                                Text(id, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Configurando Cuartel: $selectedCuartelId",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = soilInput,
                        onValueChange = { soilInput = it },
                        label = { Text("Umbral Mín. Humedad Suelo (%)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = tempInput,
                        onValueChange = { tempInput = it },
                        label = { Text("Umbral Alarma Helada (°C)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = tankInput,
                        onValueChange = { tankInput = it },
                        label = { Text("Umbral Mín. Nivel Estanque (%)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val soil = soilInput.toDoubleOrNull() ?: 20.0
                            val temp = tempInput.toDoubleOrNull() ?: 0.0
                            val tank = tankInput.toDoubleOrNull() ?: 25.0
                            viewModel.updateThreshold(selectedCuartelId, soil, temp, tank)
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Guardar Umbrales en Firestore")
                    }
                }
            }
        }

        // Notifications Toggle Card
        item {
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isNotificationsEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = "Notificaciones Push de Alertas", fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (isNotificationsEnabled) "Activas: Recibiendo avisos críticos en terreno" else "Desactivadas: Sin notificaciones push",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = isNotificationsEnabled,
                            onCheckedChange = { viewModel.toggleNotifications(it) }
                        )
                    }
                }
            }
        }

        // Connectivity & SCADA Sync Mode
        item {
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CellTower, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = "Conectividad en Terreno", fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (isOnline) "Modo Online (Sincronización Firestore Cloud)" else "Modo Offline (Caché Local Room)",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = isOnline,
                            onCheckedChange = { viewModel.setOnlineMode(it) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.syncData() },
                        enabled = !isSyncing,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Sync, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = if (isSyncing) "Sincronizando..." else "Forzar Sincronización SCADA")
                    }
                }
            }
        }

        // System Architecture & ASTI Info
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Información del Sistema AgroAlerta", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Organización: ASTI (N&A SPA)\n" +
                                "• Cliente: Agrícola FRUTIS (Predio Buin)\n" +
                                "• Plataforma Central: SCADA / Firebase Cloud\n" +
                                "• Arquitectura Móvil: MVVM + Jetpack Compose + Material Design 3\n" +
                                "• Base de Datos Cloud: Cloud Firestore (NoSQL)\n" +
                                "• Conectividad Red: Retrofit (API REST Backend)\n" +
                                "• Sincronización: Firebase Firestore Realtime Cloud\n" +
                                "• Versión MVP: 3.0.0 (Cloud Firestore & Retrofit Build)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}
