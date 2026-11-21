package vista;

import logica.ConfiguracionCombate;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class MainMenu extends JPanel {

    private final VentanaPrincipal ventanaPrincipal;
    private JButton btnPantallaCompleta;

    // Recibimos la ventana contenedora principal por constructor
    public MainMenu(VentanaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        setLayout(new BorderLayout());
        setBackground(new Color(25, 25, 35));

        // Panel superior con título centrado y botón pequeño arriba a la derecha
        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBackground(new Color(15, 15, 25));
        panelTitulo.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));

        JLabel lblTitulo = new JLabel("<html><center><font color='#f1c40f' size='6'><b>SAINT SEIYA</b></font><br><font color='#ffffff' size='4'>Sanctuary Battle</font></center></html>", SwingConstants.CENTER);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        panelTitulo.add(lblTitulo, BorderLayout.CENTER);

        btnPantallaCompleta = crearBotonEsquina(textoPantallaCompleta());
        btnPantallaCompleta.addActionListener(e -> {
            ventanaPrincipal.alternarPantallaCompleta();
            actualizarTextoPantallaCompleta();
        });

        JPanel panelEsquinaDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelEsquinaDerecha.setOpaque(false);
        panelEsquinaDerecha.add(btnPantallaCompleta);
        panelTitulo.add(panelEsquinaDerecha, BorderLayout.EAST);

        add(panelTitulo, BorderLayout.NORTH);

        // Panel central con los botones principales (4 filas)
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

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                actualizarTextoPantallaCompleta();
            }
        });
    }

    private String textoPantallaCompleta() {
        boolean activa = ventanaPrincipal != null && ventanaPrincipal.isPantallaCompleta();
        return activa ? "⛶ Ventana (F11)" : "⛶ Pantalla completa (F11)";
    }

    private void actualizarTextoPantallaCompleta() {
        if (btnPantallaCompleta != null) {
            btnPantallaCompleta.setText(textoPantallaCompleta());
        }
    }

    private JButton crearBotonEsquina(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Monospaced", Font.BOLD, 11));
        boton.setBackground(new Color(35, 38, 56));
        boton.setForeground(new Color(241, 196, 15));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 165, 32), 1),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)
        ));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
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