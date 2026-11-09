package logica;

import modelo.Caballero;
import modelo.GestorPartida;
import java.util.List;
import java.util.Scanner;
import java.util.Random;

public class ModoExhibicion {

    public static void iniciarExhibicion(Scanner scanner) {
        List<Caballero> catalogo = GestorPartida.getListaCaballeros();
        Random random = new Random();

        System.out.println("\n==========================================");
        System.out.println("          MODO EXHIBICIÓN");
        System.out.println("==========================================\n");

        // 1. Mostrar listado rápido para que el usuario vea a quién elegir
        System.out.println("--- LISTA DE CABALLEROS DISPONIBLES ---");
        for (Caballero c : catalogo) {
            System.out.println("[" + c.getId() + "] " + c.getNombre() + " (" + c.getConstelacion() + " - Rango: " + c.getRango() + ")");
        }
        System.out.println("[0] 🎲 ¡Randomizar selección completa!");

        // 2. Selección del Jugador
        System.out.print("\nElige el ID de tu Caballero (o 0 para aleatorio): ");
        int idJugador = scanner.nextInt();
        Caballero jugador;

        if (idJugador == 0) {
            jugador = catalogo.get(random.nextInt(catalogo.size()));
            System.out.println("✨ [Random] Te ha tocado: " + jugador.getNombre());
        } else {
            jugador = GestorPartida.getCaballeroPorId(idJugador);
            if (jugador == null) {
                System.out.println("ID no válido. Seleccionando a Seiya por defecto.");
                jugador = GestorPartida.getCaballeroPorId(1);
            }
        }

        // 3. Selección del Rival
        System.out.print("Elige el ID de tu RIVAL (o 0 para aleatorio): ");
        int idRival = scanner.nextInt();
        Caballero rival;

        if (idRival == 0) {
            do {
                rival = catalogo.get(random.nextInt(catalogo.size()));
            } while (rival.getId() == jugador.getId());
            System.out.println("✨ [Random] Tu rival será: " + rival.getNombre());
        } else {
            rival = GestorPartida.getCaballeroPorId(idRival);
            if (rival == null || rival.getId() == jugador.getId()) {
                System.out.println("ID no válido o repetido. Asignando rival aleatorio.");
                do {
                    rival = catalogo.get(random.nextInt(catalogo.size()));
                } while (rival.getId() == jugador.getId());
            }
        }

        System.out.println("\n⚔️ ¡Combate listo: " + jugador.getNombre() + " VS " + rival.getNombre() + "!");

        CombateInteractivo.iniciarPelea(jugador, rival, "Santuario - Doce Casas", scanner);
    }
}