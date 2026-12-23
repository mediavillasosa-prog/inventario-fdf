// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.web;

import com.google.gson.JsonParseException;
import ec.edu.uti.inventario.modelo.Bien;
import ec.edu.uti.inventario.repositorio.CodigoDuplicadoException;
import ec.edu.uti.inventario.repositorio.RepositorioBienes;
import ec.edu.uti.inventario.servicio.ValidadorBien;
import ec.edu.uti.inventario.util.Json;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** API REST de bienes en JSON: /api/bienes y /api/bienes/{id}. */
@WebServlet("/api/bienes/*")
public class BienApiServlet extends HttpServlet {

    private static final Logger REGISTRO = Logger.getLogger(BienApiServlet.class.getName());

    private final RepositorioBienes repositorio = RepositorioBienes.getInstancia();
    private final ValidadorBien validador = new ValidadorBien();

    /** Error previsto de la petición; service() lo convierte en respuesta JSON. */
    private static class ErrorApi extends RuntimeException {
        private final int estado;
        private final transient Map<String, String> errores;

        ErrorApi(int estado, String mensaje, Map<String, String> errores) {
            super(mensaje);
            this.estado = estado;
            this.errores = errores;
        }

        ErrorApi(int estado, String mensaje) {
            this(estado, mensaje, Map.of());
        }
    }

    /** Punto único de manejo de errores: el detalle va al registro, nunca al cliente. */
    @Override
    protected void service(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        try {
            super.service(peticion, respuesta);
        } catch (ErrorApi error) {
            Json.error(respuesta, error.estado, error.getMessage(), error.errores);
        } catch (CodigoDuplicadoException error) {
            Json.error(respuesta, HttpServletResponse.SC_CONFLICT, error.getMessage(), Map.of());
        } catch (RuntimeException error) {
            REGISTRO.log(Level.SEVERE, "Error no previsto en la API", error);
            Json.error(respuesta, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Ocurrió un error interno. Intente más tarde.", Map.of());
        }
    }

    /** GET: lista (con filtros q, categoriaId y codigo) o detalle por id. */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        if (esColeccion(peticion)) {
            Json.escribir(respuesta, HttpServletResponse.SC_OK, repositorio.listar(
                    peticion.getParameter("q"), leerCategoria(peticion), peticion.getParameter("codigo")));
        } else {
            long id = leerId(peticion);
            Json.escribir(respuesta, HttpServletResponse.SC_OK, exigir(repositorio.buscar(id), id));
        }
    }

    /** POST /api/bienes: crea un bien y responde 201 con la cabecera Location. */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        if (!esColeccion(peticion)) {
            respuesta.setHeader("Allow", "GET, PUT, DELETE");
            throw new ErrorApi(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Para crear un bien use /api/bienes.");
        }
        Bien guardado = repositorio.agregar(leerBien(peticion));
        respuesta.setHeader("Location", peticion.getContextPath() + "/api/bienes/" + guardado.getId());
        Json.escribir(respuesta, HttpServletResponse.SC_CREATED, guardado);
    }

    /** PUT /api/bienes/{id}: reemplaza todos los datos del bien. */
    @Override
    protected void doPut(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        long id = exigirId(peticion);
        Json.escribir(respuesta, HttpServletResponse.SC_OK,
                exigir(repositorio.actualizar(id, leerBien(peticion)), id));
    }

    /** DELETE /api/bienes/{id}: elimina y responde 204, sin cuerpo. */
    @Override
    protected void doDelete(HttpServletRequest peticion, HttpServletResponse respuesta) {
        long id = exigirId(peticion);
        if (!repositorio.eliminar(id)) {
            throw noEncontrado(id);
        }
        respuesta.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    /** Indica si la ruta es /api/bienes, sin id. */
    private static boolean esColeccion(HttpServletRequest peticion) {
        String ruta = peticion.getPathInfo();
        return ruta == null || ruta.equals("/");
    }

    /** PUT y DELETE necesitan un id en la ruta. */
    private static long exigirId(HttpServletRequest peticion) {
        if (esColeccion(peticion)) {
            throw new ErrorApi(HttpServletResponse.SC_BAD_REQUEST, "Indique el id del bien en la ruta.");
        }
        return leerId(peticion);
    }

    /** Obtiene el id numérico de la ruta /{id}. */
    private static long leerId(HttpServletRequest peticion) {
        try {
            return Long.parseLong(peticion.getPathInfo().substring(1));
        } catch (NumberFormatException error) {
            throw new ErrorApi(HttpServletResponse.SC_BAD_REQUEST, "El id debe ser un número entero.");
        }
    }

    /** Lee el filtro de categoría; vacío significa todas. */
    private static Integer leerCategoria(HttpServletRequest peticion) {
        String valor = peticion.getParameter("categoriaId");
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(valor.strip());
        } catch (NumberFormatException error) {
            throw new ErrorApi(HttpServletResponse.SC_BAD_REQUEST, "La categoría debe ser un número entero.");
        }
    }

    /** Lee y valida el cuerpo JSON: 415 si no es JSON, 400 si está mal formado o tiene datos inválidos. */
    private Bien leerBien(HttpServletRequest peticion) throws IOException {
        String tipo = peticion.getContentType();
        if (tipo == null || !tipo.toLowerCase().startsWith("application/json")) {
            throw new ErrorApi(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Envíe los datos como application/json.");
        }
        Map<String, String> datos;
        try {
            datos = Json.leer(peticion);
        } catch (JsonParseException error) {
            throw new ErrorApi(HttpServletResponse.SC_BAD_REQUEST, "El cuerpo no es un objeto JSON válido.");
        }
        ValidadorBien.Resultado resultado = validador.validar(datos);
        if (!resultado.esValido()) {
            throw new ErrorApi(HttpServletResponse.SC_BAD_REQUEST, "Hay datos inválidos.", resultado.errores());
        }
        return resultado.bien();
    }

    /** Devuelve el bien o responde 404 si no existe. */
    private static Bien exigir(Optional<Bien> bien, long id) {
        return bien.orElseThrow(() -> noEncontrado(id));
    }

    private static ErrorApi noEncontrado(long id) {
        return new ErrorApi(HttpServletResponse.SC_NOT_FOUND, "No existe un bien con id " + id + ".");
    }
}
