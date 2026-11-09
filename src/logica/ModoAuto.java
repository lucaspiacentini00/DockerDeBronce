package logica;

import modelo.Caballero;
import modelo.GestorPartida;
import vista.VentanaCombate;
import javax.swing.SwingUtilities;
import java.util.List;
import java.util.Random;

public class ModoAuto {

    public static void ejecutarSimulacion() {
        List<Caballero> catalogo = GestorPartida.getListaCaballeros();

        if (catalogo == null || catalogo.isEmpty()) {
            System.out.println("Error: El catálogo de caballeros no está cargado.");
            return;
        }

        Random random = new Random();

        // 1. Seleccionar un fondo aleatorio
        String[] fondos = {
                "Santuario - Escalinata de las Doce Casas",
                "Coliseo de la Fundación Graude",
                "Sala del Patriarca",
                "Estatua de Atenea y el Reloj de Fuego",
                "Inframundo - Colina de Giudecca"
        };
        String fondoSeleccionado = fondos[random.nextInt(fondos.length)];

        // 2. Seleccionar el primer caballero al azar
        Caballero combatiente1 = catalogo.get(random.nextInt(catalogo.size()));

        // 3. Seleccionar el segundo caballero asegurando que NO sea el mismo
        Caballero combatiente2;
        do {
            combatiente2 = catalogo.get(random.nextInt(catalogo.size()));
        } while (combatiente2.getId() == combatiente1.getId());

        final Caballero c1 = combatiente1;
        final Caballero c2 = combatiente2;
        final String escenario = fondoSeleccionado + " [Automático]";

        // 4. Lanzar la ventana de combate en modo automático
        SwingUtilities.invokeLater(() -> {
            VentanaCombate ventana = new VentanaCombate(c1, c2, escenario, true); // true = modo automático
            ventana.setVisible(true);
        });
    }
}