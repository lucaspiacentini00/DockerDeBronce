package logica;

import modelo.Caballero;
import modelo.GestorPartida;
import java.util.List;
import java.util.Random;

public class ModoAuto {

    // Estructura de datos pura para transportar la info generada
    public static class DatosSimulacion {
        private final Caballero combatiente1;
        private final Caballero combatiente2;
        private final String escenario;

        public DatosSimulacion(Caballero combatiente1, Caballero combatiente2, String escenario) {
            this.combatiente1 = combatiente1;
            this.combatiente2 = combatiente2;
            this.escenario = escenario;
        }

        public Caballero getCombatiente1() { return combatiente1; }
        public Caballero getCombatiente2() { return combatiente2; }
        public String getEscenario() { return escenario; }
    }

    // La lógica pura solo genera y retorna datos, sin abrir ventanas
    public static DatosSimulacion generarSimulacion() {
        List<Caballero> catalogo = GestorPartida.getListaCaballeros();

        if (catalogo == null || catalogo.size() < 2) {
            return null;
        }

        Random random = new Random();

        String[] fondos = {
                "Santuario - Escalinata de las Doce Casas",
                "Coliseo de la Fundación Graude",
                "Sala del Patriarca",
                "Estatua de Atenea y el Reloj de Fuego",
                "Inframundo - Colina de Giudecca"
        };
        String fondoSeleccionado = fondos[random.nextInt(fondos.length)];

        Caballero combatiente1 = catalogo.get(random.nextInt(catalogo.size()));
        Caballero combatiente2;
        do {
            combatiente2 = catalogo.get(random.nextInt(catalogo.size()));
        } while (combatiente2.getId() == combatiente1.getId());

        return new DatosSimulacion(combatiente1, combatiente2, fondoSeleccionado);
    }
}