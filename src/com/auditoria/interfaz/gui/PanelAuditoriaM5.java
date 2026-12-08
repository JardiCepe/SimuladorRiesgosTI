package com.auditoria.interfaz.gui;

import com.auditoria.modelo.ReporteAuditoria;
import com.auditoria.negocio.AuditoriaService;
import com.auditoria.negocio.GestorInventario;
import com.auditoria.negocio.OptimizadorMitigacion;
import com.auditoria.negocio.SimuladorPropagacion;
import com.auditoria.util.AuditoriaException;
import com.auditoria.util.ValidadorDatos;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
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
import java.time.LocalDate;

/**
 * Panel del Módulo 5: Perfiles Normativos, Score Global y Dictamen de Auditoría.
 */
public class PanelAuditoriaM5 extends JPanel {

    private final AuditoriaService auditoria;
    private final GestorInventario inventario;
    private final OptimizadorMitigacion optimizador;
    private final SimuladorPropagacion simulador;
    private final Runnable onCambioDatos;

    private final DefaultTableModel modeloPerfiles;
    private final JTable tablaPerfiles;

    private final JLabel lblScoreValor = new JLabel("--");
    private final ComponentesUI.BadgeLabel badgeDictamen = new ComponentesUI.BadgeLabel("Sin evaluar");
    private final JLabel lblDetallePerfil = new JLabel("Seleccione o active un perfil y ejecute la auditoría.");
    private final DefaultListModel<String> modeloBrechas = new DefaultListModel<>();

    public PanelAuditoriaM5(AuditoriaService auditoria,
                            GestorInventario inventario,
                            OptimizadorMitigacion optimizador,
                            SimuladorPropagacion simulador,
                            Runnable onCambioDatos) {
        this.auditoria = auditoria;
        this.inventario = inventario;
        this.optimizador = optimizador;
        this.simulador = simulador;
        this.onCambioDatos = onCambioDatos;

        setLayout(new BorderLayout(16, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(18, 22, 22, 22));

        // Izquierda: Perfiles normativos
        ComponentesUI.PanelTarjeta cardPerfiles = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 12));
        cardPerfiles.setMinimumSize(new Dimension(340, 0));

        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.setOpaque(false);
        JLabel tit = new JLabel("Perfiles de Auditoría");
        tit.setFont(TemaUI.FONT_SECCION);
        tit.setForeground(TemaUI.TEXT_PRIMARY);
        header.add(tit, BorderLayout.NORTH);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btns.setOpaque(false);
        ComponentesUI.BotonModerno btnNuevo = new ComponentesUI.BotonModerno("+ Perfil", ComponentesUI.VarianteBoton.PRIMARIO);
        ComponentesUI.BotonModerno btnActivar = new ComponentesUI.BotonModerno("Activar", ComponentesUI.VarianteBoton.SECUNDARIO);
        ComponentesUI.BotonModerno btnEliminar = new ComponentesUI.BotonModerno("Eliminar", ComponentesUI.VarianteBoton.PELIGRO);
        btnNuevo.addActionListener(e -> crearPerfilDialogo());
        btnActivar.addActionListener(e -> activarPerfilSeleccionado());
        btnEliminar.addActionListener(e -> eliminarPerfilSeleccionado());
        btns.add(btnNuevo);
        btns.add(btnActivar);
        btns.add(btnEliminar);
        header.add(btns, BorderLayout.SOUTH);
        cardPerfiles.add(header, BorderLayout.NORTH);

        modeloPerfiles = new DefaultTableModel(
                new String[]{"ID Perfil", "Umbral CVSS", "Cobertura", "Vigencia", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaPerfiles = new JTable(modeloPerfiles);
        cardPerfiles.add(ComponentesUI.crearScrollTabla(tablaPerfiles), BorderLayout.CENTER);
        tablaPerfiles.getColumnModel().getColumn(4).setCellRenderer(new ComponentesUI.BadgeCellRenderer());

        JPanel footerPerfiles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footerPerfiles.setOpaque(false);
        ComponentesUI.BotonModerno btnEjecutar = new ComponentesUI.BotonModerno(
                "Ejecutar Auditoría Ahora", ComponentesUI.VarianteBoton.PRIMARIO);
        btnEjecutar.addActionListener(e -> ejecutarAuditoria());
        footerPerfiles.add(btnEjecutar);
        cardPerfiles.add(footerPerfiles, BorderLayout.SOUTH);

        // Derecha: Dictamen + Brechas
        JPanel derecha = new JPanel(new BorderLayout(0, 16));
        derecha.setOpaque(false);

        ComponentesUI.PanelTarjeta cardDictamen = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 10));
        JPanel filaScore = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        filaScore.setOpaque(false);
        lblScoreValor.setFont(TemaUI.FONT_KPI);
        lblScoreValor.setForeground(TemaUI.TEXT_PRIMARY);
        filaScore.add(new JLabel("SCORE GLOBAL:"));
        filaScore.add(lblScoreValor);
        filaScore.add(badgeDictamen);

        lblDetallePerfil.setFont(TemaUI.FONT_CUERPO);
        lblDetallePerfil.setForeground(TemaUI.TEXT_SECONDARY);
        cardDictamen.add(filaScore, BorderLayout.NORTH);
        cardDictamen.add(lblDetallePerfil, BorderLayout.CENTER);

        ComponentesUI.PanelTarjeta cardBrechas = new ComponentesUI.PanelTarjeta(new BorderLayout(0, 10));
        JLabel titBrechas = new JLabel("Brechas Detectadas");
        titBrechas.setFont(TemaUI.FONT_SECCION);
        titBrechas.setForeground(TemaUI.TEXT_PRIMARY);
        cardBrechas.add(titBrechas, BorderLayout.NORTH);

        JList<String> listaBrechas = new JList<>(modeloBrechas);
        listaBrechas.setFont(TemaUI.FONT_CUERPO);
        listaBrechas.setFixedCellHeight(28);
        cardBrechas.add(new JScrollPane(listaBrechas), BorderLayout.CENTER);

        derecha.add(cardDictamen, BorderLayout.NORTH);
        derecha.add(cardBrechas, BorderLayout.CENTER);

        javax.swing.JSplitPane split = new javax.swing.JSplitPane(javax.swing.JSplitPane.HORIZONTAL_SPLIT, cardPerfiles, derecha);
        split.setResizeWeight(0.45);
        split.setContinuousLayout(true);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
        refrescar();
    }

    public void refrescar() {
        modeloPerfiles.setRowCount(0);
        for (ReporteAuditoria p : auditoria.listarPerfiles()) {
            modeloPerfiles.addRow(new Object[]{
                    p.getIdAuditoria(),
                    String.format("<= %.1f", p.getUmbralTolerancia()),
                    String.format("%.1f%%", p.getPorcentajeCoberturaExigido()),
                    p.getFechaValidez(),
                    auditoria.esPerfilActivo(p.getIdAuditoria()) ? "Activo" : "Inactivo"
            });
        }
        ejecutarAuditoriaSilenciosa();
    }

    private void ejecutarAuditoriaSilenciosa() {
        try {
            ReporteAuditoria rep = auditoria.ejecutarAuditoria(null, inventario, optimizador, simulador);
            mostrarReporte(rep);
        } catch (AuditoriaException ex) {
            lblScoreValor.setText("--");
            badgeDictamen.actualizarEstilo("Sin perfil");
            lblDetallePerfil.setText(ex.getMessage());
            modeloBrechas.clear();
        }
    }

    private void ejecutarAuditoria() {
        int fila = tablaPerfiles.getSelectedRow();
        String id = fila >= 0 ? String.valueOf(modeloPerfiles.getValueAt(fila, 0)) : null;
        try {
            ReporteAuditoria rep = auditoria.ejecutarAuditoria(id, inventario, optimizador, simulador);
            mostrarReporte(rep);
            onCambioDatos.run();
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void mostrarReporte(ReporteAuditoria rep) {
        lblScoreValor.setText(String.format("%.2f%%", rep.getScoreGlobal()));
        lblScoreValor.setForeground(TemaUI.colorEstado(rep.getDictamen()));
        badgeDictamen.actualizarEstilo(rep.getDictamen());
        lblDetallePerfil.setText(String.format(
                "Perfil: %s | Vigencia: %s | Umbral CVSS: <= %.1f | Cobertura Exigida: %.1f%%",
                rep.getIdAuditoria(), rep.getFechaValidez(),
                rep.getUmbralTolerancia(), rep.getPorcentajeCoberturaExigido()));

        modeloBrechas.clear();
        if (rep.listarBrechasPendientes().isEmpty()) {
            modeloBrechas.addElement("Sin brechas detectadas: la infraestructura cumple el perfil.");
        } else {
            for (String brecha : rep.listarBrechasPendientes()) {
                modeloBrechas.addElement("• " + brecha);
            }
        }
    }

    private void crearPerfilDialogo() {
        JTextField txtId = ComponentesUI.crearCampoTexto(14);
        JTextField txtUmbral = ComponentesUI.crearCampoTexto(8);
        JTextField txtCobertura = ComponentesUI.crearCampoTexto(8);
        JTextField txtFecha = ComponentesUI.crearCampoTexto(12);
        txtUmbral.setText("5.0");
        txtCobertura.setText("70.0");
        txtFecha.setText(LocalDate.now().plusYears(1).toString());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        int r = 0;
        agregarFila(form, gbc, r++, "ID Perfil (ej. AUD-2026):", txtId);
        agregarFila(form, gbc, r++, "Umbral CVSS (0.0 - 10.0):", txtUmbral);
        agregarFila(form, gbc, r++, "Cobertura Exigida (%):", txtCobertura);
        agregarFila(form, gbc, r++, "Vigencia (AAAA-MM-DD):", txtFecha);

        int res = JOptionPane.showConfirmDialog(this, form, "Nuevo Perfil de Auditoría",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            double umbral = Double.parseDouble(txtUmbral.getText().trim().replace(',', '.'));
            double cob = Double.parseDouble(txtCobertura.getText().trim().replace(',', '.'));
            LocalDate fecha = ValidadorDatos.validarFechaISO(txtFecha.getText());
            ReporteAuditoria nuevo = new ReporteAuditoria(txtId.getText(), umbral, cob, fecha);
            auditoria.registrarPerfil(nuevo);
            onCambioDatos.run();
        } catch (NumberFormatException ex) {
            ComponentesUI.mostrarError(this, "Umbral y cobertura deben ser valores numéricos.");
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void activarPerfilSeleccionado() {
        int fila = tablaPerfiles.getSelectedRow();
        if (fila < 0) {
            ComponentesUI.mostrarError(this, "Seleccione un perfil para activar.");
            return;
        }
        String id = String.valueOf(modeloPerfiles.getValueAt(fila, 0));
        try {
            auditoria.seleccionarPerfilActivo(id);
            onCambioDatos.run();
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private void eliminarPerfilSeleccionado() {
        int fila = tablaPerfiles.getSelectedRow();
        if (fila < 0) {
            ComponentesUI.mostrarError(this, "Seleccione un perfil para eliminar.");
            return;
        }
        String id = String.valueOf(modeloPerfiles.getValueAt(fila, 0));
        if (!ComponentesUI.confirmar(this, "Eliminar Perfil", "¿Confirma eliminar el perfil " + id + "?")) {
            return;
        }
        try {
            auditoria.eliminarPerfil(id);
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
