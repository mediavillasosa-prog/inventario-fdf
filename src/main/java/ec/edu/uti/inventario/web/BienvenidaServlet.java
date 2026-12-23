// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.web;

import ec.edu.uti.inventario.util.Html;
import ec.edu.uti.inventario.util.Reloj;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Primer Servlet dinámico: saluda por nombre y muestra la fecha del servidor. */
@WebServlet("/bienvenida")
public class BienvenidaServlet extends HttpServlet {

    private static final int LARGO_MAXIMO = 60;

    /** GET /bienvenida?nombre=...  Sin nombre saluda a "visitante". */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        String nombre = peticion.getParameter("nombre");
        if (nombre == null || nombre.isBlank()) {
            nombre = "visitante";
        }
        nombre = nombre.strip();

        // Un nombre demasiado largo es un error del cliente: 400
        if (nombre.length() > LARGO_MAXIMO) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "El nombre no puede superar " + LARGO_MAXIMO + " caracteres.");
            return;
        }

        respuesta.setContentType("text/html;charset=UTF-8");
        // El parámetro se escapa antes de escribirlo en la página
        respuesta.getWriter().printf("""
                <!DOCTYPE html>
                <html lang="es">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Bienvenida - Inventario FDF</title>
                    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
                    <link rel="stylesheet" href="estilos.css">
                </head>
                <body>
                    <main class="container py-5">
                        <section class="portada p-4 p-md-5 mb-4">
                            <h1>¡Hola, %s!</h1>
                            <p class="lead mb-0">Bienvenido al inventario de la Fundación Familia de Familias.</p>
                        </section>
                        <p>Fecha del servidor: <strong>%s</strong></p>
                        <a class="btn btn-primary" href="index.html">Ir al panel</a>
                    </main>
                </body>
                </html>
                """, Html.escapar(nombre), Reloj.ahora());
    }
}
