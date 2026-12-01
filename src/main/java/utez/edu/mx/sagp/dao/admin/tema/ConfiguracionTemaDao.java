package utez.edu.mx.sagp.dao.admin.tema;

import utez.edu.mx.sagp.model.admin.tema.ConfiguracionTema;
import utez.edu.mx.sagp.utils.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class ConfiguracionTemaDao {

    public ConfiguracionTema obtenerTemaActual() {
        String sqlSelect = "SELECT ID_TEMA, NOMBRE_INSTITUCION, COLOR_PRIMARIO, COLOR_SECUNDARIO, " +
                "COLOR_ACENTO, COLOR_FONDO, RUTA_LOGO, RUTA_PORTADA, ID_ADMIN_ACTUALIZO, FECHA_ACTUALIZACION " +
                "FROM CONFIGURACION_TEMA ORDER BY ID_TEMA DESC FETCH FIRST 1 ROWS ONLY";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlSelect);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return mapearFila(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Si aún no hay ningún registro en la tabla, se inserta el predeterminado y se vuelve a leer
        insertarTemaPorDefecto();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlSelect);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return mapearFila(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Respaldo en memoria si falla la consulta
        ConfiguracionTema fallback = new ConfiguracionTema();
        fallback.setNombreInstitucion("Poder Judicial del Estado de Morelos · SAGP");
        fallback.setColorPrimario("#4A5D45");
        fallback.setColorSecundario("#3A4A33");
        fallback.setColorAcento("#B89758");
        fallback.setColorFondo("#F5F3EC");
        return fallback;
    }

    public boolean guardarOActualizarTema(ConfiguracionTema tema) {
        ConfiguracionTema existente = obtenerTemaActual();

        if (existente != null && existente.getIdTema() > 0) {
            String sqlUpdate = "UPDATE CONFIGURACION_TEMA SET " +
                    "COLOR_PRIMARIO = ?, " +
                    "COLOR_SECUNDARIO = ?, " +
                    "COLOR_ACENTO = ?, " +
                    "RUTA_LOGO = COALESCE(?, RUTA_LOGO), " +
                    "RUTA_PORTADA = COALESCE(?, RUTA_PORTADA), " +
                    "ID_ADMIN_ACTUALIZO = ?, " +
                    "FECHA_ACTUALIZACION = CURRENT_TIMESTAMP " +
                    "WHERE ID_TEMA = ?";

            try (Connection conn = ConexionDB.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {

                ps.setString(1, tema.getColorPrimario());
                ps.setString(2, tema.getColorSecundario() != null ? tema.getColorSecundario() : tema.getColorPrimario());
                ps.setString(3, tema.getColorAcento());

                if (tema.getRutaLogo() != null && !tema.getRutaLogo().isBlank()) {
                    ps.setString(4, tema.getRutaLogo());
                } else {
                    ps.setNull(4, Types.VARCHAR);
                }

                if (tema.getRutaPortada() != null && !tema.getRutaPortada().isBlank()) {
                    ps.setString(5, tema.getRutaPortada());
                } else {
                    ps.setNull(5, Types.VARCHAR);
                }

                if (tema.getIdAdminActualizo() != null) {
                    ps.setInt(6, tema.getIdAdminActualizo());
                } else {
                    ps.setNull(6, Types.INTEGER);
                }

                ps.setInt(7, existente.getIdTema());
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }

        String sqlInsert = "INSERT INTO CONFIGURACION_TEMA " +
                "(COLOR_PRIMARIO, COLOR_SECUNDARIO, COLOR_ACENTO, RUTA_LOGO, RUTA_PORTADA, ID_ADMIN_ACTUALIZO) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlInsert)) {

            ps.setString(1, tema.getColorPrimario());
            ps.setString(2, tema.getColorSecundario() != null ? tema.getColorSecundario() : tema.getColorPrimario());
            ps.setString(3, tema.getColorAcento());
            ps.setString(4, tema.getRutaLogo());
            ps.setString(5, tema.getRutaPortada());

            if (tema.getIdAdminActualizo() != null) {
                ps.setInt(6, tema.getIdAdminActualizo());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void insertarTemaPorDefecto() {
        String sql = "INSERT INTO CONFIGURACION_TEMA (COLOR_PRIMARIO, COLOR_SECUNDARIO, COLOR_ACENTO, COLOR_FONDO) " +
                "VALUES ('#4A5D45', '#3A4A33', '#B89758', '#F5F3EC')";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private ConfiguracionTema mapearFila(ResultSet rs) throws SQLException {
        ConfiguracionTema tema = new ConfiguracionTema();
        tema.setIdTema(rs.getInt("ID_TEMA"));
        tema.setNombreInstitucion(rs.getString("NOMBRE_INSTITUCION"));
        tema.setColorPrimario(rs.getString("COLOR_PRIMARIO"));
        tema.setColorSecundario(rs.getString("COLOR_SECUNDARIO"));
        tema.setColorAcento(rs.getString("COLOR_ACENTO"));
        tema.setColorFondo(rs.getString("COLOR_FONDO"));
        tema.setRutaLogo(rs.getString("RUTA_LOGO"));
        tema.setRutaPortada(rs.getString("RUTA_PORTADA"));
        int idAdmin = rs.getInt("ID_ADMIN_ACTUALIZO");
        if (!rs.wasNull()) {
            tema.setIdAdminActualizo(idAdmin);
        }
        tema.setFechaActualizacion(rs.getTimestamp("FECHA_ACTUALIZACION"));
        return tema;
    }
    public Integer obtenerIdAdminPorUsuario(int idUsuario) {
        String sql = "SELECT ID_ADMIN FROM ADMINISTRADORES WHERE ID_USUARIO = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("ID_ADMIN");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

}