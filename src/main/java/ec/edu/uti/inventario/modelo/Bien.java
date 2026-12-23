// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.modelo;

/**
 * Bien donado a la fundación. Es inmutable: varios hilos pueden leerlo sin riesgo,
 * y para modificarlo se crea otro objeto.
 */
public class Bien {

    private final long id;
    private final String codigo;
    private final String nombre;
    private final int categoriaId;
    private final int cantidad;
    private final String unidad;
    private final String estado;
    private final String fecha;          // fecha de recepción en formato AAAA-MM-DD
    private final String donante;
    private final String correo;
    private final String telefono;
    private final String observaciones;

    public Bien(long id, String codigo, String nombre, int categoriaId, int cantidad, String unidad, String estado,
                String fecha, String donante, String correo, String telefono, String observaciones) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoriaId = categoriaId;
        this.cantidad = cantidad;
        this.unidad = unidad;
        this.estado = estado;
        this.fecha = fecha;
        this.donante = donante;
        this.correo = correo;
        this.telefono = telefono;
        this.observaciones = observaciones;
    }

    /** Copia del bien con el id asignado por el repositorio. */
    public Bien conId(long nuevoId) {
        return new Bien(nuevoId, codigo, nombre, categoriaId, cantidad, unidad, estado,
                fecha, donante, correo, telefono, observaciones);
    }

    public long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getCategoriaId() { return categoriaId; }
    public int getCantidad() { return cantidad; }
    public String getUnidad() { return unidad; }
    public String getEstado() { return estado; }
    public String getFecha() { return fecha; }
    public String getDonante() { return donante; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getObservaciones() { return observaciones; }
}
