<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Autor: Jesus Yair Mediavilla Sosa | Fecha: 22/12/2026 --%>
<%-- Vista: listado generado en el servidor. c:out escapa los datos del usuario --%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Bienes registrados - Inventario FDF</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="estilos.css">
</head>
<body>
    <header>
        <nav class="navbar navbar-expand navbar-dark barra" aria-label="Navegación principal">
            <div class="container flex-wrap">
                <a class="navbar-brand fw-bold" href="index.html">Inventario FDF <small>Fundación Familia de Familias</small></a>
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item"><a class="nav-link" href="index.html">Inicio</a></li>
                    <li class="nav-item"><a class="nav-link" href="bienes.html">Bienes</a></li>
                    <li class="nav-item"><a class="nav-link" href="ingreso.html">Registrar ingreso</a></li>
                </ul>
            </div>
        </nav>
    </header>
    <main class="container py-4 py-md-5">
        <c:if test="${not empty aviso}">
            <div class="alert alert-success estado-caja" role="status"><c:out value="${aviso}"/></div>
        </c:if>
        <div class="tarjeta p-3 p-md-4">
            <h1 class="h3">Bienes registrados</h1>
            <p class="text-secondary">Listado generado por BienServlet. Fecha del servidor: <c:out value="${ahora}"/></p>
            <div class="table-responsive">
                <table class="table table-hover align-middle tabla-fdf">
                    <thead>
                        <tr>
                            <th scope="col">Código</th>
                            <th scope="col">Nombre del bien</th>
                            <th scope="col">Categoría</th>
                            <th scope="col">Cantidad</th>
                            <th scope="col">Estado</th>
                            <th scope="col">Recepción</th>
                            <th scope="col">Donante</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="bien" items="${bienes}">
                            <tr>
                                <td><c:out value="${bien.codigo}"/></td>
                                <td><c:out value="${bien.nombre}"/></td>
                                <td><c:out value="${categorias[bien.categoriaId]}"/></td>
                                <td><c:out value="${bien.cantidad} ${bien.unidad}"/></td>
                                <td><c:out value="${bien.estado}"/></td>
                                <td><c:out value="${bien.fecha}" default="Sin dato"/></td>
                                <td><c:out value="${bien.donante}" default="Sin dato"/></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            <a class="btn btn-primary" href="ingreso.html">Registrar otro bien</a>
        </div>
    </main>
</body>
</html>
