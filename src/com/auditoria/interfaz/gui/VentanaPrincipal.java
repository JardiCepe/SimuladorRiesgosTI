package com.auditoria.interfaz.gui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.auditoria.negocio.AuditoriaService;
import com.auditoria.negocio.GestorInventario;
import com.auditoria.negocio.MotorCVSS;
import com.auditoria.negocio.OptimizadorMitigacion;
import com.auditoria.negocio.SimuladorPropagacion;
import com.auditoria.util.AuditoriaException;
import com.auditoria.util.DatosIniciales;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Ventana principal de la interfaz gráfica moderna del Simulador de Riesgos TI.
 */
public class VentanaPrincipal extends JFrame {

    private final GestorInventario inventario;
    private final MotorCVSS motorCVSS;
    private final SimuladorPropagacion simulador;
    private final OptimizadorMitigacion optimizador;
    private final AuditoriaService auditoria;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenedorVistas = new JPanel(cardLayout);

    private final JLabel lblTituloVista = new JLabel("Resumen Ejecutivo");
    private final JLabel lblSubtituloVista = new JLabel("Panorama general de riesgo, severidad y cumplimiento");

    private final Map<String, NavItem> botonesNav = new LinkedHashMap<>();
    private String vistaActual = "DASHBOARD";

    private final PanelDashboard panelDashboard;
    private final PanelInventarioM1 panelM1;
    private final PanelCVSSM2 panelM2;
    private final PanelPropagacionM3 panelM3;
    private final PanelMitigacionM4 panelM4;
    private final PanelAuditoriaM5 panelM5;

    public VentanaPrincipal(GestorInventario inventario,
                            MotorCVSS motorCVSS,
                            SimuladorPropagacion simulador,
                            OptimizadorMitigacion optimizador,
                            AuditoriaService auditoria) {
        this.inventario = inventario;
        this.motorCVSS = motorCVSS;
        this.simulador = simulador;
        this.optimizador = optimizador;
        this.auditoria = auditoria;

        setTitle("Simulador de Riesgos y Auditoría TI — POO");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 740));
        setSize(1280, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaUI.BG_APP);
        setLayout(new BorderLayout());

        // Inicializar paneles
        Runnable onCambioDatos = this::refrescarTodo;
        panelDashboard = new PanelDashboard(inventario, motorCVSS, simulador, optimizador, auditoria);
        panelM1 = new PanelInventarioM1(inventario, simulador, optimizador, onCambioDatos);
        panelM2 = new PanelCVSSM2(motorCVSS, inventario, optimizador, onCambioDatos);
        panelM3 = new PanelPropagacionM3(simulador, inventario, onCambioDatos);
        panelM4 = new PanelMitigacionM4(optimizador, inventario, motorCVSS, simulador, onCambioDatos);
        panelM5 = new PanelAuditoriaM5(auditoria, inventario, optimizador, simulador, onCambioDatos);

        contenedorVistas.setOpaque(false);
        contenedorVistas.add(panelDashboard, "DASHBOARD");
        contenedorVistas.add(panelM1, "M1");
        contenedorVistas.add(panelM2, "M2");
        contenedorVistas.add(panelM3, "M3");
        contenedorVistas.add(panelM4, "M4");
        contenedorVistas.add(panelM5, "M5");

        add(crearSidebar(), BorderLayout.WEST);

        JPanel zonaDerecha = new JPanel(new BorderLayout());
        zonaDerecha.setOpaque(false);
        zonaDerecha.add(crearTopBar(), BorderLayout.NORTH);
        zonaDerecha.add(contenedorVistas, BorderLayout.CENTER);
        add(zonaDerecha, BorderLayout.CENTER);

        navegarA("DASHBOARD", "Resumen Ejecutivo", "Panorama general de riesgo, severidad y cumplimiento");
    }

    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(TemaUI.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(246, 0));
        sidebar.setBorder(new EmptyBorder(20, 14, 18, 14));

        // Cabecera de marca
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(0, 8, 22, 8));

        JLabel lblApp = new JLabel("SimuladorRiesgosTI");
        lblApp.setFont(TemaUI.FONT_SECCION);
        lblApp.setForeground(Color.WHITE);
        JLabel lblDesc = new JLabel("Auditoría Ciberseguridad PYME");
        lblDesc.setFont(TemaUI.FONT_SMALL);
        lblDesc.setForeground(TemaUI.TEXT_MUTED);
        brand.add(lblApp);
        brand.add(Box.createVerticalStrut(3));
        brand.add(lblDesc);

        sidebar.add(brand, BorderLayout.NORTH);

        // Lista de navegación
        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        agregarItemNav(menu, "DASHBOARD", "Resumen Ejecutivo", "Resumen Ejecutivo",
                "Panorama general de riesgo, severidad y cumplimiento");
        menu.add(Box.createVerticalStrut(10));
        JLabel lblMod = new JLabel("  MÓDULOS DEL SISTEMA");
        lblMod.setFont(TemaUI.FONT_SMALL);
        lblMod.setForeground(TemaUI.TEXT_MUTED);
        lblMod.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(lblMod);
        menu.add(Box.createVerticalStrut(6));

        agregarItemNav(menu, "M1", "M1 · Inventario y Puertos", "M1 · Inventario y Exposición",
                "Gestión de servidores, estaciones, dispositivos y puertos");
        agregarItemNav(menu, "M2", "M2 · Catálogo CVSS", "M2 · Catálogo CVE y CVSS v3.1",
                "Registro de vulnerabilidades, cálculo CVSS y asociación a activos");
        agregarItemNav(menu, "M3", "M3 · Topología y Propagación", "M3 · Topología y Efecto Dominó",
                "Enlaces de red y simulación de propagación lateral");
        agregarItemNav(menu, "M4", "M4 · Plan de Mitigación", "M4 · Mitigación y Mochila 0/1",
                "Acciones de parcheo y optimización bajo presupuesto");
        agregarItemNav(menu, "M5", "M5 · Auditoría y Dictamen", "M5 · Auditoría y Cumplimiento",
                "Perfiles normativos, Score Global y brechas detectadas");

        sidebar.add(menu, BorderLayout.CENTER);

        // Pie de sidebar
        JLabel footer = new JLabel("<html><span style='color:#64748B'>ISWZ1103 · Java Swing<br>Modo --cli disponible</span></html>");
        footer.setFont(TemaUI.FONT_SMALL);
        footer.setBorder(new EmptyBorder(10, 8, 0, 8));
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private void agregarItemNav(JPanel contenedor, String clave, String etiqueta,
                                String titulo, String subtitulo) {
        NavItem btn = new NavItem(etiqueta);
        btn.addActionListener(e -> navegarA(clave, titulo, subtitulo));
        botonesNav.put(clave, btn);
        contenedor.add(btn);
        contenedor.add(Box.createVerticalStrut(4));
    }

    private JPanel crearTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(TemaUI.BG_SURFACE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaUI.BORDER),
                new EmptyBorder(14, 22, 14, 22)));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        lblTituloVista.setFont(TemaUI.FONT_TITULO);
        lblTituloVista.setForeground(TemaUI.TEXT_PRIMARY);
        lblSubtituloVista.setFont(TemaUI.FONT_SMALL);
        lblSubtituloVista.setForeground(TemaUI.TEXT_MUTED);
        textos.add(lblTituloVista);
        textos.add(Box.createVerticalStrut(2));
        textos.add(lblSubtituloVista);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        ComponentesUI.BotonModerno btnTema = new ComponentesUI.BotonModerno(
                "Modo Oscuro", ComponentesUI.VarianteBoton.SECUNDARIO);
        btnTema.addActionListener(e -> alternarTema(btnTema, top));

        ComponentesUI.BotonModerno btnReiniciar = new ComponentesUI.BotonModerno(
                "Reiniciar Escenario PYME", ComponentesUI.VarianteBoton.SECUNDARIO);
        btnReiniciar.addActionListener(e -> reiniciarEscenario());
        acciones.add(btnTema);
        acciones.add(btnReiniciar);

        top.add(textos, BorderLayout.WEST);
        top.add(acciones, BorderLayout.EAST);
        return top;
    }

    private void navegarA(String clave, String titulo, String subtitulo) {
        this.vistaActual = clave;
        lblTituloVista.setText(titulo);
        lblSubtituloVista.setText(subtitulo);
        for (Map.Entry<String, NavItem> entry : botonesNav.entrySet()) {
            entry.getValue().setActivo(entry.getKey().equals(clave));
        }
        refrescarVistaActual();
        cardLayout.show(contenedorVistas, clave);
    }

    private void refrescarVistaActual() {
        switch (vistaActual) {
            case "DASHBOARD" -> panelDashboard.refrescar();
            case "M1" -> panelM1.refrescar();
            case "M2" -> panelM2.refrescar();
            case "M3" -> panelM3.refrescar();
            case "M4" -> panelM4.refrescar();
            case "M5" -> panelM5.refrescar();
        }
    }

    public void refrescarTodo() {
        panelDashboard.refrescar();
        panelM1.refrescar();
        panelM2.refrescar();
        panelM3.refrescar();
        panelM4.refrescar();
        panelM5.refrescar();
    }

    private void alternarTema(ComponentesUI.BotonModerno btnTema, JPanel topBar) {
        boolean irAOscuro = !TemaUI.isModoOscuro();
        TemaUI.setModoOscuro(irAOscuro);
        if (irAOscuro) {
            FlatDarkLaf.setup();
            btnTema.setText("Modo Claro");
        } else {
            FlatLightLaf.setup();
            btnTema.setText("Modo Oscuro");
        }
        FlatLaf.updateUI();
        getContentPane().setBackground(TemaUI.BG_APP);
        topBar.setBackground(TemaUI.BG_SURFACE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaUI.BORDER),
                new EmptyBorder(14, 22, 14, 22)));
        lblTituloVista.setForeground(TemaUI.TEXT_PRIMARY);
        lblSubtituloVista.setForeground(TemaUI.TEXT_MUTED);
        refrescarTodo();
        repaint();
    }

    private void reiniciarEscenario() {
        if (!ComponentesUI.confirmar(this, "Reiniciar Escenario PYME",
                "Se restaurarán los activos, CVEs, enlaces, mitigaciones y perfil iniciales. ¿Desea continuar?")) {
            return;
        }
        try {
            simulador.reiniciarSimulacion();
            auditoria.reiniciarPerfiles();
            for (var acc : optimizador.listarAcciones()) {
                optimizador.eliminarAccion(acc.getIdAccion());
            }
            for (var cve : motorCVSS.listarCatalogo()) {
                motorCVSS.eliminarVulnerabilidad(cve.getCodigoCVE());
            }
            for (var act : inventario.listarActivos()) {
                inventario.eliminarActivo(act.getIdActivo());
            }
            DatosIniciales.cargarTopologiaPYME(inventario, motorCVSS, simulador, optimizador, auditoria);
            refrescarTodo();
            ComponentesUI.mostrarExito(this, "Escenario PYME restaurado correctamente.");
        } catch (AuditoriaException ex) {
            ComponentesUI.mostrarError(this, ex.getMessage());
        }
    }

    private static class NavItem extends JButton {
        private boolean activo = false;
        private boolean hovered = false;

        NavItem(String texto) {
            super(texto);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(TemaUI.FONT_CUERPO_BOLD);
            setForeground(TemaUI.TEXT_SIDEBAR);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 14, 10, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setAlignmentX(LEFT_ALIGNMENT);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setActivo(boolean activo) {
            this.activo = activo;
            setForeground(activo ? Color.WHITE : TemaUI.TEXT_SIDEBAR);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (activo) {
                g2.setColor(TemaUI.BG_SIDEBAR_ACTIVE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(TemaUI.ACCENT);
                g2.fillRoundRect(0, 6, 4, getHeight() - 12, 4, 4);
            } else if (hovered) {
                g2.setColor(TemaUI.BG_SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
