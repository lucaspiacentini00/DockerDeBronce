package dao;

import conexion.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SantuarioDAO {

    // ===============================================================
    //                              CREATE
    // ===============================================================
    public int insertarCaballero(String nombre, String constelacion, String rango,
                                 int hp, int ptsAtaque, String tecnicaEspecial,
                                 int ptsEspecial, String nombreAtaque) throws SQLException {
        String sql = "INSERT INTO caballero (nombre, constelacion, rango, hp, pts_ataque, " +
                "tecnica_especial, pts_especial, nombre_ataque) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nombre);
            ps.setString(2, constelacion);
            ps.setString(3, rango);
            ps.setInt(4, hp);
            ps.setInt(5, ptsAtaque);
            ps.setString(6, tecnicaEspecial);
            ps.setInt(7, ptsEspecial);
            ps.setString(8, nombreAtaque);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    // ===============================================================
    // READ (protegido contra SQL Injection con '?')
    // ===============================================================
    public List<String> buscarCaballerosPorNombre(String filtroNombre) throws SQLException {
        String sql = "SELECT id, nombre, constelacion, rango, hp, pts_ataque, victorias, derrotas " +
                "FROM caballero WHERE nombre LIKE ? ORDER BY id";
        List<String> resultados = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + filtroNombre + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(String.format("#%d %s (%s) - HP:%d ATK:%d [V:%d / D:%d]",
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("constelacion"),
                            rs.getInt("hp"),
                            rs.getInt("pts_ataque"),
                            rs.getInt("victorias"),
                            rs.getInt("derrotas")));
                }
            }
        }
        return resultados;
    }

    // ===============================================================
    //                          UPDATE
    // ===============================================================
    public boolean actualizarEstadisticasBase(int idCaballero, int nuevoHp, int nuevoAtaque) throws SQLException {
        String sql = "UPDATE caballero SET hp = ?, pts_ataque = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, nuevoHp);
            ps.setInt(2, nuevoAtaque);
            ps.setInt(3, idCaballero);
            return ps.executeUpdate() > 0;
        }
    }

    // ===============================================================
//                              DELETE
    // ===============================================================
    public boolean eliminarCaballero(int idCaballero) throws SQLException {
        String sql = "DELETE FROM caballero WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idCaballero);
            return ps.executeUpdate() > 0;
        }
    }

    // ===============================================================
    // RESOLVER ESCENARIO SIN FALLOS DE COINCIDENCIA
    // ===============================================================
    public Integer resolverIdEscenario(Connection conexion, String referenciaEscenario) throws SQLException {
        if (referenciaEscenario == null || referenciaEscenario.isBlank()) {
            return null;
        }

        String limpia = referenciaEscenario.trim();

        // 1. Intento directo por ID numérico (ej. "17")
        try {
            int idCandidato = Integer.parseInt(limpia);
            String sqlPorId = "SELECT id FROM escenarios WHERE id = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sqlPorId)) {
                ps.setInt(1, idCandidato);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("id");
                    }
                }
            }
        } catch (NumberFormatException ignored) {
            // No es un número entero; probamos por nombre o archivo_imagen
        }

        // 2. Intento por nombre o archivo_imagen (ej. "Torneo Galáctico" o "17.jpg")
        String sqlPorTexto = "SELECT id FROM escenarios WHERE nombre = ? OR archivo_imagen = ? LIMIT 1";
        try (PreparedStatement ps = conexion.prepareStatement(sqlPorTexto)) {
            ps.setString(1, limpia);
            ps.setString(2, limpia);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }

        // 3. Si venía con extensión o sin ella (ej. "17.jpg" vs "17")
        if (limpia.contains(".")) {
            String sinExtension = limpia.substring(0, limpia.lastIndexOf('.'));
            try {
                int idSinExt = Integer.parseInt(sinExtension);
                String sqlPorId = "SELECT id FROM escenarios WHERE id = ?";
                try (PreparedStatement ps = conexion.prepareStatement(sqlPorId)) {
                    ps.setInt(1, idSinExt);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            return rs.getInt("id");
                        }
                    }
                }
            } catch (NumberFormatException ignored) {
            }
        }

        return null;
    }

    // ===============================================================
    // TRANSACCIÓN: registrar combate + actualizar victorias/derrotas
    // ===============================================================
    public boolean registrarCombateTransaccional(int idGanador, int idPerdedor, String referenciaEscenario) {
        String sqlInsertCombate = "INSERT INTO combate (id_ganador, id_perdedor, id_escenario) VALUES (?, ?, ?)";
        String sqlSumarVictoria = "UPDATE caballero SET victorias = victorias + 1 WHERE id = ?";
        String sqlSumarDerrota = "UPDATE caballero SET derrotas = derrotas + 1 WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar()) {
            boolean autoCommitOriginal = conexion.getAutoCommit();
            conexion.setAutoCommit(false);

            try {
                Integer idEscenario = resolverIdEscenario(conexion, referenciaEscenario);

                try (PreparedStatement psCombate = conexion.prepareStatement(sqlInsertCombate);
                     PreparedStatement psVictoria = conexion.prepareStatement(sqlSumarVictoria);
                     PreparedStatement psDerrota = conexion.prepareStatement(sqlSumarDerrota)) {

                    psCombate.setInt(1, idGanador);
                    psCombate.setInt(2, idPerdedor);
                    if (idEscenario != null) {
                        psCombate.setInt(3, idEscenario);
                    } else {
                        psCombate.setNull(3, Types.INTEGER);
                    }
                    psCombate.executeUpdate();

                    psVictoria.setInt(1, idGanador);
                    if (psVictoria.executeUpdate() == 0) {
                        throw new SQLException("No existe el caballero ganador con ID " + idGanador);
                    }

                    psDerrota.setInt(1, idPerdedor);
                    if (psDerrota.executeUpdate() == 0) {
                        throw new SQLException("No existe el caballero perdedor con ID " + idPerdedor);
                    }

                    conexion.commit();
                    return true;

                } catch (SQLException ex) {
                    try {
                        conexion.rollback();
                    } catch (SQLException rbEx) {
                        rbEx.printStackTrace();
                    }
                    ex.printStackTrace();
                    return false;

                } finally {
                    try {
                        conexion.setAutoCommit(autoCommitOriginal);
                    } catch (SQLException acEx) {
                        acEx.printStackTrace();
                    }
                }

            } catch (SQLException resolverEx) {
                try {
                    conexion.rollback();
                } catch (SQLException rbEx) {
                    rbEx.printStackTrace();
                }
                resolverEx.printStackTrace();
                return false;
            }

        } catch (SQLException connEx) {
            connEx.printStackTrace();
            return false;
        }
    }

    // ===============================================================
    // TRANSACCIÓN: resetear victorias y derrotas a 0
    // ===============================================================
    public boolean resetearEstadisticas(boolean borrarHistorialCombates) {
        String sqlResetCaballeros = "UPDATE caballero SET victorias = 0, derrotas = 0";
        String sqlBorrarCombates = "DELETE FROM combate";

        try (Connection conexion = ConexionBD.conectar()) {
            boolean autoCommitOriginal = conexion.getAutoCommit();
            conexion.setAutoCommit(false);

            try (PreparedStatement psCaballeros = conexion.prepareStatement(sqlResetCaballeros)) {
                psCaballeros.executeUpdate();

                if (borrarHistorialCombates) {
                    try (PreparedStatement psCombates = conexion.prepareStatement(sqlBorrarCombates)) {
                        psCombates.executeUpdate();
                    }
                }

                conexion.commit();
                return true;

            } catch (SQLException ex) {
                try {
                    conexion.rollback();
                } catch (SQLException rbEx) {
                    rbEx.printStackTrace();
                }
                ex.printStackTrace();
                return false;

            } finally {
                try {
                    conexion.setAutoCommit(autoCommitOriginal);
                } catch (SQLException acEx) {
                    acEx.printStackTrace();
                }
            }

        } catch (SQLException connEx) {
            connEx.printStackTrace();
            return false;
        }
    }
}