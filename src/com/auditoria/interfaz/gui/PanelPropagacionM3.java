package com.auditoria.interfaz.gui;

import com.auditoria.modelo.ActivoRed;
import com.auditoria.modelo.EnlaceRed;
import com.auditoria.negocio.GestorInventario;
import com.auditoria.negocio.SimuladorPropagacion;
import com.auditoria.util.AuditoriaException;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Panel del Módulo 3: Topología Dirigida, Grafo Visual y Simulación de Propagación Lateral.
 */
public class PanelPropagacionM3 extends JPanel {

    private final SimuladorPropagacion simulador;
    private final GestorInventario inventario;
    private final Runnable onCambioDatos;

    private final DefaultTableModel modeloEnlaces;
    private final JTable tablaEnlaces;

    private final JComboBox<String> cmbPacienteCero = new JComboBox<>();
    private final JComboBox<String> cmbVector = ComponentesUI.crearCombo(
            new String[]{"Ransomware", "Worm", "Remoto", "Local"});
    private final JLabel lblResumenSim = new JLabel("Ejecute una simulación para ver el radio de explosión.");

    private final DefaultTableModel modeloSaltos;
    private final GrafoRedPanel grafoPanel = new GrafoRedPanel();

    public PanelPropagacionM3(SimuladorPropagacion simulador,
                               GestorInventario inventario,
                               Runnable onCambioDatos) {
        this.simulador = simulador;
        this.inventario = inventario;
        this.onCambioDatos = onCambioDatos;

        setLayout(new BorderLayout(16, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(18, 22, 22, 22));

        // Izquierda: Enlaces de Red
        ComponentesUI.PanelTarjeta cardEnlaces = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 12));
        cardEnlaces.setMinimumSize(new Dimension(340, 0));

        JPanel headerEnlaces = new JPanel(new BorderLayout(0, 8));
        headerEnlaces.setOpaque(false);
        JLabel titEnlaces = new JLabel("Topología (Enlaces)");
        titEnlaces.setFont(TemaUI.FONT_SECCION);
        titEnlaces.setForeground(TemaUI.TEXT_PRIMARY);
        headerEnlaces.add(titEnlaces, BorderLayout.NORTH);

        JPanel btnsEnlaces = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnsEnlaces.setOpaque(false);
        ComponentesUI.BotonModerno btnNuevoEnl = new ComponentesUI.BotonModerno("+ Enlace", ComponentesUI.VarianteBoton.PRIMARIO);
        ComponentesUI.BotonModerno btnToggle = new ComponentesUI.BotonModerno("Activar/Desactivar", ComponentesUI.VarianteBoton.SECUNDARIO);
        ComponentesUI.BotonModerno btnDelEnl = new ComponentesUI.BotonModerno("Eliminar", ComponentesUI.VarianteBoton.PELIGRO);
        btnNuevoEnl.addActionListener(e -> crearEnlaceDialogo());
        btnToggle.addActionListener(e -> alternarEnlaceSeleccionado());
        btnDelEnl.addActionListener(e -> eliminarEnlaceSeleccionado());
        btnsEnlaces.add(btnNuevoEnl);
        btnsEnlaces.add(btnToggle);
        btnsEnlaces.add(btnDelEnl);
        headerEnlaces.add(btnsEnlaces, BorderLayout.SOUTH);
        cardEnlaces.add(headerEnlaces, BorderLayout.NORTH);

        modeloEnlaces = new DefaultTableModel(
                new String[]{"ID", "Origen", "Destino", "Medio", "Prob.", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaEnlaces = new JTable(modeloEnlaces);
        cardEnlaces.add(ComponentesUI.crearScrollTabla(tablaEnlaces), BorderLayout.CENTER);
        tablaEnlaces.getColumnModel().getColumn(5).setCellRenderer(new ComponentesUI.BadgeCellRenderer());

        // Derecha: Simulación + Grafo Visual + Tabla de Saltos
        JPanel derecha = new JPanel(new BorderLayout(0, 14));
        derecha.setOpaque(false);

        ComponentesUI.PanelTarjeta cardControles = new ComponentesUI.PanelTarjeta(new GridBagLayout());
        GridBagConstraints gbcCtrl = new GridBagConstraints();
        gbcCtrl.insets = new Insets(3, 4, 3, 8);
        gbcCtrl.anchor = GridBagConstraints.WEST;

        gbcCtrl.gridx = 0; gbcCtrl.gridy = 0;
        cardControles.add(ComponentesUI.crearLabelCampo("Paciente Cero:"), gbcCtrl);
        gbcCtrl.gridx = 1; gbcCtrl.weightx = 1.0; gbcCtrl.fill = GridBagConstraints.HORIZONTAL;
        cmbPacienteCero.setFont(TemaUI.FONT_CUERPO);
        cardControles.add(cmbPacienteCero, gbcCtrl);

        gbcCtrl.gridx = 2; gbcCtrl.weightx = 0; gbcCtrl.fill = GridBagConstraints.NONE;
        cardControles.add(ComponentesUI.crearLabelCampo("Vector:"), gbcCtrl);
        gbcCtrl.gridx = 3;
        cardControles.add(cmbVector, gbcCtrl);

        gbcCtrl.gridx = 4;
        ComponentesUI.BotonModerno btnSimular = new ComponentesUI.BotonModerno("Simular Propagación", ComponentesUI.VarianteBoton.PRIMARIO);
        btnSimular.addActionListener(e -> ejecutarSimulacion());
        cardControles.add(btnSimular, gbcCtrl);

        gbcCtrl.gridx = 0; gbcCtrl.gridy = 1; gbcCtrl.gridwidth = 5; gbcCtrl.weightx = 1.0; gbcCtrl.fill = GridBagConstraints.HORIZONTAL;
        lblResumenSim.setFont(TemaUI.FONT_CUERPO_BOLD);
        lblResumenSim.setForeground(TemaUI.TEXT_SECONDARY);
        cardControles.add(lblResumenSim, gbcCtrl);

        ComponentesUI.PanelTarjeta cardGrafo = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 8));
        JLabel titGrafo = new JLabel("Mapa de Topología y Radio de Explosión");
        titGrafo.setFont(TemaUI.FONT_SECCION);
        titGrafo.setForeground(TemaUI.TEXT_PRIMARY);
        cardGrafo.add(titGrafo, BorderLayout.NORTH);
        cardGrafo.add(grafoPanel, BorderLayout.CENTER);

        ComponentesUI.PanelTarjeta cardSaltos = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 8));
        JLabel titSaltos = new JLabel("Ruta de Propagación (Efecto Dominó)");
        titSaltos.setFont(TemaUI.FONT_SECCION);
        titSaltos.setForeground(TemaUI.TEXT_PRIMARY);
        cardSaltos.add(titSaltos, BorderLayout.NORTH);
        modeloSaltos = new DefaultTableModel(
                new String[]{"Salto", "ID", "Hostname", "Desde", "Enlace", "Prob. Salto", "Prob. Acum."}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tablaSaltos = new JTable(modeloSaltos);
        cardSaltos.add(ComponentesUI.crearScrollTabla(tablaSaltos), BorderLayout.CENTER);

        JSplitPane splitResultados = new JSplitPane(JSplitPane.VERTICAL_SPLIT, cardGrafo, cardSaltos);
        splitResultados.setResizeWeight(0.55);
        splitResultados.setBorder(null);
        splitResultados.setOpaque(false);

        derecha.add(cardControles, BorderLayout.NORTH);
        derecha.add(splitResultados, BorderLayout.CENTER);

        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, cardEnlaces, derecha);
        splitPrincipal.setResizeWeight(0.40);
        splitPrincipal.setContinuousLayout(true);
        splitPrincipal.setBorder(null);
        splitPrincipal.setOpaque(false);

        add(splitPrincipal, BorderLayout.CENTER);
        refrescar();
    }

    public void refrescar() {
        modeloEnlaces.setRowCount(0);
        for (EnlaceRed e : simulador.listarEnlaces()) {
            modeloEnlaces.addRow(new Object[]{
                    e.getIdEnlace(),
                    e.getOrigen().getIdActivo(),
                    e.getDestino().getIdActivo(),
                    e.getTipoMedio(),
                    String.format("%.0f%%", e.calcularProbSalto() * 100.0),
                    e.estaActivo() ? "Activo" : "Inactivo"
            });
        }

        String prev = cmbPacienteCero.getSelectedItem() == null ? null : String.valueOf(cmbPacienteCero.getSelectedItem());
        cmbPacienteCero.removeAllItems();
        for (ActivoRed a : inventario.listarActivos()) {
            String item = a.getIdActivo() + " — " + a.getHostname();
            cmbPacienteCero.addItem(item);
            if (item.equals(prev)) {
                cmbPacienteCero.setSelectedItem(item);
            }
        }

        mostrarUltimaSimulacion();
        grafoPanel.repaint();
    }

    private void mostrarUltimaSimulacion() {
        modeloSaltos.setRowCount(0);
        SimuladorPropagacion.ResultadoSimulacion res = simulador.getUltimaSimulacion();
        if (res == null) {
            lblResumenSim.setText("Ejecute una simulación para visualizar el radio de explosión.");
            return;
        }
        int total = Math.max(1, inventario.cantidadActivos());
        lblResumenSim.setText(String.format(
                "Paciente Cero: %s (%s) | Comprometidos: %d/%d (%.1f%% de la red) | Impacto Sistémico: %.2f",
                res.getPacienteCero().getIdActivo(),
                res.getVectorCompromiso(),
                res.getNodosComprometidos().size(),
                total,
                res.getPorcentajeRedAfectada(),
                res.getIndiceImpactoSistemico()));

        for (SimuladorPropagacion.NodoComprometido n : res.getNodosComprometidos()) {
            modeloSaltos.addRow(new Object[]{
                    n.getSalto(),
                    n.getActivo().getIdActivo(),
                    n.getActivo().getHostname(),
                    n.getOrigenId(),
                    n.getIdEnlace(),
                    String.format("%.0f%%", n.getProbSalto() * 100.0),
                    String.format("%.1f%%", n.getProbAcumulada() * 100.0)
            });
        }
    }

    private void ejecutarSimulacion() {
        if (cmbPacienteCero.getSelectedItem() == null) {
            ComponentesUI.mostrarError(this, "No hay activos registrados para simular.");
            return;
        }
        String idPaciente = String.valueOf(cmbPacienteCero.getSelectedItem()).split(" — ")[0];
        String vector = String.valueOf(cmbVector.getSelectedItem());
        try {
            ActivoRed paciente = inventario.buscarActivoPorId(idPaciente);
            simulador.simularPropagacion(paciente, vector, inventario.listarActivos());
            onCambioDatos.run();
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void crearEnlaceDialogo() {
        List<ActivoRed> activos = inventario.listarActivos();
        if (activos.size() < 2) {
            ComponentesUI.mostrarError(this, "Se necesitan al menos 2 activos para crear un enlace.");
            return;
        }
        String[] opciones = activos.stream()
                .map(a -> a.getIdActivo() + " — " + a.getHostname())
                .toArray(String[]::new);
        JComboBox<String> cmbOrig = ComponentesUI.crearCombo(opciones);
        JComboBox<String> cmbDest = ComponentesUI.crearCombo(opciones);
        cmbDest.setSelectedIndex(1);
        JComboBox<String> cmbMedio = ComponentesUI.crearCombo(new String[]{"Troncal", "LAN", "WLAN"});

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; form.add(ComponentesUI.crearLabelCampo("Origen:"), gbc);
        gbc.gridx = 1; form.add(cmbOrig, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(ComponentesUI.crearLabelCampo("Destino:"), gbc);
        gbc.gridx = 1; form.add(cmbDest, gbc);
        gbc.gridx = 0; gbc.gridy = 2; form.add(ComponentesUI.crearLabelCampo("Medio:"), gbc);
        gbc.gridx = 1; form.add(cmbMedio, gbc);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Registrar Enlace (" + simulador.generarSiguienteIdEnlace() + ")",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String idO = String.valueOf(cmbOrig.getSelectedItem()).split(" — ")[0];
            String idD = String.valueOf(cmbDest.getSelectedItem()).split(" — ")[0];
            String medio = String.valueOf(cmbMedio.getSelectedItem());
            if (simulador.existeEnlaceDuplicado(idO, idD, medio, null)) {
                throw new AuditoriaException("Ya existe un enlace " + idO + " -> " + idD + " por " + medio + ".");
            }
            EnlaceRed nuevo = new EnlaceRed(
                    simulador.generarSiguienteIdEnlace(),
                    inventario.buscarActivoPorId(idO),
                    inventario.buscarActivoPorId(idD),
                    medio, true);
            simulador.registrarEnlace(nuevo);
            onCambioDatos.run();
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void alternarEnlaceSeleccionado() {
        int fila = tablaEnlaces.getSelectedRow();
        if (fila < 0) {
            ComponentesUI.mostrarError(this, "Seleccione un enlace de la tabla.");
            return;
        }
        String id = String.valueOf(modeloEnlaces.getValueAt(fila, 0));
        try {
            EnlaceRed e = simulador.buscarEnlacePorId(id);
            simulador.actualizarEnlace(id, e.getTipoMedio(), !e.estaActivo());
            onCambioDatos.run();
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void eliminarEnlaceSeleccionado() {
        int fila = tablaEnlaces.getSelectedRow();
        if (fila < 0) {
            ComponentesUI.mostrarError(this, "Seleccione un enlace para eliminar.");
            return;
        }
        String id = String.valueOf(modeloEnlaces.getValueAt(fila, 0));
        if (!ComponentesUI.confirmar(this, "Eliminar Enlace", "¿Confirma eliminar el enlace " + id + "?")) {
            return;
        }
        try {
            simulador.eliminarEnlace(id);
            onCambioDatos.run();
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    /**
     * Lienzo visual del grafo dirigido de red con Java 2D.
     */
    private class GrafoRedPanel extends JPanel {
        GrafoRedPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(400, 230));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            List<ActivoRed> activos = inventario.listarActivos();
            if (activos.isEmpty()) {
                g2.setFont(TemaUI.FONT_CUERPO);
                g2.setColor(TemaUI.TEXT_MUTED);
                g2.drawString("No hay activos para graficar.", 20, 40);
                g2.dispose();
                return;
            }

            Set<String> comprometidos = new HashSet<>();
            Set<String> enlacesUsados = new HashSet<>();
            String idPacienteCero = null;
            SimuladorPropagacion.ResultadoSimulacion sim = simulador.getUltimaSimulacion();
            if (sim != null) {
                idPacienteCero = sim.getPacienteCero().getIdActivo();
                for (SimuladorPropagacion.NodoComprometido n : sim.getNodosComprometidos()) {
                    comprometidos.add(n.getActivo().getIdActivo());
                    if (!"-".equals(n.getIdEnlace())) {
                        enlacesUsados.add(n.getIdEnlace());
                    }
                }
            }

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            int rx = Math.max(80, getWidth() / 2 - 75);
            int ry = Math.max(60, getHeight() / 2 - 42);

            Map<String, Point> pos = new HashMap<>();
            int n = activos.size();
            for (int i = 0; i < n; i++) {
                double ang = -Math.PI / 2 + (2 * Math.PI * i) / n;
                int x = cx + (int) (rx * Math.cos(ang));
                int y = cy + (int) (ry * Math.sin(ang));
                pos.put(activos.get(i).getIdActivo(), new Point(x, y));
            }

            // Dibujar aristas
            for (EnlaceRed e : simulador.listarEnlaces()) {
                Point p1 = pos.get(e.getOrigen().getIdActivo());
                Point p2 = pos.get(e.getDestino().getIdActivo());
                if (p1 == null || p2 == null) {
                    continue;
                }
                boolean usado = enlacesUsados.contains(e.getIdEnlace());
                g2.setColor(!e.estaActivo() ? TemaUI.BORDER
                        : (usado ? TemaUI.CRITICO : TemaUI.BORDER_STRONG));
                g2.setStroke(new BasicStroke(usado ? 2.4f : 1.4f));
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);

                // Punta de flecha cerca del destino
                double ang = Math.atan2(p2.y - p1.y, p2.x - p1.x);
                int rNodo = 20;
                int ax = p2.x - (int) (rNodo * Math.cos(ang));
                int ay = p2.y - (int) (rNodo * Math.sin(ang));
                int[] xPts = {ax, ax - (int) (9 * Math.cos(ang - 0.45)), ax - (int) (9 * Math.cos(ang + 0.45))};
                int[] yPts = {ay, ay - (int) (9 * Math.sin(ang - 0.45)), ay - (int) (9 * Math.sin(ang + 0.45))};
                g2.fillPolygon(xPts, yPts, 3);
            }

            // Dibujar nodos
            for (ActivoRed a : activos) {
                Point p = pos.get(a.getIdActivo());
                boolean esOrigen = a.getIdActivo().equals(idPacienteCero);
                boolean comp = comprometidos.contains(a.getIdActivo());

                Color relleno = esOrigen ? TemaUI.CRITICO
                        : (comp ? TemaUI.ALTO_BG : TemaUI.BG_SURFACE);
                Color borde = esOrigen ? TemaUI.TEXT_PRIMARY
                        : (comp ? TemaUI.CRITICO : TemaUI.ACCENT);
                Color texto = esOrigen ? Color.WHITE : TemaUI.TEXT_PRIMARY;

                g2.setColor(relleno);
                g2.fillOval(p.x - 20, p.y - 20, 40, 40);
                g2.setColor(borde);
                g2.setStroke(new BasicStroke(esOrigen ? 3f : 2f));
                g2.drawOval(p.x - 20, p.y - 20, 40, 40);

                g2.setFont(TemaUI.FONT_MONO_BOLD);
                int tw = g2.getFontMetrics().stringWidth(a.getIdActivo());
                g2.setColor(texto);
                g2.drawString(a.getIdActivo(), p.x - tw / 2, p.y + 4);
            }
            g2.dispose();
        }
    }
}
