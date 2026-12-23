// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Fecha y hora del servidor, siempre en la zona horaria de Ecuador. */
public final class Reloj {

    private static final ZoneId ZONA = ZoneId.of("America/Guayaquil");
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private Reloj() {
        // Clase de utilidad: no se instancia
    }

    /** Fecha y hora actual con formato legible. */
    public static String ahora() {
        return LocalDateTime.now(ZONA).format(FORMATO);
    }

    /** Fecha actual, usada para rechazar recepciones futuras. */
    public static LocalDate hoy() {
        return LocalDate.now(ZONA);
    }
}
