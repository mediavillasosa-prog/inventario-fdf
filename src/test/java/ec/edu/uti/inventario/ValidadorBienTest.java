// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario;

import ec.edu.uti.inventario.servicio.ValidadorBien;
import ec.edu.uti.inventario.util.Reloj;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de las reglas de validación: valores normales, límite y erróneos. */
class ValidadorBienTest {

    private final ValidadorBien validador = new ValidadorBien();

    /** Datos correctos que cada prueba modifica en un solo campo. */
    static Map<String, String> datosValidos() {
        return new HashMap<>(Map.of(
                "codigo", "ALI-017", "nombre", "Piñas en almíbar", "categoriaId", "1", "cantidad", "15",
                "unidad", "Cajas", "estado", "Nuevo", "fecha", "2026-12-01",
                "donante", "María Muñoz", "correo", "maria@ejemplo.com", "telefono", "0991234567"));
    }

    @Test
    void aceptaDatosValidosYConservaTildes() {
        ValidadorBien.Resultado resultado = validador.validar(datosValidos());
        assertTrue(resultado.esValido());
        assertEquals("Piñas en almíbar", resultado.bien().getNombre());
    }

    @ParameterizedTest
    @CsvSource({"cantidad,1", "cantidad,1000", "nombre,Pan", "codigo,ali-017", "categoriaId,5"})
    void aceptaValoresLimite(String campo, String valor) {
        Map<String, String> datos = datosValidos();
        datos.put(campo, valor);
        assertTrue(validador.validar(datos).esValido());
    }

    @ParameterizedTest
    @CsvSource({"cantidad,0", "cantidad,1001", "cantidad,-5", "cantidad,2.5", "cantidad,abc", "cantidad,99999999999",
            "codigo,ALI17", "nombre,ab", "nombre,'   '", "categoriaId,6", "unidad,Toneladas", "estado,Roto",
            "fecha,2026-02-30", "fecha,ayer", "correo,sin-arroba", "correo,a@b", "telefono,099123"})
    void rechazaValoresErroneos(String campo, String valor) {
        Map<String, String> datos = datosValidos();
        datos.put(campo, valor);
        assertEquals(Set.of(campo), validador.validar(datos).errores().keySet());
    }

    @Test
    void aceptaFechaDeHoyYRechazaLaDeManana() {
        Map<String, String> datos = datosValidos();
        datos.put("fecha", Reloj.hoy().toString());
        assertTrue(validador.validar(datos).esValido());
        datos.put("fecha", Reloj.hoy().plusDays(1).toString());
        assertEquals(Set.of("fecha"), validador.validar(datos).errores().keySet());
    }

    @Test
    void sinDatosInformaTodosLosCamposObligatorios() {
        assertEquals(10, validador.validar(Map.of()).errores().size());
    }
}
