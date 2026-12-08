package com.auditoria.interfaz.gui;

import com.auditoria.modelo.AccionMitigacion;
import com.auditoria.modelo.ActivoRed;
import com.auditoria.modelo.Vulnerabilidad;
import com.auditoria.negocio.GestorInventario;
import com.auditoria.negocio.MotorCVSS;
import com.auditoria.negocio.OptimizadorMitigacion;
import com.auditoria.negocio.SimuladorPropagacion;
import com.auditoria.util.AuditoriaException;

import javax.swing.Box;
import javax.swing.BoxLayout;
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
 * Panel del Módulo 4: Plan de Mitigación y Optimización Mochila 0/1 bajo Presupuesto.
 */
public class PanelMitigacionM4 extends JPanel {

    private final OptimizadorMitigacion optimizador;
    private final GestorInventario inventario;
    private final MotorCVSS motorCVSS;
    private final SimuladorPropagacion simulador;
    private final Runnable onCambioDatos;

    private final DefaultTableModel modeloAcciones;
    private final JTable tablaAcciones;

    private final JTextField txtPresupuesto = ComponentesUI.crearCampoTexto(10);
    private final JCheckBox chkPonderar = new JCheckBox("Ponderar con última propagación (M3)", true);
    private final JLabel lblResumenPlan = new JLabel("Ingrese un presupuesto y calcule el plan óptimo.");
    private final DefaultTableModel modeloPlan;
    private OptimizadorMitigacion.PlanMitigacion ultimoPlan;

    public PanelMitigacionM4(OptimizadorMitigacion optimizador,
                             GestorInventario inventario,
                             MotorCVSS motorCVSS,
                             SimuladorPropagacion simulador,
                             Runnable onCambioDatos) {
        this.optimizador = optimizador;
        this.inventario = inventario;
        this.motorCVSS = motorCVSS;
        this.simulador = simulador;
        this.onCambioDatos = onCambioDatos;

        setLayout(new BorderLayout(16, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(18, 22, 22, 22));

        // Izquierda: Catálogo de Acciones
        ComponentesUI.PanelTarjeta cardAcciones = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 12));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titulo = new JLabel("Acciones de Mitigación");
        titulo.setFont(TemaUI.FONT_SECCION);
        titulo.setForeground(TemaUI.TEXT_PRIMARY);
        header.add(titulo, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        ComponentesUI.BotonModerno btnNueva = new ComponentesUI.BotonModerno("+ Nueva Acción", ComponentesUI.VarianteBoton.PRIMARIO);
        ComponentesUI.BotonModerno btnDel = new ComponentesUI.BotonModerno("Eliminar", ComponentesUI.VarianteBoton.PELIGRO);
        btnNueva.addActionListener(e -> crearAccionDialogo());
        btnDel.addActionListener(e -> eliminarAccionSeleccionada());
        btns.add(btnNueva);
        btns.add(btnDel);
        header.add(btns, BorderLayout.EAST);
        cardAcciones.add(header, BorderLayout.NORTH);

        modeloAcciones = new DefaultTableModel(
                new String[]{"ID", "Activo", "CVE", "Tipo de Acción", "Costo ($)", "Horas", "Reducción", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaAcciones = new JTable(modeloAcciones);
        cardAcciones.add(ComponentesUI.crearScrollTabla(tablaAcciones), BorderLayout.CENTER);
        tablaAcciones.getColumnModel().getColumn(7).setCellRenderer(new ComponentesUI.BadgeCellRenderer());

        // Derecha: Optimizador Mochila 0/1
        ComponentesUI.PanelTarjeta cardMochila = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 12));
        cardMochila.setMinimumSize(new Dimension(340, 0));

        JPanel topMochila = new JPanel();
        topMochila.setOpaque(false);
        topMochila.setLayout(new BoxLayout(topMochila, BoxLayout.Y_AXIS));

        JLabel titMochila = new JLabel("Optimizador Mochila 0/1");
        titMochila.setFont(TemaUI.FONT_SECCION);
        titMochila.setForeground(TemaUI.TEXT_PRIMARY);
        titMochila.setAlignmentX(LEFT_ALIGNMENT);

        JPanel filaPresup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaPresup.setOpaque(false);
        filaPresup.setAlignmentX(LEFT_ALIGNMENT);
        txtPresupuesto.setText("1000.00");
        ComponentesUI.BotonModerno btnCalcular = new ComponentesUI.BotonModerno("Calcular Plan Óptimo", ComponentesUI.VarianteBoton.PRIMARIO);
        btnCalcular.addActionListener(e -> calcularPlan());
        filaPresup.add(ComponentesUI.crearLabelCampo("Presupuesto ($):"));
        filaPresup.add(txtPresupuesto);
        filaPresup.add(btnCalcular);

        chkPonderar.setFont(TemaUI.FONT_SMALL);
        chkPonderar.setForeground(TemaUI.TEXT_SECONDARY);
        chkPonderar.setOpaque(false);
        chkPonderar.setAlignmentX(LEFT_ALIGNMENT);

        lblResumenPlan.setFont(TemaUI.FONT_CUERPO);
        lblResumenPlan.setForeground(TemaUI.TEXT_PRIMARY);
        lblResumenPlan.setAlignmentX(LEFT_ALIGNMENT);

        topMochila.add(titMochila);
        topMochila.add(Box.createVerticalStrut(10));
        topMochila.add(filaPresup);
        topMochila.add(Box.createVerticalStrut(6));
        topMochila.add(chkPonderar);
        topMochila.add(Box.createVerticalStrut(10));
        topMochila.add(lblResumenPlan);
        cardMochila.add(topMochila, BorderLayout.NORTH);

        modeloPlan = new DefaultTableModel(
                new String[]{"ID", "Activo", "Acción", "Costo ($)", "Reducción"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tablaPlan = new JTable(modeloPlan);
        cardMochila.add(ComponentesUI.crearScrollTabla(tablaPlan), BorderLayout.CENTER);

        JPanel footerMochila = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footerMochila.setOpaque(false);
        ComponentesUI.BotonModerno btnAplicar = new ComponentesUI.BotonModerno("Ejecutar Plan Seleccionado", ComponentesUI.VarianteBoton.EXITO);
        btnAplicar.addActionListener(e -> aplicarPlan());
        footerMochila.add(btnAplicar);
        cardMochila.add(footerMochila, BorderLayout.SOUTH);

        javax.swing.JSplitPane split = new javax.swing.JSplitPane(javax.swing.JSplitPane.HORIZONTAL_SPLIT, cardAcciones, cardMochila);
        split.setResizeWeight(0.58);
        split.setContinuousLayout(true);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
        refrescar();
    }

    public void refrescar() {
        modeloAcciones.setRowCount(0);
        for (AccionMitigacion a : optimizador.listarAcciones()) {
            modeloAcciones.addRow(new Object[]{
                    a.getIdAccion(),
                    a.getActivo().getIdActivo(),
                    a.getVulnerabilidad().getCodigoCVE(),
                    a.getTipoAccion(),
                    String.format("%.2f", a.getCostoEstimado()),
                    String.format("%.1f h", a.getHorasHombre()),
                    String.format("%.2f pts", a.getReduccionRiesgo()),
                    a.isAplicada() ? "Ejecutada" : "Pendiente"
            });
        }
    }

    private void calcularPlan() {
        try {
            double presupuesto = Double.parseDouble(txtPresupuesto.getText().trim().replace(',', '.'));
            SimuladorPropagacion.ResultadoSimulacion sim = chkPonderar.isSelected()
                    ? simulador.getUltimaSimulacion()
                    : null;
            ultimoPlan = optimizador.optimizarPlanMitigacion(presupuesto, sim);
            modeloPlan.setRowCount(0);
            for (AccionMitigacion a : ultimoPlan.getAccionesSeleccionadas()) {
                modeloPlan.addRow(new Object[]{
                        a.getIdAccion(),
                        a.getActivo().getIdActivo(),
                        a.getTipoAccion(),
                        String.format("%.2f", a.getCostoEstimado()),
                        String.format("%.2f", a.getReduccionRiesgo())
                });
            }
            lblResumenPlan.setText(String.format(
                    "<html><b>Costo:</b> $%.2f | <b>Remanente:</b> $%.2f | <b>Horas:</b> %.1f h<br>"
                            + "<b>Reducción base:</b> %.2f pts | <b>Ponderada:</b> %.2f pts</html>",
                    ultimoPlan.getCostoTotal(),
                    ultimoPlan.getPresupuestoRestante(),
                    ultimoPlan.getHorasTotales(),
                    ultimoPlan.getReduccionRiesgoTotal(),
                    ultimoPlan.getReduccionPonderada()));
        } catch (NumberFormatException ex) {
            ComponentesUI.mostrarError(this, "Ingrese un presupuesto numérico válido.");
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void aplicarPlan() {
        if (ultimoPlan == null || ultimoPlan.getAccionesSeleccionadas().isEmpty()) {
            ComponentesUI.mostrarError(this, "Primero calcule un plan óptimo con acciones seleccionadas.");
            return;
        }
        int aplicadas = optimizador.aplicarPlan(ultimoPlan);
        ultimoPlan = null;
        modeloPlan.setRowCount(0);
        lblResumenPlan.setText("Plan ejecutado (" + aplicadas + " acciones aplicadas).");
        onCambioDatos.run();
        ComponentesUI.mostrarExito(this, "Se ejecutaron " + aplicadas + " acción(es) de mitigación.");
    }

    private void crearAccionDialogo() {
        List<ActivoRed> activos = inventario.listarActivos();
        List<Vulnerabilidad> cves = motorCVSS.listarCatalogo();
        if (activos.isEmpty() || cves.isEmpty()) {
            ComponentesUI.mostrarError(this, "Debe haber al menos un activo y un CVE registrado.");
            return;
        }
        JTextField txtId = ComponentesUI.crearCampoTexto(10);
        JComboBox<String> cmbAct = ComponentesUI.crearCombo(activos.stream()
                .map(a -> a.getIdActivo() + " — " + a.getHostname()).toArray(String[]::new));
        JComboBox<String> cmbCve = ComponentesUI.crearCombo(cves.stream()
                .map(Vulnerabilidad::getCodigoCVE).toArray(String[]::new));
        JTextField txtTipo = ComponentesUI.crearCampoTexto(16);
        JTextField txtCosto = ComponentesUI.crearCampoTexto(8);
        JTextField txtHoras = ComponentesUI.crearCampoTexto(8);
        JTextField txtReduccion = ComponentesUI.crearCampoTexto(8);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        int r = 0;
        agregarFila(form, gbc, r++, "ID Acción (ej. MIT-07):", txtId);
        agregarFila(form, gbc, r++, "Activo:", cmbAct);
        agregarFila(form, gbc, r++, "Vulnerabilidad CVE:", cmbCve);
        agregarFila(form, gbc, r++, "Tipo de Acción:", txtTipo);
        agregarFila(form, gbc, r++, "Costo Estimado ($):", txtCosto);
        agregarFila(form, gbc, r++, "Horas Hombre:", txtHoras);
        agregarFila(form, gbc, r++, "Reducción Riesgo (1-100):", txtReduccion);

        int res = JOptionPane.showConfirmDialog(this, form, "Nueva Acción de Mitigación",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String idAct = String.valueOf(cmbAct.getSelectedItem()).split(" — ")[0];
            String cve = String.valueOf(cmbCve.getSelectedItem());
            AccionMitigacion nueva = new AccionMitigacion(
                    txtId.getText(),
                    inventario.buscarActivoPorId(idAct),
                    motorCVSS.buscarPorCVE(cve),
                    txtTipo.getText(),
                    Double.parseDouble(txtCosto.getText().trim().replace(',', '.')),
                    Double.parseDouble(txtHoras.getText().trim().replace(',', '.')),
                    Double.parseDouble(txtReduccion.getText().trim().replace(',', '.')));
            optimizador.registrarAccion(nueva);
            onCambioDatos.run();
        } catch (NumberFormatException ex) {
            ComponentesUI.mostrarError(this, "Costo, horas y reducción deben ser valores numéricos.");
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void eliminarAccionSeleccionada() {
        int fila = tablaAcciones.getSelectedRow();
        if (fila < 0) {
            ComponentesUI.mostrarError(this, "Seleccione una acción para eliminar.");
            return;
        }
        String id = String.valueOf(modeloAcciones.getValueAt(fila, 0));
        if (!ComponentesUI.confirmar(this, "Eliminar Acción", "¿Confirma eliminar la acción " + id + "?")) {
            return;
        }
        try {
            optimizador.eliminarAccion(id);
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
