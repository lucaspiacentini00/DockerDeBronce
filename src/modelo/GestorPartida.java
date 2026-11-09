package modelo;

import java.util.List;
import modelo.Caballero;
import dao.CaballeroDAO;

public class GestorPartida {
    private static List<Caballero> catalogoCaballeros;

    public static void inicializarJuego() {
        System.out.println("Cargando caballeros en memoria...");
        CaballeroDAO dao = new CaballeroDAO();
        catalogoCaballeros = dao.generarLista();
    }     // Aquí guardamos la lista en memoria para no volver a consultar la BD:


    //Obtener un caballero de la memoria por su id:
    public static Caballero getCaballeroPorId(int id) {
        for (Caballero c : catalogoCaballeros) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    public static List<Caballero> getCatalogo() {
        return catalogoCaballeros;
    }
}