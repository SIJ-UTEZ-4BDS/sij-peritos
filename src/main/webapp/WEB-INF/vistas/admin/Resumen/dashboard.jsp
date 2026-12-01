<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Panel de Administración</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/estilos.css">
</head>
<body class="bg-light" style="overflow-x: hidden;">

<div class="container-fluid p-0 d-flex">
    <!-- Izquierdo -->
    <aside class="menu d-flex flex-column border-end" style="width:250px; height: 100vh; position: sticky; top: 0;">
        <jsp:include page="/WEB-INF/vistas/sidebar.jsp">
            <jsp:param name="seccionActiva" value="resumen"/>
        </jsp:include>
    </aside>

    <!-- Derecha -->
    <main class="fondo-crema" style="flex: 1;">

        <div class="p-3 bg-white row m-0">
            <div class="col-8">
                <p class="texto-gris mb-0">Gestión y asignación de peritos judiciales</p>
            </div>
            <div class="col-4 text-end">
                <p class="texto-verde fw-bold mb-1">Administrador/Morelos</p>
            </div>
        </div>

        <!-- Títulos -->
        <div class="px-4 my-4">
            <h2 class="fw-bold texto-gris">Panel de administración</h2>
            <p class="texto-dorado">Seguimiento de peritajes judiciales - ${fechaActual}</p>

            <c:if test="${not empty errorDashboard}">
                <div class="alert alert-warning mt-2 mb-0" role="alert">
                        ${errorDashboard}
                </div>
            </c:if>
        </div>

        <!-- Caja de agrupación de tarjetas -->
        <div class="px-4 mb-4">
            <div class="row g-3">
                <div class="col-md-3">
                    <a href="${pageContext.request.contextPath}/solicitudProceso" class="text-decoration-none">
                        <div class="card shadow border-0 rounded-3 h-100 bg-white">
                            <div class="card-body">
                                <p class="texto mb-2">Asignaciones en proceso</p>
                                <h1 class="texto-verde fw-bold" style="font-size: 3rem;">${metricas.enProceso}</h1>
                                <small class="text-muted">Consultar peritajes activos</small>
                            </div>
                        </div>
                    </a>
                </div>

                <div class="col-md-3">
                    <a href="${pageContext.request.contextPath}/admin/peritos" class="text-decoration-none">
                        <div class="card shadow border-0 rounded-3 h-100 bg-white">
                            <div class="card-body">
                                <p class="texto mb-2">Peritos registrados</p>
                                <h1 class="texto-verde fw-bold" style="font-size: 3rem;">${metricas.totalPeritos}</h1>
                                <small class="text-muted">${metricas.peritosActivos} activos &middot; ${metricas.peritosInactivos} inactivos</small>
                            </div>
                        </div>
                    </a>
                </div>

                <div class="col-md-3">
                    <a href="${pageContext.request.contextPath}/solicitudes" class="text-decoration-none">
                        <div class="card shadow border-0 rounded-3 h-100 bg-white">
                            <div class="card-body">
                                <p class="texto mb-2">Solicitudes Pendientes</p>
                                <h1 class="texto-verde fw-bold" style="font-size: 3rem;">${metricas.pendientes}</h1>
                                <small class="text-muted">Revisar la cola de solicitudes</small>
                            </div>
                        </div>
                    </a>
                </div>

                <div class="px-3 mt-4">
                    <div class="alert alerta-verde p-3 shadow">
                        <c:choose>
                            <c:when test="${metricas.pendientes == 1}">
                                <h5 class="fw-bold mb-1">1 solicitud pendiente de atención</h5>
                            </c:when>
                            <c:when test="${metricas.pendientes > 1}">
                                <h5 class="fw-bold mb-1">${metricas.pendientes} solicitudes pendientes de atención</h5>
                            </c:when>
                            <c:otherwise>
                                <h5 class="fw-bold mb-1">No hay solicitudes pendientes de atención</h5>
                            </c:otherwise>
                        </c:choose>
                        <p class="mb-0 text-muted" style="font-size: 0.95rem;">
                            Asigna automáticamente por menor carga y nombre A-Z, o selecciona un perito de forma manual.
                        </p>
                    </div>
                </div>

                <div class="px-3 mt-4">
                    <div class="border rounded bg-white overflow-hidden shadow-sm">
                        <table class="table mb-0 align-middle">
                            <thead class="table-light">
                            <tr>
                                <th scope="col" class="text-muted" style="font-size: 0.85rem; letter-spacing: 0.5px;">SOLICITUD</th>
                                <th scope="col" class="text-muted" style="font-size: 0.85rem; letter-spacing: 0.5px;">JUZGADO</th>
                                <th scope="col" class="text-muted" style="font-size: 0.85rem; letter-spacing: 0.5px;">CLASIFICACIÓN</th>
                                <th scope="col" class="text-muted" style="font-size: 0.85rem; letter-spacing: 0.5px;">ESTADO</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:choose>
                                <c:when test="${empty solicitudesRecientes}">
                                    <tr>
                                        <td colspan="4" class="text-center text-muted py-4">
                                            No hay solicitudes registradas en el sistema.
                                        </td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="sol" items="${solicitudesRecientes}">
                                        <tr>
                                            <td class="texto-gris fw-semibold">${sol.folio}</td>
                                            <td class="texto-gris">${sol.juzgadoOrigen} &middot; ${sol.municipioNombre}</td>
                                            <td class="texto-gris">${sol.materiaEspecialidad}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${sol.estado eq 'Pendiente'}">
                                                        <span class="badge badge-pendiente">Pendiente</span>
                                                    </c:when>
                                                    <c:when test="${sol.estado eq 'En proceso'}">
                                                        <span class="badge badge-proceso">En proceso</span>
                                                    </c:when>
                                                    <c:when test="${sol.estado eq 'Finalizada'}">
                                                        <span class="badge bg-success-subtle text-success border border-success-subtle">Finalizada</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-secondary-subtle text-secondary border">${sol.estado}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                            </tbody>
                        </table>
                    </div>

                    <div class="py-4">
                        <a href="${pageContext.request.contextPath}/solicitudes" class="btn btn-primario m-2">
                            Atender solicitudes
                        </a>
                        <a href="${pageContext.request.contextPath}/asignacionManual" class="btn btn-secundario m-2">
                            Asignación manual
                        </a>
                    </div>

                </div>
            </div>
        </div>
    </main>
</div>
</body>
</html>