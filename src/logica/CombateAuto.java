package logica;

import modelo.Caballero;
import java.util.Random;

public class CombateAuto {

    public static void simularPelea(Caballero c1Original, Caballero c2Original, String escenario) {
        // 1. CLONAR O COPIAR LOS OBJETIVOS PARA NO DEJARLOS "MUERTOS" EN LA MEMORIA GLOBAL
        // (Creamos copias con los mismos datos para esta batalla específica)
        Caballero l1 = clonarCaballero(c1Original);
        Caballero l2 = clonarCaballero(c2Original);
        int[] comboL1 = {0};
        int[] comboL2 = {0};

        Random random = new Random();

        System.out.println("\n--- ¡COMIENZA EL COMBATE EN: " + escenario + " ! ---");

        // 2. BUCLE DE TURNOS: mientras ambos tengan vida > 0)
        while (l1.getHp() > 0 && l2.getHp() > 0) {

            // --- TURNO DEL LUCHADOR 1 ---
            realizarAtaque(l1, l2, comboL1, random);
            if (l2.getHp() <= 0) {
                l2.setHp(0);
                System.out.println("\n🏆 ¡" + l1.getNombre() + " gana la batalla!");
                break;
            }

            // Pausa breve opcional para que se lea en consola (o simular los frames del texto)
            try { Thread.sleep(1000); } catch (InterruptedException e) { e.printStackTrace(); }

            // --- TURNO DEL LUCHADOR 2 ---
            realizarAtaque(l2, l1, comboL2, random);
            if (l1.getHp() <= 0) {
                l1.setHp(0);
                System.out.println("\n🏆 ¡" + l2.getNombre() + " gana la batalla!");
                break;
            }

            System.out.println("   [Estado] " + l1.getNombre() + " (HP: " + l1.getHp() + ") vs " + l2.getNombre() + " (HP: " + l2.getHp() + ")");
            try { Thread.sleep(1000); } catch (InterruptedException e) { e.printStackTrace(); }
        }
    }

    private static void realizarAtaque(Caballero atacante, Caballero defensor, int[] contadorBasicos, Random random) {
        int daño;

        // Si ya cumple el mínimo de 3 básicos, metemos una probabilidad (ej. 50% de que dispare la especial)
        // O exigimos que varíe entre 3 y 5 aleatoriamente.
        boolean activarEspecial = false;

        if (contadorBasicos[0] >= 3) {
            // 50% de probabilidad de soltar la especial una vez superado el umbral,
            // o 100% si ya llega a 5 para que no se eternice.
            if (contadorBasicos[0] >= 5 || random.nextDouble() < 0.5) {
                activarEspecial = true;
            }
        }

        if (activarEspecial) {
            daño = atacante.getPtsEspecial();
            System.out.println("⚡ ¡COSMOS AL MÁXIMO! " + atacante.getNombre() + " desata su técnica especial: " + atacante.getTecnicaEspecial() + " (Daño: " + daño + ")");
            contadorBasicos[0] = 0; // Reiniciamos el contador
        } else {
            daño = atacante.getPtsAtaque();
            System.out.println("⚔️ " + atacante.getNombre() + " ataca con " + atacante.getNombreAtaque() + " (Daño: " + daño + ")");
            contadorBasicos[0]++; // Incrementamos el contador de básicos
        }

        defensor.setHp(defensor.getHp() - daño);
    }

    // Método auxiliar para clonar al caballero y no alterar el catálogo original
    private static Caballero clonarCaballero(Caballero c) {
        return new Caballero(
                c.getId(), c.getNombre(), c.getConstelacion(), c.getRango(),
                c.getHp(), c.getPtsAtaque(), c.getNombreAtaque(),
                c.getTecnicaEspecial(), c.getPtsEspecial()
        );
    }
}