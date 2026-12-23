# Inventario de la Fundación Familia de Familias

Autor: Jesus Yair Mediavilla Sosa

Aplicación web con Servlets (Jakarta EE, Tomcat 10.1) para registrar y consultar bienes donados.
Los datos se guardan en memoria: se reinician al detener Tomcat.

## Requisitos
- JDK 21
- Apache Tomcat 10.1
- Maven 3.9 (o el incluido en IntelliJ IDEA)

## Cómo ejecutarla
1. `mvn package` compila, ejecuta las pruebas unitarias y genera `target/inventario.war`.
2. Copie `inventario.war` en la carpeta `webapps` de Tomcat e inícielo.
3. Abra http://localhost:8080/inventario/

El contexto debe llamarse `/inventario`, porque el prototipo usa esa ruta.

## Rutas
| Ruta | Método | Función |
|---|---|---|
| `/bienvenida?nombre=` | GET | Saludo y fecha del servidor |
| `/ciclo` | GET | Ciclo de vida del Servlet (ver el registro de Tomcat) |
| `/bienes` | GET, POST | Listado y registro desde el formulario (PRG) |
| `/api/bienes` | GET, POST | Lista (filtros `q`, `categoriaId`, `codigo`) y registro en JSON |
| `/api/bienes/{id}` | GET, PUT, DELETE | Detalle, actualización y eliminación |
| `/api/categorias` | GET | Categorías |
| `/api/resumen` | GET | Resumen de existencias |
| `/pruebas/fallo` | GET | Provoca un error 500; solo con `-Dinventario.pruebas=true` |

## Organización
- `modelo`: Bien y Categoria.
- `servicio`: ValidadorBien, con las reglas comunes al formulario y a la API.
- `repositorio`: RepositorioBienes, lista sincronizada en memoria.
- `filtro`: CodificacionFilter (UTF-8).
- `web`: Servlets. Las vistas JSP están en `WEB-INF/vistas`.
