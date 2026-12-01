<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String nombreSesion = (String) session.getAttribute("nombreUsuario");
    String correoSesion = (String) session.getAttribute("correo");
    String etiquetaUsuario = (nombreSesion != null && !nombreSesion.isBlank())
            ? nombreSesion.trim()
            : ((correoSesion != null && !correoSesion.isBlank()) ? correoSesion.trim() : "Usuario");

    String[] partesNombre = etiquetaUsuario.split("\\s+");
    String inicialesUsuario = (partesNombre.length >= 2)
            ? ("" + partesNombre[0].charAt(0) + partesNombre[1].charAt(0)).toUpperCase()
            : etiquetaUsuario.substring(0, Math.min(2, etiquetaUsuario.length())).toUpperCase();
%>

<aside class="menu d-flex flex-column border-end"
       style="width:250px; min-height:100vh; position:sticky; top:0; background-color: var(--primario, #4A5D45) !important; color: #FAF9F6 !important;">

    <div class="m-2 text-center">
        <img src="${not empty applicationScope.temaLogoUrl ? applicationScope.temaLogoUrl : pageContext.request.contextPath.concat('/img/logo.png')}"
             alt="Logotipo institucional"
             style="max-width: 100%; height: auto;">
    </div>

    <p class="texto-dorado fw-bold px-3 mb-3" style="font-size: 0.75rem; letter-spacing: 0.5px;">ADMINISTRACIÓN</p>

    <ul class="nav flex-column gap-2 mb-auto">
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/dashboard" class="nav-link d-flex align-items-center ${param.seccionActiva == 'resumen' ? 'menu-activo rounded' : 'enlace-menu'}">
                <i class="bi bi-grid-fill me-3 fs-5"></i> Resumen
            </a>
        </li>
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/admin/peritos" class="nav-link d-flex align-items-center ${param.seccionActiva == 'peritos' ? 'menu-activo rounded' : 'enlace-menu'}">
                <i class="bi bi-people me-3 fs-5"></i> Peritos
            </a>
        </li>
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/solicitudes" class="nav-link d-flex align-items-center ${param.seccionActiva == 'solicitudes' ? 'menu-activo rounded' : 'enlace-menu'}">
                <i class="bi bi-file-earmark-text me-3 fs-5"></i> Solicitudes
            </a>
        </li>
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/admin/carga-trabajo" class="nav-link d-flex align-items-center ${param.seccionActiva == 'carga' ? 'menu-activo rounded' : 'enlace-menu'}">
                <i class="bi bi-list-task me-3 fs-5"></i> Carga de trabajo
            </a>
        </li>
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/asignaciones-manuales" class="nav-link d-flex align-items-center ${param.seccionActiva == 'asignacion' ? 'menu-activo rounded' : 'enlace-menu'}">
                <i class="bi bi-file-earmark-text me-3 fs-5"></i> Asignación manual
            </a>
        </li>
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/tema" class="nav-link d-flex align-items-center ${param.seccionActiva == 'branding' ? 'menu-activo rounded' : 'enlace-menu'}">
                <i class="bi bi-palette me-3 fs-5"></i> Branding / Tema
            </a>
        </li>
    </ul>

    <div class="mt-auto pt-3">
        <p class="texto-dorado mx-3 mb-1" style="font-size: 0.85rem; font-weight: bold;">Cobertura estatal</p>
        <p class="texto-crema mx-3 mb-4" style="font-size: 0.75rem; line-height: 1.2; opacity: 0.8;">Todos los municipios<br>de Morelos</p>

        <div class="d-flex align-items-center m-3">
            <div class="rounded-circle d-flex justify-content-center align-items-center circulo-iniciales"><%= inicialesUsuario %></div>
            <span class="ms-2 texto-crema" style="font-size: 0.85rem; font-weight: 500;"><%= etiquetaUsuario %></span>
        </div>
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-secundario w-100 mx-3 mb-3" style="width: 90% !important; border-radius: 8px; font-size: 0.9rem;">Cerrar sesión</a>
    </div>
</aside>