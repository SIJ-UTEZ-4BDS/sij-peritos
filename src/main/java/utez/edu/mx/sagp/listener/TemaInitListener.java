package utez.edu.mx.sagp.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import utez.edu.mx.sagp.dao.admin.tema.ConfiguracionTemaDao;
import utez.edu.mx.sagp.model.admin.tema.ConfiguracionTema;

@WebListener
public class TemaInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();
        ConfiguracionTemaDao dao = new ConfiguracionTemaDao();
        ConfiguracionTema tema = dao.obtenerTemaActual();

        aplicarTemaEnContexto(context, tema);
    }

    public static void aplicarTemaEnContexto(ServletContext context, ConfiguracionTema tema) {
        if (tema == null) {
            return;
        }
        String primario = (tema.getColorPrimario() != null && !tema.getColorPrimario().isBlank())
                ? tema.getColorPrimario()
                : "#4A5D45";
        String secundario = (tema.getColorAcento() != null && !tema.getColorAcento().isBlank())
                ? tema.getColorAcento()
                : "#B89758";

        context.setAttribute("temaPrimario", primario);
        context.setAttribute("temaSecundario", secundario);

        if (tema.getNombreInstitucion() != null && !tema.getNombreInstitucion().isBlank()) {
            context.setAttribute("temaInstitucion", tema.getNombreInstitucion());
        }
        if (tema.getRutaLogo() != null && !tema.getRutaLogo().isBlank()) {
            context.setAttribute("temaLogoUrl", tema.getRutaLogo());
            context.setAttribute("temaLogoNombre", "Logotipo institucional guardado");
        }
        if (tema.getRutaPortada() != null && !tema.getRutaPortada().isBlank()) {
            context.setAttribute("temaImagenUrl", tema.getRutaPortada());
            context.setAttribute("temaImagenNombre", "Imagen institucional guardada");
        }
    }
}