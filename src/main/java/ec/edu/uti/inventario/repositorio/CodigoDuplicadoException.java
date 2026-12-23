package ec.edu.uti.inventario.repositorio;

public class CodigoDuplicadoException extends RuntimeException {
    public CodigoDuplicadoException(String codigo) {
        super("El código " + codigo + " ya existe en el inventario.");
    }
}
