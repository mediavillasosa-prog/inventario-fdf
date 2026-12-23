package ec.edu.uti.inventario.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class Reloj {
    private static final ZoneId ZONA = ZoneId.of("America/Guayaquil");
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private Reloj() {
    }

    public static String ahora() {
        return LocalDateTime.now(ZONA).format(FORMATO);
    }

    public static LocalDate hoy() {
        return LocalDate.now(ZONA);
    }
}
