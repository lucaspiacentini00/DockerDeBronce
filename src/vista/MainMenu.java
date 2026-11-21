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

    private static final int ANCHO_TITULO_BASE = 480;

    private final VentanaPrincipal ventanaPrincipal;
    private final JLabel lblTitulo;
    private final JButton btnPantallaCompleta;
    private Image imagenTituloOriginal;
    private int ultimoAnchoEscalado = -1;


    private static final Color FONDO_BOTON = new Color(26, 30, 48);
    private static final Color FONDO_BOTON_HOVER = new Color(42, 48, 76);
    private static final Color DORADO_BORDE = new Color(218, 165, 32);
    private static final Color DORADO_TEXTO = new Color(245, 200, 66);
    private static final Color TEXTO_CLARO = new Color(235, 238, 245);

    // Recibimos la ventana contenedora principal por constructor
    public MainMenu(VentanaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        setLayout(new BorderLayout());
        setBackground(new Color(25, 25, 35));

        // Panel superior con título centrado en el ancho total y botón arriba a la derecha
        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBackground(new Color(15, 15, 25));
        panelTitulo.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));

        lblTitulo = new JLabel("", SwingConstants.CENTER);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        panelTitulo.add(lblTitulo, BorderLayout.CENTER);

        btnPantallaCompleta = crearBotonEsquina(textoPantallaCompleta());
        btnPantallaCompleta.addActionListener(e -> {
            ventanaPrincipal.alternarPantallaCompleta();
            actualizarTextoPantallaCompleta();
            actualizarTituloPng(true);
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

        // Panel central con los botones principales (4 filas)
        JPanel panelBotones = new JPanel(new GridLayout(4, 1, 15, 15));
        panelBotones.setBackground(new Color(25, 25, 35));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        JButton btnAuto = crearBotonEstilizado("1. Modo Aleatorio Automático", true);
        JButton btnExhibicion = crearBotonEstilizado("2. Modo Exhibición (Elección Manual)", true);
        JButton btnTemplos = crearBotonEstilizado("3. Modo 12 Templos (Próximamente)", true);
        JButton btnSalir = crearBotonEstilizado("0. Salir del Santuario", true);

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

        actualizarTituloPng(true);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                actualizarTextoPantallaCompleta();
                actualizarTituloPng(false);
            }

            @Override
            public void componentResized(ComponentEvent e) {
                actualizarTituloPng(false);
            }
        });
    }

    @Override
    public void doLayout() {
        super.doLayout();
        actualizarTituloPng(false);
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
            lblTitulo.setForeground(new Color(241, 196, 15));
            lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 22));
            ultimoAnchoEscalado = -1;
            return;
        }

        float factor = ventanaPrincipal != null ? ventanaPrincipal.getFactorEscaladoActual() : 1.0f;
        float factorTitulo = Math.max(0.75f, Math.min(1.5f, factor));
        int anchoDeseado = Math.round(ANCHO_TITULO_BASE * factorTitulo);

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
        boton.setForeground(new Color(241, 196, 15));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 165, 32), 1),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)
        ));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private JButton crearBotonEstilizado(String texto, boolean destacado) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Monospaced", Font.BOLD, 15));
        boton.setBackground(destacado ? new Color(34, 42, 68) : FONDO_BOTON);
        boton.setForeground(destacado ? DORADO_TEXTO : TEXTO_CLARO);
        boton.setFocusPainted(false);
        boton.setContentAreaFilled(true);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(420, 52));

        Color colorBordeNormal = destacado ? DORADO_BORDE : new Color(95, 85, 50);
        Color fondoNormal = destacado ? new Color(34, 42, 68) : FONDO_BOTON;
        Color fondoPulsado = new Color(180, 135, 25);
        boton.setBorder(crearBordeBoton(colorBordeNormal));

        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (!boton.isEnabled()) return;
                boton.setBackground(FONDO_BOTON_HOVER);
                boton.setForeground(DORADO_TEXTO);
                boton.setBorder(crearBordeBoton(DORADO_BORDE));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                boton.setBackground(destacado ? new Color(34, 42, 68) : FONDO_BOTON);
                boton.setForeground(destacado ? DORADO_TEXTO : TEXTO_CLARO);
                boton.setBorder(crearBordeBoton(colorBordeNormal));
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                if (!boton.isEnabled()) return;
                boton.setBackground(fondoPulsado);
                boton.setForeground(Color.BLACK);
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                if (!boton.isEnabled()) return;
                boolean dentro = boton.contains(e.getPoint());
                boton.setBackground(dentro ? FONDO_BOTON_HOVER : fondoNormal);
                boton.setForeground(dentro ? DORADO_TEXTO : (destacado ? DORADO_TEXTO : TEXTO_CLARO));
            }
        });

        return boton;
    }

    private javax.swing.border.Border crearBordeBoton(Color colorLinea) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorLinea, 1),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
        );
    }
}