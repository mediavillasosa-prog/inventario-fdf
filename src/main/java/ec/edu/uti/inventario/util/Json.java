// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.util;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Lectura y escritura de JSON con Gson. */
public final class Json {

    private static final Gson GSON = new Gson();

    private Json() {
        // Clase de utilidad: no se instancia
    }

    /** Escribe un objeto como JSON con el código de estado indicado. */
    public static void escribir(HttpServletResponse respuesta, int estado, Object cuerpo) throws IOException {
        respuesta.setStatus(estado);
        respuesta.setContentType("application/json;charset=UTF-8");
        respuesta.getWriter().write(GSON.toJson(cuerpo));
    }

    /** Escribe un error con formato uniforme: estado, mensaje y, si hay, los errores por campo. */
    public static void error(HttpServletResponse respuesta, int estado, String mensaje, Map<String, String> errores)
            throws IOException {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("estado", estado);
        cuerpo.put("mensaje", mensaje);
        if (!errores.isEmpty()) {
            cuerpo.put("errores", errores);
        }
        escribir(respuesta, estado, cuerpo);
    }

    /** Lee un objeto JSON plano como mapa de textos; lanza JsonParseException si no lo es. */
    public static Map<String, String> leer(HttpServletRequest peticion) throws IOException {
        JsonElement raiz = JsonParser.parseReader(peticion.getReader());
        if (!raiz.isJsonObject()) {
            throw new JsonParseException("Se esperaba un objeto JSON");
        }
        JsonObject objeto = raiz.getAsJsonObject();
        Map<String, String> datos = new HashMap<>();
        for (Map.Entry<String, JsonElement> campo : objeto.entrySet()) {
            // Los valores nulos u objetos anidados se omiten y el validador los trata como faltantes
            if (campo.getValue().isJsonPrimitive()) {
                datos.put(campo.getKey(), campo.getValue().getAsString());
            }
        }
        return datos;
    }
}
