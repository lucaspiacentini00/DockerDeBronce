package vista;

import logica.ConfiguracionCombate;

import javax.swing.*;
import java.awt.*;

public class MainMenu extends JPanel {

    private final VentanaPrincipal ventanaPrincipal;

    // Recibimos la ventana contenedora principal por constructor
    public MainMenu(VentanaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        setLayout(new BorderLayout());
        setBackground(new Color(25, 25, 35));

        // Panel superior con título
        JPanel panelTitulo = new JPanel();
        panelTitulo.setBackground(new Color(15, 15, 25));
        JLabel lblTitulo = new JLabel("<html><center><font color='#f1c40f' size='6'><b>SAINT SEIYA</b></font><br><font color='#ffffff' size='4'>Sanctuary Battle</font></center></html>");
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));
        panelTitulo.add(lblTitulo);
        add(panelTitulo, BorderLayout.NORTH);

        // Panel central con los botones
        JPanel panelBotones = new JPanel(new GridLayout(4, 1, 15, 15));
        panelBotones.setBackground(new Color(25, 25, 35));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        JButton btnAuto = crearBotonEstilizado("1. Modo Aleatorio Automático");
        JButton btnExhibicion = crearBotonEstilizado("2. Modo Exhibición (Elección Manual)");
        JButton btnTemplos = crearBotonEstilizado("3. Modo 12 Templos (Próximamente)");
        JButton btnSalir = crearBotonEstilizado("0. Salir del Santuario");

        // --- 1. MODO AUTOMÁTICO (MODO NORMAL AUTOMATIZADO) ---
        btnAuto.addActionListener(e -> {
            ConfiguracionCombate config = ConfiguracionCombate.generarAutomatico();

            if (config == null) {
                JOptionPane.showMessageDialog(this, "No hay suficientes caballeros cargados.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ventanaPrincipal.cambiarACartelCombate(
                    config.getCombatiente1(),
                    config.getCombatiente2(),
                    config.getCodigoEscenario(),
                    config.isAutomatico()
            );
        });

        // --- 2. MODO EXHIBICIÓN ---
        btnExhibicion.addActionListener(e -> ventanaPrincipal.cambiarASeleccionExhibicion());

        btnTemplos.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "El camino a las 12 Casas aún está cerrado...", "Aviso", JOptionPane.INFORMATION_MESSAGE)
        );

        btnSalir.addActionListener(e -> System.exit(0));

        panelBotones.add(btnAuto);
        panelBotones.add(btnExhibicion);
        panelBotones.add(btnTemplos);
        panelBotones.add(btnSalir);

        add(panelBotones, BorderLayout.CENTER);
    }

    private JButton crearBotonEstilizado(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 14));
        boton.setBackground(new Color(41, 128, 185));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }
}