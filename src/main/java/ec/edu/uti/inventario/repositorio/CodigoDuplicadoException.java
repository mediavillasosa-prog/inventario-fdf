// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.repositorio;

/** Se lanza al guardar un bien con un código que ya usa otro; la web la traduce a HTTP 409. */
public class CodigoDuplicadoException extends RuntimeException {

    public CodigoDuplicadoException(String codigo) {
        super("El código " + codigo + " ya existe en el inventario.");
    }
}
