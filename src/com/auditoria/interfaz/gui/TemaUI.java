package com.auditoria.interfaz.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;

/**
 * Tokens de diseño visual para la interfaz gráfica (tema Claro Técnico Limpio).
 */
public final class TemaUI {

    // Superficies
    public static final Color BG_APP = new Color(0xF4, 0xF6, 0xF9);
    public static final Color BG_SURFACE = Color.WHITE;
    public static final Color BG_SURFACE_ALT = new Color(0xF8, 0xFA, 0xFC);
    public static final Color BG_SIDEBAR = new Color(0x0F, 0x17, 0x2A);
    public static final Color BG_SIDEBAR_HOVER = new Color(0x1E, 0x29, 0x3B);
    public static final Color BG_SIDEBAR_ACTIVE = new Color(0x1E, 0x3A, 0x5F);

    // Bordes
    public static final Color BORDER = new Color(0xE2, 0xE8, 0xF0);
    public static final Color BORDER_STRONG = new Color(0xCB, 0xD5, 0xE1);

    // Texto
    public static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A);
    public static final Color TEXT_SECONDARY = new Color(0x47, 0x55, 0x69);
    public static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);
    public static final Color TEXT_SIDEBAR = new Color(0xCB, 0xD5, 0xE1);

    // Acento primario (Azul Cobalto)
    public static final Color ACCENT = new Color(0x25, 0x63, 0xEB);
    public static final Color ACCENT_HOVER = new Color(0x1D, 0x4E, 0xD8);
    public static final Color ACCENT_SOFT = new Color(0xEF, 0xF6, 0xFF);

    // Estados semánticos
    public static final Color CRITICO = new Color(0xDC, 0x26, 0x26);
    public static final Color CRITICO_BG = new Color(0xFE, 0xF2, 0xF2);

    public static final Color ALTO = new Color(0xD9, 0x77, 0x06);
    public static final Color ALTO_BG = new Color(0xFF, 0xFB, 0xEB);

    public static final Color MEDIO = new Color(0xCA, 0x8A, 0x04);
    public static final Color MEDIO_BG = new Color(0xFE, 0xFC, 0xE8);

    public static final Color BAJO = new Color(0x02, 0x84, 0xC7);
    public static final Color BAJO_BG = new Color(0xF0, 0xF9, 0xFF);

    public static final Color EXITO = new Color(0x16, 0xA3, 0x4A);
    public static final Color EXITO_BG = new Color(0xF0, 0xFD, 0xF4);

    public static final Color NEUTRO_BADGE = new Color(0x47, 0x55, 0x69);
    public static final Color NEUTRO_BADGE_BG = new Color(0xF1, 0xF5, 0xF9);

    // Tipografía
    private static final String FAMILIA_UI = resolverFuenteUI();
    private static final String FAMILIA_MONO = resolverFuenteMono();

    public static final Font FONT_TITULO = new Font(FAMILIA_UI, Font.BOLD, 20);
    public static final Font FONT_SECCION = new Font(FAMILIA_UI, Font.BOLD, 15);
    public static final Font FONT_KPI = new Font(FAMILIA_UI, Font.BOLD, 26);
    public static final Font FONT_CUERPO = new Font(FAMILIA_UI, Font.PLAIN, 13);
    public static final Font FONT_CUERPO_BOLD = new Font(FAMILIA_UI, Font.BOLD, 13);
    public static final Font FONT_LABEL = new Font(FAMILIA_UI, Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font(FAMILIA_UI, Font.PLAIN, 11);
    public static final Font FONT_MONO = new Font(FAMILIA_MONO, Font.PLAIN, 12);
    public static final Font FONT_MONO_BOLD = new Font(FAMILIA_MONO, Font.BOLD, 12);

    // Dimensiones
    public static final int RADIO_CARD = 12;
    public static final int RADIO_BTN = 8;

    private TemaUI() {
    }

    private static String resolverFuenteUI() {
        String[] disponibles = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String candidata : new String[]{"Segoe UI", "Inter", "SF Pro Text", "Roboto"}) {
            if (Arrays.asList(disponibles).contains(candidata)) {
                return candidata;
            }
        }
        return Font.SANS_SERIF;
    }

    private static String resolverFuenteMono() {
        String[] disponibles = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String candidata : new String[]{"JetBrains Mono", "Consolas", "Fira Code"}) {
            if (Arrays.asList(disponibles).contains(candidata)) {
                return candidata;
            }
        }
        return Font.MONOSPACED;
    }

    public static Color colorEstado(String texto) {
        if (texto == null) {
            return NEUTRO_BADGE;
        }
        String t = texto.trim().toLowerCase();
        if (t.contains("crít") || t.contains("crit") || t.contains("no conforme") || t.contains("inseguro")) {
            return CRITICO;
        }
        if (t.contains("alto") || t.contains("moderado") || t.contains("pendiente")) {
            return ALTO;
        }
        if (t.contains("medio")) {
            return MEDIO;
        }
        if (t.contains("aceptable") || t.contains("ejecutada") || t.contains("aplicada")
                || t.contains("activo") || t.contains("seguro")) {
            return EXITO;
        }
        if (t.contains("bajo") || t.contains("baja") || t.contains("informativo")) {
            return BAJO;
        }
        return NEUTRO_BADGE;
    }

    public static Color fondoEstado(String texto) {
        if (texto == null) {
            return NEUTRO_BADGE_BG;
        }
        String t = texto.trim().toLowerCase();
        if (t.contains("crít") || t.contains("crit") || t.contains("no conforme") || t.contains("inseguro")) {
            return CRITICO_BG;
        }
        if (t.contains("alto") || t.contains("moderado") || t.contains("pendiente")) {
            return ALTO_BG;
        }
        if (t.contains("medio")) {
            return MEDIO_BG;
        }
        if (t.contains("aceptable") || t.contains("ejecutada") || t.contains("aplicada")
                || t.contains("activo") || t.contains("seguro")) {
            return EXITO_BG;
        }
        if (t.contains("bajo") || t.contains("baja") || t.contains("informativo")) {
            return BAJO_BG;
        }
        return NEUTRO_BADGE_BG;
    }
}
