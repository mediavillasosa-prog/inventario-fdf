// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.util;

/** Utilidad para mostrar texto del usuario dentro de HTML sin riesgo de inyección (XSS). */
public final class Html {

    private Html() {
        // Clase de utilidad: no se instancia
    }

    /** Reemplaza los caracteres especiales de HTML; un valor nulo se convierte en texto vacío. */
    public static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;")   // siempre primero, para no escapar dos veces
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
