<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Tema</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/estilos.css">
    <style>
        :root {
            --primario: ${not empty applicationScope.temaPrimario ? applicationScope.temaPrimario : '#4A5D45'};
            --secundario: ${not empty applicationScope.temaSecundario ? applicationScope.temaSecundario : '#B89758'};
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

    <!-- Derecha -->
    <main class="fondo-crema" style="flex: 1;">

        <div class="p-3 bg-white row">
            <div class="col-8">
                <p class="texto-gris mb-0">Gestión y asignación de peritos judiciales</p>
            </div>
            <div class="col-4">
                <p class="texto-verde fw-bold mb-1">Administrador/Morelos</p>
            </div>
        </div>

        <!-- Títulos -->
        <div class="px-4 my-4">
            <h2 class="fw-bold texto-gris">Tema</h2>
            <p class="texto-dorado">Adapta la identidad del sistema a la administración de gobierno vigente</p>
        </div>

        <form action="${pageContext.request.contextPath}/revisar-identidad" method="post" enctype="multipart/form-data">
            <div class="px-4 mb-4">
                <div class="row g-4">

                    <!-- 1. Tarjeta: Colores de la interfaz -->
                    <div class="col-md-6">
                        <div class="card shadow border-0 rounded-3 h-100 bg-white">
                            <div class="card-body">
                                <h5 class="fw-bold mb-3 texto">Colores de la interfaz</h5>

                                <label class="texto mb-1" for="colorPrimarioHex">Color primario · HEX</label>
                                <div class="input-group mb-3">
                                    <input type="color" id="colorPrimarioPicker" class="form-control form-control-color"
                                           value="${not empty primario ? primario : (not empty applicationScope.temaPrimario ? applicationScope.temaPrimario : '#4A5D45')}"
                                           title="Elegir color primario">
                                    <input type="text" id="colorPrimarioHex" name="colorPrimario" class="form-control"
                                           placeholder="#4A5D45" maxlength="7"
                                           value="${not empty primario ? primario : (not empty applicationScope.temaPrimario ? applicationScope.temaPrimario : '#4A5D45')}" required>
                                </div>

                                <label class="texto mb-1" for="colorSecundarioHex">Color secundario / acento · HEX</label>
                                <div class="input-group mb-4">
                                    <input type="color" id="colorSecundarioPicker" class="form-control form-control-color"
                                           value="${not empty secundario ? secundario : (not empty applicationScope.temaSecundario ? applicationScope.temaSecundario : '#B89758')}"
                                           title="Elegir color secundario">
                                    <input type="text" id="colorSecundarioHex" name="colorSecundario" class="form-control"
                                           placeholder="#B89758" maxlength="7"
                                           value="${not empty secundario ? secundario : (not empty applicationScope.temaSecundario ? applicationScope.temaSecundario : '#B89758')}" required>
                                </div>

                                <div class="d-flex gap-2">
                                    <div id="muestraPrimario" class="btn flex-fill btn-primario">Primario</div>
                                    <div id="muestraSecundario" class="btn flex-fill btn-secundario-solido">Acento</div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- 2. Tarjeta: Vista Previa -->
                    <div class="col-md-6">
                        <div class="card shadow border-0 rounded-3 h-100 bg-white">
                            <div class="card-body">
                                <h5 class="fw-bold mb-3 texto">Vista previa</h5>

                                <div id="previewHeader" class="p-4 mb-3 btn-primario-solido rounded">
                                    <h4 class="mb-1">PERITOS MORELOS</h4>
                                    <small>Gestión y asignación judicial</small>
                                </div>

                                <div id="previewAcento" class="p-2 mb-4 btn-secundario-solido rounded">
                                    Identidad institucional vigente
                                </div>

                                <p class="texto-muted mb-2">Solicitudes en proceso</p>
                                <button type="button" id="previewBoton" class="btn btn-primario-solido">Asignar perito</button>

                                <p class="texto-muted mt-4 mb-0">La vista previa muestra los colores antes de guardar.</p>
                            </div>
                        </div>
                    </div>

                    <!-- 3. Tarjeta: Logotipo oficial -->
                    <div class="col-md-6">
                        <div class="card shadow border-0 rounded-3 h-100 bg-white">
                            <div class="card-body">
                                <h5 class="fw-bold mb-3 texto">Logotipo oficial</h5>
                                <p class="texto-muted mb-3">Carga o reemplaza el logotipo de la administración.</p>
                                <p id="nombreLogoTexto" class="texto-verde fw-bold mb-4" style="font-size: 0.9rem;">
                                    ${not empty applicationScope.temaLogoNombre ? applicationScope.temaLogoNombre : 'Sin archivo oficial adjunto'}
                                </p>
                                <input type="file" id="inputLogo" name="logoArchivo" accept="image/png,image/jpeg,image/webp" class="d-none">
                                <button type="button" class="btn btn-secundario" onclick="document.getElementById('inputLogo').click()">
                                    Cargar / reemplazar logotipo
                                </button>
                            </div>
                        </div>
                    </div>

                    <!-- 4. Tarjeta: Imágenes institucionales -->
                    <div class="col-md-6">
                        <div class="card shadow border-0 rounded-3 h-100 bg-white">
                            <div class="card-body">
                                <h5 class="fw-bold mb-3 texto">Imágenes institucionales</h5>
                                <p class="texto-muted mb-3">Actualiza las imágenes del acceso y encabezados.</p>
                                <p id="nombreImagenTexto" class="texto-muted mb-4" style="font-size: 0.9rem;">
                                    ${not empty applicationScope.temaImagenNombre ? applicationScope.temaImagenNombre : 'Selecciona una imagen institucional'}
                                </p>
                                <input type="file" id="inputImagen" name="imagenArchivo" accept="image/png,image/jpeg,image/webp" class="d-none">
                                <button type="button" class="btn btn-secundario" onclick="document.getElementById('inputImagen').click()">
                                    Cargar / reemplazar imágenes
                                </button>
                            </div>
                        </div>
                    </div>

                </div>

                <!-- Botones de acción finales -->
                <div class="mt-4 pt-2">
                    <button type="submit" class="btn btn-primario me-2">Revisar cambios</button>
                </div>
            </div>
        </form>

    </main>
</div>

<script>
    const hexRegex = /^#[0-9A-Fa-f]{6}$/;
    const primarioPicker = document.getElementById('colorPrimarioPicker');
    const primarioHex = document.getElementById('colorPrimarioHex');
    const secundarioPicker = document.getElementById('colorSecundarioPicker');
    const secundarioHex = document.getElementById('colorSecundarioHex');

    function aplicarPreviewColores() {
        const p = primarioHex.value.trim();
        const s = secundarioHex.value.trim();

        if (hexRegex.test(p)) {
            primarioPicker.value = p;
            document.getElementById('muestraPrimario').style.backgroundColor = p;
            document.getElementById('previewHeader').style.backgroundColor = p;
            document.getElementById('previewBoton').style.backgroundColor = p;
        }
        if (hexRegex.test(s)) {
            secundarioPicker.value = s;
            document.getElementById('muestraSecundario').style.backgroundColor = s;
            document.getElementById('previewAcento').style.backgroundColor = s;
        }
    }

    primarioPicker.addEventListener('input', () => {
        primarioHex.value = primarioPicker.value.toUpperCase();
        aplicarPreviewColores();
    });
    primarioHex.addEventListener('input', aplicarPreviewColores);

    secundarioPicker.addEventListener('input', () => {
        secundarioHex.value = secundarioPicker.value.toUpperCase();
        aplicarPreviewColores();
    });
    secundarioHex.addEventListener('input', aplicarPreviewColores);

    document.getElementById('inputLogo').addEventListener('change', function () {
        if (this.files && this.files[0]) {
            document.getElementById('nombreLogoTexto').textContent = 'Archivo seleccionado: ' + this.files[0].name;
        }
    });

    document.getElementById('inputImagen').addEventListener('change', function () {
        if (this.files && this.files[0]) {
            document.getElementById('nombreImagenTexto').textContent = 'Archivo seleccionado: ' + this.files[0].name;
        }
    });

    aplicarPreviewColores();
</script>
</body>
</html>