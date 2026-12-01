package utez.edu.mx.sagp.dao.resumen;

import utez.edu.mx.sagp.model.admin.Solicitud;
import utez.edu.mx.sagp.utils.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardDao {

    public Map<String, Integer> obtenerMetricas() {
        Map<String, Integer> metricas = new LinkedHashMap<>();
        metricas.put("enProceso", 0);
        metricas.put("pendientes", 0);
        metricas.put("totalPeritos", 0);
        metricas.put("peritosActivos", 0);
        metricas.put("peritosInactivos", 0);

        String sqlSolicitudes =
                "SELECT " +
                        "  NVL(SUM(CASE WHEN UPPER(ESTADO) = 'EN PROCESO' THEN 1 ELSE 0 END), 0) AS EN_PROCESO, " +
                        "  NVL(SUM(CASE WHEN UPPER(ESTADO) = 'PENDIENTE' THEN 1 ELSE 0 END), 0) AS PENDIENTES " +
                        "FROM SOLICITUDES";

        String sqlPeritos =
                "SELECT " +
                        "  COUNT(*) AS TOTAL, " +
                        "  NVL(SUM(CASE WHEN u.ACTIVO = 1 AND p.FECHA_BAJA IS NULL THEN 1 ELSE 0 END), 0) AS ACTIVOS, " +
                        "  NVL(SUM(CASE WHEN u.ACTIVO = 0 OR p.FECHA_BAJA IS NOT NULL THEN 1 ELSE 0 END), 0) AS INACTIVOS " +
                        "FROM PERITOS p " +
                        "INNER JOIN USUARIOS u ON u.ID_USUARIO = p.ID_USUARIO";

        try (Connection conn = ConexionDB.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlSolicitudes);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    metricas.put("enProceso", rs.getInt("EN_PROCESO"));
                    metricas.put("pendientes", rs.getInt("PENDIENTES"));
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlPeritos);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    metricas.put("totalPeritos", rs.getInt("TOTAL"));
                    metricas.put("peritosActivos", rs.getInt("ACTIVOS"));
                    metricas.put("peritosInactivos", rs.getInt("INACTIVOS"));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al consultar métricas del panel de administración.", e);
        }

        return metricas;
    }

    public List<Solicitud> listarSolicitudesRecientes(int limite) {
        List<Solicitud> lista = new ArrayList<>();

        String sql =
                "SELECT s.ID_SOLICITUD, s.FOLIO, s.JUZGADO_ORIGEN, s.NUMERO_EXPEDIENTE, " +
                        "       NVL(m.NOMBRE, 'Sin municipio') AS MUNICIPIO_NOMBRE, " +
                        "       (NVL(mat.NOMBRE, 'Sin materia') || ' / ' || NVL(esp.NOMBRE, 'Sin especialidad')) AS MATERIA_ESPECIALIDAD, " +
                        "       s.ESTADO " +
                        "FROM SOLICITUDES s " +
                        "LEFT JOIN MUNICIPIOS m ON s.ID_MUNICIPIO = m.ID_MUNICIPIO " +
                        "LEFT JOIN ESPECIALIDADES esp ON s.ID_ESPECIALIDAD = esp.ID_ESPECIALIDAD " +
                        "LEFT JOIN MATERIAS mat ON esp.ID_MATERIA = mat.ID_MATERIA " +
                        "ORDER BY CASE WHEN UPPER(s.ESTADO) = 'PENDIENTE' THEN 1 " +
                        "              WHEN UPPER(s.ESTADO) = 'EN PROCESO' THEN 2 " +
                        "              ELSE 3 END, " +
                        "         s.FECHA_REGISTRO DESC " +
                        "FETCH FIRST ? ROWS ONLY";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limite);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Solicitud s = new Solicitud();
                    s.setIdSolicitud(rs.getInt("ID_SOLICITUD"));
                    s.setFolio(rs.getString("FOLIO"));
                    s.setJuzgadoOrigen(rs.getString("JUZGADO_ORIGEN"));
                    s.setNumeroExpediente(rs.getString("NUMERO_EXPEDIENTE"));
                    s.setMunicipioNombre(rs.getString("MUNICIPIO_NOMBRE"));
                    s.setMateriaEspecialidad(rs.getString("MATERIA_ESPECIALIDAD"));
                    s.setEstado(rs.getString("ESTADO"));
                    lista.add(s);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al consultar solicitudes recientes del panel.", e);
        }

        return lista;
    }
}