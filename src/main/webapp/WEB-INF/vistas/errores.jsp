<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Autor: Jesus Yair Mediavilla Sosa | Fecha: 22/12/2026 --%>
<%-- Vista: errores de validación del servidor (400) o código repetido (409) --%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Revise los datos - Inventario FDF</title>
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
        <div class="tarjeta p-3 p-md-4">
            <h1 class="h3">No se guardó el registro</h1>
            <p>Corrija estos datos y vuelva a enviar el formulario:</p>
            <div class="alert alert-danger estado-caja" role="alert">
                <ul class="mb-0">
                    <c:forEach var="error" items="${errores}">
                        <li><strong><c:out value="${error.key}"/>:</strong> <c:out value="${error.value}"/></li>
                    </c:forEach>
                </ul>
            </div>
            <%-- Volver atrás conserva lo que la persona ya había escrito --%>
            <button type="button" class="btn btn-primary" onclick="history.back()">Volver al formulario</button>
        </div>
    </main>
</body>
</html>
