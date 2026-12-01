package utez.edu.mx.sagp.controller.admin.tema;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import utez.edu.mx.sagp.dao.admin.tema.ConfiguracionTemaDao;
import utez.edu.mx.sagp.listener.TemaInitListener;
import utez.edu.mx.sagp.model.admin.tema.ConfiguracionTema;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@WebServlet(urlPatterns = {"/tema", "/revisar-identidad", "/identidad-actualizada"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024, // 1 MB
        maxFileSize = 1024 * 1024 * 5,   // 5 MB
        maxRequestSize = 1024 * 1024 * 15 // 15 MB
)
public class TemaServlet extends HttpServlet {

    private static final String HEX_PATTERN = "^#[0-9A-Fa-f]{6}$";
    private final ConfiguracionTemaDao temaDao = new ConfiguracionTemaDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();

        if ("/revisar-identidad".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/vistas/admin/Tema/RevisarIdentidad.jsp").forward(req, resp);
            return;
        }

        if ("/identidad-actualizada".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/vistas/admin/Tema/IdentidadActualizada.jsp").forward(req, resp);
            return;
        }

        req.getRequestDispatcher("/WEB-INF/vistas/admin/Tema/tema.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();
        HttpSession session = req.getSession();

        if ("/revisar-identidad".equals(path)) {
            String primario = req.getParameter("colorPrimario");
            String secundario = req.getParameter("colorSecundario");

            if (primario == null || !primario.trim().matches(HEX_PATTERN)) {
                primario = "#4A5D45";
            } else {
                primario = primario.trim().toUpperCase();
            }

            if (secundario == null || !secundario.trim().matches(HEX_PATTERN)) {
                secundario = "#B89758";
            } else {
                secundario = secundario.trim().toUpperCase();
            }

            session.setAttribute("revisionPrimario", primario);
            session.setAttribute("revisionSecundario", secundario);

            Part logoPart = req.getPart("logoArchivo");
            if (logoPart != null && logoPart.getSize() > 0) {
                String nombreLogo = extraerNombreArchivo(logoPart);
                String rutaLogoWeb = guardarArchivoEnWebapp(req, logoPart, "logo");
                session.setAttribute("revisionLogoNombre", nombreLogo);
                session.setAttribute("revisionLogoPreview", rutaLogoWeb);
            }

            Part imagenPart = req.getPart("imagenArchivo");
            if (imagenPart != null && imagenPart.getSize() > 0) {
                String nombreImagen = extraerNombreArchivo(imagenPart);
                String rutaImagenWeb = guardarArchivoEnWebapp(req, imagenPart, "portada");
                session.setAttribute("revisionImagenNombre", nombreImagen);
                session.setAttribute("revisionImagenPreview", rutaImagenWeb);
            }

            req.getRequestDispatcher("/WEB-INF/vistas/admin/Tema/RevisarIdentidad.jsp").forward(req, resp);
            return;
        }

        if ("/identidad-actualizada".equals(path)) {
            String primarioFinal = (String) session.getAttribute("revisionPrimario");
            String secundarioFinal = (String) session.getAttribute("revisionSecundario");
            String logoNombre = (String) session.getAttribute("revisionLogoNombre");
            String logoRuta = (String) session.getAttribute("revisionLogoPreview");
            String imagenNombre = (String) session.getAttribute("revisionImagenNombre");
            String imagenRuta = (String) session.getAttribute("revisionImagenPreview");

            ConfiguracionTema actual = temaDao.obtenerTemaActual();

            ConfiguracionTema nuevoTema = new ConfiguracionTema();
            nuevoTema.setColorPrimario(primarioFinal != null ? primarioFinal : actual.getColorPrimario());
            nuevoTema.setColorSecundario(actual.getColorSecundario());
            nuevoTema.setColorAcento(secundarioFinal != null ? secundarioFinal : actual.getColorAcento());
            nuevoTema.setRutaLogo(logoRuta != null ? logoRuta : actual.getRutaLogo());
            nuevoTema.setRutaPortada(imagenRuta != null ? imagenRuta : actual.getRutaPortada());

            Object idAdminAttr = session.getAttribute("idAdmin");
            Integer idAdminParaGuardar = null;
            if (idAdminAttr instanceof Integer) {
                idAdminParaGuardar = (Integer) idAdminAttr;
            } else if (idAdminAttr instanceof Number) {
                idAdminParaGuardar = ((Number) idAdminAttr).intValue();
            }

            // Si idAdmin no venía en sesión, intentamos resolverlo desde ADMINISTRADORES usando idUsuario
            if (idAdminParaGuardar == null) {
                Object idUsuarioAttr = session.getAttribute("idUsuario");
                Integer idUsuario = null;
                if (idUsuarioAttr instanceof Integer) {
                    idUsuario = (Integer) idUsuarioAttr;
                } else if (idUsuarioAttr instanceof Number) {
                    idUsuario = ((Number) idUsuarioAttr).intValue();
                }
                if (idUsuario != null) {
                    idAdminParaGuardar = temaDao.obtenerIdAdminPorUsuario(idUsuario);
                }
            }

            nuevoTema.setIdAdminActualizo(idAdminParaGuardar);

            boolean guardado = temaDao.guardarOActualizarTema(nuevoTema);
            req.setAttribute("temaGuardadoEnBd", guardado);

            ConfiguracionTema temaPersistido = temaDao.obtenerTemaActual();
            TemaInitListener.aplicarTemaEnContexto(getServletContext(), temaPersistido);

            if (logoNombre != null) {
                getServletContext().setAttribute("temaLogoNombre", logoNombre);
            }
            if (imagenNombre != null) {
                getServletContext().setAttribute("temaImagenNombre", imagenNombre);
            }

            session.removeAttribute("revisionPrimario");
            session.removeAttribute("revisionSecundario");
            session.removeAttribute("revisionLogoNombre");
            session.removeAttribute("revisionLogoPreview");
            session.removeAttribute("revisionImagenNombre");
            session.removeAttribute("revisionImagenPreview");

            req.getRequestDispatcher("/WEB-INF/vistas/admin/Tema/IdentidadActualizada.jsp").forward(req, resp);
        }
    }

    private String extraerNombreArchivo(Part part) {
        String submitted = part.getSubmittedFileName();
        if (submitted == null || submitted.isBlank()) {
            return "archivo_subido.png";
        }
        String normalizado = submitted.replace("\\", "/");
        return normalizado.substring(normalizado.lastIndexOf('/') + 1);
    }

    private String guardarArchivoEnWebapp(HttpServletRequest req, Part part, String prefijo) throws IOException {
        String nombreOriginal = extraerNombreArchivo(part);
        String extension = "";
        int punto = nombreOriginal.lastIndexOf('.');
        if (punto >= 0) {
            extension = nombreOriginal.substring(punto);
        }
        String nombreFinal = prefijo + "-" + System.currentTimeMillis() + extension;

        String rutaReal = req.getServletContext().getRealPath("/assets/img/tema");
        if (rutaReal == null) {
            rutaReal = System.getProperty("java.io.tmpdir") + "/sagp-tema";
        }

        Path carpeta = Paths.get(rutaReal);
        Files.createDirectories(carpeta);

        Path destino = carpeta.resolve(nombreFinal);
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
        }

        return req.getContextPath() + "/assets/img/tema/" + nombreFinal;
    }
}