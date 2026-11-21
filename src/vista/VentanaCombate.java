package vista;

import dao.SantuarioDAO;
import modelo.Caballero;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.util.Random;

public class VentanaCombate extends JPanel {

    private static final int ANCHO_BASE_FONDO = 1280;
    private static final int ALTO_BASE_FONDO = 720;
    private static final int ANCHO_SPRITE = 300;
    private static final int ALTO_SPRITE = 400;

    private static final int BASICOS_PARA_ESPECIAL = 3;
    private static final int MIN_REDUCCION_DEFENSA = 40;
    private static final int MAX_REDUCCION_DEFENSA = 60;

    private final VentanaPrincipal ventanaPrincipal;
    private final Caballero caballeroIzq;
    private final Caballero caballeroDer;
    private final String codigoEscenario;
    private final boolean modoAutomatico;
    private final SantuarioDAO santuarioDAO = new SantuarioDAO();

    // Colores temáticos Saint Seiya Retro
    private final Color COLOR_PANEL = new Color(20, 22, 36, 225);
    private final Color COLOR_DORADO = new Color(218, 165, 32);
    private final Color COLOR_TEXTO = new Color(240, 240, 240);
    private final Color COLOR_VIDA_ALTA = new Color(46, 204, 113);
    private final Color COLOR_VIDA_MEDIA = new Color(241, 196, 15);
    private final Color COLOR_VIDA_BAJA = new Color(231, 76, 60);

    // Estado del combate
    private int psIzq;
    private final int psMaxIzq;
    private int psDer;
    private final int psMaxDer;
    private int rachaBasicosIzq = 0;
    private int rachaBasicosDer = 0;
    private boolean defendiendoIzq = false;
    private boolean defendiendoDer = false;
    private boolean turnoJugadorIzq = true;
    private boolean combateTerminado = false;
    private boolean resultadoGuardado = false;

    // Imágenes cargadas
    private BufferedImage imagenFondo;
    private BufferedImage spriteIzq;
    private BufferedImage spriteDer;

    // Componentes de interfaz
    private ArenaCombatePanel arenaPanel;
    private JProgressBar barraVidaIzq;
    private JProgressBar barraVidaDer;
    private JLabel lblInfoIzq;
    private JLabel lblInfoDer;
    private JLabel lblEstadoTurno;
    private JTextArea areaRegistro;
    private JScrollPane scrollRegistro;
    private JButton btnAtaqueBasico;
    private JButton btnDefender;
    private JButton btnAtaqueEspecial;
    private JButton btnVolverMenu;
    private JPanel panelControles;
    private JLabel lblMensajeAutomatico;

    private Timer timerCombate;
    private final Random random = new Random();

    public VentanaCombate(Caballero jugador, Caballero rival, String escenario, boolean automatico, VentanaPrincipal ventanaPrincipal) {
        this.caballeroIzq = jugador;
        this.caballeroDer = rival;
        this.codigoEscenario = escenario;
        this.modoAutomatico = automatico;
        this.ventanaPrincipal = ventanaPrincipal;

        this.psMaxIzq = Math.max(1, caballeroIzq.getHp());
        this.psMaxDer = Math.max(1, caballeroDer.getHp());
        this.psIzq = this.psMaxIzq;
        this.psDer = this.psMaxDer;

        setLayout(new BorderLayout(8, 8));
        setBackground(new Color(15, 15, 25));

        cargarRecursosVisuales();
        construirInterfaz();
        actualizarHud();

        registrarEvento("¡Comienza el combate entre " + caballeroIzq.getNombre() + " y " + caballeroDer.getNombre() + "!");
        iniciarFlujoCombate();
    }

    @Override
    public void doLayout() {
        super.doLayout();
        actualizarEscalaCronica();
    }

    private void actualizarEscalaCronica() {
        if (scrollRegistro == null) {
            return;
        }
        float factor = ventanaPrincipal != null ? ventanaPrincipal.getFactorEscaladoActual() : 1.0f;
        int altoCronica = Math.max(76, Math.round(82 * Math.max(0.9f, Math.min(1.55f, factor))));
        scrollRegistro.setPreferredSize(new Dimension(0, altoCronica));
    }

    private void cargarRecursosVisuales() {
        imagenFondo = cargarImagenConRutas(
                new String[]{
                        "recursos/fondos/" + codigoEscenario + ".jpg",
                        "recursos/fondos/" + codigoEscenario + ".png",
                        "src/main/resources/recursos/fondos/" + codigoEscenario + ".jpg",
                        "fondos/" + codigoEscenario + ".jpg"
                },
                new String[]{
                        "/recursos/fondos/" + codigoEscenario + ".jpg",
                        "/recursos/fondos/" + codigoEscenario + ".png",
                        "/fondos/" + codigoEscenario + ".jpg"
                }
        );

        spriteIzq = cargarSpriteCaballero(caballeroIzq);
        spriteDer = cargarSpriteCaballero(caballeroDer);
    }

    private BufferedImage cargarSpriteCaballero(Caballero c) {
        String idStr = String.valueOf(c.getId());
        return cargarImagenConRutas(
                new String[]{
                        "recursos/avatares/" + idStr + ".png",
                        "recursos/avatares/" + idStr + ".jpg",
                        "src/main/resources/recursos/avatares/" + idStr + ".png",
                        "src/main/resources/recursos/avatares/" + idStr + ".jpg"
                },
                new String[]{
                        "/recursos/avatares/" + idStr + ".png",
                        "/recursos/avatares/" + idStr + ".jpg"
                }
        );
    }

    private BufferedImage cargarImagenConRutas(String[] rutasArchivo, String[] rutasClasspath) {
        for (String ruta : rutasClasspath) {
            URL url = getClass().getResource(ruta);
            if (url != null) {
                try {
                    return ImageIO.read(url);
                } catch (Exception ignored) {
                }
            }
        }
        for (String ruta : rutasArchivo) {
            if (ruta == null || ruta.isBlank()) continue;
            File archivo = new File(ruta);
            if (archivo.exists() && archivo.isFile()) {
                try {
                    return ImageIO.read(archivo);
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    private void construirInterfaz() {
        // --- PANEL SUPERIOR: HUD DE AMBOS CABALLEROS ---
        JPanel panelSuperior = new JPanel(new GridLayout(1, 3, 12, 0));
        panelSuperior.setBackground(new Color(15, 15, 25));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));

        JPanel hudIzq = crearPanelCombatiente(caballeroIzq, true);
        JPanel hudCentro = crearPanelEstadoCentral();
        JPanel hudDer = crearPanelCombatiente(caballeroDer, false);

        panelSuperior.add(hudIzq);
        panelSuperior.add(hudCentro);
        panelSuperior.add(hudDer);
        add(panelSuperior, BorderLayout.NORTH);

        // --- CENTRO: ARENA DE COMBATE CON FONDO Y SPRITES 300x400 ---
        arenaPanel = new ArenaCombatePanel();
        arenaPanel.setBorder(BorderFactory.createLineBorder(COLOR_DORADO, 2));
        add(arenaPanel, BorderLayout.CENTER);

        // --- PANEL INFERIOR: CONTROLES DE TURNO Y REGISTRO ---
        JPanel panelInferior = new JPanel(new BorderLayout(10, 6));
        panelInferior.setBackground(new Color(15, 15, 25));
        panelInferior.setBorder(BorderFactory.createEmptyBorder(4, 12, 10, 12));

        panelControles = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 6));
        panelControles.setBackground(new Color(25, 25, 40));
        panelControles.setBorder(BorderFactory.createLineBorder(COLOR_DORADO, 1));

        btnAtaqueBasico = crearBotonAccion("⚔ Ataque Básico");
        btnDefender = crearBotonAccion("🛡 Defender");
        btnAtaqueEspecial = crearBotonAccion("✨ Técnica Especial (0/" + BASICOS_PARA_ESPECIAL + ")");
        btnVolverMenu = crearBotonAccion("<< Menú");

        btnAtaqueBasico.addActionListener(e -> ejecutarTurnoManual(AccionTurno.BASICO));
        btnDefender.addActionListener(e -> ejecutarTurnoManual(AccionTurno.DEFENDER));
        btnAtaqueEspecial.addActionListener(e -> ejecutarTurnoManual(AccionTurno.ESPECIAL));
        btnVolverMenu.addActionListener(e -> {
            detenerTimer();
            ventanaPrincipal.cambiarAMenu();
        });

        lblMensajeAutomatico = new JLabel("¡Suerte a todos los combatientes! ¡Que gane el más fuerte!");
        lblMensajeAutomatico.setForeground(COLOR_DORADO);
        lblMensajeAutomatico.setFont(new Font("Monospaced", Font.BOLD, 13));

        if (modoAutomatico) {
            btnAtaqueBasico.setVisible(false);
            btnDefender.setVisible(false);
            btnAtaqueEspecial.setVisible(false);
            panelControles.add(lblMensajeAutomatico);
        } else {
            panelControles.add(btnAtaqueBasico);
            panelControles.add(btnDefender);
            panelControles.add(btnAtaqueEspecial);
        }

        panelControles.add(btnVolverMenu);

        areaRegistro = new JTextArea(4, 50);
        areaRegistro.setEditable(false);
        areaRegistro.setLineWrap(true);
        areaRegistro.setWrapStyleWord(true);
        areaRegistro.setBackground(new Color(18, 20, 32));
        areaRegistro.setForeground(COLOR_TEXTO);
        areaRegistro.setCaretColor(COLOR_DORADO);
        areaRegistro.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaRegistro.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        TitledBorder bordeCronica = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(95, 78, 28), 1),
                " CRÓNICA DEL COMBATE ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Monospaced", Font.BOLD, 11), COLOR_DORADO
        );

        scrollRegistro = new JScrollPane(areaRegistro);
        scrollRegistro.setBackground(new Color(18, 20, 32));
        scrollRegistro.getViewport().setBackground(new Color(18, 20, 32));
        scrollRegistro.setBorder(bordeCronica);
        actualizarEscalaCronica();

        panelInferior.add(panelControles, BorderLayout.NORTH);
        panelInferior.add(scrollRegistro, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
    }

    private JPanel crearPanelCombatiente(Caballero c, boolean esIzquierda) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBackground(new Color(25, 25, 40));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_DORADO, 2),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JLabel lblInfo = new JLabel(
                c.getNombre() + " [" + c.getConstelacion() + "]",
                esIzquierda ? SwingConstants.LEFT : SwingConstants.RIGHT
        );
        lblInfo.setForeground(COLOR_DORADO);
        lblInfo.setFont(new Font("Monospaced", Font.BOLD, 13));

        JProgressBar barra = new JProgressBar(0, esIzquierda ? psMaxIzq : psMaxDer);
        barra.setValue(esIzquierda ? psIzq : psDer);
        barra.setStringPainted(true);
        barra.setForeground(COLOR_VIDA_ALTA);
        barra.setBackground(new Color(45, 45, 60));
        barra.setFont(new Font("Monospaced", Font.BOLD, 12));

        if (esIzquierda) {
            lblInfoIzq = lblInfo;
            barraVidaIzq = barra;
        } else {
            lblInfoDer = lblInfo;
            barraVidaDer = barra;
        }

        panel.add(lblInfo, BorderLayout.NORTH);
        panel.add(barra, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelEstadoCentral() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBackground(new Color(20, 22, 34));
        panel.setBorder(BorderFactory.createLineBorder(COLOR_DORADO, 1));

        JLabel lblModo = new JLabel(
                modoAutomatico ? "MODO AUTOMÁTICO (CPU vs CPU)" : "MODO EXHIBICIÓN (TURNOS)",
                SwingConstants.CENTER
        );
        lblModo.setForeground(COLOR_DORADO);
        lblModo.setFont(new Font("Monospaced", Font.BOLD, 12));

        lblEstadoTurno = new JLabel("Preparando combate...", SwingConstants.CENTER);
        lblEstadoTurno.setForeground(COLOR_TEXTO);
        lblEstadoTurno.setFont(new Font("Monospaced", Font.BOLD, 12));

        panel.add(lblModo);
        panel.add(lblEstadoTurno);
        return panel;
    }

    private JButton crearBotonAccion(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(new Color(45, 48, 75));
        boton.setForeground(COLOR_DORADO);
        boton.setFont(new Font("Monospaced", Font.BOLD, 13));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_DORADO, 2),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private void iniciarFlujoCombate() {
        detenerTimer();
        if (modoAutomatico) {
            actualizarControlesManuales();
            lblEstadoTurno.setText("Simulación en curso...");
            timerCombate = new Timer(1200, e -> ejecutarPasoAutomatico());
            timerCombate.start();
        } else {
            prepararTurnoManual();
        }
    }

    private void prepararTurnoManual() {
        if (combateTerminado) {
            actualizarControlesManuales();
            return;
        }
        if (turnoJugadorIzq) {
            lblEstadoTurno.setText("Turno de " + caballeroIzq.getNombre() + " | Cosmos: " + formatoProgresoCosmos(rachaBasicosIzq));
            actualizarControlesManuales();
        } else {
            lblEstadoTurno.setText("Turno de " + caballeroDer.getNombre() + "...");
            actualizarControlesManuales();
            detenerTimer();
            timerCombate = new Timer(900, e -> {
                detenerTimer();
                if (!combateTerminado) {
                    AccionTurno accionCpu = decidirAccionCpu(rachaBasicosDer, psDer, psMaxDer, defendiendoDer);
                    ejecutarAccion(caballeroDer, caballeroIzq, false, accionCpu);
                    if (!combateTerminado) {
                        turnoJugadorIzq = true;
                        prepararTurnoManual();
                    }
                }
            });
            timerCombate.setRepeats(false);
            timerCombate.start();
        }
    }

    private void ejecutarTurnoManual(AccionTurno accion) {
        if (combateTerminado || !turnoJugadorIzq) return;
        if (accion == AccionTurno.ESPECIAL && rachaBasicosIzq < BASICOS_PARA_ESPECIAL) {
            return;
        }
        ejecutarAccion(caballeroIzq, caballeroDer, true, accion);
        if (!combateTerminado) {
            turnoJugadorIzq = false;
            prepararTurnoManual();
        }
    }

    private void ejecutarPasoAutomatico() {
        if (combateTerminado) {
            detenerTimer();
            return;
        }
        if (turnoJugadorIzq) {
            AccionTurno accion = decidirAccionCpu(rachaBasicosIzq, psIzq, psMaxIzq, defendiendoIzq);
            lblEstadoTurno.setText("Ataca " + caballeroIzq.getNombre() + " (" + formatoProgresoCosmos(rachaBasicosIzq) + ")");
            ejecutarAccion(caballeroIzq, caballeroDer, true, accion);
        } else {
            AccionTurno accion = decidirAccionCpu(rachaBasicosDer, psDer, psMaxDer, defendiendoDer);
            lblEstadoTurno.setText("Ataca " + caballeroDer.getNombre() + " (" + formatoProgresoCosmos(rachaBasicosDer) + ")");
            ejecutarAccion(caballeroDer, caballeroIzq, false, accion);
        }
        turnoJugadorIzq = !turnoJugadorIzq;
    }

    private AccionTurno decidirAccionCpu(int rachaActual, int psActual, int psMax, boolean yaDefendiendo) {
        if (rachaActual >= BASICOS_PARA_ESPECIAL) {
            return AccionTurno.ESPECIAL;
        }
        boolean vidaBaja = psActual <= psMax * 0.35;
        if (!yaDefendiendo && vidaBaja && random.nextDouble() < 0.45) {
            return AccionTurno.DEFENDER;
        }
        if (!yaDefendiendo && random.nextDouble() < 0.20) {
            return AccionTurno.DEFENDER;
        }
        return AccionTurno.BASICO;
    }

    private void ejecutarAccion(Caballero atacante, Caballero defensor, boolean atacanteEsIzq, AccionTurno accion) {
        boolean objetivoEsDerecha = atacanteEsIzq;

        if (accion == AccionTurno.DEFENDER) {
            if (atacanteEsIzq) {
                defendiendoIzq = true;
            } else {
                defendiendoDer = true;
            }
            registrarEvento("🛡 " + atacante.getNombre() + " adopta postura defensiva para el próximo golpe rival (reducción del " + MIN_REDUCCION_DEFENSA + "% al " + MAX_REDUCCION_DEFENSA + "%).");
            actualizarControlesManuales();
            arenaPanel.repaint();
            return;
        }

        boolean esEspecial = (accion == AccionTurno.ESPECIAL);
        int danoBase;
        String descripcionAtaque;

        if (esEspecial) {
            danoBase = Math.max(1, atacante.getPtsEspecial());
            String nombreTecnica = (atacante.getTecnicaEspecial() != null && !atacante.getTecnicaEspecial().isBlank())
                    ? atacante.getTecnicaEspecial()
                    : "Técnica Especial";
            descripcionAtaque = "⚡ ¡COSMOS AL MÁXIMO! " + nombreTecnica;
            resetearRachaBasicos(atacanteEsIzq);
        } else {
            danoBase = Math.max(1, atacante.getPtsAtaque());
            String nombreBasico = (atacante.getNombreAtaque() != null && !atacante.getNombreAtaque().isBlank())
                    ? atacante.getNombreAtaque()
                    : "ataque básico";
            descripcionAtaque = "⚔ " + nombreBasico;
            incrementarRachaBasicos(atacanteEsIzq);
        }

        int danoFinal = danoBase;
        String detalleDefensa = "";
        boolean defensorEstabaCubriendose = objetivoEsDerecha ? defendiendoDer : defendiendoIzq;

        if (defensorEstabaCubriendose) {
            if (objetivoEsDerecha) {
                defendiendoDer = false;
            } else {
                defendiendoIzq = false;
            }
            int porcentajeReduccion = MIN_REDUCCION_DEFENSA + random.nextInt(MAX_REDUCCION_DEFENSA - MIN_REDUCCION_DEFENSA + 1);
            danoFinal = Math.max(1, (int) Math.round(danoBase * (1.0 - (porcentajeReduccion / 100.0))));
            detalleDefensa = " [🛡 Defensa -" + porcentajeReduccion + "%]";
        }

        registrarEvento(atacante.getNombre() + " lanza " + descripcionAtaque + " sobre " + defensor.getNombre() + " (-" + danoFinal + " PS)" + detalleDefensa);

        if (objetivoEsDerecha) {
            psDer = Math.max(0, psDer - danoFinal);
        } else {
            psIzq = Math.max(0, psIzq - danoFinal);
        }

        actualizarHud();
        actualizarControlesManuales();
        arenaPanel.repaint();

        if (psIzq <= 0 || psDer <= 0) {
            combateTerminado = true;
            detenerTimer();
            actualizarControlesManuales();

            Caballero ganador = psDer <= 0 ? caballeroIzq : caballeroDer;
            Caballero perdedor = psDer <= 0 ? caballeroDer : caballeroIzq;

            lblEstadoTurno.setText("¡Victoria de " + ganador.getNombre() + "!");
            registrarEvento("★ ¡" + ganador.getNombre() + " gana el combate!");

            guardarResultadoTransaccional(ganador, perdedor);
        }
    }

    private void guardarResultadoTransaccional(Caballero ganador, Caballero perdedor) {
        if (resultadoGuardado) {
            return;
        }
        resultadoGuardado = true;

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return santuarioDAO.registrarCombateTransaccional(
                        ganador.getId(),
                        perdedor.getId(),
                        codigoEscenario
                );
            }

            @Override
            protected void done() {
                try {
                    boolean ok = get();
                    if (ok) {
                        registrarEvento("💾 Transacción confirmada (COMMIT): combate registrado y estadísticas actualizadas.");
                    } else {
                        registrarEvento("⚠ Error al guardar combate: transacción revertida (ROLLBACK).");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    registrarEvento("⚠ Error al confirmar la transacción en BD.");
                }
            }
        };
        worker.execute();
    }

    private void incrementarRachaBasicos(boolean esIzquierda) {
        if (esIzquierda) {
            rachaBasicosIzq = Math.min(BASICOS_PARA_ESPECIAL, rachaBasicosIzq + 1);
        } else {
            rachaBasicosDer = Math.min(BASICOS_PARA_ESPECIAL, rachaBasicosDer + 1);
        }
    }

    private void resetearRachaBasicos(boolean esIzquierda) {
        if (esIzquierda) {
            rachaBasicosIzq = 0;
        } else {
            rachaBasicosDer = 0;
        }
    }

    private String formatoProgresoCosmos(int racha) {
        int progresoMostrado = Math.min(BASICOS_PARA_ESPECIAL, racha);
        if (racha >= BASICOS_PARA_ESPECIAL) {
            return progresoMostrado + "/" + BASICOS_PARA_ESPECIAL + " ¡LISTA!";
        }
        return progresoMostrado + "/" + BASICOS_PARA_ESPECIAL;
    }

    private void actualizarControlesManuales() {
        if (modoAutomatico) {
            return;
        }

        boolean habilitadoJugador = !combateTerminado && turnoJugadorIzq;
        boolean especialLista = rachaBasicosIzq >= BASICOS_PARA_ESPECIAL;

        btnAtaqueBasico.setEnabled(habilitadoJugador);
        btnDefender.setEnabled(habilitadoJugador && !defendiendoIzq);
        btnAtaqueEspecial.setEnabled(habilitadoJugador && especialLista);

        if (especialLista) {
            btnAtaqueEspecial.setText("✨ Técnica Especial (3/3 ¡LISTA!)");
        } else {
            btnAtaqueEspecial.setText("✨ Técnica Especial (" + rachaBasicosIzq + "/" + BASICOS_PARA_ESPECIAL + ")");
        }
    }

    private void actualizarHud() {
        barraVidaIzq.setValue(psIzq);
        barraVidaIzq.setString(psIzq + " / " + psMaxIzq + " PS" + (defendiendoIzq ? " [DEF]" : ""));
        barraVidaIzq.setForeground(colorSegunVida(psIzq, psMaxIzq));

        barraVidaDer.setValue(psDer);
        barraVidaDer.setString(psDer + " / " + psMaxDer + " PS" + (defendiendoDer ? " [DEF]" : ""));
        barraVidaDer.setForeground(colorSegunVida(psDer, psMaxDer));
    }

    private Color colorSegunVida(int actual, int maximo) {
        double ratio = (double) actual / Math.max(1, maximo);
        if (ratio > 0.5) return COLOR_VIDA_ALTA;
        if (ratio > 0.25) return COLOR_VIDA_MEDIA;
        return COLOR_VIDA_BAJA;
    }

    private void registrarEvento(String mensaje) {
        if (areaRegistro.getText().isEmpty()) {
            areaRegistro.setText(mensaje);
        } else {
            areaRegistro.append("\n" + mensaje);
        }
        areaRegistro.setCaretPosition(areaRegistro.getDocument().getLength());
    }

    private void detenerTimer() {
        if (timerCombate != null && timerCombate.isRunning()) {
            timerCombate.stop();
        }
    }

    private enum AccionTurno {
        BASICO,
        DEFENDER,
        ESPECIAL
    }

    // --- PANEL INTERNO DE PINTADO (FONDO 1280x720 + SPRITES 300x400) ---
    private class ArenaCombatePanel extends JPanel {
        ArenaCombatePanel() {
            setBackground(new Color(18, 20, 32));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int anchoPanel = getWidth();
            int altoPanel = getHeight();

            // 1. Escenario de fondo (base 1280x720 escalada al espacio de la arena)
            if (imagenFondo != null) {
                g2d.drawImage(imagenFondo, 0, 0, anchoPanel, altoPanel, this);
            } else {
                g2d.setColor(new Color(22, 26, 44));
                g2d.fillRect(0, 0, anchoPanel, altoPanel);
                g2d.setColor(COLOR_DORADO);
                g2d.setFont(new Font("Monospaced", Font.BOLD, 16));
                g2d.drawString("ESCENARIO [" + codigoEscenario + "] (" + ANCHO_BASE_FONDO + "x" + ALTO_BASE_FONDO + ")", 24, 34);
            }

            // 2. Escalado proporcional de sprites 300x400 según tamaño de la arena
            double escalaAncho = anchoPanel / (double) ANCHO_BASE_FONDO;
            double escalaAlto = altoPanel / (double) ALTO_BASE_FONDO;
            double escala = Math.max(0.45, Math.min(1.75, Math.min(escalaAncho, escalaAlto)));

            int spriteW = (int) Math.round(ANCHO_SPRITE * escala);
            int spriteH = (int) Math.round(ALTO_SPRITE * escala);

            if (spriteH > altoPanel - 44) {
                double ajusteAlto = Math.max(0.35, (altoPanel - 44) / (double) ALTO_SPRITE);
                spriteH = (int) Math.round(ALTO_SPRITE * ajusteAlto);
                spriteW = (int) Math.round(ANCHO_SPRITE * ajusteAlto);
            }

            int margenX = Math.max(24, (int) Math.round(120 * escalaAncho));
            int posY = Math.max(20, (altoPanel - spriteH) / 2);

            int xIzq = margenX;
            int xDer = Math.max(xIzq + spriteW + 20, anchoPanel - margenX - spriteW);

            dibujarCombatiente(g2d, spriteIzq, caballeroIzq.getNombre(), xIzq, posY, spriteW, spriteH, psIzq > 0, defendiendoIzq, COLOR_DORADO);
            dibujarCombatiente(g2d, spriteDer, caballeroDer.getNombre(), xDer, posY, spriteW, spriteH, psDer > 0, defendiendoDer, new Color(231, 76, 60));

            g2d.dispose();
        }

        private void dibujarCombatiente(Graphics2D g2d, BufferedImage sprite, String nombre,
                                        int x, int y, int w, int h, boolean vivo, boolean defendiendo, Color colorMarco) {
            if (!vivo) {
                Composite original = g2d.getComposite();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
                pintarSpriteOMarcador(g2d, sprite, nombre, x, y, w, h, defendiendo, colorMarco);
                g2d.setComposite(original);
            } else {
                pintarSpriteOMarcador(g2d, sprite, nombre, x, y, w, h, defendiendo, colorMarco);
            }
        }

        private void pintarSpriteOMarcador(Graphics2D g2d, BufferedImage sprite, String nombre,
                                           int x, int y, int w, int h, boolean defendiendo, Color colorMarco) {
            if (sprite != null) {
                g2d.drawImage(sprite, x, y, w, h, this);
            } else {
                g2d.setColor(COLOR_PANEL);
                g2d.fillRect(x, y, w, h);
                g2d.setColor(COLOR_TEXTO);
                g2d.setFont(new Font("Monospaced", Font.BOLD, 14));
                g2d.drawString(nombre, x + 12, y + h / 2);
                g2d.setFont(new Font("Monospaced", Font.PLAIN, 11));
                g2d.drawString("Sprite " + ANCHO_SPRITE + "x" + ALTO_SPRITE, x + 12, y + h / 2 + 20);
            }

            // Recuadro exterior alrededor del avatar
            g2d.setColor(defendiendo ? new Color(52, 152, 219) : colorMarco);
            g2d.setStroke(new BasicStroke(3f));
            g2d.drawRect(x, y, w, h);

            if (defendiendo) {
                g2d.setFont(new Font("Monospaced", Font.BOLD, 12));
                g2d.drawString("DEFENDIENDO", x + 8, y - 6);
            }
        }
    }
}