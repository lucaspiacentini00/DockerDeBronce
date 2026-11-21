package vista;

import logica.ConfiguracionCombate;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.File;
import java.net.URL;

public class MainMenu extends JPanel {

    private static final int ANCHO_TITULO_BASE = 720;
    private static final int ANCHO_BOTON_BASE = 540;
    private static final int ALTO_BOTON_BASE = 165;
    private static final int SEPARACION_CUADRICULA = 26;

    private static final Color COLOR_FONDO_MENU = new Color(22, 23, 33);
    private static final Color COLOR_FONDO_CABECERA = new Color(14, 15, 24);
    private static final Color COLOR_FONDO_CUADRICULA = new Color(18, 20, 30);
    private static final Color COLOR_FONDO_CELDA = new Color(27, 30, 44);
    private static final Color COLOR_FONDO_CELDA_HOVER = new Color(36, 41, 60);
    private static final Color COLOR_FONDO_CELDA_PULSADA = new Color(52, 44, 24);
    private static final Color COLOR_DORADO = new Color(241, 196, 15);
    private static final Color COLOR_BORDE_DORADO = new Color(218, 165, 32);
    private static final Color COLOR_LINEA_CUADRICULA = new Color(110, 92, 42);

    private final VentanaPrincipal ventanaPrincipal;
    private final JLabel lblTitulo;
    private final JButton btnPantallaCompleta;
    private final JPanel panelCentroExterior;
    private final JPanel panelCuadricula;

    private Image imagenTituloOriginal;
    private int ultimoAnchoEscalado = -1;

    public MainMenu(VentanaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        setLayout(new BorderLayout());
        setBackground(COLOR_FONDO_MENU);

        // Panel superior con título PNG centrado en el ancho total y botón arriba a la derecha
        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBackground(COLOR_FONDO_CABECERA);
        panelTitulo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_LINEA_CUADRICULA),
                BorderFactory.createEmptyBorder(10, 20, 12, 20)
        ));

        lblTitulo = new JLabel("", SwingConstants.CENTER);
        panelTitulo.add(lblTitulo, BorderLayout.CENTER);

        btnPantallaCompleta = crearBotonEsquina(textoPantallaCompleta());
        btnPantallaCompleta.addActionListener(e -> {
            ventanaPrincipal.alternarPantallaCompleta();
            actualizarTextoPantallaCompleta();
            actualizarTituloPng(true);
            refrescarCuadricula();
        });

        JPanel panelEsquinaDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelEsquinaDerecha.setOpaque(false);
        panelEsquinaDerecha.add(btnPantallaCompleta);
        panelTitulo.add(panelEsquinaDerecha, BorderLayout.EAST);

        // Compensación izquierda con el mismo ancho que la esquina derecha para centrar el PNG
        JPanel panelCompensacionIzquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelCompensacionIzquierda.setOpaque(false);
        panelCompensacionIzquierda.setPreferredSize(panelEsquinaDerecha.getPreferredSize());
        panelTitulo.add(panelCompensacionIzquierda, BorderLayout.WEST);

        add(panelTitulo, BorderLayout.NORTH);

        // Contenedor exterior centrado para que la cuadrícula tenga aspecto de marco definido
        panelCentroExterior = new JPanel(new GridBagLayout());
        panelCentroExterior.setBackground(COLOR_FONDO_MENU);
        panelCentroExterior.setBorder(BorderFactory.createEmptyBorder(12, 26, 18, 26));

        panelCuadricula = new JPanel(new GridLayout(2, 2, SEPARACION_CUADRICULA, SEPARACION_CUADRICULA));
        panelCuadricula.setBackground(COLOR_FONDO_CUADRICULA);
        panelCuadricula.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_DORADO, 2),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JButton btnAuto = crearBotonImagen(
                "ModoRandomAutomatico.png",
                "1. Modo Random Automático"
        );
        JButton btnExhibicion = crearBotonImagen(
                "ModoExhibicion.png",
                "2. Modo Exhibición"
        );
        JButton btnTemplos = crearBotonImagen(
                "12Templos.png",
                "3. 12 Templos (Próximamente)"
        );
        JButton btnSalir = crearBotonImagen(
                "Salir.png",
                "0. Salir del Sanctuario"
        );

        // --- 1. MODO AUTOMÁTICO ---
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

        // --- 3. 12 TEMPLOS ---
        btnTemplos.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "El camino a las 12 Casas aún está cerrado...", "Aviso", JOptionPane.INFORMATION_MESSAGE)
        );

        // --- 0. SALIR ---
        btnSalir.addActionListener(e -> System.exit(0));

        panelCuadricula.add(btnAuto);
        panelCuadricula.add(btnExhibicion);
        panelCuadricula.add(btnTemplos);
        panelCuadricula.add(btnSalir);

        panelCentroExterior.add(panelCuadricula);
        add(panelCentroExterior, BorderLayout.CENTER);

        actualizarTituloPng(true);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                actualizarTextoPantallaCompleta();
                actualizarTituloPng(false);
                refrescarCuadricula();
            }

            @Override
            public void componentResized(ComponentEvent e) {
                actualizarTituloPng(false);
                refrescarCuadricula();
            }
        });
    }

    @Override
    public void doLayout() {
        super.doLayout();
        actualizarTituloPng(false);
    }

    private float getFactorEscalaMenu() {
        float factor = ventanaPrincipal != null ? ventanaPrincipal.getFactorEscaladoActual() : 1.0f;
        return Math.max(0.85f, Math.min(1.45f, factor));
    }

    private int calcularAnchoCeldaSeguro() {
        float factor = getFactorEscalaMenu();
        int anchoDeseado = Math.round(ANCHO_BOTON_BASE * factor);

        int anchoContenedor = panelCentroExterior != null ? panelCentroExterior.getWidth() : 0;
        if (anchoContenedor <= 0 && ventanaPrincipal != null) {
            anchoContenedor = ventanaPrincipal.getWidth();
        }

        if (anchoContenedor > 0) {
            // Reservamos márgenes laterales, bordes y separación entre las 2 columnas
            int espacioDisponible = anchoContenedor - 120 - SEPARACION_CUADRICULA;
            int maxPorColumna = Math.max(220, espacioDisponible / 2);
            anchoDeseado = Math.min(anchoDeseado, maxPorColumna);
        }

        return anchoDeseado;
    }

    private int calcularAltoCeldaSeguro() {
        float factor = getFactorEscalaMenu();
        int altoDeseado = Math.round(ALTO_BOTON_BASE * factor);

        int altoContenedor = panelCentroExterior != null ? panelCentroExterior.getHeight() : 0;
        if (altoContenedor > 0) {
            int espacioDisponible = altoContenedor - 100 - SEPARACION_CUADRICULA;
            int maxPorFila = Math.max(80, espacioDisponible / 2);
            altoDeseado = Math.min(altoDeseado, maxPorFila);
        }

        return altoDeseado;
    }

    private void refrescarCuadricula() {
        if (panelCuadricula != null) {
            panelCuadricula.revalidate();
            panelCuadricula.repaint();
        }
    }

    private JButton crearBotonImagen(String nombreArchivoPng, String textoRespaldo) {
        Image imagenOriginal = cargarImagenBoton(nombreArchivoPng);
        double ratioOriginal = (imagenOriginal != null && imagenOriginal.getWidth(null) > 0 && imagenOriginal.getHeight(null) > 0)
                ? (double) imagenOriginal.getHeight(null) / imagenOriginal.getWidth(null)
                : 0.20;

        JButton boton = new JButton() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(calcularAnchoCeldaSeguro(), calcularAltoCeldaSeguro());
            }

            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Celda de cuadrícula definida sin destellos blancos al pulsar
                Color fondoCelda = getModel().isPressed()
                        ? COLOR_FONDO_CELDA_PULSADA
                        : (getModel().isRollover() ? COLOR_FONDO_CELDA_HOVER : COLOR_FONDO_CELDA);
                g2.setColor(fondoCelda);
                g2.fillRect(0, 0, w, h);

                // Borde interno de celda para reforzar la cuadrícula
                g2.setColor(getModel().isRollover() || getModel().isPressed() ? COLOR_DORADO : COLOR_LINEA_CUADRICULA);
                g2.drawRect(0, 0, w - 1, h - 1);

                if (imagenOriginal != null) {
                    float zoomHover = getModel().isRollover() ? 1.05f : 1.0f;
                    int maxW = Math.max(20, Math.round((w - 24) * zoomHover));
                    int maxH = Math.max(20, Math.round((h - 14) * zoomHover));

                    int drawW = maxW;
                    int drawH = (int) Math.round(drawW * ratioOriginal);

                    if (drawH > maxH) {
                        drawH = maxH;
                        drawW = (int) Math.round(drawH / ratioOriginal);
                    }

                    int x = (w - drawW) / 2;
                    int y = (h - drawH) / 2 + (getModel().isPressed() ? 2 : 0);

                    g2.drawImage(imagenOriginal, x, y, drawW, drawH, this);
                } else {
                    g2.setColor(COLOR_DORADO);
                    g2.setFont(new Font("Monospaced", Font.BOLD, 14));
                    FontMetrics fm = g2.getFontMetrics();
                    int tx = (w - fm.stringWidth(textoRespaldo)) / 2;
                    int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(textoRespaldo, tx, ty);
                }

                g2.dispose();
            }
        };

        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        boton.setOpaque(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(ANCHO_BOTON_BASE, ALTO_BOTON_BASE));

        return boton;
    }

    private Image cargarImagenBoton(String nombreArchivoPng) {
        String[] rutasClasspath = {
                "/recursos/botones/" + nombreArchivoPng,
                "/botones/" + nombreArchivoPng
        };
        for (String ruta : rutasClasspath) {
            URL url = getClass().getResource(ruta);
            if (url != null) {
                try {
                    return ImageIO.read(url);
                } catch (Exception ignored) {
                }
            }
        }

        String[] rutasArchivo = {
                "recursos/botones/" + nombreArchivoPng,
                "src/main/resources/recursos/botones/" + nombreArchivoPng,
                "src/main/resources/botones/" + nombreArchivoPng,
                "botones/" + nombreArchivoPng
        };
        for (String ruta : rutasArchivo) {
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

    private Image cargarImagenTitulo() {
        if (imagenTituloOriginal != null) {
            return imagenTituloOriginal;
        }

        String[] rutasClasspath = {
                "/recursos/title.png",
                "/title.png"
        };
        for (String ruta : rutasClasspath) {
            URL url = getClass().getResource(ruta);
            if (url != null) {
                try {
                    imagenTituloOriginal = ImageIO.read(url);
                    return imagenTituloOriginal;
                } catch (Exception ignored) {
                }
            }
        }

        String[] rutasArchivo = {
                "recursos/title.png",
                "src/main/resources/recursos/title.png",
                "src/main/resources/title.png",
                "title.png"
        };
        for (String ruta : rutasArchivo) {
            File archivo = new File(ruta);
            if (archivo.exists() && archivo.isFile()) {
                try {
                    imagenTituloOriginal = ImageIO.read(archivo);
                    return imagenTituloOriginal;
                } catch (Exception ignored) {
                }
            }
        }

        return null;
    }

    private void actualizarTituloPng(boolean forzar) {
        Image original = cargarImagenTitulo();
        if (original == null) {
            lblTitulo.setIcon(null);
            lblTitulo.setText("SAINT SEIYA - Sanctuary Battle");
            lblTitulo.setForeground(COLOR_DORADO);
            lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 22));
            ultimoAnchoEscalado = -1;
            return;
        }

        float anchoDeseadoFloat = ANCHO_TITULO_BASE * getFactorEscalaMenu();
        int anchoDeseado = Math.round(anchoDeseadoFloat);

        if (!forzar && anchoDeseado == ultimoAnchoEscalado && lblTitulo.getIcon() != null) {
            return;
        }

        double proporcion = (original.getWidth(null) > 0 && original.getHeight(null) > 0)
                ? (double) original.getHeight(null) / original.getWidth(null)
                : 0.25;
        int altoDeseado = Math.max(24, (int) Math.round(anchoDeseado * proporcion));

        Image escalada = original.getScaledInstance(anchoDeseado, altoDeseado, Image.SCALE_SMOOTH);
        lblTitulo.setIcon(new ImageIcon(escalada));
        lblTitulo.setText(null);
        ultimoAnchoEscalado = anchoDeseado;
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
        boton.setForeground(COLOR_DORADO);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_DORADO, 1),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)
        ));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }
}