package vista;

import modelo.Caballero;
import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel panelContenedor;
    private VentanaCombate panelCombateActual;

    public VentanaPrincipal() {
        setTitle("Saint Seiya: Sanctuary Battle");
        setSize(1280, 720);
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
        cardLayout.show(panelContenedor, "MENU");
    }

    // Método para cambiar al panel de selección retro
    public void cambiarASeleccionExhibicion() {
        cardLayout.show(panelContenedor, "SELECCION_EXHIBICION");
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
        panelContenedor.revalidate();
        panelContenedor.repaint();
    }

    // Volver al menú principal
    public void cambiarAMenu() {
        cardLayout.show(panelContenedor, "MENU");
    }
}