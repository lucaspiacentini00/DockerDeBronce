package dao;

import conexion.JPAUtil;
import jakarta.persistence.EntityManager;
import modelo.Caballero;
import modelo.Combate;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas JPQL de lectura. Cada una enseña una técnica distinta:
 *  1. JOIN FETCH sobre relaciones ManyToOne + filtro OR + ordenación.
 *  2. JOIN sobre la relación OneToMany + agregación (COUNT / GROUP BY).
 *  3. JOIN FETCH sobre la relación OneToOne + filtro por parámetro + ordenación.
 */
public class ConsultasDAO {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ===============================================================
    // CONSULTA 1: historial de combates de un caballero (como ganador o perdedor)
    // ===============================================================
    public List<String> historialDeCaballero(int idCaballero) {
        List<String> lineas = new ArrayList<>();

        try (EntityManager em = JPAUtil.crearEntityManager()) {
            List<Combate> combates = em.createQuery(
                            "SELECT cb FROM Combate cb " +
                                    "JOIN FETCH cb.ganador " +
                                    "JOIN FETCH cb.perdedor " +
                                    "LEFT JOIN FETCH cb.escenario " +
                                    "WHERE cb.ganador.id = :id OR cb.perdedor.id = :id " +
                                    "ORDER BY cb.fechaCombate DESC, cb.id DESC",
                            Combate.class)
                    .setParameter("id", idCaballero)
                    .getResultList();

            for (Combate cb : combates) {
                String fecha = cb.getFechaCombate() == null ? "?" : cb.getFechaCombate().format(FORMATO_FECHA);
                String escenario = cb.getEscenario() == null ? "sin escenario" : cb.getEscenario().getNombre();
                String resultado = cb.getGanador().getId() == idCaballero ? "VICTORIA" : "DERROTA";

                lineas.add(String.format("[%s] %s venció a %s en %s -> %s",
                        fecha,
                        cb.getGanador().getNombre(),
                        cb.getPerdedor().getNombre(),
                        escenario,
                        resultado));
            }
        }
        return lineas;
    }

    // ===============================================================
    // CONSULTA 2: ranking de caballeros por combates ganados según el historial
    //             (usa la relación OneToMany Caballero -> combatesGanados)
    // ===============================================================
    public List<String> rankingPorVictoriasEnHistorial(int limite) {
        List<String> lineas = new ArrayList<>();

        try (EntityManager em = JPAUtil.crearEntityManager()) {
            List<Object[]> filas = em.createQuery(
                            "SELECT c.nombre, COUNT(g) " +
                                    "FROM Caballero c LEFT JOIN c.combatesGanados g " +
                                    "GROUP BY c.id, c.nombre " +
                                    "ORDER BY COUNT(g) DESC, c.nombre",
                            Object[].class)
                    .setMaxResults(limite)
                    .getResultList();

            int puesto = 1;
            for (Object[] fila : filas) {
                lineas.add(String.format("%d. %s - %d victorias", puesto++, fila[0], (Long) fila[1]));
            }
        }
        return lineas;
    }

    // ===============================================================
    // CONSULTA 3: caballeros de un rango con su armadura, de más a menos defensa
    //             (usa la relación OneToOne Caballero -> armadura)
    // ===============================================================
    public List<String> caballerosConArmaduraPorRango(String rango) {
        List<String> lineas = new ArrayList<>();

        try (EntityManager em = JPAUtil.crearEntityManager()) {
            List<Caballero> caballeros = em.createQuery(
                            "SELECT c FROM Caballero c " +
                                    "JOIN FETCH c.armadura a " +
                                    "WHERE c.rango = :rango " +
                                    "ORDER BY a.defensa DESC, c.nombre",
                            Caballero.class)
                    .setParameter("rango", rango)
                    .getResultList();

            for (Caballero c : caballeros) {
                lineas.add(String.format("%s (%s, %s) -> %s [%s, DEF %d]",
                        c.getNombre(),
                        c.getConstelacion(),
                        c.getRango(),
                        c.getArmadura().getNombre(),
                        c.getArmadura().getMaterial(),
                        c.getArmadura().getDefensa()));
            }
        }
        return lineas;
    }
}
