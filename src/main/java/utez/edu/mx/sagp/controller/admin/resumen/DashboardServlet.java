package utez.edu.mx.sagp.controller.admin.resumen;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utez.edu.mx.sagp.dao.resumen.DashboardDao;
import utez.edu.mx.sagp.model.admin.Solicitud;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@WebServlet(name = "DashboardServlet", value = "/dashboard")
public class DashboardServlet extends HttpServlet {

    private final DashboardDao dashboardDao = new DashboardDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LocalDate hoy = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "MX"));
        request.setAttribute("fechaActual", hoy.format(formatter));

        try {
            Map<String, Integer> metricas = dashboardDao.obtenerMetricas();
            List<Solicitud> solicitudesRecientes = dashboardDao.listarSolicitudesRecientes(5);

            request.setAttribute("metricas", metricas);
            request.setAttribute("solicitudesRecientes", solicitudesRecientes);
        } catch (RuntimeException e) {
            getServletContext().log("Error al cargar datos del dashboard.", e);
            request.setAttribute("errorDashboard", "No se pudieron cargar algunas estadísticas desde la base de datos.");

            Map<String, Integer> vacio = new LinkedHashMap<>();
            vacio.put("enProceso", 0);
            vacio.put("pendientes", 0);
            vacio.put("totalPeritos", 0);
            vacio.put("peritosActivos", 0);
            vacio.put("peritosInactivos", 0);

            request.setAttribute("metricas", vacio);
            request.setAttribute("solicitudesRecientes", new ArrayList<Solicitud>());
        }

        request.getRequestDispatcher("/WEB-INF/vistas/admin/Resumen/dashboard.jsp").forward(request, response);
    }
}