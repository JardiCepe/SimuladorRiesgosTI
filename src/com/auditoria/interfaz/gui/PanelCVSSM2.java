package com.auditoria.interfaz.gui;

import com.auditoria.modelo.AccionMitigacion;
import com.auditoria.modelo.ActivoRed;
import com.auditoria.modelo.Vulnerabilidad;
import com.auditoria.negocio.GestorInventario;
import com.auditoria.negocio.MotorCVSS;
import com.auditoria.negocio.OptimizadorMitigacion;
import com.auditoria.util.AuditoriaException;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Panel del Módulo 2: Catálogo CVE, Motor CVSS v3.1 y Asociación a Activos.
 */
public class PanelCVSSM2 extends JPanel {

    private final MotorCVSS motorCVSS;
    private final GestorInventario inventario;
    private final OptimizadorMitigacion optimizador;
    private final Runnable onCambioDatos;

    private final DefaultTableModel modeloCatalogo;
    private final JTable tablaCatalogo;

    private final JComboBox<String> cmbActivos = new JComboBox<>();
    private final JLabel lblInfoCve = new JLabel("Seleccione una vulnerabilidad del catálogo");
    private final JLabel lblEstadoAsoc = new JLabel(" ");

    public PanelCVSSM2(MotorCVSS motorCVSS,
                       GestorInventario inventario,
                       OptimizadorMitigacion optimizador,
                       Runnable onCambioDatos) {
        this.motorCVSS = motorCVSS;
        this.inventario = inventario;
        this.optimizador = optimizador;
        this.onCambioDatos = onCambioDatos;

        setLayout(new BorderLayout(16, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(18, 22, 22, 22));

        // Izquierda: Catálogo CVE
        ComponentesUI.PanelTarjeta cardCatalogo = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 12));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titulo = new JLabel("Catálogo de Vulnerabilidades (CVE)");
        titulo.setFont(TemaUI.FONT_SECCION);
        titulo.setForeground(TemaUI.TEXT_PRIMARY);
        header.add(titulo, BorderLayout.WEST);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        ComponentesUI.BotonModerno btnNueva = new ComponentesUI.BotonModerno("+ Registrar CVE", ComponentesUI.VarianteBoton.PRIMARIO);
        ComponentesUI.BotonModerno btnEditar = new ComponentesUI.BotonModerno("Actualizar", ComponentesUI.VarianteBoton.SECUNDARIO);
        ComponentesUI.BotonModerno btnEliminar = new ComponentesUI.BotonModerno("Eliminar", ComponentesUI.VarianteBoton.PELIGRO);
        btnNueva.addActionListener(e -> dialogoCVE(null));
        btnEditar.addActionListener(e -> {
            String cve = obtenerCVESeleccionado();
            if (cve == null) {
                ComponentesUI.mostrarError(this, "Seleccione una vulnerabilidad para actualizar.");
                return;
            }
            try {
                dialogoCVE(motorCVSS.buscarPorCVE(cve));
            } catch (AuditoriaException ex) {
                ComponentesUI.mostrarError(this, ex.getMessage());
            }
        });
        btnEliminar.addActionListener(e -> eliminarCVESeleccionado());
        botones.add(btnNueva);
        botones.add(btnEditar);
        botones.add(btnEliminar);
        header.add(botones, BorderLayout.EAST);
        cardCatalogo.add(header, BorderLayout.NORTH);

        modeloCatalogo = new DefaultTableModel(
                new String[]{"Código CVE", "Descripción", "SO Afectado", "Puerto", "Vector", "CVSS", "Severidad"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaCatalogo = new JTable(modeloCatalogo);
        cardCatalogo.add(ComponentesUI.crearScrollTabla(tablaCatalogo), BorderLayout.CENTER);
        tablaCatalogo.getColumnModel().getColumn(6).setCellRenderer(new ComponentesUI.BadgeCellRenderer());
        tablaCatalogo.getColumnModel().getColumn(0).setPreferredWidth(110);
        tablaCatalogo.getColumnModel().getColumn(3).setPreferredWidth(55);
        tablaCatalogo.getColumnModel().getColumn(5).setPreferredWidth(55);
        tablaCatalogo.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarDetalleSeleccion();
            }
        });

        // Derecha: Panel de Asociación a Activos
        ComponentesUI.PanelTarjeta cardAsoc = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 14));
        cardAsoc.setMinimumSize(new Dimension(300, 0));

        JLabel titAsoc = new JLabel("Asociación a Activos de Red");
        titAsoc.setFont(TemaUI.FONT_SECCION);
        titAsoc.setForeground(TemaUI.TEXT_PRIMARY);
        cardAsoc.add(titAsoc, BorderLayout.NORTH);

        JPanel cuerpoAsoc = new JPanel();
        cuerpoAsoc.setOpaque(false);
        cuerpoAsoc.setLayout(new BoxLayout(cuerpoAsoc, BoxLayout.Y_AXIS));

        lblInfoCve.setFont(TemaUI.FONT_CUERPO);
        lblInfoCve.setForeground(TemaUI.TEXT_SECONDARY);
        lblInfoCve.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblAct = ComponentesUI.crearLabelCampo("Activo destino:");
        lblAct.setAlignmentX(LEFT_ALIGNMENT);
        cmbActivos.setFont(TemaUI.FONT_CUERPO);
        cmbActivos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbActivos.setAlignmentX(LEFT_ALIGNMENT);

        lblEstadoAsoc.setFont(TemaUI.FONT_SMALL);
        lblEstadoAsoc.setForeground(TemaUI.TEXT_MUTED);
        lblEstadoAsoc.setAlignmentX(LEFT_ALIGNMENT);

        JPanel filaBtnsAsoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaBtnsAsoc.setOpaque(false);
        filaBtnsAsoc.setAlignmentX(LEFT_ALIGNMENT);
        ComponentesUI.BotonModerno btnAsociar = new ComponentesUI.BotonModerno("Asociar CVE", ComponentesUI.VarianteBoton.PRIMARIO);
        ComponentesUI.BotonModerno btnDesasociar = new ComponentesUI.BotonModerno("Desasociar", ComponentesUI.VarianteBoton.SECUNDARIO);
        btnAsociar.addActionListener(e -> asociarAActivo());
        btnDesasociar.addActionListener(e -> desasociarDeActivo());
        filaBtnsAsoc.add(btnAsociar);
        filaBtnsAsoc.add(btnDesasociar);

        cuerpoAsoc.add(lblInfoCve);
        cuerpoAsoc.add(Box.createVerticalStrut(14));
        cuerpoAsoc.add(lblAct);
        cuerpoAsoc.add(Box.createVerticalStrut(6));
        cuerpoAsoc.add(cmbActivos);
        cuerpoAsoc.add(Box.createVerticalStrut(12));
        cuerpoAsoc.add(filaBtnsAsoc);
        cuerpoAsoc.add(Box.createVerticalStrut(12));
        cuerpoAsoc.add(lblEstadoAsoc);

        cardAsoc.add(cuerpoAsoc, BorderLayout.CENTER);

        javax.swing.JSplitPane split = new javax.swing.JSplitPane(javax.swing.JSplitPane.HORIZONTAL_SPLIT, cardCatalogo, cardAsoc);
        split.setResizeWeight(0.65);
        split.setContinuousLayout(true);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
        refrescar();
    }

    public void refrescar() {
        String cvePrevio = obtenerCVESeleccionado();
        modeloCatalogo.setRowCount(0);
        int rowSel = -1;
        int idx = 0;
        for (Vulnerabilidad v : motorCVSS.listarCatalogo()) {
            modeloCatalogo.addRow(new Object[]{
                    v.getCodigoCVE(),
                    v.getDescripcion(),
                    v.getSoAfectado(),
                    v.getPuertoAsociado() == 0 ? "N/A" : v.getPuertoAsociado(),
                    v.getVectorAtaque(),
                    String.format("%.1f", v.getPuntajeCVSS()),
                    v.obtenerEtiquetaSeveridad()
            });
            if (v.getCodigoCVE().equals(cvePrevio)) {
                rowSel = idx;
            }
            idx++;
        }
        if (rowSel >= 0) {
            tablaCatalogo.setRowSelectionInterval(rowSel, rowSel);
        } else if (modeloCatalogo.getRowCount() > 0) {
            tablaCatalogo.setRowSelectionInterval(0, 0);
        }

        cmbActivos.removeAllItems();
        for (ActivoRed a : inventario.listarActivos()) {
            cmbActivos.addItem(a.getIdActivo() + " — " + a.getHostname() + " (" + a.getSistemaOperativo() + ")");
        }
        actualizarDetalleSeleccion();
    }

    private String obtenerCVESeleccionado() {
        int fila = tablaCatalogo.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        return String.valueOf(modeloCatalogo.getValueAt(fila, 0));
    }

    private void actualizarDetalleSeleccion() {
        String cve = obtenerCVESeleccionado();
        if (cve == null) {
            lblInfoCve.setText("Seleccione una vulnerabilidad del catálogo.");
            return;
        }
        try {
            Vulnerabilidad v = motorCVSS.buscarPorCVE(cve);
            double[] cia = v.getImpactoCIA();
            lblInfoCve.setText("<html><b>" + v.getCodigoCVE() + "</b> (" + v.obtenerEtiquetaSeveridad()
                    + " · CVSS " + String.format("%.1f", v.getPuntajeCVSS()) + ")<br>"
                    + "SO: " + v.getSoAfectado() + " | Puerto: "
                    + (v.getPuertoAsociado() == 0 ? "Cualquiera" : v.getPuertoAsociado())
                    + "<br>CIA: C=" + cia[0] + " · I=" + cia[1] + " · A=" + cia[2] + "</html>");
        } catch (AuditoriaException ignored) {
        }
    }

    private void dialogoCVE(Vulnerabilidad existente) {
        boolean esNuevo = existente == null;
        JTextField txtCodigo = ComponentesUI.crearCampoTexto(16);
        JTextField txtDesc = ComponentesUI.crearCampoTexto(20);
        JTextField txtSo = ComponentesUI.crearCampoTexto(16);
        JTextField txtPuerto = ComponentesUI.crearCampoTexto(8);
        JComboBox<String> cmbVector = ComponentesUI.crearCombo(new String[]{"Remoto", "Local"});
        JTextField txtC = ComponentesUI.crearCampoTexto(6);
        JTextField txtI = ComponentesUI.crearCampoTexto(6);
        JTextField txtA = ComponentesUI.crearCampoTexto(6);

        if (!esNuevo) {
            txtCodigo.setText(existente.getCodigoCVE());
            txtCodigo.setEnabled(false);
            txtDesc.setText(existente.getDescripcion());
            txtSo.setText(existente.getSoAfectado());
            txtPuerto.setText(String.valueOf(existente.getPuertoAsociado()));
            cmbVector.setSelectedItem(existente.getVectorAtaque());
            double[] cia = existente.getImpactoCIA();
            txtC.setText(String.valueOf(cia[0]));
            txtI.setText(String.valueOf(cia[1]));
            txtA.setText(String.valueOf(cia[2]));
        } else {
            txtPuerto.setText("0");
            txtC.setText("0.56");
            txtI.setText("0.56");
            txtA.setText("0.56");
        }

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        agregarFila(form, gbc, row++, "Código CVE (ej. CVE-2024-1234):", txtCodigo);
        agregarFila(form, gbc, row++, "Descripción:", txtDesc);
        agregarFila(form, gbc, row++, "SO Afectado:", txtSo);
        agregarFila(form, gbc, row++, "Puerto (0 si no aplica):", txtPuerto);
        agregarFila(form, gbc, row++, "Vector de Ataque:", cmbVector);
        agregarFila(form, gbc, row++, "Confidencialidad (0.0 - 1.0):", txtC);
        agregarFila(form, gbc, row++, "Integridad (0.0 - 1.0):", txtI);
        agregarFila(form, gbc, row++, "Disponibilidad (0.0 - 1.0):", txtA);

        int res = JOptionPane.showConfirmDialog(this, form,
                esNuevo ? "Registrar Vulnerabilidad CVE" : "Actualizar " + existente.getCodigoCVE(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            int puerto = Integer.parseInt(txtPuerto.getText().trim());
            double[] cia = new double[]{
                    Double.parseDouble(txtC.getText().trim().replace(',', '.')),
                    Double.parseDouble(txtI.getText().trim().replace(',', '.')),
                    Double.parseDouble(txtA.getText().trim().replace(',', '.'))
            };
            String vector = String.valueOf(cmbVector.getSelectedItem());
            if (esNuevo) {
                Vulnerabilidad v = new Vulnerabilidad(txtCodigo.getText(), txtDesc.getText(),
                        txtSo.getText(), puerto, vector, cia);
                motorCVSS.registrarVulnerabilidad(v);
                ComponentesUI.mostrarExito(this, "Registrada: " + v);
            } else {
                motorCVSS.actualizarVulnerabilidad(existente.getCodigoCVE(), txtDesc.getText(),
                        txtSo.getText(), puerto, vector, cia);
                ComponentesUI.mostrarExito(this, "Vulnerabilidad " + existente.getCodigoCVE() + " actualizada.");
            }
            onCambioDatos.run();
        } catch (NumberFormatException ex) {
            ComponentesUI.mostrarError(this, "Verifique que puerto e impacto CIA sean números válidos.");
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void eliminarCVESeleccionado() {
        String cve = obtenerCVESeleccionado();
        if (cve == null) {
            ComponentesUI.mostrarError(this, "Seleccione una vulnerabilidad del catálogo.");
            return;
        }
        List<AccionMitigacion> acciones = optimizador.listarAccionesDeCVE(cve);
        String msg = "¿Confirma eliminar " + cve + " del catálogo?";
        if (!acciones.isEmpty()) {
            msg += "\nTambién se desvinculará de los activos afectados y se eliminarán "
                    + acciones.size() + " acción(es) de mitigación asociadas.";
        }
        if (!ComponentesUI.confirmar(this, "Eliminar Vulnerabilidad", msg)) {
            return;
        }
        try {
            motorCVSS.eliminarVulnerabilidad(cve);
            for (ActivoRed a : inventario.listarActivos()) {
                a.removerVulnerabilidad(cve);
            }
            optimizador.eliminarAccionesDeCVE(cve);
            onCambioDatos.run();
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void asociarAActivo() {
        String cve = obtenerCVESeleccionado();
        if (cve == null || cmbActivos.getSelectedItem() == null) {
            ComponentesUI.mostrarError(this, "Seleccione una vulnerabilidad y un activo destino.");
            return;
        }
        String idActivo = String.valueOf(cmbActivos.getSelectedItem()).split(" — ")[0];
        try {
            ActivoRed activo = inventario.buscarActivoPorId(idActivo);
            String nota = motorCVSS.asociarVulnerabilidadAActivo(cve, activo);
            lblEstadoAsoc.setText("<html><b>" + idActivo + ":</b> " + nota + "</html>");
            onCambioDatos.run();
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void desasociarDeActivo() {
        String cve = obtenerCVESeleccionado();
        if (cve == null || cmbActivos.getSelectedItem() == null) {
            ComponentesUI.mostrarError(this, "Seleccione una vulnerabilidad y un activo.");
            return;
        }
        String idActivo = String.valueOf(cmbActivos.getSelectedItem()).split(" — ")[0];
        try {
            ActivoRed activo = inventario.buscarActivoPorId(idActivo);
            boolean quitada = motorCVSS.desasociarVulnerabilidadDeActivo(cve, activo);
            lblEstadoAsoc.setText(quitada
                    ? "Desasociada " + cve + " de " + idActivo + "."
                    : idActivo + " no tenía asociada " + cve + ".");
            onCambioDatos.run();
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(ComponentesUI.crearLabelCampo(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }
}
