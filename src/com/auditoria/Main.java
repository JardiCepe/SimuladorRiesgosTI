package com.auditoria;

import com.formdev.flatlaf.FlatLightLaf;
import com.auditoria.interfaz.MenuConsola;
import com.auditoria.interfaz.gui.VentanaPrincipal;
import com.auditoria.negocio.AuditoriaService;
import com.auditoria.negocio.GestorInventario;
import com.auditoria.negocio.MotorCVSS;
import com.auditoria.negocio.OptimizadorMitigacion;
import com.auditoria.negocio.SimuladorPropagacion;
import com.auditoria.util.AuditoriaException;
import com.auditoria.util.DatosIniciales;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;

public class Main {

    public static void main(String[] args) {
        GestorInventario inventario = new GestorInventario();
        MotorCVSS motorCVSS = new MotorCVSS();
        SimuladorPropagacion simulador = new SimuladorPropagacion();
        OptimizadorMitigacion optimizador = new OptimizadorMitigacion();
        AuditoriaService auditoria = new AuditoriaService();

        try {
            DatosIniciales.cargarTopologiaPYME(inventario, motorCVSS, simulador, optimizador, auditoria);
        } catch (AuditoriaException ex) {
            System.err.println("Advertencia al cargar datos iniciales: " + ex.getMessage());
        }

        boolean modoConsola = GraphicsEnvironment.isHeadless();
        if (args != null) {
            for (String arg : args) {
                if ("--cli".equalsIgnoreCase(arg)) {
                    modoConsola = true;
                    break;
                }
            }
        }

        if (modoConsola) {
            MenuConsola menu = new MenuConsola(inventario, motorCVSS, simulador, optimizador, auditoria);
            menu.iniciar();
        } else {
            FlatLightLaf.setup();
            javax.swing.UIManager.put("Button.arc", 8);
            javax.swing.UIManager.put("Component.arc", 8);
            javax.swing.UIManager.put("TextComponent.arc", 8);
            javax.swing.UIManager.put("ScrollBar.width", 10);
            javax.swing.UIManager.put("ScrollBar.thumbArc", 999);
            javax.swing.UIManager.put("TitlePane.unifiedBackground", true);
            SwingUtilities.invokeLater(() -> {
                VentanaPrincipal ventana = new VentanaPrincipal(
                        inventario, motorCVSS, simulador, optimizador, auditoria);
                ventana.setVisible(true);
            });
        }
    }
}
