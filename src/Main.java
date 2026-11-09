import modelo.Caballero;
import modelo.GestorPartida;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("===== SAINT SEIYA DOCKER FIGHT =====");
        System.out.println("Conectando con la base de datos en Docker...\n");

        GestorPartida.inicializarJuego();
        List<Caballero> caballeros = GestorPartida.getCatalogo();

        Caballero caballeroMemoria = GestorPartida.getCaballeroPorId(1);

        if (caballeros == null || caballeros.isEmpty()) {
            System.out.println("No se encontraron caballeros en la base de datos.");

        } else {
            System.out.println("¡Caballeros registrados recuperados y guardados en memoria!\n");
            for (Caballero c : caballeros) {
                System.out.println(c);
            }
        }
        System.out.println("\nPrueba print caballero en memoria con id1:" + caballeroMemoria);
    }
}