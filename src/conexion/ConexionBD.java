package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/saint_seiya_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "root";

    public static Connection conectar() throws SQLException {
        try {
            // Carga explícita del driver JDBC de MySQL:
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: Driver JDBC de MySQL no encontrado.");
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}

