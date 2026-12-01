package utez.edu.mx.sagp.controller.admin.peritos;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import utez.edu.mx.sagp.model.peritos.Perito;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(
        name = "PeritosServlet",
        urlPatterns = {"/admin/peritos"}
)
public class PeritosServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final utez.edu.mx.sagp.service.admin.peritos.PeritoService peritoService =
            new utez.edu.mx.sagp.service.admin.peritos.PeritoService();
    // =====================================================
    // MOSTRAR DIRECTORIO DE PERITOS
    // =====================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String busqueda = request.getParameter("buscar");

        if (busqueda != null) {
            busqueda = busqueda.trim();
        }

        List<Perito> peritos = new ArrayList<>();

        try {

            // Consultar todos los peritos
            if (busqueda == null || busqueda.isEmpty()) {

                peritos = peritoService.obtenerTodos();

            } else {

                // Buscar por nombre, correo o especialidad
                peritos = peritoService.buscarPorNombre(busqueda);
            }

            request.setAttribute("peritos", peritos);
            request.setAttribute("busqueda", busqueda);

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Error al cargar el directorio de peritos.",
                    e
            );

            request.setAttribute(
                    "error",
                    "No fue posible cargar el directorio de peritos. Intenta nuevamente."
            );

            request.setAttribute("peritos", new ArrayList<>());
            request.setAttribute("busqueda", busqueda);
        }

        // Mostrar la vista de gestión
        request.getRequestDispatcher(
                "/WEB-INF/vistas/admin/peritos/gestion.jsp"
        ).forward(request, response);
    }
}
