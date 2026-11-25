package conexion;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Sustituye a la antigua ConexionBD (JDBC).
 * Mantiene un único EntityManagerFactory para toda la aplicación (es caro de crear)
 * y entrega un EntityManager nuevo cada vez que un DAO lo pide.
 */
public class JPAUtil {

    private static final String UNIDAD_PERSISTENCIA = "SaintSeiyaPU";

    private static EntityManagerFactory emf;

    private JPAUtil() {
    }

    private static synchronized EntityManagerFactory getFactory() {
        if (emf == null || !emf.isOpen()) {
            emf = Persistence.createEntityManagerFactory(UNIDAD_PERSISTENCIA);
            // Cierra el pool de conexiones al salir de la aplicación
            Runtime.getRuntime().addShutdownHook(new Thread(JPAUtil::cerrar));
        }
        return emf;
    }

    /** Devuelve un EntityManager nuevo. Quien lo pide es responsable de cerrarlo. */
    public static EntityManager crearEntityManager() {
        return getFactory().createEntityManager();
    }

    public static synchronized void cerrar() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
