package ec.edu.uti.inventario.repositorio;

import ec.edu.uti.inventario.modelo.Bien;
import ec.edu.uti.inventario.modelo.Categoria;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class RepositorioBienes {
    private static final List<Categoria> CATEGORIAS = List.of(
            new Categoria(1, "Alimentos"),
            new Categoria(2, "Vestimenta"),
            new Categoria(3, "Hogar"),
            new Categoria(4, "Útiles escolares"),
            new Categoria(5, "Higiene"));

    private static final RepositorioBienes INSTANCIA = conDatosIniciales();

    private final List<Bien> bienes = Collections.synchronizedList(new ArrayList<>());
    private long ultimoId = 0;

    public static RepositorioBienes getInstancia() {
        return INSTANCIA;
    }

    public static List<Categoria> categorias() {
        return CATEGORIAS;
    }

    public List<Bien> listar(String texto, Integer categoriaId, String codigo) {
        String buscado = texto == null ? "" : texto.strip().toLowerCase(Locale.ROOT);
        synchronized (bienes) {
            return bienes.stream()
                    .filter(b -> buscado.isEmpty()
                            || b.getNombre().toLowerCase(Locale.ROOT).contains(buscado)
                            || b.getCodigo().toLowerCase(Locale.ROOT).contains(buscado))
                    .filter(b -> categoriaId == null || b.getCategoriaId() == categoriaId)
                    .filter(b -> codigo == null || codigo.isBlank() || b.getCodigo().equalsIgnoreCase(codigo.strip()))
                    .toList();
        }
    }

    public List<Bien> listar() {
        return listar(null, null, null);
    }

    public Optional<Bien> buscar(long id) {
        synchronized (bienes) {
            return bienes.stream().filter(b -> b.getId() == id).findFirst();
        }
    }

    public Bien agregar(Bien bien) {
        synchronized (bienes) {
            verificarCodigo(bien.getCodigo(), 0);
            Bien guardado = bien.conId(++ultimoId);
            bienes.add(guardado);
            return guardado;
        }
    }

    public Optional<Bien> actualizar(long id, Bien datos) {
        synchronized (bienes) {
            for (int i = 0; i < bienes.size(); i++) {
                if (bienes.get(i).getId() == id) {
                    verificarCodigo(datos.getCodigo(), id);
                    Bien guardado = datos.conId(id);
                    bienes.set(i, guardado);
                    return Optional.of(guardado);
                }
            }
            return Optional.empty();
        }
    }

    public boolean eliminar(long id) {
        return bienes.removeIf(b -> b.getId() == id);
    }

    private void verificarCodigo(String codigo, long idPropio) {
        boolean repetido = bienes.stream()
                .anyMatch(b -> b.getId() != idPropio && b.getCodigo().equalsIgnoreCase(codigo));
        if (repetido) {
            throw new CodigoDuplicadoException(codigo);
        }
    }

    private static RepositorioBienes conDatosIniciales() {
        RepositorioBienes r = new RepositorioBienes();
        r.sembrar("ALI-001", "Arroz blanco", 1, 50, "Kilogramos", "Nuevo");
        r.sembrar("ALI-002", "Aceite vegetal", 1, 30, "Litros", "Nuevo");
        r.sembrar("ALI-003", "Leche en polvo", 1, 25, "Cajas", "Nuevo");
        r.sembrar("ALI-004", "Frijol seco", 1, 40, "Kilogramos", "Nuevo");
        r.sembrar("VES-005", "Ropa infantil", 2, 60, "Unidades", "Buen estado");
        r.sembrar("HOG-006", "Cobijas térmicas", 3, 20, "Unidades", "Nuevo");
        r.sembrar("EDU-007", "Cuadernos escolares", 4, 80, "Unidades", "Nuevo");
        r.sembrar("HIG-008", "Kit de aseo personal", 5, 35, "Unidades", "Nuevo");
        r.sembrar("ALI-009", "Azúcar morena", 1, 45, "Kilogramos", "Nuevo");
        r.sembrar("ALI-010", "Fideos", 1, 70, "Cajas", "Nuevo");
        r.sembrar("VES-011", "Zapatos escolares", 2, 30, "Unidades", "Buen estado");
        r.sembrar("VES-012", "Abrigos de invierno", 2, 25, "Unidades", "Buen estado");
        r.sembrar("HOG-013", "Sábanas", 3, 40, "Unidades", "Nuevo");
        r.sembrar("EDU-014", "Mochilas escolares", 4, 45, "Unidades", "Nuevo");
        r.sembrar("HIG-015", "Jabón de tocador", 5, 90, "Unidades", "Nuevo");
        r.sembrar("HIG-016", "Pasta dental", 5, 55, "Unidades", "Nuevo");
        return r;
    }

    private void sembrar(String codigo, String nombre, int categoriaId, int cantidad, String unidad, String estado) {
        agregar(new Bien(0, codigo, nombre, categoriaId, cantidad, unidad, estado, null, null, null, null, null));
    }
}
