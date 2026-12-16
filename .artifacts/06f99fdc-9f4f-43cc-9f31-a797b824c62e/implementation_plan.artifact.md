# Rediseño Frontend: Agropistachi (Botanical Agritech Aesthetic)

Transformación completa del diseño visual y de interacción de la aplicación **Agropistachi** para eliminar cualquier estética genérica ("AI slop", fuentes predeterminadas, gradientes morados repetitivos) y establecer una identidad visual coherente, distintiva y de alta gama inspirada en la agricultura de precisión de pistachos y sistemas de control IoT botánicos.

## Objetivos del Rediseño

1. **Tipografía Distintiva**:
   - Cabeceras y títulos con `FontFamily.Serif` y pesos elegantes (`FontWeight.Light`, `FontWeight.Bold`) para transmitir la naturaleza biológica y artesanal del cultivo.
   - Datos, métricas y telemetría con `FontFamily.Monospace` para evocar precisión técnica e instrumental de sensores SCADA.
   - Eliminación total de fuentes genéricas (Inter, Roboto, Arial).

2. **Paleta de Color y Tema Botánico-Agronómico**:
   - **Modo Oscuro (Obsidian Botany)**:
     - Fondo: Carbón vegetal profundo / Obsidiana (`#0B1310`).
     - Acento Primario: Verde Pistacho Esmeralda (`#52B788` / `#74C69D`).
     - Acentos de Estado y Alerta: Cobre Arcilloso / Terracota (`#D4A373` / `#E07A5F`).
     - Superficies: Tarjetas de vidrio esmerilado oscuro con bordes luminosos tenues (`#14221A`).
   - **Modo Claro (Organic Parchment)**:
     - Fondo: Lino orgánico / Pergamino natural (`#F7F9F6`).
     - Acento Primario: Verde Bosque Profundo (`#1B4332`).
     - Acento Secundario: Bronce agronómico (`#8D6B4F`).

3. **Fondos Atmosféricos y Profundidad**:
   - Gradientes radiales sutiles y tarjetas multicapa con sombras y bordes estilizados para evitar superficies planas.

4. **Movimiento y Dinamismo**:
   - Transiciones escalonadas (staggered entry animations) en el Dashboard y detalles de telemetría para un impacto visual fluido y orquestado.

## Proposed Changes

### [Theme & Typography]
- #### [MODIFY] [Color.kt](file:///C:/Users/danie/AndroidStudioProjects/AgroPistaChachi/app/src/main/java/com/example/agropistachi/ui/theme/Color.kt)
  - Definición de la paleta botánica (Obsidian Botany, Pistachio Emerald, Terracotta Soil, Organic Parchment).
- #### [MODIFY] [Type.kt](file:///C:/Users/danie/AndroidStudioProjects/AgroPistaChachi/app/src/main/java/com/example/agropistachi/ui/theme/Type.kt)
  - Configuración tipográfica con `FontFamily.Serif` para títulos y `FontFamily.Monospace` para datos numéricos y telemetría.
- #### [MODIFY] [Theme.kt](file:///C:/Users/danie/AndroidStudioProjects/AgroPistaChachi/app/src/main/java/com/example/agropistachi/ui/theme/Theme.kt)
  - Actualización de esquemas `darkColorScheme` y `lightColorScheme` con la nueva identidad visual.

### [UI Components & Screens]
- #### [MODIFY] [CommonUi.kt](file:///C:/Users/danie/AndroidStudioProjects/AgroPistaChachi/app/src/main/java/com/example/agropistachi/ui/components/CommonUi.kt)
  - Rediseño de componentes reutilizables (`ConnectionPill`, `RoleBadge`, `MetricGaugeCard`) con estética botánica, bordes sutiles y tipografía monospace.
- #### [MODIFY] [DashboardScreen.kt](file:///C:/Users/danie/AndroidStudioProjects/AgroPistaChachi/app/src/main/java/com/example/agropistachi/ui/screens/DashboardScreen.kt)
  - Implementación de fondo atmosférico con gradiente, animaciones de entrada escalonadas, y tarjetas de telemetría refinadas.
- #### [MODIFY] [TelemetryDetailScreen.kt](file:///C:/Users/danie/AndroidStudioProjects/AgroPistaChachi/app/src/main/java/com/example/agropistachi/ui/screens/TelemetryDetailScreen.kt)
  - Refinamiento visual para gráficos de sensores e indicadores de riego con estética SCADA / Agritech.
- #### [MODIFY] [LoginScreen.kt](file:///C:/Users/danie/AndroidStudioProjects/AgroPistaChachi/app/src/main/java/com/example/agropistachi/ui/screens/LoginScreen.kt)
  - Pantalla de acceso con atmósfera botánica, tipografía elegante y diseño limpio.

## Verification Plan

### Automated Tests
- Ejecutar compilación con gradle (`app:assembleDebug`) para asegurar cero errores de sintaxis o referencias.
- Ejecutar pruebas unitarias existentes.

### Manual Verification
- Inspeccionar visualmente la aplicación desplegada en el emulador/dispositivo para verificar la coherencia de colores, tipografías Serif/Monospace y animaciones fluidas.
