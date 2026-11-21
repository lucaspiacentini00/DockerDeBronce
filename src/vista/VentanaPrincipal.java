package vista;

import modelo.Caballero;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class VentanaPrincipal extends JFrame {

    private static final int ANCHO_VENTANA = 1280;
    private static final int ALTO_VENTANA = 720;

    private final CardLayout cardLayout;
    private final JPanel panelContenedor;
    private VentanaCombate panelCombateActual;
    private boolean pantallaCompleta = false;

    public VentanaPrincipal() {
        setTitle("Saint Seiya: Sanctuary Battle");
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        panelContenedor = new JPanel(cardLayout);

        // 1. Menú Principal
        MainMenu panelMenu = new MainMenu(this);
        panelContenedor.add(panelMenu, "MENU");

        // 2. Panel de Selección de Exhibición (El panel retro/arcade estilizado)
        PanelSeleccionExhibicion panelSeleccion = new PanelSeleccionExhibicion(this);
        panelContenedor.add(panelSeleccion, "SELECCION_EXHIBICION");

        add(panelContenedor);

        configurarAtajoPantallaCompleta();
        configurarReescaladoAutomatico();

        cardLayout.show(panelContenedor, "MENU");
        refrescarEscaladoActual();
    }

    // Método para cambiar al panel de selección retro
    public void cambiarASeleccionExhibicion() {
        cardLayout.show(panelContenedor, "SELECCION_EXHIBICION");
        refrescarEscaladoActual();
    }

    // Método para cambiar a la arena de combate
    public void cambiarACartelCombate(Caballero jugador, Caballero rival, String escenario, boolean automatico) {
        String escenarioLimpio = (escenario != null && !escenario.isBlank())
                ? escenario.replace(".jpg", "").replace(".png", "").trim()
                : "17";

        if (panelCombateActual != null) {
            panelContenedor.remove(panelCombateActual);
        }

        panelCombateActual = new VentanaCombate(jugador, rival, escenarioLimpio, automatico, this);
        panelContenedor.add(panelCombateActual, "COMBATE");
        cardLayout.show(panelContenedor, "COMBATE");
        refrescarEscaladoActual();
    }

    // Volver al menú principal
    public void cambiarAMenu() {
        cardLayout.show(panelContenedor, "MENU");
        refrescarEscaladoActual();
    }

    public void alternarPantallaCompleta() {
        pantallaCompleta = !pantallaCompleta;
        dispose();
        setUndecorated(pantallaCompleta);

        if (pantallaCompleta) {
            setExtendedState(JFrame.MAXIMIZED_BOTH);
        } else {
            setExtendedState(JFrame.NORMAL);
            setSize(ANCHO_VENTANA, ALTO_VENTANA);
            setLocationRelativeTo(null);
        }

        setVisible(true);
        refrescarEscaladoActual();
    }

    public boolean isPantallaCompleta() {
        return pantallaCompleta;
    }

    public float getFactorEscaladoActual() {
        return EscaladoUI.calcularFactor(getWidth(), getHeight());
    }

    public void refrescarEscaladoActual() {
        EscaladoUI.aplicarEscalado(panelContenedor, getWidth(), getHeight());
    }

    private void configurarReescaladoAutomatico() {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                refrescarEscaladoActual();
            }
        });
    }

    private void configurarAtajoPantallaCompleta() {
        JRootPane root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        im.put(KeyStroke.getKeyStroke("F11"), "toggleFullscreen");
        am.put("toggleFullscreen", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                alternarPantallaCompleta();
            }
        });
    }
}