package vista;

import modelo.Caballero;
import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class VentanaCombate extends JPanel {

    private JTextArea cajaTexto;
    private JLabel lblInfoJugador;
    private JLabel lblInfoRival;
    private JButton btnAtacar;

    private Caballero jugador;
    private Caballero rival;

    private int comboJugador = 0;
    private int comboRival = 0;
    private Random random = new Random();
    private boolean combateTerminado = false;

    private boolean esAutomatico;
    private Timer timerAuto;

    // Constructor normal (Exhibición / Manual)
    public VentanaCombate(Caballero jugadorOriginal, Caballero rivalOriginal, String escenario) {
        this(jugadorOriginal, rivalOriginal, escenario, false);
    }

    // Constructor completo (Soporta modo automático o manual)
    public VentanaCombate(Caballero jugadorOriginal, Caballero rivalOriginal, String escenario, boolean esAutomatico) {
        this.esAutomatico = esAutomatico;
        this.jugador = clonarCaballero(jugadorOriginal);
        this.rival = clonarCaballero(rivalOriginal);

        setTitle("Saint Seiya: Sanctuary Battle - " + (esAutomatico ? "[Modo Automático]" : "[Modo Exhibición]"));
        setSize(850, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. PANEL CENTRAL: ARENA Y LUCHADORES
        JPanel panelArena = new JPanel(new BorderLayout());
        panelArena.setBackground(new Color(20, 20, 30));

        JPanel panelLuchadores = new JPanel(new GridLayout(1, 2, 50, 0));
        panelLuchadores.setOpaque(false);
        panelLuchadores.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        lblInfoJugador = new JLabel("", SwingConstants.CENTER);
        lblInfoJugador.setForeground(Color.WHITE);
        lblInfoJugador.setFont(new Font("Arial", Font.BOLD, 14));

        lblInfoRival = new JLabel("", SwingConstants.CENTER);
        lblInfoRival.setForeground(Color.WHITE);
        lblInfoRival.setFont(new Font("Arial", Font.BOLD, 14));

        panelLuchadores.add(lblInfoJugador);
        panelLuchadores.add(lblInfoRival);

        JLabel lblEscenario = new JLabel("🏟️ Escenario: " + escenario, SwingConstants.CENTER);
        lblEscenario.setForeground(Color.YELLOW);
        lblEscenario.setFont(new Font("Arial", Font.BOLD, 16));
        lblEscenario.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        panelArena.add(lblEscenario, BorderLayout.NORTH);
        panelArena.add(panelLuchadores, BorderLayout.CENTER);
        add(panelArena, BorderLayout.CENTER);

        // 2. PANEL INFERIOR: LOG + BOTÓN
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBackground(Color.BLACK);

        cajaTexto = new JTextArea(8, 40);
        cajaTexto.setEditable(false);
        cajaTexto.setBackground(Color.BLACK);
        cajaTexto.setForeground(new Color(0, 255, 128));
        cajaTexto.setFont(new Font("Monospaced", Font.BOLD, 13));
        cajaTexto.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(cajaTexto);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        panelInferior.add(scrollPane, BorderLayout.CENTER);

        // Botón inferior
        btnAtacar = new JButton();
        btnAtacar.setFont(new Font("Arial", Font.BOLD, 16));
        btnAtacar.setFocusPainted(false);

        if (esAutomatico) {
            btnAtacar.setText("🤖 SIMULACIÓN AUTOMÁTICA EN CURSO...");
            btnAtacar.setBackground(new Color(127, 140, 141));
            btnAtacar.setForeground(Color.WHITE);
            btnAtacar.setEnabled(false); // Deshabilitado durante la simulación
        } else {
            btnAtacar.setText("⚔️ ¡GOLPEAR / ATACAR!");
            btnAtacar.setBackground(new Color(41, 128, 185));
            btnAtacar.setForeground(Color.WHITE);
            btnAtacar.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnAtacar.addActionListener(e -> ejecutarTurno());
        }

        panelInferior.add(btnAtacar, BorderLayout.SOUTH);
        add(panelInferior, BorderLayout.SOUTH);

        actualizarInfoLuchadores();
        registrarMensaje("--- ¡COMIENZA EL COMBATE EN " + escenario.toUpperCase() + " ! ---");

        if (esAutomatico) {
            registrarMensaje(jugador.getNombre() + " VS " + rival.getNombre() + ". La simulación comenzará automáticamente...");

            // Creamos un Timer que ejecuta un turno cada 1.5 segundos (1500 ms)
            timerAuto = new Timer(1500, e -> {
                if (!combateTerminado) {
                    ejecutarTurno();
                } else {
                    timerAuto.stop();
                }
            });
            timerAuto.start();
        } else {
            registrarMensaje(jugador.getNombre() + " se enfrenta a " + rival.getNombre() + ". ¡Haz clic en el botón para atacar!");
        }
    }

    private void ejecutarTurno() {
        if (combateTerminado) return;

        // ================= TURNO COMBATIENTE 1 =================
        int daño1;
        boolean especial1 = false;

        if (comboJugador >= 3) {
            if (comboJugador >= 5 || random.nextDouble() < 0.5) {
                especial1 = true;
            }
        }

        if (especial1) {
            daño1 = jugador.getPtsEspecial();
            registrarMensaje("\n⚡ " + jugador.getNombre() + " desata su técnica especial: " + jugador.getTecnicaEspecial() + " (Daño: " + daño1 + ")");
            comboJugador = 0;
        } else {
            daño1 = jugador.getPtsAtaque();
            registrarMensaje("\n⚔️ " + jugador.getNombre() + " ataca con " + jugador.getNombreAtaque() + " (Daño: " + daño1 + ")");
            comboJugador++;
        }

        rival.setHp(Math.max(0, rival.getHp() - daño1));
        actualizarInfoLuchadores();

        if (rival.getHp() <= 0) {
            registrarMensaje("\n🏆 ¡FIN DE LA SIMULACIÓN! " + jugador.getNombre() + " ha ganado el combate.");
            finalizarCombate();
            return;
        }

        // ================= TURNO COMBATIENTE 2 =================
        int daño2;
        boolean especial2 = false;

        if (comboRival >= 3) {
            if (comboRival >= 5 || random.nextDouble() < 0.5) {
                especial2 = true;
            }
        }

        if (especial2) {
            daño2 = rival.getPtsEspecial();
            registrarMensaje("⚡ " + rival.getNombre() + " desata su técnica especial: " + rival.getTecnicaEspecial() + " (Daño: " + daño2 + ")");
            comboRival = 0;
        } else {
            daño2 = rival.getPtsAtaque();
            registrarMensaje("⚔️ " + rival.getNombre() + " ataca con " + rival.getNombreAtaque() + " (Daño: " + daño2 + ")");
            comboRival++;
        }

        jugador.setHp(Math.max(0, jugador.getHp() - daño2));
        actualizarInfoLuchadores();

        if (jugador.getHp() <= 0) {
            registrarMensaje("\n🏆 ¡FIN DE LA SIMULACIÓN! " + rival.getNombre() + " ha ganado el combate.");
            finalizarCombate();
        }
    }

    private void finalizarCombate() {
        combateTerminado = true;
        if (esAutomatico && timerAuto != null) {
            timerAuto.stop();
        }

        btnAtacar.setText("🏠 Volver al Menú Principal");
        btnAtacar.setEnabled(true);
        btnAtacar.setBackground(new Color(230, 126, 34));
        btnAtacar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        for (java.awt.event.ActionListener al : btnAtacar.getActionListeners()) {
            btnAtacar.removeActionListener(al);
        }

        btnAtacar.addActionListener(e -> {
            VentanaPrincipal.cambiarAMenu();
            new MainMenu().setVisible(true);
        });
    }

    public void registrarMensaje(String mensaje) {
        cajaTexto.append(mensaje + "\n");
        cajaTexto.setCaretPosition(cajaTexto.getDocument().getLength());
    }

    public void actualizarInfoLuchadores() {
        lblInfoJugador.setText(
                "<html><center>🛡️<br><b>" + jugador.getNombre() + "</b><br>" +
                        "<font color='#2ecc71' size='4'>HP: " + jugador.getHp() + "</font></center></html>"
        );

        lblInfoRival.setText(
                "<html><center>⚔️<br><b>" + rival.getNombre() + "</b><br>" +
                        "<font color='#e74c3c' size='4'>HP: " + rival.getHp() + "</font></center></html>"
        );
    }

    private Caballero clonarCaballero(Caballero c) {
        return new Caballero(
                c.getId(), c.getNombre(), c.getConstelacion(), c.getRango(),
                c.getHp(), c.getPtsAtaque(), c.getNombreAtaque(),
                c.getTecnicaEspecial(), c.getPtsEspecial()
        );
    }
}