package dao;

import conexion.ConexionBD;
import modelo.Escenario;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EscenarioDAO {

    public List<Escenario> generarListaEscenarios() {
        List<Escenario> listaEscenarios = new ArrayList<>();
        String sql = "SELECT id, nombre, archivo_imagen FROM escenarios";

        try (Connection conn = ConexionBD.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String archivoImagen = rs.getString("archivo_imagen");

                Escenario escenario = new Escenario(id, nombre, archivoImagen);
                listaEscenarios.add(escenario);
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar los escenarios: " + e.getMessage());
        }

        return listaEscenarios;
    }
}