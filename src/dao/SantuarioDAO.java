package dao;

import conexion.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import modelo.Armadura;
import modelo.Caballero;
import modelo.Combate;
import modelo.Escenario;

import java.util.ArrayList;
import java.util.List;

public class SantuarioDAO {

    // ===============================================================
    //                              CREATE
    // ===============================================================
    public int insertarCaballero(String nombre, String constelacion, String rango,
                                 int hp, int ptsAtaque, String tecnicaEspecial,
                                 int ptsEspecial, String nombreAtaque) {
        Caballero caballero = new Caballero();
        caballero.setNombre(nombre);
        caballero.setConstelacion(constelacion);
        caballero.setRango(rango);
        caballero.setHp(hp);
        caballero.setPtsAtaque(ptsAtaque);
        caballero.setTecnicaEspecial(tecnicaEspecial);
        caballero.setPtsEspecial(ptsEspecial);
        caballero.setNombreAtaque(nombreAtaque);

        try (EntityManager em = JPAUtil.crearEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                em.persist(caballero); // el id AUTO_INCREMENT se rellena al persistir
                tx.commit();
                return caballero.getId();
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    // ===============================================================
    // CREATE de la relación ONE TO ONE: asignar una armadura a un caballero
    // ===============================================================
    public boolean asignarArmadura(int idCaballero, String nombre, String material, int defensa) {
        try (EntityManager em = JPAUtil.crearEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Caballero caballero = em.find(Caballero.class, idCaballero);
                if (caballero == null || caballero.getArmadura() != null) {
                    tx.rollback();
                    return false; // no existe el caballero o ya tiene armadura
                }
                Armadura armadura = new Armadura(nombre, material, defensa);
                caballero.setArmadura(armadura); // enlaza los dos lados
                em.persist(armadura);            // INSERT en la tabla armadura
                tx.commit();
                return true;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    // ===============================================================
    // READ (protegido contra SQL Injection con parámetros con nombre)
    // ===============================================================
    public List<String> buscarCaballerosPorNombre(String filtroNombre) {
        List<String> resultados = new ArrayList<>();

        try (EntityManager em = JPAUtil.crearEntityManager()) {
            List<Caballero> caballeros = em.createQuery(
                            "SELECT c FROM Caballero c WHERE c.nombre LIKE :filtro ORDER BY c.id",
                            Caballero.class)
                    .setParameter("filtro", "%" + filtroNombre + "%")
                    .getResultList();

            for (Caballero c : caballeros) {
                resultados.add(String.format("#%d %s (%s) - HP:%d ATK:%d [V:%d / D:%d]",
                        c.getId(),
                        c.getNombre(),
                        c.getConstelacion(),
                        c.getHp(),
                        c.getPtsAtaque(),
                        c.getVictorias(),
                        c.getDerrotas()));
            }
        }
        return resultados;
    }

    // ===============================================================
    //                          UPDATE
    // ===============================================================
    public boolean actualizarEstadisticasBase(int idCaballero, int nuevoHp, int nuevoAtaque) {
        try (EntityManager em = JPAUtil.crearEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Caballero caballero = em.find(Caballero.class, idCaballero);
                if (caballero == null) {
                    tx.rollback();
                    return false;
                }
                // Entidad "gestionada": al hacer commit, JPA detecta el cambio y lanza el UPDATE
                caballero.setHp(nuevoHp);
                caballero.setPtsAtaque(nuevoAtaque);
                tx.commit();
                return true;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    // ===============================================================
    //                              DELETE
    // ===============================================================
    public boolean eliminarCaballero(int idCaballero) {
        try (EntityManager em = JPAUtil.crearEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Caballero caballero = em.find(Caballero.class, idCaballero);
                if (caballero == null) {
                    tx.rollback();
                    return false;
                }
                // Los combates asociados se borran por el ON DELETE CASCADE de la BD
                em.remove(caballero);
                tx.commit();
                return true;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    // ===============================================================
    // RESOLVER ESCENARIO SIN FALLOS DE COINCIDENCIA
    // ===============================================================
    public Escenario resolverEscenario(EntityManager em, String referenciaEscenario) {
        if (referenciaEscenario == null || referenciaEscenario.isBlank()) {
            return null;
        }

        String limpia = referenciaEscenario.trim();

        // 1. Intento directo por ID numérico (ej. "17")
        try {
            Escenario porId = em.find(Escenario.class, Integer.parseInt(limpia));
            if (porId != null) {
                return porId;
            }
        } catch (NumberFormatException ignored) {
            // No es un número entero; probamos por nombre o archivo_imagen
        }

        // 2. Intento por nombre o archivo_imagen (ej. "Torneo Galáctico" o "17.jpg")
        List<Escenario> porTexto = em.createQuery(
                        "SELECT e FROM Escenario e WHERE e.nombre = :texto OR e.archivoImagen = :texto",
                        Escenario.class)
                .setParameter("texto", limpia)
                .setMaxResults(1)
                .getResultList();
        if (!porTexto.isEmpty()) {
            return porTexto.get(0);
        }

        // 3. Si venía con extensión o sin ella (ej. "17.jpg" vs "17")
        if (limpia.contains(".")) {
            String sinExtension = limpia.substring(0, limpia.lastIndexOf('.'));
            try {
                Escenario sinExt = em.find(Escenario.class, Integer.parseInt(sinExtension));
                if (sinExt != null) {
                    return sinExt;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        return null;
    }

    // ===============================================================
    // TRANSACCIÓN: registrar combate + actualizar victorias/derrotas
    // ===============================================================
    public boolean registrarCombateTransaccional(int idGanador, int idPerdedor, String referenciaEscenario) {
        try (EntityManager em = JPAUtil.crearEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();

                Escenario escenario = resolverEscenario(em, referenciaEscenario);

                Caballero ganador = em.find(Caballero.class, idGanador);
                if (ganador == null) {
                    throw new IllegalStateException("No existe el caballero ganador con ID " + idGanador);
                }
                Caballero perdedor = em.find(Caballero.class, idPerdedor);
                if (perdedor == null) {
                    throw new IllegalStateException("No existe el caballero perdedor con ID " + idPerdedor);
                }

                // INSERT en combate
                em.persist(new Combate(ganador, perdedor, escenario));

                // UPDATE de victorias/derrotas (JPA lo detecta al hacer commit)
                ganador.setVictorias(ganador.getVictorias() + 1);
                perdedor.setDerrotas(perdedor.getDerrotas() + 1);

                tx.commit();
                return true;

            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    try {
                        tx.rollback();
                    } catch (PersistenceException rbEx) {
                        rbEx.printStackTrace();
                    }
                }
                ex.printStackTrace();
                return false;
            }
        } catch (PersistenceException connEx) {
            connEx.printStackTrace();
            return false;
        }
    }

    // ===============================================================
    // TRANSACCIÓN: resetear victorias y derrotas a 0
    // ===============================================================
    public boolean resetearEstadisticas(boolean borrarHistorialCombates) {
        try (EntityManager em = JPAUtil.crearEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();

                em.createQuery("UPDATE Caballero c SET c.victorias = 0, c.derrotas = 0")
                        .executeUpdate();

                if (borrarHistorialCombates) {
                    em.createQuery("DELETE FROM Combate").executeUpdate();
                }

                tx.commit();
                return true;

            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    try {
                        tx.rollback();
                    } catch (PersistenceException rbEx) {
                        rbEx.printStackTrace();
                    }
                }
                ex.printStackTrace();
                return false;
            }
        } catch (PersistenceException connEx) {
            connEx.printStackTrace();
            return false;
        }
    }
}
