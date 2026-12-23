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

public final class Json {
    private static final Gson GSON = new Gson();

    private Json() {
    }

    public static void escribir(HttpServletResponse respuesta, int estado, Object cuerpo) throws IOException {
        respuesta.setStatus(estado);
        respuesta.setContentType("application/json;charset=UTF-8");
        respuesta.getWriter().write(GSON.toJson(cuerpo));
    }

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

    public static Map<String, String> leer(HttpServletRequest peticion) throws IOException {
        JsonElement raiz = JsonParser.parseReader(peticion.getReader());
        if (!raiz.isJsonObject()) {
            throw new JsonParseException("Se esperaba un objeto JSON");
        }
        JsonObject objeto = raiz.getAsJsonObject();
        Map<String, String> datos = new HashMap<>();
        for (Map.Entry<String, JsonElement> campo : objeto.entrySet()) {
            if (campo.getValue().isJsonPrimitive()) {
                datos.put(campo.getKey(), campo.getValue().getAsString());
            }
        }
        return datos;
    }
}
