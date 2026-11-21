package vista;

import logica.ConfiguracionCombate;
import modelo.Caballero;
import modelo.Escenario;
import modelo.GestorPartida;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;
import java.net.URL;

public class PanelSeleccionExhibicion extends JPanel {

    private static final int ANCHO_AVATAR_BASE = 250;
    private static final int ALTO_AVATAR_BASE = 300;
    private static final int ANCHO_ESCENARIO_BASE = 400;
    private static final int ALTO_ESCENARIO_BASE = 260;

    private final VentanaPrincipal ventanaPrincipal;

    private final JComboBox<Caballero> comboJugador1;
    private final JComboBox<Caballero> comboJugador2;
    private final JComboBox<Escenario> comboEscenario;

    // Colores temáticos Saint Seiya Retro
    private final Color COLOR_FONDO = new Color(15, 15, 25);
    private final Color COLOR_PANEL = new Color(25, 25, 40);
    private final Color COLOR_DORADO = new Color(218, 165, 32);
    private final Color COLOR_TEXTO = new Color(240, 240, 240);
    private final Color COLOR_BORDE_FINO_J1 = new Color(90, 175, 255);
    private final Color COLOR_BORDE_FINO_J2 = new Color(240, 90, 90);
    private final Color COLOR_BORDE_PANEL = new Color(140, 110, 40);

    private JLabel lblAvatarJ1;
    private JLabel lblPreviewEscenario;
    private JLabel lblAvatarJ2;

    private Image imagenAvatarJ1Original;
    private Image imagenAvatarJ2Original;
    private Image imagenEscenarioOriginal;

    public PanelSeleccionExhibicion(VentanaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        setLayout(new GridBagLayout());
        setBackground(COLOR_FONDO);

        // --- 1. CONFIGURACIÓN RESPONSIVA DEL PANEL PRINCIPAL ---
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(16, 24, 16, 24);
        gbc.weightx = 1.0;

        // Título (fila 0): ancho completo, altura fija natural
        JLabel lblTitulo = new JLabel("--- MODO EXHIBICIÓN ---", JLabel.CENTER);
        lblTitulo.setForeground(COLOR_DORADO);
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(lblTitulo, gbc);

        // Caja central (fila 1): crece con el tamaño de la ventana con borde fino
        JPanel panelContenedorOpciones = new JPanel(new GridBagLayout());
        panelContenedorOpciones.setBackground(COLOR_PANEL);

        Border bordeLineaPanel = BorderFactory.createLineBorder(COLOR_BORDE_PANEL, 1);
        TitledBorder bordeTitulo = BorderFactory.createTitledBorder(
                bordeLineaPanel, " CONFIGURACIÓN DE BATALLA ",
                TitledBorder.CENTER, TitledBorder.TOP,
                new Font("Monospaced", Font.BOLD, 14), COLOR_DORADO
        );
        panelContenedorOpciones.setBorder(bordeTitulo);

        // --- 2. CONFIGURACIÓN RESPONSIVA DENTRO DE LA CAJA ---
        GridBagConstraints gbcInterno = new GridBagConstraints();
        gbcInterno.insets = new Insets(8, 15, 8, 15);
        gbcInterno.fill = GridBagConstraints.HORIZONTAL;

        Font fuenteEtiquetas = new Font("Monospaced", Font.BOLD, 14);

        // Fila 0: Jugador 1
        gbcInterno.gridy = 0;
        gbcInterno.gridx = 0;
        gbcInterno.weightx = 0.0;
        gbcInterno.gridwidth = 1;
        JLabel lblJ1 = new JLabel("LADO IZQ (Jugador):");
        lblJ1.setForeground(COLOR_TEXTO);
        lblJ1.setFont(fuenteEtiquetas);
        panelContenedorOpciones.add(lblJ1, gbcInterno);

        comboJugador1 = new JComboBox<>();
        estilizarComboBox(comboJugador1);
        comboJugador1.setRenderer(crearRenderizadorSoloNombre());
        for (Caballero c : GestorPartida.getListaCaballeros()) {
            comboJugador1.addItem(c);
        }
        gbcInterno.gridx = 1;
        gbcInterno.weightx = 1.0;
        panelContenedorOpciones.add(comboJugador1, gbcInterno);

        // Fila 1: Jugador 2
        gbcInterno.gridy = 1;
        gbcInterno.gridx = 0;
        gbcInterno.weightx = 0.0;
        JLabel lblJ2 = new JLabel("LADO DER (Rival):");
        lblJ2.setForeground(COLOR_TEXTO);
        lblJ2.setFont(fuenteEtiquetas);
        panelContenedorOpciones.add(lblJ2, gbcInterno);

        comboJugador2 = new JComboBox<>();
        estilizarComboBox(comboJugador2);
        comboJugador2.setRenderer(crearRenderizadorSoloNombre());
        for (Caballero c : GestorPartida.getListaCaballeros()) {
            comboJugador2.addItem(c);
        }
        gbcInterno.gridx = 1;
        gbcInterno.weightx = 1.0;
        panelContenedorOpciones.add(comboJugador2, gbcInterno);

        // Fila 2: Escenario
        gbcInterno.gridy = 2;
        gbcInterno.gridx = 0;
        gbcInterno.weightx = 0.0;
        JLabel lblEscenario = new JLabel("ESCENARIO:");
        lblEscenario.setForeground(COLOR_TEXTO);
        lblEscenario.setFont(fuenteEtiquetas);
        panelContenedorOpciones.add(lblEscenario, gbcInterno);

        comboEscenario = new JComboBox<>();
        estilizarComboBox(comboEscenario);
        comboEscenario.setRenderer(crearRenderizadorNombreEscenario());
        for (Escenario e : GestorPartida.getListaEscenarios()) {
            comboEscenario.addItem(e);
        }
        gbcInterno.gridx = 1;
        gbcInterno.weightx = 1.0;
        panelContenedorOpciones.add(comboEscenario, gbcInterno);

        // Fila 3: Vista previa de avatares y escenario con borde fino alrededor del panel
        JPanel panelVistaPrevia = new JPanel(new GridLayout(1, 3, 14, 0));
        panelVistaPrevia.setBackground(COLOR_PANEL);
        panelVistaPrevia.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_PANEL, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        lblAvatarJ1 = crearEtiquetaImagen(BorderFactory.createLineBorder(COLOR_BORDE_FINO_J1, 2));
        lblPreviewEscenario = crearEtiquetaImagen(BorderFactory.createLineBorder(COLOR_DORADO, 1));
        lblAvatarJ2 = crearEtiquetaImagen(BorderFactory.createLineBorder(COLOR_BORDE_FINO_J2, 2));

        panelVistaPrevia.add(envolverCentrado(lblAvatarJ1));
        panelVistaPrevia.add(envolverCentrado(lblPreviewEscenario));
        panelVistaPrevia.add(envolverCentrado(lblAvatarJ2));

        gbcInterno.gridy = 3;
        gbcInterno.gridx = 0;
        gbcInterno.gridwidth = 2;
        gbcInterno.weightx = 1.0;
        gbcInterno.weighty = 1.0;
        gbcInterno.fill = GridBagConstraints.BOTH;
        panelContenedorOpciones.add(panelVistaPrevia, gbcInterno);

        comboJugador1.addActionListener(e -> recargarYActualizarVistaPrevia());
        comboJugador2.addActionListener(e -> recargarYActualizarVistaPrevia());
        comboEscenario.addActionListener(e -> recargarYActualizarVistaPrevia());

        recargarYActualizarVistaPrevia();

        // Añadimos la caja central haciendo que ocupe y escale en alto y ancho
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        add(panelContenedorOpciones, gbc);

        // Botones inferiores (fila 2): altura fija, centrados
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelBotones.setBackground(COLOR_FONDO);

        JButton btnVolver = crearBotonEstilizado("<< MENÚ");
        JButton btnComenzar = crearBotonEstilizado("¡¡ COMBATIR !!");

        panelBotones.add(btnVolver);
        panelBotones.add(btnComenzar);

        gbc.gridy = 2;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        add(panelBotones, gbc);

        // --- ACCIONES DE LOS BOTONES ---
        btnVolver.addActionListener(e -> ventanaPrincipal.cambiarAMenu());

        btnComenzar.addActionListener(e -> {
            Caballero j1 = (Caballero) comboJugador1.getSelectedItem();
            Caballero j2 = (Caballero) comboJugador2.getSelectedItem();
            Escenario esc = (Escenario) comboEscenario.getSelectedItem();

            if (j1 != null && j2 != null && esc != null) {
                ConfiguracionCombate config = ConfiguracionCombate.crearExhibicion(j1, j2, esc);
                ventanaPrincipal.cambiarACartelCombate(
                        config.getCombatiente1(),
                        config.getCombatiente2(),
                        config.getCodigoEscenario(),
                        config.isAutomatico()
                );
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona todos los combatientes y el escenario.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    @Override
    public void doLayout() {
        super.doLayout();
        actualizarEscalaVistaPrevia();
    }

    private JPanel envolverCentrado(JLabel etiqueta) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(COLOR_PANEL);
        wrapper.add(etiqueta);
        return wrapper;
    }

    private JLabel crearEtiquetaImagen(Border bordeFino) {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setForeground(COLOR_TEXTO);
        label.setFont(new Font("Monospaced", Font.BOLD, 11));
        label.setOpaque(true);
        label.setBackground(new Color(18, 20, 32));
        label.setBorder(bordeFino);
        return label;
    }

    private void recargarYActualizarVistaPrevia() {
        Caballero j1 = (Caballero) comboJugador1.getSelectedItem();
        Caballero j2 = (Caballero) comboJugador2.getSelectedItem();
        Escenario esc = (Escenario) comboEscenario.getSelectedItem();

        imagenAvatarJ1Original = j1 != null ? cargarAvatarCaballero(j1) : null;
        imagenAvatarJ2Original = j2 != null ? cargarAvatarCaballero(j2) : null;

        String codigoEsc = null;
        if (esc != null && esc.getArchivoImagen() != null) {
            codigoEsc = esc.getArchivoImagen().replace(".jpg", "").replace(".png", "");
        }
        imagenEscenarioOriginal = codigoEsc != null ? cargarFondoEscenario(codigoEsc) : null;

        actualizarEscalaVistaPrevia();
    }

    private void actualizarEscalaVistaPrevia() {
        float factor = ventanaPrincipal != null ? ventanaPrincipal.getFactorEscaladoActual() : 1.0f;
        float factorPreview = Math.max(0.85f, Math.min(1.5f, factor));

        int anchoAvatar = Math.round(ANCHO_AVATAR_BASE * factorPreview);
        int altoAvatar = Math.round(ALTO_AVATAR_BASE * factorPreview);
        int anchoEscenario = Math.round(ANCHO_ESCENARIO_BASE * factorPreview);
        int altoEscenario = Math.round(ALTO_ESCENARIO_BASE * factorPreview);

        Caballero j1 = (Caballero) comboJugador1.getSelectedItem();
        Caballero j2 = (Caballero) comboJugador2.getSelectedItem();
        Escenario esc = (Escenario) comboEscenario.getSelectedItem();

        pintarImagenEnLabel(lblAvatarJ1, imagenAvatarJ1Original, anchoAvatar, altoAvatar, j1 != null ? j1.getNombre() : "J1");
        pintarImagenEnLabel(lblAvatarJ2, imagenAvatarJ2Original, anchoAvatar, altoAvatar, j2 != null ? j2.getNombre() : "J2");
        pintarImagenEnLabel(
                lblPreviewEscenario,
                imagenEscenarioOriginal,
                anchoEscenario,
                altoEscenario,
                esc != null && esc.getNombre() != null ? esc.getNombre() : "ESCENARIO"
        );
    }

    private void pintarImagenEnLabel(JLabel label, Image imagen, int ancho, int alto, String textoRespaldo) {
        Dimension tamImagen = new Dimension(ancho, alto);
        label.setPreferredSize(tamImagen);
        label.setMinimumSize(tamImagen);
        label.setMaximumSize(tamImagen);

        if (imagen != null) {
            Image escalada = imagen.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(escalada));
            label.setText(null);
        } else {
            label.setIcon(null);
            label.setText(textoRespaldo);
        }
    }

    private Image cargarAvatarCaballero(Caballero c) {
        String idStr = String.valueOf(c.getId());
        String[] rutasArchivo = {
                "recursos/avatares/" + idStr + ".png",
                "recursos/avatares/" + idStr + ".jpg",
                "src/main/resources/recursos/avatares/" + idStr + ".png",
                "src/main/resources/recursos/avatares/" + idStr + ".jpg"
        };
        String[] rutasClasspath = {
                "/recursos/avatares/" + idStr + ".png",
                "/recursos/avatares/" + idStr + ".jpg"
        };
        return leerImagen(rutasArchivo, rutasClasspath);
    }

    private Image cargarFondoEscenario(String codigoEscenario) {
        String[] rutasArchivo = {
                "recursos/fondos/" + codigoEscenario + ".jpg",
                "recursos/fondos/" + codigoEscenario + ".png",
                "src/main/resources/recursos/fondos/" + codigoEscenario + ".jpg",
                "fondos/" + codigoEscenario + ".jpg"
        };
        String[] rutasClasspath = {
                "/recursos/fondos/" + codigoEscenario + ".jpg",
                "/recursos/fondos/" + codigoEscenario + ".png",
                "/fondos/" + codigoEscenario + ".jpg"
        };
        return leerImagen(rutasArchivo, rutasClasspath);
    }

    private Image leerImagen(String[] rutasArchivo, String[] rutasClasspath) {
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

    private ListCellRenderer<Object> crearRenderizadorNombreEscenario() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Escenario escenario) {
                    String nombre = escenario.getNombre();
                    if (nombre != null && !nombre.isBlank()) {
                        setText(nombre);
                    } else {
                        setText(escenario.getArchivoImagen());
                    }
                }
                setBackground(isSelected ? COLOR_DORADO : new Color(40, 40, 60));
                setForeground(isSelected ? Color.BLACK : Color.WHITE);
                setFont(new Font("Monospaced", Font.PLAIN, 13));
                return this;
            }
        };
    }

    private ListCellRenderer<Object> crearRenderizadorSoloNombre() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Caballero caballero) {
                    setText(caballero.getNombre());
                }
                setBackground(isSelected ? COLOR_DORADO : new Color(40, 40, 60));
                setForeground(isSelected ? Color.BLACK : Color.WHITE);
                setFont(new Font("Monospaced", Font.PLAIN, 13));
                return this;
            }
        };
    }

    private void estilizarComboBox(JComboBox<?> combo) {
        combo.setBackground(new Color(40, 40, 60));
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("Monospaced", Font.PLAIN, 13));
    }

    private JButton crearBotonEstilizado(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(new Color(50, 50, 80));
        boton.setForeground(COLOR_DORADO);
        boton.setFont(new Font("Monospaced", Font.BOLD, 15));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(COLOR_DORADO, 2));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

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