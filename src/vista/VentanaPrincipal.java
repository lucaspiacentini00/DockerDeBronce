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

        // Inicializamos el CardLayout y el panel contenedor principal
        cardLayout = new CardLayout();
        panelContenedor = new JPanel(cardLayout);

        // Instanciamos tu MainMenu pasándole la referencia de esta ventana
        MainMenu panelMenu = new MainMenu(this);

        // Añadimos el menú al contenedor con la clave "MENU"
        panelContenedor.add(panelMenu, "MENU");

        add(panelContenedor);

        // Mostramos el menú al arrancar la aplicación
        cardLayout.show(panelContenedor, "MENU");
    }

    // Método para cambiar de la vista del menú a la arena de combate
    public void cambiarACartelCombate(Caballero jugador, Caballero rival, String escenario, boolean automatico) {
        // Creamos el panel de combate y se lo pasamos al contenedor
        VentanaCombate panelCombate = new VentanaCombate(jugador, rival, escenario, automatico, this);
        panelContenedor.add(panelCombate, "COMBATE");

        // Hacemos visible la "carta" del combate
        cardLayout.show(panelContenedor, "COMBATE");
    }

    // Método para volver al menú principal desde el combate
    public void cambiarAMenu() {
        cardLayout.show(panelContenedor, "MENU");
    }
}