package com.example.agropistachi

import com.example.agropistachi.data.local.AlertEntity
import com.example.agropistachi.data.local.TelemetryEntity
import com.example.agropistachi.data.local.UserEntity
import com.example.agropistachi.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias del backend local (Modelos, Entidades Room, Roles y Lógica de Datos AgroAlerta).
 */
class AgroAlertaBackendUnitTest {

    @Test
    fun testUserRolesDefinitions() {
        val supervisor = UserRole.SUPERVISOR
        assertEquals("Supervisor Agrícola", supervisor.displayName)
        assertTrue(supervisor.description.contains("sensores y actuadores"))

        val tecnico = UserRole.TECNICO
        assertEquals("Técnico Mantenimiento", tecnico.displayName)
        assertTrue(tecnico.description.contains("sensores, diagnósticos y errores"))

        val gerencia = UserRole.GERENCIA
        assertEquals("Gerencia Explotación", gerencia.displayName)
        assertTrue(gerencia.description.contains("Resumen ejecutivo"))

        val asti = UserRole.ASTI_TEAM
        assertEquals("Equipo Técnico ASTI", asti.displayName)
    }

    @Test
    fun testTelemetryEntityDataModel() {
        val telemetry = TelemetryEntity(
            cuartelId = "C1",
            soilHumidityPercent = 25.432,
            temperatureCelsius = 14.120,
            relativeHumidityPercent = 78.500,
            solarRadiationWM2 = 450.210,
            tankLevelPercent = 65.400,
            flowRateLps = 12.500
        )

        assertEquals("C1", telemetry.cuartelId)
        assertEquals(25.432, telemetry.soilHumidityPercent, 0.001)
        assertEquals(14.120, telemetry.temperatureCelsius, 0.001)
    }

    @Test
    fun testAlertEntityModel() {
        val alert = AlertEntity(
            cuartelId = "C2",
            cuartelName = "Cuartel 2",
            type = "HELADA",
            severity = "CRITICAL",
            message = "Temperatura bajo 0°C detectada"
        )

        assertEquals("C2", alert.cuartelId)
        assertEquals("HELADA", alert.type)
        assertEquals("CRITICAL", alert.severity)
        assertTrue(!alert.isAcknowledged)
    }

    @Test
    fun testUserEntityCredentialsModel() {
        val user = UserEntity(
            username = "supervisor",
            password = "1234",
            roleName = "SUPERVISOR",
            fullName = "Carlos Supervisor",
            email = "carlos@agricolafrutis.cl",
            phone = "+56911111111"
        )

        assertEquals("supervisor", user.username)
        assertEquals("1234", user.password)
        assertEquals("SUPERVISOR", user.roleName)
    }
}
