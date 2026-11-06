package dao;

import conexion.ConexionBD;
import modelo.Caballero;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CaballeroDAO {

    // Método para obtener todos los caballeros de la base de datos
    public List<Caballero> obtenerTodos() {
        List<Caballero> listaCaballeros = new ArrayList<>();
        String sql = "SELECT * FROM caballero";

        // Usamos try-with-resources para cerrar automáticamente la conexión y las consultas
        try (Connection conn = ConexionBD.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String constelacion = rs.getString("constelacion");
                String rango = rs.getString("rango");
                int hp = rs.getInt("hp");
                int ataque = rs.getInt("ataque");
                String tecnicaEspecial = rs.getString("tecnica_especial");

                // Creamos el objeto modelo.Caballero con los datos de la fila actual
                Caballero caballero = new Caballero(id, nombre, constelacion, rango, hp, ataque, tecnicaEspecial);
                listaCaballeros.add(caballero);
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar los caballeros: " + e.getMessage());
        }

        return listaCaballeros;
    }
}