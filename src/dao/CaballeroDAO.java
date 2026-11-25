package dao;

import conexion.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import modelo.Caballero;

import java.util.ArrayList;
import java.util.List;

public class CaballeroDAO {

    // Método para obtener todos los caballeros de la bd:
    public List<Caballero> generarLista() {
        try (EntityManager em = JPAUtil.crearEntityManager()) {
            return em.createQuery("SELECT c FROM Caballero c LEFT JOIN FETCH c.armadura", Caballero.class)
                    .getResultList();
        } catch (PersistenceException e) {
            System.out.println("Error al consultar los caballeros: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
