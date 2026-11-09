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

    // Métxdo para obtener todos los caballeros de la bd:
    public List<Caballero> generarLista() {
        List<Caballero> listaCaballeros = new ArrayList<>();
        String sql = "SELECT * FROM caballero";

        try (Connection conn = ConexionBD.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String constelacion = rs.getString("constelacion");
                String rango = rs.getString("rango");
                int hp = rs.getInt("hp");
                int ptsAtaque = rs.getInt("pts_ataque");
                String nombreAtaque = rs.getString("nombre_ataque");
                String tecnicaEspecial = rs.getString("tecnica_especial");
                int ptsEspecial = rs.getInt("pts_especial");

                Caballero caballero = new Caballero(id, nombre, constelacion, rango, hp, ptsAtaque, nombreAtaque, tecnicaEspecial, ptsEspecial);
                listaCaballeros.add(caballero);
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar los caballeros: " + e.getMessage());
        }

        return listaCaballeros;
    }
}