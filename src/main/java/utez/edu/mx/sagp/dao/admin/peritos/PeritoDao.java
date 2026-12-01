
package utez.edu.mx.sagp.dao.admin.peritos;

import utez.edu.mx.sagp.utils.ConexionDB;
import utez.edu.mx.sagp.model.peritos.EspecialidadPerito;
import utez.edu.mx.sagp.model.peritos.Perito;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PeritoDao {

    private static final String SQL_BASE =
            "SELECT " +
                    "p.ID_PERITO, " +
                    "p.ID_ESPECIALIDAD AS ID_ESPECIALIDAD_PRINCIPAL, " +
                    "p.ID_MUNICIPIO, " +
                    "p.NUMERO_CEDULA, " +
                    "p.DISPONIBLE, " +
                    "p.CARGA_ACTIVA, " +
                    "p.NOMBRE, " +
                    "p.APELLIDOS, " +
                    "p.TELEFONO, " +
                    "p.FECHA_BAJA, " +
                    "u.CORREO, " +
                    "u.ACTIVO, " +
                    "NVL(pe.ID_ESPECIALIDAD, p.ID_ESPECIALIDAD) AS ID_ESPECIALIDAD_REL, " +
                    "e.ID_MATERIA, " +
                    "e.NOMBRE AS NOMBRE_ESPECIALIDAD, " +
                    "m.NOMBRE AS NOMBRE_MATERIA, " +
                    "NVL(pe.ES_PRINCIPAL, " +
                    "CASE WHEN e.ID_ESPECIALIDAD = p.ID_ESPECIALIDAD THEN 1 ELSE 0 END) AS ES_PRINCIPAL " +
                    "FROM PERITOS p " +
                    "INNER JOIN USUARIOS u ON u.ID_USUARIO = p.ID_USUARIO " +
                    "LEFT JOIN PERITO_ESPECIALIDADES pe ON pe.ID_PERITO = p.ID_PERITO " +
                    "LEFT JOIN ESPECIALIDADES e ON e.ID_ESPECIALIDAD = " +
                    "NVL(pe.ID_ESPECIALIDAD, p.ID_ESPECIALIDAD) " +
                    "LEFT JOIN MATERIAS m ON m.ID_MATERIA = e.ID_MATERIA ";

    // =====================================================
    // LISTAR TODOS LOS PERITOS
    // =====================================================

    public List<Perito> findAll() {

        String sql = SQL_BASE + " ORDER BY p.ID_PERITO";

        return consultar(sql, null, false);
    }

    // =====================================================
    // BUSCAR PERITO POR ID
    // =====================================================

    public Optional<Perito> findById(String id) {

        if (!esIdValido(id)) {
            return Optional.empty();
        }

        String sql = SQL_BASE +
                " WHERE p.ID_PERITO = ? " +
                " ORDER BY p.ID_PERITO";

        List<Perito> resultado = consultar(sql, id, true);

        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(resultado.get(0));
    }

    // =====================================================
    // BUSCAR POR NOMBRE, CORREO O ESPECIALIDAD
    // =====================================================

    public List<Perito> findByName(String busqueda) {

        if (busqueda == null || busqueda.trim().isEmpty()) {
            return findAll();
        }

        String sql = SQL_BASE +
                " WHERE (" +
                "LOWER(NVL(p.NOMBRE, ' ')) LIKE ? OR " +
                "LOWER(NVL(p.APELLIDOS, ' ')) LIKE ? OR " +
                "LOWER(NVL(u.CORREO, ' ')) LIKE ? OR " +
                "LOWER(NVL(e.NOMBRE, ' ')) LIKE ? OR " +
                "LOWER(NVL(m.NOMBRE, ' ')) LIKE ?" +
                ") ORDER BY p.ID_PERITO";

        return consultar(sql, busqueda.trim(), false);
    }

    // =====================================================
    // MÉTODO GENERAL PARA CONSULTAR PERITOS
    // =====================================================

    private List<Perito> consultar(
            String sql,
            String filtro,
            boolean buscarPorId
    ) {

        Map<String, Perito> resultado = new LinkedHashMap<>();

        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            if (filtro != null) {

                if (buscarPorId) {

                    ps.setLong(1, Long.parseLong(filtro));

                } else {

                    String valor = "%" + filtro.toLowerCase() + "%";

                    for (int i = 1; i <= 5; i++) {
                        ps.setString(i, valor);
                    }
                }
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String id = rs.getString("ID_PERITO");

                    Perito perito = resultado.get(id);

                    if (perito == null) {

                        perito = new Perito();

                        perito.setIdPerito(id);
                        perito.setNombre(rs.getString("NOMBRE"));
                        perito.setApellidos(rs.getString("APELLIDOS"));
                        perito.setCorreo(rs.getString("CORREO"));
                        perito.setTelefono(rs.getString("TELEFONO"));

                        perito.setNumeroCedula(
                                rs.getString("NUMERO_CEDULA")
                        );

                        perito.setIdMunicipio(
                                rs.getString("ID_MUNICIPIO")
                        );

                        perito.setIdEspecialidad(
                                rs.getString("ID_ESPECIALIDAD_PRINCIPAL")
                        );

                        perito.setActivo(rs.getInt("ACTIVO") == 1);

                        perito.setDisponible(
                                rs.getInt("DISPONIBLE") == 1
                        );

                        perito.setCargaActiva(
                                rs.getInt("CARGA_ACTIVA")
                        );

                        Timestamp fechaBaja =
                                rs.getTimestamp("FECHA_BAJA");

                        if (fechaBaja != null) {
                            perito.setFechaBaja(
                                    fechaBaja.toLocalDateTime().toLocalDate()
                            );
                        }

                        resultado.put(id, perito);
                    }

                    // Agregar especialidades del perito.
                    String idEspecialidad =
                            rs.getString("ID_ESPECIALIDAD_REL");

                    if (idEspecialidad != null
                            && !yaExisteEspecialidad(
                            perito, idEspecialidad
                    )) {

                        EspecialidadPerito especialidad =
                                new EspecialidadPerito();

                        especialidad.setIdEspecialidad(idEspecialidad);

                        especialidad.setIdMateria(
                                rs.getString("ID_MATERIA")
                        );

                        especialidad.setMateria(
                                rs.getString("NOMBRE_MATERIA")
                        );

                        especialidad.setEspecialidad(
                                rs.getString("NOMBRE_ESPECIALIDAD")
                        );

                        // CORREGIDO: coincide con EspecialidadPerito.java
                        especialidad.setEsPrincipal(
                                rs.getInt("ES_PRINCIPAL") == 1
                        );

                        perito.getEspecialidades().add(especialidad);
                    }
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al consultar los peritos en Oracle.", e
            );
        }

        return new ArrayList<>(resultado.values());
    }

    // =====================================================
    // CONSULTAR CATÁLOGO DE MATERIAS
    // =====================================================

    public List<Map<String, Object>> findMaterias() {

        String sql =
                "SELECT ID_MATERIA, NOMBRE " +
                        "FROM MATERIAS " +
                        "ORDER BY NOMBRE";

        List<Map<String, Object>> materias = new ArrayList<>();

        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> materia = new LinkedHashMap<>();

                materia.put(
                        "idMateria",
                        rs.getString("ID_MATERIA")
                );

                materia.put(
                        "nombre",
                        rs.getString("NOMBRE")
                );

                materias.add(materia);
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al consultar las materias.", e
            );
        }

        return materias;
    }

    // =====================================================
    // CONSULTAR CATÁLOGO DE ESPECIALIDADES
    // =====================================================

    public List<Map<String, Object>> findEspecialidades() {

        String sql =
                "SELECT ID_ESPECIALIDAD, ID_MATERIA, NOMBRE " +
                        "FROM ESPECIALIDADES " +
                        "ORDER BY NOMBRE";

        List<Map<String, Object>> especialidades =
                new ArrayList<>();

        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> especialidad =
                        new LinkedHashMap<>();

                especialidad.put(
                        "idEspecialidad",
                        rs.getString("ID_ESPECIALIDAD")
                );

                especialidad.put(
                        "idMateria",
                        rs.getString("ID_MATERIA")
                );

                especialidad.put(
                        "nombre",
                        rs.getString("NOMBRE")
                );

                especialidades.add(especialidad);
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al consultar las especialidades.", e
            );
        }

        return especialidades;
    }

    // =====================================================
    // CONSULTAR CATÁLOGO DE MUNICIPIOS
    // =====================================================

    public List<Map<String, Object>> findMunicipios() {

        String sql =
                "SELECT ID_MUNICIPIO, NOMBRE " +
                        "FROM MUNICIPIOS " +
                        "ORDER BY NOMBRE";

        List<Map<String, Object>> municipios = new ArrayList<>();

        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> municipio = new LinkedHashMap<>();

                municipio.put(
                        "idMunicipio",
                        rs.getString("ID_MUNICIPIO")
                );

                municipio.put(
                        "nombre",
                        rs.getString("NOMBRE")
                );

                municipios.add(municipio);
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al consultar los municipios.", e
            );
        }

        return municipios;
    }

    // =====================================================
    // REGISTRAR UN PERITO
    // =====================================================

    public boolean save(Perito perito) {

        if (perito == null) {
            return false;
        }

        String idPrincipal = obtenerIdPrincipal(perito);

        if (!esIdValido(perito.getIdMunicipio())
                || !esIdValido(idPrincipal)
                || perito.getNumeroCedula() == null
                || perito.getNumeroCedula().trim().isEmpty()
                || perito.getNombre() == null
                || perito.getApellidos() == null
                || perito.getCorreo() == null) {

            return false;
        }

        String sql =
                "INSERT INTO PERITOS (" +
                        "ID_USUARIO, ID_ESPECIALIDAD, ID_MUNICIPIO, " +
                        "NUMERO_CEDULA, DISPONIBLE, CARGA_ACTIVA, " +
                        "NOMBRE, APELLIDOS, TELEFONO, FECHA_BAJA" +
                        ") VALUES (?, ?, ?, ?, ?, 0, ?, ?, ?, NULL)";

        try (Connection conexion = ConexionDB.getConnection()) {

            boolean autoCommit = conexion.getAutoCommit();
            conexion.setAutoCommit(false);

            try {

                Long idUsuario = buscarUsuarioPerito(
                        conexion,
                        perito.getCorreo()
                );

                if (idUsuario == null) {
                    conexion.rollback();
                    return false;
                }

                try (PreparedStatement ps =
                             conexion.prepareStatement(sql)) {

                    ps.setLong(1, idUsuario);
                    ps.setLong(2, Long.parseLong(idPrincipal));
                    ps.setLong(3, Long.parseLong(perito.getIdMunicipio()));
                    ps.setString(4, perito.getNumeroCedula().trim());
                    ps.setInt(5, perito.isDisponible() ? 1 : 0);
                    ps.setString(6, perito.getNombre().trim());
                    ps.setString(7, perito.getApellidos().trim());

                    if (perito.getTelefono() == null
                            || perito.getTelefono().trim().isEmpty()) {

                        ps.setNull(8, Types.VARCHAR);

                    } else {

                        ps.setString(8, perito.getTelefono().trim());
                    }

                    ps.executeUpdate();
                }

                String idGenerado = buscarIdPeritoPorUsuario(
                        conexion, idUsuario
                );

                if (idGenerado == null) {
                    conexion.rollback();
                    return false;
                }

                perito.setIdPerito(idGenerado);

                insertarEspecialidades(conexion, perito);

                conexion.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;

            } finally {

                conexion.setAutoCommit(autoCommit);
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al registrar el perito en Oracle.", e
            );
        }
    }

    // =====================================================
    // ACTUALIZAR INFORMACIÓN DEL PERITO
    // =====================================================

    public boolean update(Perito perito) {

        if (perito == null || !esIdValido(perito.getIdPerito())) {
            return false;
        }

        String idPrincipal = obtenerIdPrincipal(perito);

        if (!esIdValido(idPrincipal)
                || !esIdValido(perito.getIdMunicipio())) {
            return false;
        }

        String sqlPerito =
                "UPDATE PERITOS SET " +
                        "NOMBRE = ?, " +
                        "APELLIDOS = ?, " +
                        "TELEFONO = ?, " +
                        "NUMERO_CEDULA = ?, " +
                        "ID_MUNICIPIO = ?, " +
                        "ID_ESPECIALIDAD = ? " +
                        "WHERE ID_PERITO = ?";

        String sqlUsuario =
                "UPDATE USUARIOS SET CORREO = ? " +
                        "WHERE ID_USUARIO = (" +
                        "SELECT ID_USUARIO FROM PERITOS WHERE ID_PERITO = ?" +
                        ")";

        try (Connection conexion = ConexionDB.getConnection()) {

            boolean autoCommit = conexion.getAutoCommit();
            conexion.setAutoCommit(false);

            try {

                try (PreparedStatement ps =
                             conexion.prepareStatement(sqlPerito)) {

                    ps.setString(1, perito.getNombre().trim());
                    ps.setString(2, perito.getApellidos().trim());

                    if (perito.getTelefono() == null
                            || perito.getTelefono().trim().isEmpty()) {

                        ps.setNull(3, Types.VARCHAR);

                    } else {

                        ps.setString(3, perito.getTelefono().trim());
                    }

                    ps.setString(4, perito.getNumeroCedula().trim());
                    ps.setLong(5, Long.parseLong(perito.getIdMunicipio()));
                    ps.setLong(6, Long.parseLong(idPrincipal));
                    ps.setLong(7, Long.parseLong(perito.getIdPerito()));

                    if (ps.executeUpdate() == 0) {
                        conexion.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                             conexion.prepareStatement(sqlUsuario)) {

                    ps.setString(1, perito.getCorreo().trim());
                    ps.setLong(2, Long.parseLong(perito.getIdPerito()));

                    if (ps.executeUpdate() == 0) {
                        conexion.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps = conexion.prepareStatement(
                        "DELETE FROM PERITO_ESPECIALIDADES WHERE ID_PERITO = ?"
                )) {

                    ps.setLong(1, Long.parseLong(perito.getIdPerito()));
                    ps.executeUpdate();
                }

                insertarEspecialidades(conexion, perito);

                conexion.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;

            } finally {

                conexion.setAutoCommit(autoCommit);
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al actualizar el perito en Oracle.", e
            );
        }
    }

    // =====================================================
    // ACTUALIZAR DISPONIBILIDAD
    // =====================================================

    public boolean updateStatus(String id, boolean disponible) {

        if (!esIdValido(id)) {
            return false;
        }

        String sql;

        if (disponible) {

            sql =
                    "UPDATE PERITOS p SET DISPONIBLE = 1 " +
                            "WHERE p.ID_PERITO = ? " +
                            "AND p.FECHA_BAJA IS NULL " +
                            "AND EXISTS (" +
                            "SELECT 1 FROM USUARIOS u " +
                            "WHERE u.ID_USUARIO = p.ID_USUARIO " +
                            "AND u.ACTIVO = 1" +
                            ")";

        } else {

            sql =
                    "UPDATE PERITOS SET DISPONIBLE = 0 " +
                            "WHERE ID_PERITO = ?";
        }

        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, Long.parseLong(id));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al actualizar la disponibilidad del perito.", e
            );
        }
    }

    // =====================================================
    // ACTUALIZAR ESTADO DE LA CUENTA
    // =====================================================

    public boolean updateAccountStatus(String id, boolean activo) {

        if (!esIdValido(id)) {
            return false;
        }

        try (Connection conexion = ConexionDB.getConnection()) {

            boolean autoCommit = conexion.getAutoCommit();
            conexion.setAutoCommit(false);

            try {

                String sqlUsuario =
                        "UPDATE USUARIOS SET ACTIVO = ? " +
                                "WHERE ID_USUARIO = (" +
                                "SELECT ID_USUARIO FROM PERITOS WHERE ID_PERITO = ?" +
                                ")";

                try (PreparedStatement ps =
                             conexion.prepareStatement(sqlUsuario)) {

                    ps.setInt(1, activo ? 1 : 0);
                    ps.setLong(2, Long.parseLong(id));

                    if (ps.executeUpdate() == 0) {
                        conexion.rollback();
                        return false;
                    }
                }

                String sqlPerito =
                        "UPDATE PERITOS SET " +
                                "DISPONIBLE = CASE WHEN ? = 0 THEN 0 ELSE DISPONIBLE END, " +
                                "FECHA_BAJA = CASE WHEN ? = 0 THEN SYSTIMESTAMP ELSE NULL END " +
                                "WHERE ID_PERITO = ?";

                try (PreparedStatement ps =
                             conexion.prepareStatement(sqlPerito)) {

                    ps.setInt(1, activo ? 1 : 0);
                    ps.setInt(2, activo ? 1 : 0);
                    ps.setLong(3, Long.parseLong(id));

                    ps.executeUpdate();
                }

                conexion.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;

            } finally {

                conexion.setAutoCommit(autoCommit);
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error al actualizar el estado de la cuenta.", e
            );
        }
    }

    // =====================================================
    // BUSCAR CUENTA EXISTENTE CON ROL PERITO
    // =====================================================

    private Long buscarUsuarioPerito(
            Connection conexion,
            String correo
    ) throws SQLException {

        String sql =
                "SELECT u.ID_USUARIO " +
                        "FROM USUARIOS u " +
                        "INNER JOIN ROLES r ON r.ID_ROL = u.ID_ROL " +
                        "LEFT JOIN PERITOS p ON p.ID_USUARIO = u.ID_USUARIO " +
                        "WHERE LOWER(u.CORREO) = LOWER(?) " +
                        "AND UPPER(r.NOMBRE) = 'PERITO' " +
                        "AND u.ACTIVO = 1 " +
                        "AND p.ID_PERITO IS NULL";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, correo.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getLong("ID_USUARIO");
                }
            }
        }

        return null;
    }

    // =====================================================
    // RECUPERAR ID DEL PERITO
    // =====================================================

    private String buscarIdPeritoPorUsuario(
            Connection conexion,
            Long idUsuario
    ) throws SQLException {

        String sql =
                "SELECT ID_PERITO FROM PERITOS WHERE ID_USUARIO = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("ID_PERITO");
                }
            }
        }

        return null;
    }

    // =====================================================
    // INSERTAR ESPECIALIDADES DEL PERITO
    // =====================================================

    private void insertarEspecialidades(
            Connection conexion,
            Perito perito
    ) throws SQLException {

        Map<String, Boolean> relaciones = new LinkedHashMap<>();

        String idPrincipal = obtenerIdPrincipal(perito);

        if (perito.getEspecialidades() != null) {

            for (EspecialidadPerito especialidad :
                    perito.getEspecialidades()) {

                if (especialidad == null
                        || !esIdValido(especialidad.getIdEspecialidad())) {
                    continue;
                }

                String id = especialidad.getIdEspecialidad();

                relaciones.put(
                        id,
                        id.equals(idPrincipal)
                );
            }
        }

        if (esIdValido(idPrincipal)) {
            relaciones.put(idPrincipal, true);
        }

        String sql =
                "INSERT INTO PERITO_ESPECIALIDADES " +
                        "(ID_PERITO, ID_ESPECIALIDAD, ES_PRINCIPAL) " +
                        "VALUES (?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            for (Map.Entry<String, Boolean> relacion :
                    relaciones.entrySet()) {

                ps.setLong(1, Long.parseLong(perito.getIdPerito()));
                ps.setLong(2, Long.parseLong(relacion.getKey()));
                ps.setInt(3, relacion.getValue() ? 1 : 0);

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    // =====================================================
    // OBTENER ESPECIALIDAD PRINCIPAL
    // =====================================================

    private String obtenerIdPrincipal(Perito perito) {

        if (perito.getEspecialidades() != null) {

            for (EspecialidadPerito especialidad :
                    perito.getEspecialidades()) {

                if (especialidad != null
                        && especialidad.isEsPrincipal()
                        && esIdValido(especialidad.getIdEspecialidad())) {

                    return especialidad.getIdEspecialidad();
                }
            }

            for (EspecialidadPerito especialidad :
                    perito.getEspecialidades()) {

                if (especialidad != null
                        && esIdValido(especialidad.getIdEspecialidad())) {

                    return especialidad.getIdEspecialidad();
                }
            }
        }

        return perito.getIdEspecialidad();
    }

    // =====================================================
    // EVITAR ESPECIALIDADES DUPLICADAS
    // =====================================================

    private boolean yaExisteEspecialidad(
            Perito perito,
            String idEspecialidad
    ) {

        for (EspecialidadPerito especialidad :
                perito.getEspecialidades()) {

            if (idEspecialidad.equals(
                    especialidad.getIdEspecialidad()
            )) {
                return true;
            }
        }

        return false;
    }

    // =====================================================
    // VALIDAR IDENTIFICADORES NUMÉRICOS DE ORACLE
    // =====================================================

    private boolean esIdValido(String id) {

        if (id == null || id.trim().isEmpty()) {
            return false;
        }

        try {
            return Long.parseLong(id.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
