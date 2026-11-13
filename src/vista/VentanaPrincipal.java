package vista;

import modelo.Caballero;
import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {

    private CardLayout cardLayout;
    private JPanel panelContenedor;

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
        VentanaCombate panelCombate = new VentanaCombate(jugador, rival, escenario, automatico, this);
        panelContenedor.add(panelCombate, "COMBATE");
        cardLayout.show(panelContenedor, "COMBATE");
    }

    // Volver al menú principal
    public void cambiarAMenu() {
        cardLayout.show(panelContenedor, "MENU");
    }
}