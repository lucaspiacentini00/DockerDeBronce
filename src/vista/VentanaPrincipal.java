package vista;

import modelo.Caballero;
import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {

    private CardLayout cardLayout;
    private JPanel panelContenedor;

    public VentanaPrincipal() {
        setTitle("Saint Seiya: Sanctuary Battle");
        setSize(850, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Inicializamos el CardLayout y el panel contenedor
        cardLayout = new CardLayout();
        panelContenedor = new JPanel(cardLayout);

        // Creamos las vistas pasándoles una interfaz o referencia para cambiar de pantalla
        PanelMenu panelMenu = new PanelMenu(this);

        // Añadimos el menú al contenedor con la clave "MENU"
        panelContenedor.add(panelMenu, "MENU");

        add(panelContenedor);

        // Mostramos el menú al arrancar
        cardLayout.show(panelContenedor, "MENU");
    }

    // Método público para que cualquier panel pueda solicitar un cambio de pantalla
    public void cambiarACartelCombate(Caballero jugador, Caballero rival, String escenario, boolean automatico) {
        // Creamos el panel de combate dinámicamente o lo reutilizamos
        PanelCombate panelCombate = new PanelCombate(jugador, rival, escenario, automatico, this);

        // Añadimos el combate con la clave "COMBATE"
        panelContenedor.add(panelCombate, "COMBATE");

        // Cambiamos instantáneamente a la vista de combate
        cardLayout.show(panelContenedor, "COMBATE");
    }

    // Método para volver al menú principal
    public void cambiarAMenu() {
        cardLayout.show(panelContenedor, "MENU");
    }
}