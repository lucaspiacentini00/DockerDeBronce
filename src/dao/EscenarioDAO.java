package dao;

import conexion.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import modelo.Escenario;

import java.util.ArrayList;
import java.util.List;

public class EscenarioDAO {

    public List<Escenario> generarListaEscenarios() {
        try (EntityManager em = JPAUtil.crearEntityManager()) {
            return em.createQuery("SELECT e FROM Escenario e", Escenario.class)
                    .getResultList();
        } catch (PersistenceException e) {
            System.out.println("Error al consultar los escenarios: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
