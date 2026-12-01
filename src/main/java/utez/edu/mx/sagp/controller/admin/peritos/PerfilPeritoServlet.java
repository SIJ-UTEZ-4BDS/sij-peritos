package utez.edu.mx.sagp.controller.admin.peritos;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import utez.edu.mx.sagp.model.peritos.Perito;
import utez.edu.mx.sagp.model.peritos.EspecialidadPerito;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@WebServlet("/admin/peritos/perfil")
public class PerfilPeritoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final utez.edu.mx.sagp.service.admin.peritos.PeritoService peritoService =
            new utez.edu.mx.sagp.service.admin.peritos.PeritoService();
    // =============================================
    // MOSTRAR PERFIL
    // =============================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        cargarPerfil(request, response);
    }

    // =============================================
    // PROCESAR ACCIONES
    // =============================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String id = request.getParameter("id");
        String accion = request.getParameter("accion");

        if (id == null || id.trim().isEmpty()) {
            response.sendRedirect(
                    request.getContextPath() + "/admin/peritos"
            );
            return;
        }

        Perito perito = null;

        try {

            Optional<Perito> resultado =
                    peritoService.obtenerPorId(id);

            if (resultado.isEmpty()) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "No se encontró el perito solicitado."
                );
                return;
            }

            perito = resultado.get();

            // =====================================
            // 1. ACTUALIZAR INFORMACIÓN
            // =====================================

            if ("actualizar".equals(accion)) {

                actualizarInformacion(request, perito);

                boolean actualizado =
                        peritoService.actualizar(perito);

                if (!actualizado) {
                    throw new IllegalStateException(
                            "No fue posible actualizar la información."
                    );
                }

                response.sendRedirect(
                        request.getContextPath()
                                + "/admin/peritos/perfil?id=" + id
                                + "&actualizado=true"
                );

                return;
            }

            // =====================================
            // 2. ACTUALIZAR ESTADO DE CUENTA
            // =====================================

            if ("actualizarEstadoCuenta".equals(accion)) {

                boolean activo = "true".equals(
                        request.getParameter("activo")
                );

                boolean actualizado =
                        peritoService.cambiarEstadoCuenta(id, activo);

                if (!actualizado) {
                    throw new IllegalStateException(
                            "No fue posible actualizar el estado de la cuenta."
                    );
                }

                response.sendRedirect(
                        request.getContextPath()
                                + "/admin/peritos/perfil?id=" + id
                                + "&estadoActualizado=true"
                );

                return;
            }

            // =====================================
            // 3. ACTUALIZAR DISPONIBILIDAD
            // =====================================

            if ("actualizarDisponibilidad".equals(accion)) {

                boolean disponible = "true".equals(
                        request.getParameter("disponible")
                );

                boolean actualizado =
                        peritoService.cambiarDisponibilidad(
                                id,
                                disponible
                        );

                if (!actualizado) {
                    throw new IllegalStateException(
                            "No fue posible actualizar la disponibilidad."
                    );
                }

                response.sendRedirect(
                        request.getContextPath()
                                + "/admin/peritos/perfil?id=" + id
                                + "&estadoActualizado=true"
                );

                return;
            }

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "La acción solicitada no es válida."
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute("error", e.getMessage());

            mostrarPerfil(
                    request,
                    response,
                    perito
            );

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Error al procesar el perfil del perito: " + id,
                    e
            );

            request.setAttribute(
                    "error",
                    "Ocurrió un error al guardar los cambios. "
                            + "Verifica la información e inténtalo nuevamente."
            );

            mostrarPerfil(
                    request,
                    response,
                    perito
            );
        }
    }

    // =============================================
    // ACTUALIZAR INFORMACIÓN PERSONAL
    // =============================================

    private void actualizarInformacion(
            HttpServletRequest request,
            Perito perito
    ) {

        String nombre = obtenerParametro(request, "nombre");
        String apellidos = obtenerParametro(request, "apellidos");
        String correo = obtenerParametro(request, "correo");
        String telefono = obtenerParametro(request, "telefono");
        String numeroCedula = obtenerParametro(request, "numeroCedula");
        String idMunicipio = obtenerParametro(request, "idMunicipio");

        if (nombre.isEmpty() || apellidos.isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre y los apellidos son obligatorios."
            );
        }

        if (correo.isEmpty()) {
            throw new IllegalArgumentException(
                    "El correo electrónico es obligatorio."
            );
        }

        // =====================================
        // RECIBIR ESPECIALIDADES
        // NOMBRES REALES DEL JSP
        // =====================================

        String[] materias =
                request.getParameterValues("idMaterias");

        String[] especialidades =
                request.getParameterValues("idEspecialidades");

        if (materias == null || especialidades == null
                || materias.length == 0
                || materias.length != especialidades.length) {

            throw new IllegalArgumentException(
                    "Debes conservar al menos una combinación "
                            + "de materia y especialidad."
            );
        }

        // Conservar la especialidad principal actual.
        String idPrincipalAnterior = null;

        for (EspecialidadPerito actual : perito.getEspecialidades()) {

            if (actual.isEsPrincipal()) {
                idPrincipalAnterior = actual.getIdEspecialidad();
                break;
            }
        }

        List<EspecialidadPerito> listaEspecialidades =
                new ArrayList<>();

        for (int i = 0; i < materias.length; i++) {

            String idMateria = materias[i] != null
                    ? materias[i].trim() : "";

            String idEspecialidad = especialidades[i] != null
                    ? especialidades[i].trim() : "";

            if (idMateria.isEmpty() || idEspecialidad.isEmpty()) {
                throw new IllegalArgumentException(
                        "Todas las combinaciones deben estar completas."
                );
            }

            boolean principal = idPrincipalAnterior != null
                    && idPrincipalAnterior.equals(idEspecialidad);

            listaEspecialidades.add(
                    new EspecialidadPerito(
                            idMateria,
                            null,
                            idEspecialidad,
                            null,
                            principal
                    )
            );
        }

        // Si la especialidad principal anterior fue eliminada,
        // la primera combinación será la principal.
        boolean existePrincipal = false;

        for (EspecialidadPerito esp : listaEspecialidades) {
            if (esp.isEsPrincipal()) {
                existePrincipal = true;
                break;
            }
        }

        if (!existePrincipal) {
            listaEspecialidades.get(0).setEsPrincipal(true);
        }

        // =====================================
        // ACTUALIZAR MODELO
        // =====================================

        perito.setNombre(nombre);
        perito.setApellidos(apellidos);
        perito.setCorreo(correo);
        perito.setTelefono(telefono);
        perito.setNumeroCedula(numeroCedula);
        perito.setIdMunicipio(idMunicipio);
        perito.setEspecialidades(listaEspecialidades);
    }

    // =============================================
    // CARGAR PERFIL DESDE ORACLE
    // =============================================

    private void cargarPerfil(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String id = request.getParameter("id");

        if (id == null || id.trim().isEmpty()) {
            response.sendRedirect(
                    request.getContextPath() + "/admin/peritos"
            );
            return;
        }

        Optional<Perito> resultado =
                peritoService.obtenerPorId(id);

        if (resultado.isEmpty()) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "No se encontró el perito solicitado."
            );
            return;
        }

        mostrarPerfil(
                request,
                response,
                resultado.get()
        );
    }

    // =============================================
    // CARGAR CATÁLOGOS Y MOSTRAR JSP
    // =============================================

    private void mostrarPerfil(
            HttpServletRequest request,
            HttpServletResponse response,
            Perito perito
    ) throws ServletException, IOException {

        try {

            if (perito == null) {
                response.sendRedirect(
                        request.getContextPath() + "/admin/peritos"
                );
                return;
            }

            request.setAttribute("perito", perito);

            request.setAttribute(
                    "materias",
                    peritoService.obtenerMaterias()
            );

            request.setAttribute(
                    "especialidades",
                    peritoService.obtenerEspecialidades()
            );

            request.setAttribute(
                    "municipios",
                    peritoService.obtenerMunicipios()
            );

            // El historial se conectará cuando esté disponible
            // el DAO correspondiente a las asignaciones.
            request.setAttribute(
                    "historialAsignaciones",
                    new ArrayList<>()
            );

            request.getRequestDispatcher(
                    "/WEB-INF/vistas/admin/peritos/perfil.jsp"
            ).forward(request, response);

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Error al cargar los datos del perfil.",
                    e
            );

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No fue posible cargar el perfil del perito."
            );
        }
    }

    // =============================================
    // OBTENER PARÁMETROS
    // =============================================

    private String obtenerParametro(
            HttpServletRequest request,
            String nombre
    ) {

        String valor = request.getParameter(nombre);

        return valor != null ? valor.trim() : "";
    }
}
