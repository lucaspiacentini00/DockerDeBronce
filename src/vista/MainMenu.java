package vista;

import logica.ModoAuto;
import modelo.Caballero;
import modelo.GestorPartida;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Random;

public class MainMenu extends JPanel {

    private VentanaPrincipal ventanaPrincipal;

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

        // --- 1. MODO AUTOMÁTICO ---
        btnAuto.addActionListener(e -> {
            ModoAuto.DatosSimulacion sim = ModoAuto.generarSimulacion();

            if (sim == null) {
                JOptionPane.showMessageDialog(this, "No hay suficientes caballeros cargados.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Cambiamos al panel de combate en modo automático (true) pasando los datos limpios
            ventanaPrincipal.cambiarACartelCombate(sim.getCombatiente1(), sim.getCombatiente2(), sim.getEscenario(), true);
        });

        // --- 2. MODO EXHIBICIÓN ---
        btnExhibicion.addActionListener(e -> abrirDialogoSeleccionExhibicion());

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

    // Ventana emergente para elegir los combatientes manualmente
    private void abrirDialogoSeleccionExhibicion() {
        List<Caballero> catalogo = GestorPartida.getListaCaballeros();
        if (catalogo == null || catalogo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El catálogo de caballeros está vacío.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialogo = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Selección - Modo Exhibición", true);
        dialogo.setSize(400, 300);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new GridLayout(4, 1, 10, 10));

        JPanel panelJugador = new JPanel(new FlowLayout());
        panelJugador.add(new JLabel("Elige tu Caballero:"));
        JComboBox<Caballero> comboJugador = new JComboBox<>(catalogo.toArray(new Caballero[0]));
        comboJugador.setRenderer(crearRenderizadorCaballero());
        panelJugador.add(comboJugador);

        JPanel panelRival = new JPanel(new FlowLayout());
        panelRival.add(new JLabel("Elige tu Rival:"));
        JComboBox<Caballero> comboRival = new JComboBox<>(catalogo.toArray(new Caballero[0]));
        comboRival.setRenderer(crearRenderizadorCaballero());
        if (catalogo.size() > 1) comboRival.setSelectedIndex(1);
        panelRival.add(comboRival);

        JButton btnComenzar = new JButton("⚔️ ¡Iniciar Combate!");
        btnComenzar.setBackground(new Color(46, 204, 113));
        btnComenzar.setForeground(Color.WHITE);
        btnComenzar.setFont(new Font("Arial", Font.BOLD, 14));

        btnComenzar.addActionListener(e -> {
            Caballero jugador = (Caballero) comboJugador.getSelectedItem();
            Caballero rival = (Caballero) comboRival.getSelectedItem();

            if (jugador.getId() == rival.getId()) {
                JOptionPane.showMessageDialog(dialogo, "¡Un caballero no puede luchar contra sí mismo! Elige oponentes distintos.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String[] escenarios = {
                    "Santuario - Escalinata de las Doce Casas",
                    "Coliseo de la Fundación Graude",
                    "Sala del Patriarca",
                    "Estatua de Atenea y el Reloj de Fuego"
            };
            String escenario = escenarios[new Random().nextInt(escenarios.length)];

            dialogo.dispose(); // Cierra el diálogo de selección

            // Cambiamos al panel de combate en modo manual (false)
            ventanaPrincipal.cambiarACartelCombate(jugador, rival, escenario, false);        });

        JPanel panelBoton = new JPanel();
        panelBoton.add(btnComenzar);

        dialogo.add(new JLabel("   Configura tu enfrentamiento:", SwingConstants.CENTER));
        dialogo.add(panelJugador);
        dialogo.add(panelRival);
        dialogo.add(panelBoton);

        dialogo.setVisible(true);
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

    private ListCellRenderer<Object> crearRenderizadorCaballero() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Caballero) {
                    Caballero c = (Caballero) value;
                    setText(c.getNombre() + " (" + c.getConstelacion() + ")");
                }
                return this;
            }
        };
    }
}