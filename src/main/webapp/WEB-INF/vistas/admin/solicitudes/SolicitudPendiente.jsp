<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="utez.edu.mx.sagp.model.admin.Solicitud" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Solicitudes de audiencias - Administrador</title>
    <!-- Bootstrap CSS y Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    <!-- Hoja de estilos oficial del proyecto -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/estilos.css">
    <style>
        /* Estilo refinado idéntico a Gestión de peritos */
        .panel-peritos {
            background-color: #FFFFFF;
            border: 1px solid #ECEEEB;
            border-radius: 16px;
        }
        .tabla-peritos {
            border-collapse: separate;
            border-spacing: 0;
            width: 100%;
        }
        .tabla-peritos thead th {
            background-color: #F4F5F4;
            color: #2B2E2B;
            font-size: 0.76rem;
            font-weight: 700;
            letter-spacing: 0.4px;
            text-transform: uppercase;
            padding: 13px 16px;
            border-top: 1px solid #F0F1EF;
            border-bottom: 1px solid #ECEEEB;
        }
        .tabla-peritos thead th:first-child {
            border-top-left-radius: 8px;
        }
        .tabla-peritos thead th:last-child {
            border-top-right-radius: 8px;
        }
        .tabla-peritos tbody td {
            padding: 15px 16px;
            font-size: 0.9rem;
            color: #2B2E2B;
            border-bottom: 1px solid #F1F2F0;
            vertical-align: middle;
        }
        .tabla-peritos tbody tr:hover {
            background-color: #FAFBF9;
        }
        .folio-link {
            color: #4A5D45;
            font-weight: 500;
            text-decoration: underline;
            text-underline-offset: 3px;
        }
    </style>
</head>
<body>

<div class="d-flex">
    <!-- BARRA LATERAL REUTILIZABLE -->
    <jsp:include page="/WEB-INF/vistas/sidebar.jsp">
        <jsp:param name="seccionActiva" value="solicitudes" />
    </jsp:include>

    <!-- Contenido Principal -->
    <main class="fondo-crema" style="flex: 1;">
          <div class="p-3 bg-white row">
            <div class="col-8">
              <p class="texto mb-0">Gestión y asignación de peritos judiciales</p>
            </div>
            <div class="col-4">
              <p class="texto-verde fw-bold mb-1">Administrador/Morelos</p>
            </div>
          </div>

        <div class="p-5 flex-grow-1">
            <small class="texto-verde fw-bold" style="font-size: 0.75rem;">ADMINISTRACIÓN / SOLICITUDES DE AUDIENCIAS</small>
            <h2 class="texto">Solicitudes de audiencias</h2>
            <p class="texto-dorado">Revisa cada solicitud antes de asignarla o cambiar su estado.</p>

            <!-- Card principal idéntica a Gestión de peritos -->
            <div class="panel-peritos p-4 mb-4">
                <!-- Filtros de Pestañas dentro de la card -->
                <div class="mb-4 d-flex gap-2">
                    <a href="${pageContext.request.contextPath}/solicitudes" class="btn btn-primario px-3">
                        Pendientes · ${totalPendientes != null ? totalPendientes : 0}
                    </a>
                    <a href="${pageContext.request.contextPath}/solicitudProceso" class="btn btn-secundario px-3">
                        En proceso · ${totalEnProceso != null ? totalEnProceso : 0}
                    </a>
                </div>

                <!-- Tabla limpia sin recuadro exterior grueso -->
                <div class="table-responsive">
                    <table class="tabla-peritos" id="tablaSolicitudes">
                        <thead>
                        <tr>
                            <th>NÚMERO DE SOLICITUD</th>
                            <th>JUZGADO DE ORIGEN</th>
                            <th>MATERIA / ESPECIALIDAD</th>
                            <th>FECHA</th>
                            <th class="text-end">ACCIONES</th>
                        </tr>
                        </thead>
                        <tbody>
                        <%
                            List<Solicitud> solicitudes = (List<Solicitud>) request.getAttribute("listaSolicitudes");
                            if (solicitudes != null && !solicitudes.isEmpty()) {
                                for (Solicitud sol : solicitudes) {
                                    String folioActual = sol.getNumeroSolicitud();
                        %>
                        <tr>
                            <td><span class="folio-link"><%= folioActual %></span></td>
                            <td><%= sol.getJuzgadoOrigen() %></td>
                            <td><%= sol.getMateriaEspecialidad() %></td>
                            <td class="texto-muted"><%= sol.getFecha() %></td>
                            <td>
                                <div class="d-flex justify-content-end gap-2 flex-nowrap">
                                    <!-- 1. Asignación automática -->
                                    <form action="${pageContext.request.contextPath}/solicitudes" method="post" class="m-0">
                                        <input type="hidden" name="folio" value="<%= folioActual %>">
                                        <button type="submit" class="btn btn-primario btn-sm px-3 py-1 text-nowrap">
                                            Aceptar
                                        </button>
                                    </form>

                                    <!-- 2. Asignación manual -->
                                    <a href="${pageContext.request.contextPath}/seleccionar-perito?folio=<%= folioActual %>"
                                       class="btn btn-secundario btn-sm px-3 py-1 text-nowrap">
                                        Manual
                                    </a>

                                    <!-- 3. Rechazar / Cancelar -->
                                    <form action="${pageContext.request.contextPath}/solicitudCancelada" method="post" class="m-0"
                                          onsubmit="return confirm('¿Seguro que deseas cancelar la solicitud <%= folioActual %>?');">
                                        <input type="hidden" name="folio" value="<%= folioActual %>">
                                        <button type="submit" class="btn btn-outline-danger btn-sm px-3 py-1 text-nowrap">
                                            Cancelar
                                        </button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                        <%
                                }
                            } else {
                        %>
                        <tr>
                            <td colspan="5" class="text-center py-4 texto-muted">No hay solicitudes pendientes disponibles.</td>
                        </tr>
                        <%
                            }
                        %>
                        </tbody>
                    </table>
                </div>
        </div>
    </div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>