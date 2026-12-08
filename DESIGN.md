# Design System — SimuladorRiesgosTI (GUI Swing)

## Visual Direction
- **Mode:** `Operate` (herramienta de auditoría técnica, tablas de densidad media, escaneo rápido de riesgo).
- **Theme:** Claro Técnico Limpio (`#F4F6F9` fondo general, `#FFFFFF` tarjetas elevadas con borde `#E2E8F0`, sidebar `#0F172A` pizarra oscuro).
- **Color Strategy:** `Restrained` — neutros fríos + acento único azul cobalto (`#2563EB`) para acciones principales e ítem activo, y colores semánticos reservados estrictamente para severidad y dictamen.

## Tokens (`TemaUI.java`)
- **Surfaces:** `BG_APP (#F4F6F9)`, `BG_SURFACE (#FFFFFF)`, `BG_SURFACE_ALT (#F8FAFC)`, `BG_SIDEBAR (#0F172A)`.
- **Text:** `TEXT_PRIMARY (#0F172A)`, `TEXT_SECONDARY (#475569)`, `TEXT_MUTED (#64748B)`.
- **Semantic States:**
  - Crítico / No Conforme / Inseguro: `#DC2626` sobre `#FEF2F2`
  - Alto / Riesgo Moderado / Pendiente: `#D97706` sobre `#FFFBEB`
  - Medio: `#CA8A04` sobre `#FEFCE8`
  - Bajo / Informativo: `#0284C7` sobre `#F0F9FF`
  - Aceptable / Ejecutada / Activo: `#16A34A` sobre `#F0FDF4`
- **Typography:** Familia UI del sistema (`Segoe UI` / `SansSerif`) con escala `11 / 12 / 13 / 15 / 20 / 26 pt`, y monoespaciada (`JetBrains Mono` / `Consolas`) para IDs, códigos CVE y conteos.

## Reusable Components (`ComponentesUI.java`)
- `PanelTarjeta`: Contenedor redondeado (`12px`) con borde de `1px` y padding `16x18`.
- `BotonModerno`: Variantes `PRIMARIO`, `SECUNDARIO`, `PELIGRO`, `EXITO` con radio `8px` y estado hover.
- `BadgeLabel` / `BadgeCellRenderer`: Píldoras semánticas para severidad, exposición, estado y dictamen.
- `estilizarTabla`: Filas de `34px`, sin cuadrícula vertical, cabecera plana `#F8FAFC` y selección suave `#EFF6FF`.
