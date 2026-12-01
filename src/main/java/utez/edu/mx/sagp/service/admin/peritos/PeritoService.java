package utez.edu.mx.sagp.service.admin.peritos;

import utez.edu.mx.sagp.dao.admin.peritos.PeritoDao;
import utez.edu.mx.sagp.model.peritos.EspecialidadPerito;
import utez.edu.mx.sagp.model.peritos.Perito;
import utez.edu.mx.sagp.model.peritos.EspecialidadPerito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class PeritoService {

    private final PeritoDao peritoDao;

    public PeritoService() {
        this.peritoDao = new PeritoDao();
    }

    // =====================================================
    // LISTAR PERITOS
    // =====================================================

    public List<Perito> obtenerTodos() {
        return peritoDao.findAll();
    }

    // =====================================================
    // BUSCAR PERITOS
    // =====================================================

    public List<Perito> buscarPorNombre(String busqueda) {

        if (busqueda == null || busqueda.trim().isEmpty()) {
            return obtenerTodos();
        }

        return peritoDao.findByName(busqueda.trim());
    }

    // =====================================================
    // CONSULTAR PERITO POR ID
    // =====================================================

    public Optional<Perito> obtenerPorId(String id) {

        if (!esIdValido(id)) {
            return Optional.empty();
        }

        return peritoDao.findById(id.trim());
    }

    // =====================================================
    // CARGAR CATÁLOGOS DE ORACLE
    // =====================================================

    public List<Map<String, Object>> obtenerMaterias() {
        return peritoDao.findMaterias();
    }

    public List<Map<String, Object>> obtenerEspecialidades() {
        return peritoDao.findEspecialidades();
    }

    public List<Map<String, Object>> obtenerMunicipios() {
        return peritoDao.findMunicipios();
    }

    // =====================================================
    // REGISTRAR PERITO
    // =====================================================

    public boolean registrar(Perito perito) {

        validarDatos(perito);

        if (correoExiste(perito.getCorreo(), null)) {
            throw new IllegalArgumentException(
                    "Ya existe un perito registrado con ese correo."
            );
        }

        if (cedulaExiste(perito.getNumeroCedula(), null)) {
            throw new IllegalArgumentException(
                    "La cédula profesional ya está registrada."
            );
        }

        boolean registrado = peritoDao.save(perito);

        if (!registrado) {
            throw new IllegalStateException(
                    "No se encontró una cuenta activa con rol PERITO "
                            + "asociada al correo indicado. Verifica la cuenta "
                            + "antes de registrar el perfil."
            );
        }

        return true;
    }

    // =====================================================
    // ACTUALIZAR PERITO
    // =====================================================

    public boolean actualizar(Perito perito) {

        validarDatos(perito);

        if (!esIdValido(perito.getIdPerito())) {
            throw new IllegalArgumentException(
                    "El identificador del perito no es válido."
            );
        }

        if (correoExiste(
                perito.getCorreo(),
                perito.getIdPerito()
        )) {
            throw new IllegalArgumentException(
                    "Ese correo ya pertenece a otro perito."
            );
        }

        if (cedulaExiste(
                perito.getNumeroCedula(),
                perito.getIdPerito()
        )) {
            throw new IllegalArgumentException(
                    "La cédula profesional ya pertenece a otro perito."
            );
        }

        return peritoDao.update(perito);
    }

    // =====================================================
    // CAMBIAR ESTADO DE LA CUENTA
    // =====================================================

    public boolean cambiarEstadoCuenta(
            String id,
            boolean activo
    ) {

        validarIdPerito(id);

        return peritoDao.updateAccountStatus(id, activo);
    }

    // =====================================================
    // CAMBIAR DISPONIBILIDAD
    // =====================================================

    public boolean cambiarDisponibilidad(
            String id,
            boolean disponible
    ) {

        validarIdPerito(id);

        Optional<Perito> perito = peritoDao.findById(id);

        if (perito.isEmpty()) {
            throw new IllegalArgumentException(
                    "No se encontró el perito seleccionado."
            );
        }

        if (!perito.get().isActivo() && disponible) {
            throw new IllegalArgumentException(
                    "No puedes habilitar la disponibilidad de una "
                            + "cuenta inactiva."
            );
        }

        return peritoDao.updateStatus(id, disponible);
    }

    // =====================================================
    // VALIDAR DATOS DEL PERITO
    // =====================================================

    private void validarDatos(Perito perito) {

        if (perito == null) {
            throw new IllegalArgumentException(
                    "No se recibieron los datos del perito."
            );
        }

        if (vacio(perito.getNombre())) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio."
            );
        }

        if (perito.getNombre().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 100 caracteres."
            );
        }

        if (vacio(perito.getApellidos())) {
            throw new IllegalArgumentException(
                    "Los apellidos son obligatorios."
            );
        }

        if (perito.getApellidos().trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Los apellidos no pueden superar los 150 caracteres."
            );
        }

        if (vacio(perito.getCorreo())
                || !perito.getCorreo().trim().matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        )) {
            throw new IllegalArgumentException(
                    "Ingresa un correo electrónico válido."
            );
        }

        if (vacio(perito.getNumeroCedula())
                || perito.getNumeroCedula().trim().length() > 40) {
            throw new IllegalArgumentException(
                    "La cédula profesional es obligatoria y debe "
                            + "tener máximo 40 caracteres."
            );
        }

        if (!vacio(perito.getTelefono())
                && !perito.getTelefono().trim().matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "El teléfono debe contener exactamente 10 dígitos."
            );
        }

        if (!esIdValido(perito.getIdMunicipio())) {
            throw new IllegalArgumentException(
                    "Selecciona un municipio válido."
            );
        }

        validarEspecialidades(perito.getEspecialidades());
    }

    // =====================================================
    // VALIDAR MATERIAS Y ESPECIALIDADES
    // =====================================================

    private void validarEspecialidades(
            List<EspecialidadPerito> especialidades
    ) {

        if (especialidades == null || especialidades.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debes agregar al menos una combinación "
                            + "de materia y especialidad."
            );
        }

        List<Map<String, Object>> catalogo =
                peritoDao.findEspecialidades();

        Map<String, String> materiaPorEspecialidad =
                new HashMap<>();

        for (Map<String, Object> elemento : catalogo) {

            materiaPorEspecialidad.put(
                    String.valueOf(elemento.get("idEspecialidad")),
                    String.valueOf(elemento.get("idMateria"))
            );
        }

        Set<String> combinaciones = new HashSet<>();

        for (EspecialidadPerito especialidad : especialidades) {

            if (especialidad == null
                    || !esIdValido(especialidad.getIdMateria())
                    || !esIdValido(especialidad.getIdEspecialidad())) {

                throw new IllegalArgumentException(
                        "Una de las materias o especialidades "
                                + "seleccionadas no es válida."
                );
            }

            String idMateria = especialidad.getIdMateria();
            String idEspecialidad = especialidad.getIdEspecialidad();

            String materiaRegistrada =
                    materiaPorEspecialidad.get(idEspecialidad);

            if (materiaRegistrada == null
                    || !materiaRegistrada.equals(idMateria)) {

                throw new IllegalArgumentException(
                        "La especialidad seleccionada no corresponde "
                                + "a la materia indicada."
                );
            }

            String combinacion = idMateria + "-" + idEspecialidad;

            if (!combinaciones.add(combinacion)) {
                throw new IllegalArgumentException(
                        "No puedes agregar dos veces la misma combinación."
                );
            }
        }
    }

    // =====================================================
    // COMPROBAR CORREO DUPLICADO
    // =====================================================

    private boolean correoExiste(
            String correo,
            String idExcluir
    ) {

        if (vacio(correo)) {
            return false;
        }

        for (Perito perito : peritoDao.findAll()) {

            boolean mismoCorreo =
                    perito.getCorreo() != null
                            && perito.getCorreo().equalsIgnoreCase(
                            correo.trim()
                    );

            boolean mismoPerito =
                    idExcluir != null
                            && idExcluir.equals(perito.getIdPerito());

            if (mismoCorreo && !mismoPerito) {
                return true;
            }
        }

        return false;
    }

    // =====================================================
    // COMPROBAR CÉDULA DUPLICADA
    // =====================================================

    private boolean cedulaExiste(
            String cedula,
            String idExcluir
    ) {

        if (vacio(cedula)) {
            return false;
        }

        for (Perito perito : peritoDao.findAll()) {

            boolean mismaCedula =
                    perito.getNumeroCedula() != null
                            && perito.getNumeroCedula().equalsIgnoreCase(
                            cedula.trim()
                    );

            boolean mismoPerito =
                    idExcluir != null
                            && idExcluir.equals(perito.getIdPerito());

            if (mismaCedula && !mismoPerito) {
                return true;
            }
        }

        return false;
    }

    // =====================================================
    // VALIDAR IDENTIFICADOR
    // =====================================================

    private void validarIdPerito(String id) {

        if (!esIdValido(id)) {
            throw new IllegalArgumentException(
                    "El identificador del perito no es válido."
            );
        }
    }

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

    private boolean vacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
