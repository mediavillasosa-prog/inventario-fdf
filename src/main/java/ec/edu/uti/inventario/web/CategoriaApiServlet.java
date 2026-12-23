// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.web;

import ec.edu.uti.inventario.repositorio.RepositorioBienes;
import ec.edu.uti.inventario.util.Json;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Lista de categorías en JSON para los selectores del prototipo. */
@WebServlet("/api/categorias")
public class CategoriaApiServlet extends HttpServlet {

    /** GET /api/categorias */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        Json.escribir(respuesta, HttpServletResponse.SC_OK, RepositorioBienes.categorias());
    }
}
