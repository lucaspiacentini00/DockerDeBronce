package vista;

import modelo.Caballero;
import modelo.Escenario;
import modelo.GestorPartida;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class PanelSeleccionExhibicion extends JPanel {

    private VentanaPrincipal ventanaPrincipal;

    private JComboBox<Caballero> comboJugador1;
    private JComboBox<Caballero> comboJugador2;
    private JComboBox<Escenario> comboEscenario;
    private JCheckBox checkAutomatico;

    // Colores temáticos Saint Seiya Retro
    private final Color COLOR_FONDO = new Color(15, 15, 25);       // Azul noche muy oscuro
    private final Color COLOR_PANEL = new Color(25, 25, 40);       // Azul oscuro para contenedores
    private final Color COLOR_DORADO = new Color(218, 165, 32);    // Dorado armadura
    private final Color COLOR_TEXTO = new Color(240, 240, 240);    // Blanco grisáceo

    public PanelSeleccionExhibicion(VentanaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        setLayout(new GridBagLayout());
        setBackground(COLOR_FONDO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. Título con estilo Arcade / Retro
        JLabel lblTitulo = new JLabel("--- MODO EXHIBICIÓN ---", JLabel.CENTER);
        lblTitulo.setForeground(COLOR_DORADO);
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(lblTitulo, gbc);

        // Panel central contenedor de los selectores para darle efecto de "caja"
        JPanel panelContenedorOpciones = new JPanel(new GridBagLayout());
        panelContenedorOpciones.setBackground(COLOR_PANEL);

        // Borde dorado clásico de recreativa
        Border bordeLinea = BorderFactory.createLineBorder(COLOR_DORADO, 2);
        TitledBorder bordeTitulo = BorderFactory.createTitledBorder(
                bordeLinea, " CONFIGURACIÓN DE BATALLA ",
                TitledBorder.CENTER, TitledBorder.TOP,
                new Font("Monospaced", Font.BOLD, 14), COLOR_DORADO
        );
        panelContenedorOpciones.setBorder(bordeTitulo);

        GridBagConstraints gbcInterno = new GridBagConstraints();
        gbcInterno.insets = new Insets(10, 15, 10, 15);
        gbcInterno.fill = GridBagConstraints.HORIZONTAL;

        // Estilo común para etiquetas
        Font fuenteEtiquetas = new Font("Monospaced", Font.BOLD, 14);

        // 2. Selector Jugador 1
        gbcInterno.gridy = 0; gbcInterno.gridx = 0;
        JLabel lblJ1 = new JLabel("LADO IZQ (Jugador):");
        lblJ1.setForeground(COLOR_TEXTO);
        lblJ1.setFont(fuenteEtiquetas);
        panelContenedorOpciones.add(lblJ1, gbcInterno);

        comboJugador1 = crearComboBoxEstilizado();
        for (Caballero c : GestorPartida.listaCaballeros) {
            comboJugador1.addItem(c);
        }
        gbcInterno.gridx = 1;
        panelContenedorOpciones.add(comboJugador1, gbcInterno);

        // 3. Selector Jugador 2 (Rival)
        gbcInterno.gridy = 1; gbcInterno.gridx = 0;
        JLabel lblJ2 = new JLabel("LADO DER (Rival):");
        lblJ2.setForeground(COLOR_TEXTO);
        lblJ2.setFont(fuenteEtiquetas);
        panelContenedorOpciones.add(lblJ2, gbcInterno);

        comboJugador2 = crearComboBoxEstilizado();
        for (Caballero c : GestorPartida.listaCaballeros) {
            comboJugador2.addItem(c);
        }
        gbcInterno.gridx = 1;
        panelContenedorOpciones.add(comboJugador2, gbcInterno);

        // 4. Selector de Escenario
        gbcInterno.gridy = 2; gbcInterno.gridx = 0;
        JLabel lblEscenario = new JLabel("ESCENARIO:");
        lblEscenario.setForeground(COLOR_TEXTO);
        lblEscenario.setFont(fuenteEtiquetas);
        panelContenedorOpciones.add(lblEscenario, gbcInterno);

        comboEscenario = crearComboBoxEstilizado();
        for (Escenario e : GestorPartida.listaEscenarios) {
            comboEscenario.addItem(e);
        }
        gbcInterno.gridx = 1;
        panelContenedorOpciones.add(comboEscenario, gbcInterno);

        // 5. Checkbox Automático
        checkAutomatico = new JCheckBox(" Activar Modo CPU vs CPU (Automático)");
        checkAutomatico.setForeground(COLOR_DORADO);
        checkAutomatico.setBackground(COLOR_PANEL);
        checkAutomatico.setFont(fuenteEtiquetas);
        gbcInterno.gridy = 3; gbcInterno.gridx = 0; gbcInterno.gridwidth = 2;
        panelContenedorOpciones.add(checkAutomatico, gbcInterno);

        // Añadimos el panel contenedor a la ventana principal
        gbc.gridy = 1; gbc.gridwidth = 2;
        add(panelContenedorOpciones, gbc);

        // 6. Botones de acción inferiores
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelBotones.setBackground(COLOR_FONDO);

        JButton btnVolver = crearBotonEstilizado("<< MENÚ");
        JButton btnComenzar = crearBotonEstilizado("¡¡ COMBATIR !!");

        panelBotones.add(btnVolver);
        panelBotones.add(btnComenzar);

        gbc.gridy = 2; gbc.gridwidth = 2;
        add(panelBotones, gbc);

        // --- ACCIONES DE LOS BOTONES ---
        btnVolver.addActionListener(e -> ventanaPrincipal.cambiarAMenu());

        btnComenzar.addActionListener(e -> {
            Caballero j1 = (Caballero) comboJugador1.getSelectedItem();
            Caballero j2 = (Caballero) comboJugador2.getSelectedItem();
            Escenario esc = (Escenario) comboEscenario.getSelectedItem();
            boolean esAutomatico = checkAutomatico.isSelected();

            if (j1 != null && j2 != null && esc != null) {
                String nombreArchivoEscenario = esc.getArchivoImagen().replace(".jpg", "");
                ventanaPrincipal.cambiarACartelCombate(j1, j2, nombreArchivoEscenario, esAutomatico);
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona todos los combatientes y el escenario.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    // Métodos auxiliares para mantener el diseño limpio y unificado
    private JComboBox crearComboBoxEstilizado() {
        JComboBox combo = new JComboBox();
        combo.setBackground(new Color(40, 40, 60));
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("Monospaced", Font.PLAIN, 13));
        return combo;
    }

    private JButton crearBotonEstilizado(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(new Color(50, 50, 80));
        boton.setForeground(COLOR_DORADO);
        boton.setFont(new Font("Monospaced", Font.BOLD, 15));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(COLOR_DORADO, 2));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Efecto hover simple al pasar el ratón
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                boton.setBackground(COLOR_DORADO);
                boton.setForeground(Color.BLACK);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                boton.setBackground(new Color(50, 50, 80));
                boton.setForeground(COLOR_DORADO);
            }
        });
        return boton;
    }
}