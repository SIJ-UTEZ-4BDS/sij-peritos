package utez.edu.mx.sagp.controller.admin.peritos;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import utez.edu.mx.sagp.model.peritos.EspecialidadPerito;
import utez.edu.mx.sagp.model.peritos.Perito;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/peritos/registrar")
public class RegistroPeritoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final utez.edu.mx.sagp.service.admin.peritos.PeritoService peritoService = new utez.edu.mx.sagp.service.admin.peritos.PeritoService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        mostrarFormulario(
                request,
                response,
                new HashMap<>(),
                new ArrayList<>()
        );
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Map<String, String> valores = new HashMap<>();
        List<EspecialidadPerito> listaEspecialidades = new ArrayList<>();

        try {

            // =========================================
            // RECIBIR INFORMACIÓN PERSONAL
            // =========================================

            String nombre = obtenerParametro(request, "nombre");
            String apellidos = obtenerParametro(request, "apellidos");
            String correo = obtenerParametro(request, "correo");
            String telefono = obtenerParametro(request, "telefono");
            String numeroCedula = obtenerParametro(request, "numeroCedula");
            String idMunicipio = obtenerParametro(request, "idMunicipio");
            String disponibilidad = obtenerParametro(request, "disponible");

            valores.put("nombre", nombre);
            valores.put("apellidos", apellidos);
            valores.put("correo", correo);
            valores.put("telefono", telefono);
            valores.put("numeroCedula", numeroCedula);
            valores.put("idMunicipio", idMunicipio);
            valores.put("disponible", disponibilidad);

            if (!"true".equals(disponibilidad)
                    && !"false".equals(disponibilidad)) {

                throw new IllegalArgumentException(
                        "Selecciona una disponibilidad válida."
                );
            }

            // =========================================
            // RECIBIR MATERIAS Y ESPECIALIDADES
            // NOMBRES REALES DEL JSP
            // =========================================

            String[] materias =
                    request.getParameterValues("idMaterias");

            String[] especialidades =
                    request.getParameterValues("idEspecialidades");

            if (materias == null || especialidades == null
                    || materias.length == 0
                    || materias.length != especialidades.length) {

                throw new IllegalArgumentException(
                        "Debes agregar al menos una combinación "
                                + "de materia y especialidad."
                );
            }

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

                // La primera combinación será la principal.
                listaEspecialidades.add(
                        new EspecialidadPerito(
                                idMateria,
                                null,
                                idEspecialidad,
                                null,
                                i == 0
                        )
                );
            }

            // =========================================
            // CONSTRUIR MODELO DEL PERITO
            // =========================================

            Perito perito = new Perito();

            perito.setNombre(nombre);
            perito.setApellidos(apellidos);
            perito.setCorreo(correo);
            perito.setTelefono(telefono);
            perito.setNumeroCedula(numeroCedula);
            perito.setIdMunicipio(idMunicipio);

            perito.setDisponible(
                    Boolean.parseBoolean(disponibilidad)
            );

            perito.setEspecialidades(listaEspecialidades);

            // =========================================
            // REGISTRAR EN ORACLE
            // =========================================

            boolean registrado = peritoService.registrar(perito);

            if (!registrado) {

                throw new IllegalStateException(
                        "No fue posible registrar el perito."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/admin/peritos?registro=exitoso"
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute("error", e.getMessage());

            mostrarFormulario(
                    request,
                    response,
                    valores,
                    listaEspecialidades
            );

        } catch (IllegalStateException e) {

            getServletContext().log(
                    "Error al registrar el perito.",
                    e
            );

            String mensaje = e.getMessage() != null
                    && e.getMessage().contains(
                    "No se encontró una cuenta activa"
            )
                    ? e.getMessage()
                    : "No fue posible registrar el perito. "
                    + "Verifica la información e inténtalo nuevamente.";

            request.setAttribute("error", mensaje);

            mostrarFormulario(
                    request,
                    response,
                    valores,
                    listaEspecialidades
            );
        }
    }

    // =============================================
    // CARGAR CATÁLOGOS Y MOSTRAR FORMULARIO
    // =============================================

    private void mostrarFormulario(
            HttpServletRequest request,
            HttpServletResponse response,
            Map<String, String> valores,
            List<EspecialidadPerito> combinaciones
    ) throws ServletException, IOException {

        try {

            List<Map<String, Object>> materias =
                    peritoService.obtenerMaterias();

            List<Map<String, Object>> especialidades =
                    peritoService.obtenerEspecialidades();

            List<Map<String, Object>> municipios =
                    peritoService.obtenerMunicipios();

            request.setAttribute("materias", materias);
            request.setAttribute("especialidades", especialidades);
            request.setAttribute("municipios", municipios);

            // Recuperar nombres para conservar las combinaciones
            // cuando exista un error de validación.

            for (EspecialidadPerito combinacion : combinaciones) {

                for (Map<String, Object> materia : materias) {

                    if (combinacion.getIdMateria().equals(
                            String.valueOf(materia.get("idMateria"))
                    )) {

                        combinacion.setMateria(
                                String.valueOf(materia.get("nombre"))
                        );

                        break;
                    }
                }

                for (Map<String, Object> especialidad : especialidades) {

                    if (combinacion.getIdEspecialidad().equals(
                            String.valueOf(
                                    especialidad.get("idEspecialidad")
                            )
                    )) {

                        combinacion.setEspecialidad(
                                String.valueOf(especialidad.get("nombre"))
                        );

                        break;
                    }
                }
            }

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Error al cargar los catálogos de peritos.",
                    e
            );

            if (request.getAttribute("error") == null) {
                request.setAttribute(
                        "error",
                        "No fue posible cargar los catálogos. "
                                + "Intenta nuevamente."
                );
            }

            request.setAttribute("materias", new ArrayList<>());
            request.setAttribute("especialidades", new ArrayList<>());
            request.setAttribute("municipios", new ArrayList<>());
        }

        request.setAttribute(
                "valoresFormulario",
                valores != null ? valores : new HashMap<>()
        );

        request.setAttribute(
                "combinacionesSeleccionadas",
                combinaciones != null ? combinaciones : new ArrayList<>()
        );

        request.getRequestDispatcher(
                "/WEB-INF/vistas/admin/peritos/registrar.jsp"
        ).forward(request, response);
    }

    // =============================================
    // OBTENER PARÁMETROS LIMPIOS
    // =============================================

    private String obtenerParametro(
            HttpServletRequest request,
            String nombre
    ) {

        String valor = request.getParameter(nombre);

        return valor != null ? valor.trim() : "";
    }
}
