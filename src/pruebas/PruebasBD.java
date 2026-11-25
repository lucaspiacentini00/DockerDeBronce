package pruebas;

import dao.ConsultasDAO;
import dao.SantuarioDAO;

import jakarta.persistence.PersistenceException;

import java.util.List;
import java.util.Scanner;

public class PruebasBD {

    public static void main(String[] args) {
        SantuarioDAO dao = new SantuarioDAO();
        ConsultasDAO consultas = new ConsultasDAO();

        try (Scanner sc = new Scanner(System.in)) {
            boolean salir = false;

            while (!salir) {
                System.out.println("\n=== PRUEBAS DAO (SCANNER) ===");
                System.out.println("1. Añadir caballero (CREATE)");
                System.out.println("2. Buscar caballero por nombre (READ)");
                System.out.println("3. Actualizar HP y ataque (UPDATE)");
                System.out.println("4. Borrar caballero por ID (DELETE)");
                System.out.println("5. Probar transacción de combate");
                System.out.println("6. Resetear victorias y derrotas a 0");
                System.out.println("7. Asignar armadura a un caballero (ONE TO ONE)");
                System.out.println("8. Consulta 1: historial de combates de un caballero");
                System.out.println("9. Consulta 2: ranking de victorias (ONE TO MANY)");
                System.out.println("10. Consulta 3: caballeros de un rango con su armadura (ONE TO ONE)");
                System.out.println("0. Salir");
                System.out.print("Elige opción: ");

                String opcion = sc.nextLine().trim();

                switch (opcion) {
                    case "1" -> {
                        System.out.print("Nombre: ");
                        String nombre = sc.nextLine().trim();

                        System.out.print("Constelación: ");
                        String constelacion = sc.nextLine().trim();

                        System.out.print("Rango (Bronce/Plata/Oro): ");
                        String rango = sc.nextLine().trim();

                        int hp = leerEntero(sc, "HP: ");
                        int ptsAtaque = leerEntero(sc, "Puntos de ataque: ");

                        System.out.print("Técnica especial: ");
                        String tecnicaEspecial = sc.nextLine().trim();

                        int ptsEspecial = leerEntero(sc, "Puntos especial: ");

                        System.out.print("Nombre ataque básico: ");
                        String nombreAtaque = sc.nextLine().trim();

                        int idCreado = dao.insertarCaballero(
                                nombre, constelacion, rango,
                                hp, ptsAtaque, tecnicaEspecial,
                                ptsEspecial, nombreAtaque
                        );
                        System.out.println("Caballero creado con ID: " + idCreado);
                    }

                    case "2" -> {
                        System.out.print("Nombre o parte del nombre a buscar: ");
                        String filtro = sc.nextLine().trim();

                        List<String> resultados = dao.buscarCaballerosPorNombre(filtro);
                        if (resultados.isEmpty()) {
                            System.out.println("No se encontraron caballeros.");
                        } else {
                            resultados.forEach(System.out::println);
                        }
                    }

                    case "3" -> {
                        int id = leerEntero(sc, "ID del caballero a actualizar: ");
                        int nuevoHp = leerEntero(sc, "Nuevo HP: ");
                        int nuevoAtaque = leerEntero(sc, "Nuevo ataque: ");

                        boolean ok = dao.actualizarEstadisticasBase(id, nuevoHp, nuevoAtaque);
                        System.out.println(ok ? "Estadísticas actualizadas." : "No se encontró ese ID.");
                    }

                    case "4" -> {
                        int id = leerEntero(sc, "ID del caballero a borrar: ");
                        boolean ok = dao.eliminarCaballero(id);
                        System.out.println(ok ? "Caballero eliminado." : "No se encontró ese ID.");
                    }

                    case "5" -> {
                        int idGanador = leerEntero(sc, "ID ganador: ");
                        int idPerdedor = leerEntero(sc, "ID perdedor: ");
                        System.out.print("Escenario (ID, nombre o archivo, o vacío): ");
                        String escenario = sc.nextLine().trim();
                        String refEscenario = escenario.isEmpty() ? null : escenario;

                        boolean ok = dao.registrarCombateTransaccional(idGanador, idPerdedor, refEscenario);
                        System.out.println(ok
                                ? "Transacción confirmada (COMMIT)."
                                : "Transacción revertida (ROLLBACK).");
                    }

                    case "6" -> {
                        System.out.print("¿Seguro que quieres poner victorias y derrotas a 0? (s/n): ");
                        String confirmacion = sc.nextLine().trim().toLowerCase();

                        if (!confirmacion.equals("s") && !confirmacion.equals("si")) {
                            System.out.println("Reseteo cancelado.");
                            break;
                        }

                        System.out.print("¿Borrar también el historial de la tabla combate? (s/n): ");
                        String respHistorial = sc.nextLine().trim().toLowerCase();
                        boolean borrarHistorial = respHistorial.equals("s") || respHistorial.equals("si");

                        boolean ok = dao.resetearEstadisticas(borrarHistorial);
                        System.out.println(ok
                                ? "Estadísticas reseteadas a 0 (COMMIT)."
                                : "Error al resetear estadísticas (ROLLBACK).");
                    }

                    case "7" -> {
                        int id = leerEntero(sc, "ID del caballero: ");
                        System.out.print("Nombre de la armadura: ");
                        String nombreArmadura = sc.nextLine().trim();
                        System.out.print("Material (Bronce/Plata/Oro): ");
                        String material = sc.nextLine().trim();
                        int defensa = leerEntero(sc, "Defensa: ");

                        boolean ok = dao.asignarArmadura(id, nombreArmadura, material, defensa);
                        System.out.println(ok ? "Armadura asignada." : "No existe ese caballero o ya tiene armadura.");
                    }

                    case "8" -> {
                        int id = leerEntero(sc, "ID del caballero: ");
                        List<String> historial = consultas.historialDeCaballero(id);
                        if (historial.isEmpty()) {
                            System.out.println("Ese caballero no tiene combates registrados.");
                        } else {
                            historial.forEach(System.out::println);
                        }
                    }

                    case "9" -> {
                        int limite = leerEntero(sc, "¿Cuántos puestos mostrar? ");
                        consultas.rankingPorVictoriasEnHistorial(limite).forEach(System.out::println);
                    }

                    case "10" -> {
                        System.out.print("Rango (Bronce/Plata/Oro): ");
                        String rango = sc.nextLine().trim();
                        List<String> lista = consultas.caballerosConArmaduraPorRango(rango);
                        if (lista.isEmpty()) {
                            System.out.println("No hay caballeros con armadura en ese rango.");
                        } else {
                            lista.forEach(System.out::println);
                        }
                    }

                    case "0" -> salir = true;
                    default -> System.out.println("Opción no válida.");
                }
            }
        } catch (PersistenceException e) {
            e.printStackTrace();
        }
    }

    private static int leerEntero(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = sc.nextLine().trim();
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número entero válido.");
            }
        }
    }
}