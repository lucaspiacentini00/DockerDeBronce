package logica;

import modelo.Caballero;
import modelo.Escenario;
import modelo.GestorPartida;

import java.util.List;
import java.util.Random;

public class ConfiguracionCombate {

    private final Caballero combatiente1;
    private final Caballero combatiente2;
    private final String codigoEscenario;
    private final boolean automatico;

    public ConfiguracionCombate(Caballero combatiente1, Caballero combatiente2, String codigoEscenario, boolean automatico) {
        this.combatiente1 = combatiente1;
        this.combatiente2 = combatiente2;
        this.codigoEscenario = normalizarCodigoEscenario(codigoEscenario);
        this.automatico = automatico;
    }

    public Caballero getCombatiente1() {
        return combatiente1;
    }

    public Caballero getCombatiente2() {
        return combatiente2;
    }

    public String getCodigoEscenario() {
        return codigoEscenario;
    }

    public boolean isAutomatico() {
        return automatico;
    }

    // --- MODO EXHIBICIÓN (ELECCIÓN MANUAL O POR DEFECTO) ---
    public static ConfiguracionCombate crearExhibicion(Caballero jugador, Caballero rival, Escenario escenario) {
        if (jugador == null || rival == null) {
            return null;
        }
        String codigo = (escenario != null && escenario.getArchivoImagen() != null && !escenario.getArchivoImagen().isBlank())
                ? escenario.getArchivoImagen()
                : obtenerEscenarioPorDefecto();
        return new ConfiguracionCombate(jugador, rival, codigo, false);
    }

    public static Caballero[] obtenerSeleccionPorDefecto() {
        List<Caballero> catalogo = GestorPartida.getListaCaballeros();
        if (catalogo == null || catalogo.isEmpty()) {
            return null;
        }
        Caballero jugador = catalogo.get(0);
        Caballero rival = catalogo.size() > 1 ? catalogo.get(1) : catalogo.get(0);
        return new Caballero[]{jugador, rival};
    }

    // --- MODO AUTOMÁTICO (MODO NORMAL AUTOMATIZADO) ---
    public static ConfiguracionCombate generarAutomatico() {
        List<Caballero> catalogo = GestorPartida.getListaCaballeros();
        if (catalogo == null || catalogo.size() < 2) {
            return null;
        }

        Random random = new Random();

        Caballero c1 = catalogo.get(random.nextInt(catalogo.size()));
        Caballero c2;
        do {
            c2 = catalogo.get(random.nextInt(catalogo.size()));
        } while (c2.getId() == c1.getId());

        String codigoEscenario = obtenerEscenarioAleatorio(random);
        return new ConfiguracionCombate(c1, c2, codigoEscenario, true);
    }

    private static String obtenerEscenarioAleatorio(Random random) {
        List<Escenario> escenarios = GestorPartida.getListaEscenarios();
        if (escenarios != null && !escenarios.isEmpty()) {
            Escenario esc = escenarios.get(random.nextInt(escenarios.size()));
            if (esc != null && esc.getArchivoImagen() != null && !esc.getArchivoImagen().isBlank()) {
                return normalizarCodigoEscenario(esc.getArchivoImagen());
            }
        }
        String[] respaldos = {"17", "18", "19", "20", "21", "22"};
        return respaldos[random.nextInt(respaldos.length)];
    }

    private static String obtenerEscenarioPorDefecto() {
        List<Escenario> escenarios = GestorPartida.getListaEscenarios();
        if (escenarios != null && !escenarios.isEmpty()
                && escenarios.get(0).getArchivoImagen() != null
                && !escenarios.get(0).getArchivoImagen().isBlank()) {
            return normalizarCodigoEscenario(escenarios.get(0).getArchivoImagen());
        }
        return "17";
    }

    public static String normalizarCodigoEscenario(String escenario) {
        if (escenario == null || escenario.isBlank()) {
            return "17";
        }
        return escenario
                .replace(".jpg", "")
                .replace(".jpeg", "")
                .replace(".png", "")
                .trim();
    }
}