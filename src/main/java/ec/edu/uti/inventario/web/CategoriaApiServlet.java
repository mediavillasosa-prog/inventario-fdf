package ec.edu.uti.inventario.web;

import ec.edu.uti.inventario.repositorio.RepositorioBienes;
import ec.edu.uti.inventario.util.Json;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/categorias")
public class CategoriaApiServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        Json.escribir(respuesta, HttpServletResponse.SC_OK, RepositorioBienes.categorias());
    }
}
