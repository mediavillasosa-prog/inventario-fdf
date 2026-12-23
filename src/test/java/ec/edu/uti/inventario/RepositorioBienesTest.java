// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario;

import ec.edu.uti.inventario.modelo.Bien;
import ec.edu.uti.inventario.repositorio.CodigoDuplicadoException;
import ec.edu.uti.inventario.repositorio.RepositorioBienes;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas del almacén en memoria, incluido el acceso simultáneo. */
class RepositorioBienesTest {

    private final RepositorioBienes repositorio = new RepositorioBienes();

    private static Bien bien(String codigo) {
        return new Bien(0, codigo, "Bien " + codigo, 1, 10, "Cajas", "Nuevo", null, null, null, null, null);
    }

    @Test
    void agregaBuscaActualizaYElimina() {
        long id = repositorio.agregar(bien("AAA-001")).getId();
        assertTrue(repositorio.buscar(id).isPresent());
        assertEquals("AAA-002", repositorio.actualizar(id, bien("AAA-002")).orElseThrow().getCodigo());
        assertTrue(repositorio.eliminar(id));
        assertFalse(repositorio.eliminar(id));
        assertTrue(repositorio.actualizar(id, bien("AAA-003")).isEmpty());
    }

    @Test
    void rechazaCodigoRepetidoPeroPermiteConservarElPropio() {
        long id = repositorio.agregar(bien("AAA-001")).getId();
        repositorio.agregar(bien("AAA-002"));
        assertThrows(CodigoDuplicadoException.class, () -> repositorio.agregar(bien("AAA-001")));
        assertThrows(CodigoDuplicadoException.class, () -> repositorio.actualizar(id, bien("AAA-002")));
        assertTrue(repositorio.actualizar(id, bien("AAA-001")).isPresent());
    }

    @Test
    void conVeinteHilosSoloUnoGuardaElMismoCodigo() throws InterruptedException {
        AtomicInteger rechazados = new AtomicInteger();
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService hilos = Executors.newFixedThreadPool(20);
        for (int i = 0; i < 20; i++) {
            hilos.submit(() -> {
                salida.await();
                try {
                    repositorio.agregar(bien("AAA-001"));
                } catch (CodigoDuplicadoException error) {
                    rechazados.incrementAndGet();
                }
                return null;
            });
        }
        salida.countDown();
        hilos.shutdown();
        assertTrue(hilos.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(1, repositorio.listar().size());
        assertEquals(19, rechazados.get());
    }

    @Test
    void filtraPorTextoCategoriaYCodigo() {
        repositorio.agregar(bien("AAA-001"));
        repositorio.agregar(bien("BBB-002"));
        assertEquals(1, repositorio.listar("bbb", null, null).size());
        assertEquals(2, repositorio.listar("", 1, "").size());
        assertEquals(0, repositorio.listar(null, 2, null).size());
        assertEquals(1, repositorio.listar(null, null, "aaa-001").size());
    }
}
