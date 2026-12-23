// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.web;

import ec.edu.uti.inventario.modelo.Bien;
import ec.edu.uti.inventario.modelo.Categoria;
import ec.edu.uti.inventario.repositorio.RepositorioBienes;
import ec.edu.uti.inventario.util.Json;
import ec.edu.uti.inventario.util.Reloj;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Devuelve en JSON el resumen de existencias que muestra el panel de inicio. */
@WebServlet("/api/resumen")
public class ResumenServlet extends HttpServlet {

    /** Total de una categoría. */
    private record Fila(String categoria, int bienes, int unidades) { }

    /** Resumen completo; "generado" es la fecha del servidor. */
    private record Resumen(int totalBienes, int totalUnidades, List<Fila> categorias, String generado) { }

    /** GET /api/resumen */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        // Se trabaja sobre una sola lectura para que los totales sean coherentes entre sí
        List<Bien> bienes = RepositorioBienes.getInstancia().listar();
        List<Fila> filas = new ArrayList<>();
        for (Categoria categoria : RepositorioBienes.categorias()) {
            List<Bien> propios = bienes.stream().filter(b -> b.getCategoriaId() == categoria.getId()).toList();
            filas.add(new Fila(categoria.getNombre(), propios.size(), sumar(propios)));
        }
        Json.escribir(respuesta, HttpServletResponse.SC_OK,
                new Resumen(bienes.size(), sumar(bienes), filas, Reloj.ahora()));
    }

    /** Suma las cantidades de una lista de bienes. */
    private static int sumar(List<Bien> bienes) {
        return bienes.stream().mapToInt(Bien::getCantidad).sum();
    }
}
