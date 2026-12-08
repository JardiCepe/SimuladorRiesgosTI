package com.auditoria.interfaz.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Componentes Swing reutilizables con estética moderna (Java 2D puro).
 */
public final class ComponentesUI {

    public enum VarianteBoton {
        PRIMARIO,
        SECUNDARIO,
        PELIGRO,
        EXITO
    }

    private ComponentesUI() {
    }

    /**
     * Tarjeta con fondo blanco, esquinas redondeadas y borde sutil.
     */
    public static class PanelTarjeta extends JPanel {
        private Color colorFondo = TemaUI.BG_SURFACE;
        private Color colorBorde = TemaUI.BORDER;
        private int radio = TemaUI.RADIO_CARD;

        public PanelTarjeta() {
            this(new BorderLayout());
        }

        public PanelTarjeta(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 16, 18));
        }

        public void setColorFondo(Color colorFondo) {
            this.colorFondo = colorFondo;
            repaint();
        }

        public void setColorBorde(Color colorBorde) {
            this.colorBorde = colorBorde;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(colorFondo);
            g2.fillRoundRect(0, 0, w - 1, h - 1, radio, radio);
            g2.setColor(colorBorde);
            g2.drawRoundRect(0, 0, w - 1, h - 1, radio, radio);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Botón plano con esquinas redondeadas y estado hover.
     */
    public static class BotonModerno extends JButton {
        private final VarianteBoton variante;
        private boolean hovered = false;

        public BotonModerno(String texto, VarianteBoton variante) {
            super(texto);
            this.variante = variante;
            setFont(TemaUI.FONT_CUERPO_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(8, 16, 8, 16));
            setBorder(new EmptyBorder(8, 16, 8, 16));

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

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg;
            Color fg;
            Color borde = null;

            switch (variante) {
                case PRIMARIO -> {
                    bg = !isEnabled() ? TemaUI.BORDER_STRONG
                            : (hovered ? TemaUI.ACCENT_HOVER : TemaUI.ACCENT);
                    fg = Color.WHITE;
                }
                case PELIGRO -> {
                    bg = !isEnabled() ? TemaUI.BORDER_STRONG
                            : (hovered ? new Color(0xB9, 0x1C, 0x1C) : TemaUI.CRITICO);
                    fg = Color.WHITE;
                }
                case EXITO -> {
                    bg = !isEnabled() ? TemaUI.BORDER_STRONG
                            : (hovered ? new Color(0x15, 0x80, 0x3D) : TemaUI.EXITO);
                    fg = Color.WHITE;
                }
                default -> {
                    bg = hovered ? TemaUI.BG_SURFACE_ALT : Color.WHITE;
                    fg = isEnabled() ? TemaUI.TEXT_PRIMARY : TemaUI.TEXT_MUTED;
                    borde = TemaUI.BORDER_STRONG;
                }
            }

            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, TemaUI.RADIO_BTN, TemaUI.RADIO_BTN);
            if (borde != null) {
                g2.setColor(borde);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, TemaUI.RADIO_BTN, TemaUI.RADIO_BTN);
            }
            setForeground(fg);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Etiqueta tipo píldora para estados y severidades.
     */
    public static class BadgeLabel extends JLabel {
        private Color bg = TemaUI.NEUTRO_BADGE_BG;

        public BadgeLabel(String texto) {
            super(texto, SwingConstants.CENTER);
            setFont(TemaUI.FONT_SMALL);
            setOpaque(false);
            setBorder(new EmptyBorder(3, 10, 3, 10));
            actualizarEstilo(texto);
        }

        public void actualizarEstilo(String texto) {
            setText(texto);
            setForeground(TemaUI.colorEstado(texto));
            this.bg = TemaUI.fondoEstado(texto);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Renderizador de celdas de tabla como píldoras semánticas.
     */
    public static class BadgeCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            String texto = value == null ? "" : value.toString();
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
            wrapper.setOpaque(true);
            wrapper.setBackground(isSelected ? TemaUI.ACCENT_SOFT
                    : (row % 2 == 0 ? TemaUI.BG_SURFACE : TemaUI.BG_SURFACE_ALT));
            wrapper.add(new BadgeLabel(texto));
            return wrapper;
        }
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(TemaUI.FONT_CUERPO);
        tabla.setRowHeight(34);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(TemaUI.BORDER);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(TemaUI.ACCENT_SOFT);
        tabla.setSelectionForeground(TemaUI.TEXT_PRIMARY);
        tabla.setFillsViewportHeight(true);
        tabla.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = tabla.getTableHeader();
        header.setFont(TemaUI.FONT_LABEL);
        header.setBackground(TemaUI.BG_SURFACE_ALT);
        header.setForeground(TemaUI.TEXT_SECONDARY);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TemaUI.BORDER_STRONG));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? TemaUI.BG_SURFACE : TemaUI.BG_SURFACE_ALT);
                    c.setForeground(TemaUI.TEXT_PRIMARY);
                }
                return c;
            }
        };
        tabla.setDefaultRenderer(Object.class, cellRenderer);
    }

    public static JScrollPane crearScrollTabla(JTable tabla) {
        estilizarTabla(tabla);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(TemaUI.BORDER));
        scroll.getViewport().setBackground(TemaUI.BG_SURFACE);
        return scroll;
    }

    public static JTextField crearCampoTexto(int columnas) {
        JTextField campo = new JTextField(columnas);
        estilizarCampo(campo);
        return campo;
    }

    public static void estilizarCampo(JComponent campo) {
        campo.setFont(TemaUI.FONT_CUERPO);
        campo.setBackground(Color.WHITE);
        campo.setForeground(TemaUI.TEXT_PRIMARY);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUI.BORDER_STRONG, 1),
                new EmptyBorder(6, 10, 6, 10)));
    }

    public static <T> JComboBox<T> crearCombo(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setFont(TemaUI.FONT_CUERPO);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TemaUI.TEXT_PRIMARY);
        return combo;
    }

    public static JLabel crearLabelCampo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(TemaUI.FONT_LABEL);
        label.setForeground(TemaUI.TEXT_SECONDARY);
        return label;
    }

    public static PanelTarjeta crearTarjetaKPI(String titulo, JLabel valorLabel, JLabel subLabel, Color acento) {
        PanelTarjeta card = new PanelTarjeta(new BorderLayout(0, 6));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(TemaUI.FONT_LABEL);
        lblTitulo.setForeground(TemaUI.TEXT_MUTED);
        top.add(lblTitulo, BorderLayout.WEST);

        JPanel barra = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(acento);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose();
            }
        };
        barra.setPreferredSize(new Dimension(28, 5));
        barra.setOpaque(false);
        top.add(barra, BorderLayout.EAST);

        valorLabel.setFont(TemaUI.FONT_KPI);
        valorLabel.setForeground(TemaUI.TEXT_PRIMARY);

        subLabel.setFont(TemaUI.FONT_SMALL);
        subLabel.setForeground(TemaUI.TEXT_SECONDARY);

        card.add(top, BorderLayout.NORTH);
        card.add(valorLabel, BorderLayout.CENTER);
        card.add(subLabel, BorderLayout.SOUTH);
        return card;
    }

    public static void mostrarError(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Validación / Error de Operación",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarExito(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Operación Completada",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component parent, String titulo, String mensaje) {
        int res = JOptionPane.showConfirmDialog(parent, mensaje, titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return res == JOptionPane.YES_OPTION;
    }
}
