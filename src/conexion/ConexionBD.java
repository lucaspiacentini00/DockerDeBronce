package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // Si tu app corre en la VM fuera de Docker, usa 'localhost'.
    // Si corre dentro del entorno contenedorizado, ajusta según tu red.
    private static final String URL = "jdbc:mysql://localhost:3306/saint_seiya_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USUARIO = "root"; // o el usuario configurado en tu docker-compose
    private static final String PASSWORD = "root"; // tu contraseña de MySQL

    public static Connection conectar() throws SQLException {
        try {
            // Carga explícita del driver JDBC de MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: Driver JDBC de MySQL no encontrado.");
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}

