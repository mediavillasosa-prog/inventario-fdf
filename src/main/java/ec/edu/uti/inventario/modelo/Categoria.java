package ec.edu.uti.inventario.modelo;

public class Categoria {
    private final int id;
    private final String nombre;

    public Categoria(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
}
