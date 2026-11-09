import logica.CombateAuto;
import logica.ModoAuto;
import logica.ModoExhibicion;
import modelo.Caballero;
import modelo.GestorPartida;
import vista.MainMenu;

import javax.swing.*;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("===== SAINT SEIYA DOCKER FIGHT =====");
        System.out.println("Conectando con la base de datos y cargando memoria...\n");

        // 1. Cargamos los datos en memoria una sola vez al arrancar
        GestorPartida.inicializarJuego();
        // Lanzamos la interfaz gráfica principal en el hilo de Swing
        SwingUtilities.invokeLater(() -> {
            MainMenu menu = new MainMenu();
            menu.setVisible(true);
        });

        List<Caballero> catalogo = GestorPartida.getListaCaballeros();

        if (catalogo == null || catalogo.isEmpty()) {
            System.out.println("No se pudieron cargar los caballeros. Revisa la conexión con Docker.");
            return;
        }

        System.out.println("¡" + catalogo.size() + " caballeros cargados con éxito en memoria!\n");

        Scanner scanner = new Scanner(System.in);
        int opcion;

        // 2. Bucle principal del Menú
        do {
            System.out.println("\n=================================");
            System.out.println("      MENÚ PRINCIPAL - SANCTUARY");
            System.out.println("=================================");
            System.out.println("1. Modo Aleatorio Automático (Simulación)");
            System.out.println("2. Modo Exhibición");
            System.out.println("3. Modo 12 Templos (Próximamente)");
            System.out.println("0. Salir");
            System.out.print("Elige una opción: ");

            opcion = scanner.nextInt();

            switch (opcion) {
                case 1:
                    System.out.println("\n[Iniciando Modo Automático...]");
                    // Seleccionamos dos combatientes al azar para la prueba automática
                    java.util.Random rand = new java.util.Random();
                    Caballero c1 = catalogo.get(rand.nextInt(catalogo.size()));
                    Caballero c2;
                    do {
                        c2 = catalogo.get(rand.nextInt(catalogo.size()));
                    } while (c2.getId() == c1.getId());

                    String[] escenarios = {
                            "Santuario - Escalinata de las Doce Casas",
                            "Coliseo de la Fundación Graude",
                            "Sala del Patriarca",
                            "Estatua de Atenea"
                    };
                    String escenarioElegido = escenarios[rand.nextInt(escenarios.length)];

                    // Lanzamos el combate automático
                    CombateAuto.simularPelea(c1, c2, escenarioElegido);
                    break;

                case 2:
                    ModoExhibicion.iniciarExhibicion(scanner);
                    break;

                case 3:
                    System.out.println("\n[El camino a las 12 Casas aún está cerrado...]");
                    break;

                case 0:
                    System.out.println("\n¡Gracias por jugar! Saliendo del Santuario...");
                    break;

                default:
                    System.out.println("\nOpción no válida. Elige un número del 0 al 3.");
            }

        } while (opcion != 0);

        scanner.close();
    }
}