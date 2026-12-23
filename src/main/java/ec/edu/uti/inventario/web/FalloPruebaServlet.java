// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Provoca un fallo a propósito para comprobar la página de error 500.
 * Solo funciona si Tomcat se inicia con -Dinventario.pruebas=true; en otro caso responde 404.
 */
@WebServlet("/pruebas/fallo")
public class FalloPruebaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        if (!Boolean.getBoolean("inventario.pruebas")) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        throw new IllegalStateException("Fallo provocado para la prueba");
    }
}
