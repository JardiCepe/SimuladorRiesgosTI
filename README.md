# Simulador de Evaluación de Riesgos y Auditoría de Ciberseguridad TI

[![CI Java - Compilación y Pruebas](https://github.com/JardiCepe/SimuladorRiesgosTI/actions/workflows/ci.yml/badge.svg)](https://github.com/JardiCepe/SimuladorRiesgosTI/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?logo=openjdk&logoColor=white)
![Dependencias](https://img.shields.io/badge/Dependencias-Ninguna%20(Java%20Puro)-1E3A8A)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

Aplicación de consola desarrollada en **Java estándar (sin librerías externas)** para la asignatura **ISWZ1103 - Programación II** (Ingeniería de Software). Modela de extremo a extremo la superficie de ataque, propagación lateral de brechas, priorización presupuestaria de parches y auditoría normativa de una infraestructura TI tipo PYME.

> **Alcance del Entregable N° 2:** Implementa la arquitectura POO completa en tres capas (`modelo`, `negocio`, `interfaz` en modo consola) junto con el paquete de validaciones (`util`), precarga realista de escenario PYME y suite automatizada de pruebas unitarias e integración (`test/`).

---

## Equipo y Módulos Funcionales

| Módulo | Responsabilidad Funcional | Clase Gestora (`negocio`) | Responsable | Rol |
| :---: | :--- | :--- | :--- | :--- |
| **M1** | Inventario de Activos, Puertos y Exposición Perimetral | `GestorInventario` | **Egas Kevin** | Desarrollo |
| **M2** | Catálogo CVE y Motor de Severidad CVSS v3.1 | `MotorCVSS` | **Cáseres Jardi** | Análisis y Diseño |
| **M3** | Topología Dirigida y Simulación de Propagación Lateral | `SimuladorPropagacion` | **Albiño Alexis** | Líder de Proyecto |
| **M4** | Plan de Mitigación y Mochila 0/1 bajo Presupuesto | `OptimizadorMitigacion` | **Fiallos Christian** | Desarrollo |
| **M5** | Reportes de Cumplimiento, Score Global y Dictamen | `AuditoriaService` | **Yunga César** | Pruebas y QA |

---

## Arquitectura e Integración entre Módulos

```mermaid
flowchart LR
    M1["M1: Inventario y Puertos<br/>(GestorInventario)"] -->|Activos, Criticidad y Exposicion| M2["M2: Vulnerabilidades CVSS<br/>(MotorCVSS)"]
    M2 -->|Puntaje CVSS Consolidado| M3["M3: Topologia y Propagacion<br/>(SimuladorPropagacion)"]
    M3 -->|Probabilidad Acumulada| M4["M4: Mochila 0/1 Presupuesto<br/>(OptimizadorMitigacion)"]
    M1 -->|Criticidad y Puertos| M5["M5: Auditoria y Dictamen<br/>(AuditoriaService)"]
    M3 -->|Impacto en Red| M5
    M4 -->|Cobertura de Parches| M5
```

### Diagrama de Clases UML y Documentación

- Documento completo de especificaciones (incluye tablas de requerimientos, fórmulas matemáticas exactas y estructura IDE): **[`docs/ProyectoProgramacionEntregable2.pdf`](docs/ProyectoProgramacionEntregable2.pdf)**

![Diagrama de Clases UML](docs/DiagramaUML.png)

---

## Resumen de Cálculos, Validaciones y Controles de Integridad

### Modelos Matemáticos Implementados
- **M1 — Exposición Perimetral y Criticidad:** Clasifica alertas de puertos en `CRÍTICA` (puertos inseguros como `21`, `23`, `135`, `139`, `445`, `5900` o servicios como Telnet/FTP/SMB/VNC), `MEDIA` y `BAJA`; calcula polimórficamente el factor de criticidad entre `1.00` y `1.90` según el tipo de activo (`Servidor`, `EstacionTrabajo`, `DispositivoRed`).
- **M2 — Severidad CVSS v3.1 y Consolidado:** Calcula `ISS = 1 - (1 - C)(1 - I)(1 - A)`, `Impacto = 6.42 * ISS` y `Explotabilidad = 8.22 * AV * AC * PR * UI` con redondeo superior a 1 decimal, consolidando múltiples vulnerabilidades (`+0.25 * (k - 1)`) y exposición perimetral (`+0.70` Crítica, `+0.30` Media).
- **M3 — Propagación Lateral (Efecto Dominó):** Calcula probabilidad de salto por medio (`Troncal 0.85`, `LAN 0.70`, `WLAN 0.55`), factor de vector (`Ransomware/Worm 1.15`, `Remoto 1.05`) y ejecuta un recorrido recursivo con umbral mínimo acumulado de `0.15`.
- **M4 — Optimización Mochila 0/1 (Programación Dinámica):** Selecciona acciones pendientes dentro del presupuesto maximizando la reducción de riesgo ponderada por la probabilidad de compromiso de cada equipo, ordenadas por ratio beneficio/costo (`Reducción / Costo`).
- **M5 — Score Global y Dictamen:** Pondera riesgo CVSS (`60%`), cobertura de mitigaciones (`25%`) e higiene perimetral (`15%`), menos `5` puntos si la propagación superó el `50%`, clasificando el dictamen en `Aceptable`, `Riesgo Moderado` o `No Conforme`.

### Reglas de Validación e Integridad en Cascada
- **Validación inmediata campo a campo (*fail-fast*):** Se verifica unicidad de IDs, unicidad y formato estricto IPv4 (sin ceros a la izquierda), rangos de puertos (`1–65535`), formato `CVE-AAAA-NNNN...`, fechas ISO reales (`AAAA-MM-DD`), rechazo de auto-enlaces y enlaces duplicados `(origen, destino, medio)` antes de avanzar al siguiente campo.
- **Protección al remover puertos (M1):** Verifica primero que el número de puerto esté registrado en el activo antes de pedir protocolo adicional (`TCP`/`UDP`).
- **Autogeneración de IDs (M3):** Al registrar un nuevo enlace de red, genera automáticamente el identificador secuencial (`LNK-08`, `LNK-09`, etc.).
- **Control estandarizado de eliminaciones en cascada (M1–M5):** Antes de eliminar activos, CVEs, enlaces, mitigaciones o perfiles, el sistema lista todas las dependencias afectadas (puertos, asociaciones CVE, enlaces o acciones vinculadas) y exige confirmación explícita `(S/N)`.

---

## Estructura del Repositorio

```text
SimuladorRiesgosTI/
├── .github/workflows/
│   └── ci.yml                          # Compilación y pruebas automáticas (GitHub Actions)
├── docs/
│   ├── DiagramaUML.png                 # Diagrama de Clases UML
│   └── ProyectoProgramacionEntregable2.pdf
├── src/com/auditoria/
│   ├── Main.java                       # Punto de entrada y precarga del escenario PYME
│   ├── modelo/                         # ActivoRed, Servidor, EstacionTrabajo, DispositivoRed,
│   │                                   # PuertoServicio, Vulnerabilidad, EnlaceRed,
│   │                                   # AccionMitigacion, ReporteAuditoria
│   ├── negocio/                        # GestorInventario, MotorCVSS, SimuladorPropagacion,
│   │                                   # OptimizadorMitigacion, AuditoriaService
│   ├── interfaz/                       # MenuConsola
│   └── util/                           # ValidadorDatos, AuditoriaException, DatosIniciales
├── test/com/auditoria/
│   └── SimuladorTestRunner.java        # Suite de pruebas unitarias y de integración (6 bloques)
├── dist/
│   └── SimuladorCiberseguridad.jar     # Ejecutable empaquetado listo para correr
├── build.sh                            # Script de compilación, pruebas y JAR (Linux/macOS)
├── build.bat                           # Script de compilación, pruebas y JAR (Windows)
├── MANIFEST.MF
├── LICENSE
└── README.md
```

---

## Compilación, Pruebas y Ejecución

### Requisitos
- **Java JDK 21 o superior** (compatible y probado con JDK 21 y JDK 27).

### En Linux / macOS
```bash
chmod +x build.sh
./build.sh
java -jar dist/SimuladorCiberseguridad.jar
```

### En Windows (CMD / PowerShell)
```bat
build.bat
java -jar dist\SimuladorCiberseguridad.jar
```

### En IntelliJ IDEA
1. Abrir la carpeta `SimuladorRiesgosTI` (`File -> Open`).
2. Verificar que `Project SDK` apunte a **JDK 21+** (nivel de lenguaje 21).
3. Ejecutar `com.auditoria.Main` (o `com.auditoria.SimuladorTestRunner` para la suite de pruebas).

---

## Ejemplo Real de Ejecución (Escenario PYME Precargado)

Al ejecutar una simulación de `Ransomware` desde `WS-01` (M3), optimizar un presupuesto de `$1000.00` (M4) y auditar con el perfil `AUD-PYME-2026` (M5):

```text
=== RESULTADO DEL RADIO DE EXPLOSIÓN Y EFECTO DOMINÓ ===
Paciente Cero: WS-01 (pc-contabilidad) | Vector: Ransomware
Nodos comprometidos: 3 / 6 (50.00% de la red) | Impacto Sistémico: 46.75

Salto  ID       Hostname           Desde      Enlace     Prob. Salto  Prob. Acum.
0      WS-01    pc-contabilidad    ORIGEN     -          100%         100.0%
1      SRV-01   fs-archivos-01     WS-01      LNK-06     98%          97.7%
2      SRV-02   db-erp-central     SRV-01     LNK-07     90%          87.6%

=== PLAN ÓPTIMO DE MITIGACIÓN (MOCHILA 0/1) ===
(Ponderado con impacto de propagación desde WS-01)
Presupuesto: $1000.00 | Costo del Plan: $930.00 | Remanente: $70.00
Horas totales: 13.0 h | Reducción base: 30.00 pts | Reducción ponderada: 41.89 pts

================ DICTAMEN DE AUDITORÍA TÉCNICA ================
Perfil Evaluado : AUD-PYME-2026 (Vigencia: 2027-12-31)
Umbral CVSS     : <= 5.0 | Cobertura Exigida: 70.0%
SCORE GLOBAL    : 23.59%
DICTAMEN FINAL  : NO CONFORME
Brechas detectadas: 16
```
