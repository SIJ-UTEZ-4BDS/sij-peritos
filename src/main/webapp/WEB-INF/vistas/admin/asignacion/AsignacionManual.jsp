<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Asignación y Reasignación Manual - Administrador</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/estilos.css">
</head>
<body>

<div class="d-flex">
    <!-- BARRA LATERAL REUTILIZABLE DE ADMINISTRACIÓN -->
    <jsp:include page="/WEB-INF/vistas/sidebar.jsp">
        <jsp:param name="seccionActiva" value="asignacion" />
    </jsp:include>

    <!-- Contenido -->
    <div class="flex-grow-1 fondo-crema d-flex flex-column">
        <div class="p-3 bg-white border-bottom d-flex justify-content-between header-top">
            <span class="texto-muted">Gestión y asignación de peritos judiciales</span>
            <div><span class="texto-verde fw-bold">MORELOS</span> <span class="texto-muted">/ Administrador</span></div>
        </div>

        <div class="p-5 flex-grow-1">
            <small class="texto-verde fw-bold" style="font-size: 0.75rem; letter-spacing: 0.5px;">ADMINISTRACIÓN / ASIGNACIÓN MANUAL</small>
            <h2 class="texto-verde mt-2 mb-1">Asignación y reasignación manual</h2>
            <p class="texto-dorado mb-4">Gestiona solicitudes de audiencias y elige un perito activo compatible.</p>

            <c:if test="${not empty mensaje}">
                <div class="alert alert-success mb-3">${mensaje}</div>
            </c:if>
            <c:if test="${not empty error}">
                <div class="alert alert-danger mb-3">${error}</div>
            </c:if>

            <!-- Filtros: Buscar solicitud y Estado -->
            <form method="get" action="${pageContext.request.contextPath}/asignaciones-manuales" class="row g-3 mb-4">
                <div class="col-md-7">
                    <label for="buscarSolicitud" class="form-label fw-bold text-dark" style="font-size: 0.85rem;">Buscar solicitud</label>
                    <input type="text" id="buscarSolicitud" name="q" value="${q}"
                           class="form-control bg-white py-2"
                           style="border: 1px solid #E2E0D8; border-radius: 8px;"
                           placeholder="Folio, expediente o juzgado" onkeyup="filtrarSolicitudes()">
                </div>
                <div class="col-md-5">
                    <label for="filtroEstado" class="form-label fw-bold text-dark" style="font-size: 0.85rem;">Estado</label>
                    <select id="filtroEstado" name="estado" class="form-select bg-white py-2"
                            style="border: 1px solid #E2E0D8; border-radius: 8px;"
                            onchange="this.form.submit()">
                        <option value="POR_ASIGNAR_Y_EN_PROCESO" ${estadoSeleccionado == 'POR_ASIGNAR_Y_EN_PROCESO' ? 'selected' : ''}>
                            Por asignar y en proceso
                        </option>
                        <option value="POR_ASIGNAR" ${estadoSeleccionado == 'POR_ASIGNAR' ? 'selected' : ''}>
                            Por asignar
                        </option>
                        <option value="EN_PROCESO" ${estadoSeleccionado == 'EN_PROCESO' ? 'selected' : ''}>
                            En proceso
                        </option>
                    </select>
                </div>
            </form>

            <!-- Alerta informativa -->
            <div class="alerta-verde p-3 mb-4">
                <div class="fw-bold mb-1">La elección manual no depende de la menor carga</div>
                <div class="texto" style="font-size: 0.85rem;">Puedes elegir cualquier perito activo que cumpla con la materia y especialidad de la solicitud.</div>
            </div>

            <!-- Tabla de Solicitudes / Audiencias -->
            <div class="card-custom mb-4 overflow-hidden">
                <table class="table table-custom align-middle mb-0" id="tablaSolicitudes">
                    <thead>
                    <tr>
                        <th class="ps-3 py-3">SOLICITUD / AUDIENCIA</th>
                        <th class="py-3">CLASIFICACIÓN</th>
                        <th class="py-3">PERITO ACTUAL</th>
                        <th class="py-3">ACCIÓN</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:set var="primeraSinAsignar" value="" />
                    <c:set var="primeraAsignada" value="" />

                    <c:forEach var="s" items="${solicitudes}">
                        <c:if test="${not s.tienePerito and empty primeraSinAsignar}">
                            <c:set var="primeraSinAsignar" value="${s}" />
                        </c:if>
                        <c:if test="${s.tienePerito and empty primeraAsignada}">
                            <c:set var="primeraAsignada" value="${s}" />
                        </c:if>

                        <tr class="fila-solicitud" data-estado="${s.estado}">
                            <td class="ps-3 py-3">
                                <div class="texto-verde fw-bold">${s.folio} · ${s.municipio}</div>
                                <small class="texto-muted">
                                        ${s.numeroExpediente} · ${s.estado == 'POR_ASIGNAR' ? 'Por asignar' : 'En proceso'}
                                </small>
                            </td>
                            <td class="fw-semibold texto">${s.especialidad}</td>
                            <td class="texto">
                                <c:choose>
                                    <c:when test="${s.tienePerito}">${s.peritoActualLabel}</c:when>
                                    <c:otherwise>Sin asignar</c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${s.tienePerito}">
                                        <a href="${pageContext.request.contextPath}/reasignacion-manual?idSolicitud=${s.idSolicitud}&folio=${s.folio}"
                                           class="text-decoration-none texto-verde fw-bold">Reasignar perito</a>
                                    </c:when>
                                    <c:otherwise>
                                        <a href="${pageContext.request.contextPath}/seleccionar-perito?idSolicitud=${s.idSolicitud}&folio=${s.folio}"
                                           class="text-decoration-none texto-verde fw-bold">Asignar perito</a>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>

                    <c:if test="${empty solicitudes}">
                        <tr>
                            <td colspan="4" class="text-center texto-muted py-4">
                                No hay solicitudes disponibles para este filtro.
                            </td>
                        </tr>
                    </c:if>
                    </tbody>
                </table>
            </div>

            <!-- Botones de acción rápida -->
            <div class="d-flex gap-2 mb-3">
                <c:if test="${not empty primeraSinAsignar}">
                    <a href="${pageContext.request.contextPath}/seleccionar-perito?idSolicitud=${primeraSinAsignar.idSolicitud}&folio=${primeraSinAsignar.folio}"
                       class="btn btn-primario px-4 py-2 rounded-2">Asignar ${primeraSinAsignar.folio}</a>
                </c:if>
                <c:if test="${not empty primeraAsignada}">
                    <a href="${pageContext.request.contextPath}/reasignacion-manual?idSolicitud=${primeraAsignada.idSolicitud}&folio=${primeraAsignada.folio}"
                       class="btn btn-secundario px-4 py-2 rounded-2">Reasignar ${primeraAsignada.folio}</a>
                </c:if>
            </div>

            <p class="texto-muted mb-0" style="font-size: 0.85rem;">Las solicitudes finalizadas se consultan en el historial; no se reasignan.</p>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
    function filtrarSolicitudes() {
        const texto = document.getElementById('buscarSolicitud').value.toLowerCase();
        const estado = document.getElementById('filtroEstado').value;
        const filas = document.querySelectorAll('.fila-solicitud');

        filas.forEach(fila => {
            const contenido = fila.textContent.toLowerCase();
            const estadoFila = fila.getAttribute('data-estado');
            const coincideTexto = contenido.includes(texto);
            const coincideEstado = (estado === 'POR_ASIGNAR_Y_EN_PROCESO' || estadoFila === estado);

            fila.style.display = (coincideTexto && coincideEstado) ? '' : 'none';
        });
    }
</script>
</body>
</html>