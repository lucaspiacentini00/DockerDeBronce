import modelo.GestorPartida;
import vista.VentanaPrincipal;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // 1. Construir e inicializar los datos de la partida en memoria
        GestorPartida.inicializarJuego();

        // 2. Lanzar la VentanaPrincipal gráfica de forma segura en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventanaPrincipal = new VentanaPrincipal();
            ventanaPrincipal.setVisible(true);
        });
    }
}