// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.servicio;

import ec.edu.uti.inventario.modelo.Bien;
import ec.edu.uti.inventario.repositorio.RepositorioBienes;
import ec.edu.uti.inventario.util.Reloj;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Reglas de validación del servidor. El formulario HTML y la API JSON usan las mismas,
 * porque la validación del navegador se puede omitir (por ejemplo, con curl).
 */
public class ValidadorBien {

    public static final int CANTIDAD_MINIMA = 1;
    public static final int CANTIDAD_MAXIMA = 1000;

    private static final Pattern CODIGO = Pattern.compile("[A-Z]{3}-[0-9]{3}");
    private static final Pattern CORREO = Pattern.compile("[^@\\s]+@[^@\\s.]+(\\.[^@\\s.]+)+");
    private static final Pattern TELEFONO = Pattern.compile("[0-9]{10}");
    private static final Pattern ENTERO = Pattern.compile("-?[0-9]{1,9}");
    private static final List<String> UNIDADES = List.of("Unidades", "Kilogramos", "Litros", "Cajas");
    private static final List<String> ESTADOS = List.of("Nuevo", "Buen estado");

    /** Resultado: errores por campo y, si no hay ninguno, el bien listo para guardar. */
    public record Resultado(Map<String, String> errores, Bien bien) {
        public boolean esValido() {
            return errores.isEmpty();
        }
    }

    /** Valida los datos recibidos como texto, sin importar si vienen del formulario o de JSON. */
    public Resultado validar(Map<String, String> datos) {
        Map<String, String> errores = new LinkedHashMap<>();

        String codigo = texto(datos, "codigo").toUpperCase(Locale.ROOT);
        if (!CODIGO.matcher(codigo).matches()) {
            errores.put("codigo", "Use el formato AAA-000 (tres letras, guion y tres números).");
        }

        String nombre = texto(datos, "nombre");
        validarLargo(errores, "nombre", nombre, 3, 60);

        Integer categoriaId = entero(texto(datos, "categoriaId"));
        boolean existe = categoriaId != null
                && RepositorioBienes.categorias().stream().anyMatch(c -> c.getId() == categoriaId);
        if (!existe) {
            errores.put("categoriaId", "Seleccione una categoría válida.");
        }

        Integer cantidad = entero(texto(datos, "cantidad"));
        if (cantidad == null || cantidad < CANTIDAD_MINIMA || cantidad > CANTIDAD_MAXIMA) {
            errores.put("cantidad", "Ingrese un número entero entre " + CANTIDAD_MINIMA + " y " + CANTIDAD_MAXIMA + ".");
        }

        String unidad = texto(datos, "unidad");
        if (!UNIDADES.contains(unidad)) {
            errores.put("unidad", "Seleccione una unidad válida.");
        }

        String estado = texto(datos, "estado");
        if (!ESTADOS.contains(estado)) {
            errores.put("estado", "Seleccione el estado físico del bien.");
        }

        String fecha = texto(datos, "fecha");
        validarFecha(errores, fecha);

        String donante = texto(datos, "donante");
        validarLargo(errores, "donante", donante, 3, 100);

        String correo = texto(datos, "correo");
        if (correo.length() > 100 || !CORREO.matcher(correo).matches()) {
            errores.put("correo", "Ingrese un correo válido.");
        }

        String telefono = texto(datos, "telefono");
        if (!TELEFONO.matcher(telefono).matches()) {
            errores.put("telefono", "Ingrese exactamente 10 dígitos.");
        }

        String observaciones = texto(datos, "observaciones");
        if (observaciones.length() > 200) {
            errores.put("observaciones", "Use como máximo 200 caracteres.");
        }

        if (!errores.isEmpty()) {
            return new Resultado(errores, null);
        }
        return new Resultado(errores, new Bien(0, codigo, nombre, categoriaId, cantidad, unidad, estado,
                fecha, donante, correo, telefono, observaciones));
    }

    /** Devuelve el valor sin espacios sobrantes; si falta, texto vacío. */
    private static String texto(Map<String, String> datos, String campo) {
        String valor = datos.get(campo);
        return valor == null ? "" : valor.strip();
    }

    /** Convierte a entero; devuelve null si no lo es (evita la excepción NumberFormatException). */
    private static Integer entero(String valor) {
        return ENTERO.matcher(valor).matches() ? Integer.valueOf(valor) : null;
    }

    /** Comprueba el largo mínimo y máximo de un texto. */
    private static void validarLargo(Map<String, String> errores, String campo, String valor, int minimo, int maximo) {
        if (valor.length() < minimo || valor.length() > maximo) {
            errores.put(campo, "Debe tener entre " + minimo + " y " + maximo + " caracteres.");
        }
    }

    /** La fecha debe existir en el calendario y no puede ser futura. */
    private static void validarFecha(Map<String, String> errores, String fecha) {
        try {
            if (LocalDate.parse(fecha).isAfter(Reloj.hoy())) {
                errores.put("fecha", "La fecha de recepción no puede ser futura.");
            }
        } catch (DateTimeParseException error) {
            errores.put("fecha", "Ingrese una fecha válida (AAAA-MM-DD).");
        }
    }
}
