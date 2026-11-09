package logica;

import modelo.Caballero;
import modelo.GestorPartida;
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

        // 2. Seleccionar el primer caballero al azar de la memoria
        Caballero combatiente1 = catalogo.get(random.nextInt(catalogo.size()));

        // 3. Seleccionar el segundo caballero asegurando que NO sea el mismo
        Caballero combatiente2;
        do {
            combatiente2 = catalogo.get(random.nextInt(catalogo.size()));
        } while (combatiente2.getId() == combatiente1.getId());

        // 4. Mostrar la previa del combate automático
        System.out.println("\n==========================================");
        System.out.println("  MODO AUTOMÁTICO: SIMULACIÓN EN CURSO");
        System.out.println("==========================================");
        System.out.println("🏟️ Escenario: " + fondoSeleccionado);
        System.out.println("⚔️ " + combatiente1.getNombre() + " (" + combatiente1.getRango() + " - HP: " + combatiente1.getHp() + ")");
        System.out.println("       VS");
        System.out.println("⚔️ " + combatiente2.getNombre() + " (" + combatiente2.getRango() + " - HP: " + combatiente2.getHp() + ")");
        System.out.println("==========================================\n");

        // TODx: Aquí lanzaremos el bucle automático de golpes hasta que uno llegue a 0 HP
    }
}