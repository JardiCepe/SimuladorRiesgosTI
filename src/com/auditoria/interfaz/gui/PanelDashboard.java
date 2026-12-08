package com.auditoria.interfaz.gui;

import com.auditoria.modelo.AccionMitigacion;
import com.auditoria.modelo.ActivoRed;
import com.auditoria.modelo.ReporteAuditoria;
import com.auditoria.modelo.Vulnerabilidad;
import com.auditoria.negocio.AuditoriaService;
import com.auditoria.negocio.GestorInventario;
import com.auditoria.negocio.MotorCVSS;
import com.auditoria.negocio.OptimizadorMitigacion;
import com.auditoria.negocio.SimuladorPropagacion;
import com.auditoria.util.AuditoriaException;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.List;

/**
 * Vista de resumen ejecutivo con KPIs, tabla de riesgo por activo y distribución CVSS.
 */
public class PanelDashboard extends JPanel {

    private final GestorInventario inventario;
    private final MotorCVSS motorCVSS;
    private final SimuladorPropagacion simulador;
    private final OptimizadorMitigacion optimizador;
    private final AuditoriaService auditoria;

    private final JLabel lblKpiActivos = new JLabel("0");
    private final JLabel lblSubActivos = new JLabel("Sin activos");

    private final JLabel lblKpiCvss = new JLabel("0.0");
    private final JLabel lblSubCvss = new JLabel("0 CVEs en catálogo");

    private final JLabel lblKpiMitig = new JLabel("0");
    private final JLabel lblSubMitig = new JLabel("$0.00 pendientes");

    private final JLabel lblKpiScore = new JLabel("--");
    private final JLabel lblSubScore = new JLabel("Sin perfil activo");

    private final DefaultTableModel modeloTabla;
    private final GraficoSeveridad graficoSeveridad = new GraficoSeveridad();

    public PanelDashboard(GestorInventario inventario,
                          MotorCVSS motorCVSS,
                          SimuladorPropagacion simulador,
                          OptimizadorMitigacion optimizador,
                          AuditoriaService auditoria) {
        this.inventario = inventario;
        this.motorCVSS = motorCVSS;
        this.simulador = simulador;
        this.optimizador = optimizador;
        this.auditoria = auditoria;

        setLayout(new BorderLayout(16, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(18, 22, 22, 22));

        // 1. Fila superior de 4 KPIs
        JPanel filaKpis = new JPanel(new GridLayout(1, 4, 14, 0));
        filaKpis.setOpaque(false);
        filaKpis.add(ComponentesUI.crearTarjetaKPI("ACTIVOS DE RED", lblKpiActivos, lblSubActivos, TemaUI.ACCENT));
        filaKpis.add(ComponentesUI.crearTarjetaKPI("CVSS MÁXIMO EN RED", lblKpiCvss, lblSubCvss, TemaUI.CRITICO));
        filaKpis.add(ComponentesUI.crearTarjetaKPI("MITIGACIONES PENDIENTES", lblKpiMitig, lblSubMitig, TemaUI.ALTO));
        filaKpis.add(ComponentesUI.crearTarjetaKPI("SCORE DE AUDITORÍA", lblKpiScore, lblSubScore, TemaUI.EXITO));
        add(filaKpis, BorderLayout.NORTH);

        // 2. Contenido central: tabla de activos + gráfico de severidad
        JPanel centro = new JPanel(new BorderLayout(16, 0));
        centro.setOpaque(false);

        ComponentesUI.PanelTarjeta cardTabla = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 12));
        JLabel tituloTabla = new JLabel("Estado de Riesgo por Activo");
        tituloTabla.setFont(TemaUI.FONT_SECCION);
        tituloTabla.setForeground(TemaUI.TEXT_PRIMARY);
        cardTabla.add(tituloTabla, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Hostname", "Tipo", "IP", "Exposición", "CVEs", "CVSS", "Severidad"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabla = new JTable(modeloTabla);
        cardTabla.add(ComponentesUI.crearScrollTabla(tabla), BorderLayout.CENTER);
        tabla.getColumnModel().getColumn(4).setCellRenderer(new ComponentesUI.BadgeCellRenderer());
        tabla.getColumnModel().getColumn(7).setCellRenderer(new ComponentesUI.BadgeCellRenderer());
        tabla.getColumnModel().getColumn(0).setPreferredWidth(65);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(55);

        ComponentesUI.PanelTarjeta cardGrafico = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 12));
        cardGrafico.setPreferredSize(new Dimension(340, 0));
        JLabel tituloGraf = new JLabel("Distribución del Catálogo CVE");
        tituloGraf.setFont(TemaUI.FONT_SECCION);
        tituloGraf.setForeground(TemaUI.TEXT_PRIMARY);
        cardGrafico.add(tituloGraf, BorderLayout.NORTH);
        cardGrafico.add(graficoSeveridad, BorderLayout.CENTER);

        centro.add(cardTabla, BorderLayout.CENTER);
        centro.add(cardGrafico, BorderLayout.EAST);
        add(centro, BorderLayout.CENTER);

        refrescar();
    }

    public void refrescar() {
        List<ActivoRed> activos = inventario.listarActivos();
        int critExp = 0;
        double maxCvss = 0.0;
        modeloTabla.setRowCount(0);

        for (ActivoRed a : activos) {
            String exp = a.evaluarExposicion();
            if ("Crítica".equalsIgnoreCase(exp)) {
                critExp++;
            }
            double cvss = a.getPuntajeCVSS();
            if (cvss > maxCvss) {
                maxCvss = cvss;
            }
            modeloTabla.addRow(new Object[]{
                    a.getIdActivo(),
                    a.getHostname(),
                    a.getTipoActivo(),
                    a.getDireccionIP(),
                    exp,
                    a.getVulnerabilidades().size(),
                    String.format("%.1f", cvss),
                    motorCVSS.obtenerEtiquetaSeveridad(cvss)
            });
        }

        lblKpiActivos.setText(String.valueOf(activos.size()));
        lblSubActivos.setText(critExp + " con exposición crítica · " + simulador.listarEnlaces().size() + " enlaces");

        List<Vulnerabilidad> catalogo = motorCVSS.listarCatalogo();
        lblKpiCvss.setText(String.format("%.1f", maxCvss));
        lblKpiCvss.setForeground(maxCvss >= 9.0 ? TemaUI.CRITICO : (maxCvss >= 7.0 ? TemaUI.ALTO : TemaUI.TEXT_PRIMARY));
        lblSubCvss.setText(catalogo.size() + " vulnerabilidades en catálogo");

        List<AccionMitigacion> pendientes = optimizador.listarAccionesPendientes();
        double costoPendiente = 0.0;
        for (AccionMitigacion acc : pendientes) {
            costoPendiente += acc.getCostoEstimado();
        }
        lblKpiMitig.setText(String.valueOf(pendientes.size()));
        lblSubMitig.setText(String.format("$%.2f costo total pendiente", costoPendiente));

        try {
            ReporteAuditoria rep = auditoria.ejecutarAuditoria(null, inventario, optimizador, simulador);
            lblKpiScore.setText(String.format("%.1f%%", rep.getScoreGlobal()));
            lblKpiScore.setForeground(TemaUI.colorEstado(rep.getDictamen()));
            lblSubScore.setText(rep.getDictamen() + " · " + rep.listarBrechasPendientes().size() + " brechas");
        } catch (AuditoriaException ex) {
            lblKpiScore.setText("--");
            lblKpiScore.setForeground(TemaUI.TEXT_MUTED);
            lblSubScore.setText(ex.getMessage());
        }

        graficoSeveridad.actualizarDatos(catalogo);
    }

    /**
     * Gráfico de barras horizontales limpio dibujado con Java 2D.
     */
    private static class GraficoSeveridad extends JPanel {
        private int critico;
        private int alto;
        private int medio;
        private int bajo;
        private int total;

        GraficoSeveridad() {
            setOpaque(false);
        }

        void actualizarDatos(List<Vulnerabilidad> catalogo) {
            critico = 0;
            alto = 0;
            medio = 0;
            bajo = 0;
            total = catalogo.size();
            for (Vulnerabilidad v : catalogo) {
                String et = v.obtenerEtiquetaSeveridad();
                switch (et) {
                    case "Crítico" -> critico++;
                    case "Alto" -> alto++;
                    case "Medio" -> medio++;
                    default -> bajo++;
                }
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            String[] labels = {"Crítico (9.0 - 10.0)", "Alto (7.0 - 8.9)", "Medio (4.0 - 6.9)", "Bajo / Info (< 4.0)"};
            int[] valores = {critico, alto, medio, bajo};
            Color[] colores = {TemaUI.CRITICO, TemaUI.ALTO, TemaUI.MEDIO, TemaUI.BAJO};

            int w = getWidth();
            int y = 12;
            int barWidthMax = Math.max(80, w - 24);

            for (int i = 0; i < labels.length; i++) {
                g2.setFont(TemaUI.FONT_LABEL);
                g2.setColor(TemaUI.TEXT_SECONDARY);
                g2.drawString(labels[i], 4, y + 12);

                String countText = valores[i] + " CVEs";
                g2.setFont(TemaUI.FONT_MONO_BOLD);
                int textW = g2.getFontMetrics().stringWidth(countText);
                g2.setColor(TemaUI.TEXT_PRIMARY);
                g2.drawString(countText, w - textW - 4, y + 12);

                int barY = y + 20;
                g2.setColor(TemaUI.NEUTRO_BADGE_BG);
                g2.fillRoundRect(4, barY, barWidthMax, 12, 8, 8);

                if (total > 0 && valores[i] > 0) {
                    int fillW = Math.max(12, (int) ((double) valores[i] / total * barWidthMax));
                    g2.setColor(colores[i]);
                    g2.fillRoundRect(4, barY, fillW, 12, 8, 8);
                }
                y += 52;
            }

            if (total == 0) {
                g2.setFont(new Font(TemaUI.FONT_CUERPO.getFamily(), Font.ITALIC, 12));
                g2.setColor(TemaUI.TEXT_MUTED);
                g2.drawString("No hay CVEs registrados en el catálogo.", 4, y + 20);
            }

            g2.dispose();
        }
    }
}
