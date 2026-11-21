package vista;

import javax.swing.JComponent;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;

public final class EscaladoUI {

    private static final double ANCHO_BASE = 1280.0;
    private static final double ALTO_BASE = 720.0;
    private static final String CLAVE_TAMANO_BASE = "escalado.tamanoFuenteBase";

    private EscaladoUI() {
    }

    public static float calcularFactor(int anchoActual, int altoActual) {
        if (anchoActual <= 0 || altoActual <= 0) {
            return 1.0f;
        }
        double fx = anchoActual / ANCHO_BASE;
        double fy = altoActual / ALTO_BASE;
        double escala = Math.min(fx, fy);
        return (float) Math.max(0.8, Math.min(1.75, escala));
    }

    public static void aplicarEscalado(Container raiz, int anchoActual, int altoActual) {
        if (raiz == null) {
            return;
        }
        float factor = calcularFactor(anchoActual, altoActual);
        escalarRecursivo(raiz, factor);
        raiz.revalidate();
        raiz.repaint();
    }

    private static void escalarRecursivo(Container contenedor, float factor) {
        for (Component comp : contenedor.getComponents()) {
            Font fuenteActual = comp.getFont();
            if (fuenteActual != null) {
                float tamanoBase = obtenerTamanoBase(comp, fuenteActual);
                float nuevoTamano = Math.max(10f, tamanoBase * factor);
                comp.setFont(fuenteActual.deriveFont(nuevoTamano));
            }
            if (comp instanceof Container hijo) {
                escalarRecursivo(hijo, factor);
            }
        }
    }

    private static float obtenerTamanoBase(Component comp, Font fuenteActual) {
        if (comp instanceof JComponent jComp) {
            Object guardado = jComp.getClientProperty(CLAVE_TAMANO_BASE);
            if (guardado instanceof Float tamanoGuardado) {
                return tamanoGuardado;
            }
            float inicial = fuenteActual.getSize2D();
            jComp.putClientProperty(CLAVE_TAMANO_BASE, inicial);
            return inicial;
        }
        return fuenteActual.getSize2D();
    }
}