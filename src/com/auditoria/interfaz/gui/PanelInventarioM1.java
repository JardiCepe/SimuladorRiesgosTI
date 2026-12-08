package com.auditoria.interfaz.gui;

import com.auditoria.modelo.AccionMitigacion;
import com.auditoria.modelo.ActivoRed;
import com.auditoria.modelo.DispositivoRed;
import com.auditoria.modelo.EnlaceRed;
import com.auditoria.modelo.EstacionTrabajo;
import com.auditoria.modelo.PuertoServicio;
import com.auditoria.modelo.Servidor;
import com.auditoria.negocio.GestorInventario;
import com.auditoria.negocio.OptimizadorMitigacion;
import com.auditoria.negocio.SimuladorPropagacion;
import com.auditoria.util.AuditoriaException;

import javax.swing.JCheckBox;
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
 * Panel del Módulo 1: Inventario de Activos, Puertos y Exposición Perimetral.
 */
public class PanelInventarioM1 extends JPanel {

    private final GestorInventario inventario;
    private final SimuladorPropagacion simulador;
    private final OptimizadorMitigacion optimizador;
    private final Runnable onCambioDatos;

    private final DefaultTableModel modeloActivos;
    private final JTable tablaActivos;

    private final DefaultTableModel modeloPuertos;
    private final JTable tablaPuertos;
    private final JLabel lblActivoSel = new JLabel("Seleccione un activo para ver sus puertos");

    private final JTextField txtNumPuerto = ComponentesUI.crearCampoTexto(6);
    private final JComboBox<String> cmbProtocolo = ComponentesUI.crearCombo(new String[]{"TCP", "UDP"});
    private final JTextField txtServicio = ComponentesUI.crearCampoTexto(10);

    public PanelInventarioM1(GestorInventario inventario,
                             SimuladorPropagacion simulador,
                             OptimizadorMitigacion optimizador,
                             Runnable onCambioDatos) {
        this.inventario = inventario;
        this.simulador = simulador;
        this.optimizador = optimizador;
        this.onCambioDatos = onCambioDatos;

        setLayout(new BorderLayout(16, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(18, 22, 22, 22));

        // Izquierda: Tabla de Activos
        ComponentesUI.PanelTarjeta cardActivos = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 12));
        JPanel headerActivos = new JPanel(new BorderLayout());
        headerActivos.setOpaque(false);
        JLabel titulo = new JLabel("Activos de Red Registrados");
        titulo.setFont(TemaUI.FONT_SECCION);
        titulo.setForeground(TemaUI.TEXT_PRIMARY);
        headerActivos.add(titulo, BorderLayout.WEST);

        JPanel accionesActivos = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accionesActivos.setOpaque(false);
        ComponentesUI.BotonModerno btnNuevo = new ComponentesUI.BotonModerno("+ Nuevo Activo", ComponentesUI.VarianteBoton.PRIMARIO);
        ComponentesUI.BotonModerno btnEditar = new ComponentesUI.BotonModerno("Editar", ComponentesUI.VarianteBoton.SECUNDARIO);
        ComponentesUI.BotonModerno btnEliminar = new ComponentesUI.BotonModerno("Eliminar", ComponentesUI.VarianteBoton.PELIGRO);
        btnNuevo.addActionListener(e -> crearActivoDialogo());
        btnEditar.addActionListener(e -> editarActivoDialogo());
        btnEliminar.addActionListener(e -> eliminarActivoSeleccionado());
        accionesActivos.add(btnNuevo);
        accionesActivos.add(btnEditar);
        accionesActivos.add(btnEliminar);
        headerActivos.add(accionesActivos, BorderLayout.EAST);
        cardActivos.add(headerActivos, BorderLayout.NORTH);

        modeloActivos = new DefaultTableModel(
                new String[]{"ID", "Tipo", "Hostname", "IP", "Sistema Operativo", "Exposición", "Criticidad"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaActivos = new JTable(modeloActivos);
        cardActivos.add(ComponentesUI.crearScrollTabla(tablaActivos), BorderLayout.CENTER);
        tablaActivos.getColumnModel().getColumn(5).setCellRenderer(new ComponentesUI.BadgeCellRenderer());
        tablaActivos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refrescarPuertosSeleccionado();
            }
        });

        // Derecha: Detalle de Puertos
        ComponentesUI.PanelTarjeta cardPuertos = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 12));
        cardPuertos.setMinimumSize(new Dimension(320, 0));

        JPanel headerPuertos = new JPanel(new BorderLayout(0, 4));
        headerPuertos.setOpaque(false);
        JLabel titPuertos = new JLabel("Puertos y Servicios");
        titPuertos.setFont(TemaUI.FONT_SECCION);
        titPuertos.setForeground(TemaUI.TEXT_PRIMARY);
        lblActivoSel.setFont(TemaUI.FONT_SMALL);
        lblActivoSel.setForeground(TemaUI.TEXT_MUTED);
        headerPuertos.add(titPuertos, BorderLayout.NORTH);
        headerPuertos.add(lblActivoSel, BorderLayout.SOUTH);
        cardPuertos.add(headerPuertos, BorderLayout.NORTH);

        modeloPuertos = new DefaultTableModel(
                new String[]{"Puerto", "Proto", "Servicio", "Alerta"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaPuertos = new JTable(modeloPuertos);
        cardPuertos.add(ComponentesUI.crearScrollTabla(tablaPuertos), BorderLayout.CENTER);
        tablaPuertos.getColumnModel().getColumn(3).setCellRenderer(new ComponentesUI.BadgeCellRenderer());

        // Formulario rápido de puerto
        JPanel formPuerto = new JPanel(new GridBagLayout());
        formPuerto.setOpaque(false);
        formPuerto.setBorder(new EmptyBorder(8, 0, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPuerto.add(ComponentesUI.crearLabelCampo("Puerto:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        formPuerto.add(txtNumPuerto, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        formPuerto.add(ComponentesUI.crearLabelCampo("Proto:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.4;
        formPuerto.add(cmbProtocolo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPuerto.add(ComponentesUI.crearLabelCampo("Servicio:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        formPuerto.add(txtServicio, gbc);

        JPanel btnsPuerto = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnsPuerto.setOpaque(false);
        ComponentesUI.BotonModerno btnAddPuerto = new ComponentesUI.BotonModerno("+ Agregar Puerto", ComponentesUI.VarianteBoton.PRIMARIO);
        ComponentesUI.BotonModerno btnDelPuerto = new ComponentesUI.BotonModerno("Quitar Puerto", ComponentesUI.VarianteBoton.PELIGRO);
        btnAddPuerto.addActionListener(e -> agregarPuerto());
        btnDelPuerto.addActionListener(e -> quitarPuerto());
        btnsPuerto.add(btnDelPuerto);
        btnsPuerto.add(btnAddPuerto);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        formPuerto.add(btnsPuerto, gbc);
        cardPuertos.add(formPuerto, BorderLayout.SOUTH);

        javax.swing.JSplitPane split = new javax.swing.JSplitPane(javax.swing.JSplitPane.HORIZONTAL_SPLIT, cardActivos, cardPuertos);
        split.setResizeWeight(0.62);
        split.setContinuousLayout(true);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
        refrescar();
    }

    public void refrescar() {
        String idPrevio = obtenerIdActivoSeleccionado();
        modeloActivos.setRowCount(0);
        int rowASeleccionar = -1;
        int idx = 0;
        for (ActivoRed a : inventario.listarActivos()) {
            modeloActivos.addRow(new Object[]{
                    a.getIdActivo(),
                    a.getTipoActivo(),
                    a.getHostname(),
                    a.getDireccionIP(),
                    a.getSistemaOperativo(),
                    a.evaluarExposicion(),
                    String.format("%.2f", a.calcularFactorCriticidad())
            });
            if (a.getIdActivo().equals(idPrevio)) {
                rowASeleccionar = idx;
            }
            idx++;
        }
        if (rowASeleccionar >= 0) {
            tablaActivos.setRowSelectionInterval(rowASeleccionar, rowASeleccionar);
        } else if (modeloActivos.getRowCount() > 0) {
            tablaActivos.setRowSelectionInterval(0, 0);
        }
        refrescarPuertosSeleccionado();
    }

    private String obtenerIdActivoSeleccionado() {
        int fila = tablaActivos.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        return String.valueOf(modeloActivos.getValueAt(fila, 0));
    }

    private void refrescarPuertosSeleccionado() {
        modeloPuertos.setRowCount(0);
        String id = obtenerIdActivoSeleccionado();
        if (id == null) {
            lblActivoSel.setText("Seleccione un activo para ver sus puertos");
            return;
        }
        try {
            ActivoRed activo = inventario.buscarActivoPorId(id);
            lblActivoSel.setText("Activo: " + activo.getIdActivo() + " (" + activo.getHostname() + ")");
            for (PuertoServicio p : activo.getPuertos()) {
                modeloPuertos.addRow(new Object[]{
                        p.getNumeroPuerto(),
                        p.getProtocolo(),
                        p.getServicio(),
                        p.getNivelAlerta()
                });
            }
        } catch (AuditoriaException ignored) {
        }
    }

    private void crearActivoDialogo() {
        JComboBox<String> cmbTipo = ComponentesUI.crearCombo(new String[]{"Servidor", "Estación de Trabajo", "Dispositivo de Red"});
        JTextField txtId = ComponentesUI.crearCampoTexto(14);
        JTextField txtIp = ComponentesUI.crearCampoTexto(14);
        JTextField txtHost = ComponentesUI.crearCampoTexto(14);
        JTextField txtSo = ComponentesUI.crearCampoTexto(14);
        JTextField txtExtra1 = ComponentesUI.crearCampoTexto(14);
        JTextField txtExtra2 = ComponentesUI.crearCampoTexto(14);
        JCheckBox chkFlag = new JCheckBox("Datos críticos / Privilegios admin", false);
        chkFlag.setOpaque(false);

        JLabel lblExtra1 = ComponentesUI.crearLabelCampo("Rol del Servidor:");
        JLabel lblExtra2 = ComponentesUI.crearLabelCampo("Versión Firmware:");
        lblExtra2.setVisible(false);
        txtExtra2.setVisible(false);

        cmbTipo.addActionListener(e -> {
            int sel = cmbTipo.getSelectedIndex();
            if (sel == 0) {
                lblExtra1.setText("Rol del Servidor:");
                lblExtra2.setVisible(false);
                txtExtra2.setVisible(false);
                chkFlag.setText("¿Almacena datos críticos?");
                chkFlag.setVisible(true);
            } else if (sel == 1) {
                lblExtra1.setText("Departamento:");
                lblExtra2.setVisible(false);
                txtExtra2.setVisible(false);
                chkFlag.setText("¿Tiene privilegios admin?");
                chkFlag.setVisible(true);
            } else {
                lblExtra1.setText("Tipo (Router/Switch/Firewall):");
                lblExtra2.setVisible(true);
                txtExtra2.setVisible(true);
                chkFlag.setVisible(false);
            }
        });

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        agregarFila(form, gbc, row++, "Tipo de Activo:", cmbTipo);
        agregarFila(form, gbc, row++, "ID (ej. SRV-03):", txtId);
        agregarFila(form, gbc, row++, "Dirección IPv4:", txtIp);
        agregarFila(form, gbc, row++, "Hostname:", txtHost);
        agregarFila(form, gbc, row++, "Sistema Operativo:", txtSo);
        agregarFila(form, gbc, row++, lblExtra1, txtExtra1);
        agregarFila(form, gbc, row++, lblExtra2, txtExtra2);
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        form.add(chkFlag, gbc);

        int res = JOptionPane.showConfirmDialog(this, form, "Registrar Nuevo Activo",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            ActivoRed nuevo;
            int tipo = cmbTipo.getSelectedIndex();
            if (tipo == 0) {
                nuevo = new Servidor(txtId.getText(), txtIp.getText(), txtHost.getText(),
                        txtSo.getText(), txtExtra1.getText(), chkFlag.isSelected());
            } else if (tipo == 1) {
                nuevo = new EstacionTrabajo(txtId.getText(), txtIp.getText(), txtHost.getText(),
                        txtSo.getText(), txtExtra1.getText(), chkFlag.isSelected());
            } else {
                nuevo = new DispositivoRed(txtId.getText(), txtIp.getText(), txtHost.getText(),
                        txtSo.getText(), txtExtra1.getText(), txtExtra2.getText());
            }
            inventario.registrarActivo(nuevo);
            onCambioDatos.run();
            ComponentesUI.mostrarExito(this, "Activo registrado: " + nuevo.getIdActivo());
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void editarActivoDialogo() {
        String id = obtenerIdActivoSeleccionado();
        if (id == null) {
            ComponentesUI.mostrarError(this, "Seleccione un activo de la tabla para editar.");
            return;
        }
        try {
            ActivoRed a = inventario.buscarActivoPorId(id);
            JTextField txtIp = ComponentesUI.crearCampoTexto(14);
            txtIp.setText(a.getDireccionIP());
            JTextField txtHost = ComponentesUI.crearCampoTexto(14);
            txtHost.setText(a.getHostname());
            JTextField txtSo = ComponentesUI.crearCampoTexto(14);
            txtSo.setText(a.getSistemaOperativo());

            JPanel form = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            agregarFila(form, gbc, 0, "Nueva IPv4:", txtIp);
            agregarFila(form, gbc, 1, "Nuevo Hostname:", txtHost);
            agregarFila(form, gbc, 2, "Nuevo SO:", txtSo);

            int res = JOptionPane.showConfirmDialog(this, form, "Editar Activo " + id,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res == JOptionPane.OK_OPTION) {
                inventario.actualizarActivo(id, txtIp.getText(), txtHost.getText(), txtSo.getText());
                onCambioDatos.run();
                ComponentesUI.mostrarExito(this, "Activo " + id + " actualizado.");
            }
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void eliminarActivoSeleccionado() {
        String id = obtenerIdActivoSeleccionado();
        if (id == null) {
            ComponentesUI.mostrarError(this, "Seleccione un activo para eliminar.");
            return;
        }
        try {
            ActivoRed a = inventario.buscarActivoPorId(id);
            List<EnlaceRed> enlaces = simulador.listarEnlacesDeActivo(id);
            List<AccionMitigacion> acciones = optimizador.listarAccionesDeActivo(id);

            StringBuilder msg = new StringBuilder();
            msg.append("¿Confirma eliminar el activo ").append(id).append(" (").append(a.getHostname()).append(")?\n");
            if (!enlaces.isEmpty() || !acciones.isEmpty() || !a.getVulnerabilidades().isEmpty()) {
                msg.append("\nDependencias afectadas en cascada:\n");
                if (!a.getVulnerabilidades().isEmpty()) {
                    msg.append("- ").append(a.getVulnerabilidades().size()).append(" vulnerabilidad(es) desvinculadas\n");
                }
                if (!enlaces.isEmpty()) {
                    msg.append("- ").append(enlaces.size()).append(" enlace(s) de red eliminados\n");
                }
                if (!acciones.isEmpty()) {
                    msg.append("- ").append(acciones.size()).append(" acción(es) de mitigación eliminadas\n");
                }
            }
            if (!ComponentesUI.confirmar(this, "Eliminar Activo", msg.toString())) {
                return;
            }
            simulador.eliminarEnlacesDeActivo(id);
            optimizador.eliminarAccionesDeActivo(id);
            inventario.eliminarActivo(id);
            onCambioDatos.run();
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void agregarPuerto() {
        String id = obtenerIdActivoSeleccionado();
        if (id == null) {
            ComponentesUI.mostrarError(this, "Seleccione un activo primero.");
            return;
        }
        try {
            int num = Integer.parseInt(txtNumPuerto.getText().trim());
            String proto = String.valueOf(cmbProtocolo.getSelectedItem());
            String serv = txtServicio.getText();
            List<String> alertas = inventario.agregarPuertoAActivo(id, new PuertoServicio(num, proto, serv));
            txtNumPuerto.setText("");
            txtServicio.setText("");
            onCambioDatos.run();
            if (!alertas.isEmpty()) {
                ComponentesUI.mostrarExito(this, "Puerto agregado. Alertas de exposición:\n" + String.join("\n", alertas));
            }
        } catch (NumberFormatException ex) {
            ComponentesUI.mostrarError(this, "El número de puerto debe ser un entero válido (1-65535).");
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void quitarPuerto() {
        String id = obtenerIdActivoSeleccionado();
        int filaPuerto = tablaPuertos.getSelectedRow();
        if (id == null || filaPuerto < 0) {
            ComponentesUI.mostrarError(this, "Seleccione un activo y un puerto de la lista para quitar.");
            return;
        }
        int num = Integer.parseInt(String.valueOf(modeloPuertos.getValueAt(filaPuerto, 0)));
        String proto = String.valueOf(modeloPuertos.getValueAt(filaPuerto, 1));
        try {
            inventario.removerPuertoDeActivo(id, num, proto);
            onCambioDatos.run();
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        agregarFila(panel, gbc, row, ComponentesUI.crearLabelCampo(label), comp);
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int row, JLabel lbl, java.awt.Component comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }
}
