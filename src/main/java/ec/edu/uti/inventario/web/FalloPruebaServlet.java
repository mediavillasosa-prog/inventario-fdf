package ec.edu.uti.inventario.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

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
