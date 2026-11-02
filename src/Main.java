package com.pokedex; // O el nombre del paquete que estés usando

import dao.PokemonDAO;
import modelo.Pokemon;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== INICIANDO POKÉDEX EN JAVA ===");

        // Instanciamos el DAO
        PokemonDAO pokemonDAO = new PokemonDAO();

        // Obtenemos la lista de Pokémon desde MySQL
        List<Pokemon> listaPokemones = pokemonDAO.obtenerTodos();//a

        // Verificamos si se obtuvieron resultados
        if (listaPokemones.isEmpty()) { //a
            System.out.println("No se encontraron Pokémon en la base de datos.");
        } else {
            System.out.println("¡Pokémon cargados con éxito desde la BD!\n");

            // Recorremos la lista y mostramos los datos por consola
            for (Pokemon p : listaPokemones) {
                System.out.println("ID: " + p.getId());
                System.out.println("Nombre: " + p.getNombre());
                System.out.println("Tipo: " + p.getTipo());
                System.out.println("HP: " + p.getHp() + " / Ataque: " + p.getAtaque() + " / Fuerza: " + p.getFuerza());
                System.out.println("Habilidades: " + p.getHabilidades());
                System.out.println("--------------------------------------------------");
            }
        }
    }
}