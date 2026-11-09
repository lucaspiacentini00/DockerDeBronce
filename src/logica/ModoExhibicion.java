package logica;

import modelo.Caballero;
import modelo.GestorPartida;
import java.util.List;
import java.util.Random;

public class ModoExhibicion {

    // Lógica pura: Selecciona un caballero y un rival válido al azar (o por defecto)
    public static Caballero[] obtenerSeleccionPorDefecto() {
        List<Caballero> catalogo = GestorPartida.getListaCaballeros();
        if (catalogo == null || catalogo.isEmpty()) {
            return null;
        }

        Random random = new Random();
        Caballero jugador = catalogo.get(0);
        Caballero rival = catalogo.size() > 1 ? catalogo.get(1) : catalogo.get(0);

        return new Caballero[]{jugador, rival};
    }
}