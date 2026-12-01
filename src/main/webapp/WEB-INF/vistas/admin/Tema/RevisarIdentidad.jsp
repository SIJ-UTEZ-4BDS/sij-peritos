<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Revisar identidad</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/estilos.css">
    <style>
        :root {
            --primario: ${not empty revisionPrimario ? revisionPrimario : (not empty applicationScope.temaPrimario ? applicationScope.temaPrimario : '#4A5D45')};
            --secundario: ${not empty revisionSecundario ? revisionSecundario : (not empty applicationScope.temaSecundario ? applicationScope.temaSecundario : '#B89758')};
        }
    </style>
</head>
<body class="bg-light" style="overflow-x: hidden;">

<div class="container-fluid p-0 d-flex">
    <!-- Izquierdo -->
    <aside class="menu d-flex flex-column border-end" style="width:250px; height: 100vh; position: sticky; top: 0;">
        <jsp:include page="/WEB-INF/vistas/sidebar.jsp">
            <jsp:param name="seccionActiva" value="branding"/>
        </jsp:include>
    </aside>

    <!-- Derecho -->
    <main class="fondo-crema" style="flex: 1;">
        <div class="p-3 bg-white row">
            <div class="col-8">
                <p class="texto-gris mb-0">Gestión y asignación de peritos judiciales</p>
            </div>
            <div class="col-4">
                <p class="texto-verde fw-bold mb-1">MORELOS / Administrador</p>
            </div>
        </div>

        <div class="px-4 my-4">
            <h2 class="texto-gris">Revisar identidad institucional</h2>
            <p class="texto-dorado">Vista de ejemplo de cambios preparados antes de guardar</p>
        </div>

        <div class="px-4 my-4">
            <div class="alerta-verde p-2">
                <h5 class="texto-verde fw-bold">Confirma la nueva identidad</h5>
                <p class="texto">Al guardar se aplicarán los colores y recursos institucionales</p>
            </div>
        </div>

        <div class="px-4 my-4">
            <div class="card shadow border-0 rounded-3 bg-white p-4">
                <h3 class="texto mb-3">Resumen de cambios</h3>

                <div class="row g-3 mb-4">
                    <div class="col-md-6">
                        <label class="form-label texto-verde">Color primario</label>
                        <div class="input-group">
                            <span class="input-group-text" style="background-color: var(--primario); width: 42px;"></span>
                            <input type="text" class="form-control"
                                   value="${not empty revisionPrimario ? revisionPrimario : (not empty applicationScope.temaPrimario ? applicationScope.temaPrimario : '#4A5D45')}"
                                   readonly>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label texto-verde">Color secundario / acento</label>
                        <div class="input-group">
                            <span class="input-group-text" style="background-color: var(--secundario); width: 42px;"></span>
                            <input type="text" class="form-control"
                                   value="${not empty revisionSecundario ? revisionSecundario : (not empty applicationScope.temaSecundario ? applicationScope.temaSecundario : '#B89758')}"
                                   readonly>
                        </div>
                    </div>
                </div>

                <h5 class="texto">Logotipo oficial:
                    <span class="fw-bold texto-verde">
                        ${not empty revisionLogoNombre ? revisionLogoNombre : (not empty applicationScope.temaLogoNombre ? applicationScope.temaLogoNombre : 'logo.png')}
                    </span>
                </h5>
                <h5 class="texto">Imagen de acceso:
                    <span class="fw-bold texto-verde">
                        ${not empty revisionImagenNombre ? revisionImagenNombre : (not empty applicationScope.temaImagenNombre ? applicationScope.temaImagenNombre : 'Imagen-institucional.png')}
                    </span>
                </h5>
                <p class="texto-muted">Revisa los valores y recursos antes de confirmar el guardado.</p>

                <div class="row p-3 rounded my-3" style="background-color: #F4F5F4;">
                    <div class="col-md-4 bg-white p-3 rounded d-flex flex-column align-items-center justify-content-center border">
                        <small class="texto-verde fw-bold mb-2">LOGOTIPO INSTITUCIONAL</small>
                        <img src="${not empty revisionLogoPreview ? revisionLogoPreview : (not empty applicationScope.temaLogoUrl ? applicationScope.temaLogoUrl : pageContext.request.contextPath.concat('/img/logo.png'))}"
                             alt="Logotipo institucional"
                             style="max-height: 80px; max-width: 100%; object-fit: contain;">
                    </div>
                    <div class="col-md-8 mt-3 mt-md-0">
                        <div class="alerta-verde p-3 h-100 d-flex flex-column justify-content-center">
                            <h4 class="texto-verde mb-1">Área de imagen institucional</h4>
                            <p class="texto-muted mb-2">Recurso oficial configurable</p>
                            <c:if test="${not empty revisionImagenPreview || not empty applicationScope.temaImagenUrl}">
                                <img src="${not empty revisionImagenPreview ? revisionImagenPreview : applicationScope.temaImagenUrl}"
                                     alt="Imagen institucional"
                                     style="max-height: 110px; max-width: 100%; object-fit: cover; border-radius: 6px;">
                            </c:if>
                        </div>
                    </div>
                </div>

                <div class="d-flex gap-2 mt-3">
                    <form action="${pageContext.request.contextPath}/identidad-actualizada" method="post" class="m-0">
                        <button type="submit" class="btn btn-primario px-4">Guardar</button>
                    </form>
                    <a href="${pageContext.request.contextPath}/tema" class="btn btn-secundario px-4">Seguir editando</a>
                </div>
            </div>
        </div>
    </main>
</div>

</body>
</html>