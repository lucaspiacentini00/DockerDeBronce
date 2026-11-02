package dao;

import conexion.ConexionBD;
import modelo.Pokemon;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PokemonDAO {

    // Métxdo para obtener todos los Pokémon de la base de datos
    public List<Pokemon> obtenerTodos() {
        List<Pokemon> listaPokemons = new ArrayList<>();
        String sql = "SELECT * FROM pokemon";

        // Usamos try-with-resources para cerrar automáticamente la conexión y las consultas
        try (Connection conn = ConexionBD.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String tipo = rs.getString("tipo");
                int fuerza = rs.getInt("fuerza");
                int hp = rs.getInt("hp");
                int ataque = rs.getInt("ataque");
                String habilidades = rs.getString("habilidades");

                // Creamos el objeto modelo.Pokemon con los datos de la fila actual
                Pokemon pokemon = new Pokemon(id, nombre, tipo, fuerza, hp, ataque, habilidades);
                listaPokemons.add(pokemon);
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar los Pokémon: " + e.getMessage());
        }

        return listaPokemons;
    }
}