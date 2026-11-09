package logica;

import modelo.Caballero;
import java.util.Scanner;

public class CombateInteractivo {

    public static void iniciarPelea(Caballero c1Original, Caballero c2Original, String escenario, Scanner scanner) {
        // 1. Clonamos los caballeros para no alterar el catálogo original en memoria
        Caballero jugador = clonarCaballero(c1Original);
        Caballero rival = clonarCaballero(c2Original);

        // Contadores de combo para la regla de los 3 ataques básicos
        int[] comboJugador = {0};
        int[] comboRival = {0};

        System.out.println("\n==========================================");
        System.out.println(" 🏟️ ARENA: " + escenario);
        System.out.println(" ⚔️ " + jugador.getNombre() + " VS " + rival.getNombre());
        System.out.println("==========================================");

        // 2. Bucle principal del combate interactivo
        while (jugador.getHp() > 0 && rival.getHp() > 0) {

            System.out.println("\n------------------------------------------");
            System.out.println("❤️ TU VIDA (" + jugador.getNombre() + "): " + jugador.getHp() + " HP | 🛡️ RIVAL (" + rival.getNombre() + "): " + rival.getHp() + " HP");
            System.out.println("------------------------------------------");

            // ================= TURNO DEL JUGADOR =================
            System.out.println("\n👉 ¡ES TU TURNO!");

            // Si ya lleva 3 básicos, el siguiente ataque es obligatorio especial
            if (comboJugador[0] >= 3) {
                System.out.println("⚡ ¡COMBO CARGADO! Tu próxima técnica especial está lista.");
            } else {
                System.out.println("Ataques básicos acumulados para el combo: " + comboJugador[0] + "/3");
            }

            System.out.println("Elige tu acción:");
            System.out.println("1. Ejecutar ataque (" + (comboJugador[0] >= 3 ? jugador.getTecnicaEspecial() : jugador.getNombreAtaque()) + ")");
            System.out.print("Pulsa 1 para golpear: ");

            int accion = scanner.nextInt();

            if (comboJugador[0] >= 3) {
                // Se desata la técnica especial automáticamente
                int daño = jugador.getPtsEspecial();
                System.out.println("\n⚡ ¡" + jugador.getNombre() + " desata su técnica definitiva: " + jugador.getTecnicaEspecial() + "! (Daño: " + daño + ")");
                rival.setHp(rival.getHp() - daño);
                comboJugador[0] = 0; // Reiniciamos combo
            } else {
                // Ataque básico normal
                int daño = jugador.getPtsAtaque();
                System.out.println("\n⚔️ " + jugador.getNombre() + " ataca con " + jugador.getNombreAtaque() + " (Daño: " + daño + ")");
                rival.setHp(rival.getHp() - daño);
                comboJugador[0]++; // Sumamos al contador de básicos
            }

            // Comprobar si el rival ha caído
            if (rival.getHp() <= 0) {
                rival.setHp(0);
                System.out.println("\n🏆 ¡VICTORIA! Has derrotado a " + rival.getNombre() + ".");
                break;
            }

            // Breve pausa dramática
            try { Thread.sleep(1000); } catch (InterruptedException e) { e.printStackTrace(); }

            // ================= TURNO DEL RIVAL (IA) =================
            System.out.println("\n🤖 Turno del rival...");

            if (comboRival[0] >= 3) {
                int dañoRival = rival.getPtsEspecial();
                System.out.println("⚡ ¡COMBO CARGADO! " + rival.getNombre() + " desata su técnica especial: " + rival.getTecnicaEspecial() + " (Daño: " + dañoRival + ")");
                jugador.setHp(jugador.getHp() - dañoRival);
                comboRival[0] = 0;
            } else {
                int dañoRival = rival.getPtsAtaque();
                System.out.println("⚔️ " + rival.getNombre() + " ataca con " + rival.getNombreAtaque() + " (Daño: " + dañoRival + ")");
                jugador.setHp(jugador.getHp() - dañoRival);
                comboRival[0]++;
            }

            // Comprobar si el jugador ha caído
            if (jugador.getHp() <= 0) {
                jugador.setHp(0);
                System.out.println("\n💀 DERROTA... " + rival.getNombre() + " te ha vencido en el Santuario.");
                break;
            }
        }
    }

    // Método auxiliar de clonación
    private static Caballero clonarCaballero(Caballero c) {
        return new Caballero(
                c.getId(), c.getNombre(), c.getConstelacion(), c.getRango(),
                c.getHp(), c.getPtsAtaque(), c.getNombreAtaque(),
                c.getTecnicaEspecial(), c.getPtsEspecial()
        );
    }
}