# Product

<!-- impeccable:product-schema 1 -->

## Platform

desktop

## Stack

Java 21+ con Java Swing puro estilizado (cero librerías externas, compatible con `build.bat`, `build.sh` y el JAR ejecutable actual).

## Users

- **Estudiantes y docentes (defensa académica ISWZ1103 - Programación II):** Necesitan demostrar de forma clara y visual los 5 módulos POO (M1–M5), sus cálculos matemáticos, validaciones e integridad en cascada.
- **Auditores / administradores TI de PYME (escenario simulado):** Evalúan la superficie de ataque, asignan vulnerabilidades CVSS v3.1, simulan propagación lateral, optimizan el presupuesto de mitigación y emiten el dictamen de cumplimiento.

## Product Purpose

Proveer una interfaz gráfica de escritorio moderna, limpia y responsiva para el **Simulador de Evaluación de Riesgos y Auditoría de Ciberseguridad TI**, conectada directamente a las capas existentes de `modelo` y `negocio` (M1–M5), manteniendo `MenuConsola` accesible vía `--cli`.

## Positioning

Simulador educativo-técnico de ciberseguridad en **Java puro sin dependencias externas**, que unifica inventario de red, cálculo CVSS v3.1, propagación lateral en grafo dirigido, optimización Mochila 0/1 bajo presupuesto y dictamen normativo en un único flujo operativo.

## Operating Context

- Ejecución local desde IntelliJ IDEA o `java -jar dist/SimuladorCiberseguridad.jar` (GUI por defecto; `--cli` para consola).
- Precarga realista del escenario PYME (`DatosIniciales.cargarTopologiaPYME`) con opción de recargar/reiniciar datos de demostración.
- Rama experimental `experimento-gui` aislada de `main`.

## Capabilities and Constraints

- **Alcance completo:** Dashboard ejecutivo + gestión e interacción completa de los 5 módulos:
  - **M1 (`GestorInventario`):** CRUD de activos (`Servidor`, `EstacionTrabajo`, `DispositivoRed`), puertos/servicios, exposición perimetral y confirmaciones de eliminación en cascada.
  - **M2 (`MotorCVSS`):** Catálogo CVE, cálculo CVSS v3.1, asociación/desasociación a activos con verificación SO/puerto y ranking de severidad.
  - **M3 (`SimuladorPropagacion`):** Topología dirigida (`EnlaceRed`), autogeneración de IDs, simulación de efecto dominó (paciente cero + vector) y visualización de radio de explosión.
  - **M4 (`OptimizadorMitigacion`):** Gestión de acciones de mitigación, optimización Mochila 0/1 bajo presupuesto (con/sin ponderación de propagación) y ejecución de parches.
  - **M5 (`AuditoriaService`):** Perfiles de auditoría, cálculo de Score Global, brechas detectadas y dictamen (`Aceptable`, `Riesgo Moderado`, `No Conforme`).
- **Restricción técnica estricta:** Cero librerías externas (sin FlatLaf, sin JavaFX); solo JDK 21 estándar.
- **Integridad:** No duplicar lógica de negocio ni validaciones en la GUI; reutilizar `ValidadorDatos`, `AuditoriaException` y los servicios de `negocio`.
- **Convivencia:** `MenuConsola` permanece intacto y ejecutable con `--cli`.

## Evidence on Hand

- Escenario PYME precargado en `src/com/auditoria/util/DatosIniciales.java`.
- Suite de pruebas automatizadas en `test/com/auditoria/SimuladorTestRunner.java`.
- Documentación de fórmulas y arquitectura en `README.md` y `docs/ProyectoProgramacionEntregable2.pdf`.

## Product Principles

1. **Operación primero (Operate):** Priorizar escaneo rápido de riesgo, jerarquía clara y flujos sin fricción sobre decoración innecesaria.
2. **Integridad de negocio:** Toda validación y cálculo sigue viviendo en `modelo`, `negocio` y `util`; la GUI muestra errores de `AuditoriaException` de forma clara junto al campo o acción.
3. **Transparencia matemática:** Mostrar los resultados clave (CVSS, probabilidad acumulada, mochila 0/1, score global) con desglose comprensible para defensa académica.
4. **Cero dependencias externas:** Estética moderna lograda con `Graphics2D`, tokens de diseño propios y componentes Swing reutilizables.
