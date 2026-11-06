import dao.CaballeroDAO;
import modelo.Caballero;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== SISTEMA DE COMBATE: SAINT SEIYA ===");
        System.out.println("Conectando con la base de datos en Docker...\n");

        CaballeroDAO caballeroDAO = new CaballeroDAO();
        List<Caballero> caballeros = caballeroDAO.obtenerTodos();

        if (caballeros.isEmpty()) {
            System.out.println("No se encontraron caballeros en la base de datos.");
            System.out.println("Asegúrate de insertar algunos registros en la tabla 'caballero'.");
        } else {
            System.out.println("¡Caballeros registrados recuperados con éxito!\n");
            for (Caballero c : caballeros) {
                System.out.println(c);
            }
        }
    }
}