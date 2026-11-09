package logica;

import modelo.Caballero;
import modelo.GestorPartida;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import javax.swing.SwingUtilities;
import vista.VentanaCombate;

public class ModoExhibicion {

    public static void iniciarExhibicion(Scanner scanner) {
        List<Caballero> catalogo = GestorPartida.getListaCaballeros();
        Random random = new Random();

        if (catalogo == null || catalogo.isEmpty()) {
            System.out.println("Error: El catálogo de caballeros no está disponible.");
            return;
        }

        System.out.println("\n==========================================");
        System.out.println("          MODO EXHIBICIÓN");
        System.out.println("==========================================\n");

        // 1. Mostrar listado de caballeros disponibles con sus IDs
        System.out.println("--- LISTA DE CABALLEROS DISPONIBLES ---");
        for (Caballero c : catalogo) {
            System.out.println("[" + c.getId() + "] " + c.getNombre() + " (" + c.getConstelacion() + " - " + c.getRango() + ")");
        }
        System.out.println("[0] 🎲 ¡Randomizar selección completa!");

        // 2. Selección del Caballero del Jugador
        System.out.print("\nElige el ID de tu Caballero (o 0 para aleatorio): ");
        int idJugador = scanner.nextInt();

        final Caballero jugador; // Declaramos como final / effectively final
        if (idJugador == 0) {
            jugador = catalogo.get(random.nextInt(catalogo.size()));
            System.out.println("✨ [Random] Te ha tocado: " + jugador.getNombre());
        } else {
            Caballero temp = GestorPartida.getCaballeroPorId(idJugador);
            if (temp == null) {
                System.out.println("ID no válido. Seleccionando a Seiya (ID 1) por defecto.");
                temp = GestorPartida.getCaballeroPorId(1);
            }
            jugador = temp;
        }

        // 3. Selección del Caballero Rival
        System.out.print("Elige el ID de tu RIVAL (o 0 para aleatorio): ");
        int idRival = scanner.nextInt();

        final Caballero rival; // Declaramos como final / effectively final
        if (idRival == 0) {
            Caballero tempRival;
            do {
                tempRival = catalogo.get(random.nextInt(catalogo.size()));
            } while (tempRival.getId() == jugador.getId());
            rival = tempRival;
            System.out.println("✨ [Random] Tu rival será: " + rival.getNombre());
        } else {
            Caballero tempRival = GestorPartida.getCaballeroPorId(idRival);
            if (tempRival == null || tempRival.getId() == jugador.getId()) {
                System.out.println("ID no válido o repetido. Asignando rival aleatorio.");
                do {
                    tempRival = catalogo.get(random.nextInt(catalogo.size()));
                } while (tempRival.getId() == jugador.getId());
            }
            rival = tempRival;
        }

        // 4. Seleccionar un escenario aleatorio para la pelea
        String[] escenarios = {
                "Santuario - Escalinata de las Doce Casas",
                "Coliseo de la Fundación Graude",
                "Sala del Patriarca",
                "Estatua de Atenea y el Reloj de Fuego"
        };
        String escenarioElegido = escenarios[random.nextInt(escenarios.length)];

        System.out.println("\n⚔️ ¡Todo listo para la batalla!");
        System.out.println("Combatientes: " + jugador.getNombre() + " VS " + rival.getNombre());
        System.out.println("Escenario: " + escenarioElegido);
        System.out.println("\n🚀 Abriendo la interfaz gráfica de combate...");

        // 5. Lanzar la ventana gráfica de Swing de forma segura
        SwingUtilities.invokeLater(() -> {
            VentanaCombate ventana = new VentanaCombate(jugador, rival, escenarioElegido);
            ventana.setVisible(true);
        });
    }
}