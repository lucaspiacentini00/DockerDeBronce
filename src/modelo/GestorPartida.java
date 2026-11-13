package modelo;

import java.util.ArrayList;
import java.util.List;
import dao.CaballeroDAO;
import dao.EscenarioDAO;

public class GestorPartida {
    public static List<Caballero> listaCaballeros;
    public static List<Escenario> listaEscenarios = new ArrayList<>();

    public static void inicializarJuego() {
        System.out.println("Cargando en memoria...");
        CaballeroDAO dao = new CaballeroDAO();
        listaCaballeros = dao.generarLista();

        EscenarioDAO escenarioDAO = new EscenarioDAO();
        listaEscenarios = escenarioDAO.generarListaEscenarios();
        System.out.println("[INFO] Datos cargados en memoria con éxito:");
        System.out.println(" -> Caballeros en memoria: " + listaCaballeros.size());
        System.out.println(" -> Escenarios en memoria: " + listaEscenarios.size());
    }     


    //Obtener un caballero de la memoria por su id:
    public static Caballero getCaballeroPorId(int id) {
        for (Caballero c : listaCaballeros) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    public static List<Caballero> getListaCaballeros() {
        return listaCaballeros;
    }

    public static List<Escenario> getListaEscenarios() {
        return listaEscenarios;
    }
}