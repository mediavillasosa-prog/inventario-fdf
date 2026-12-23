// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.web;

import ec.edu.uti.inventario.util.Reloj;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

/** Muestra el ciclo de vida: init (una vez), doGet (por petición) y destroy (al retirar la aplicación). */
@WebServlet("/ciclo")
public class CicloServlet extends HttpServlet {

    private static final Logger REGISTRO = Logger.getLogger(CicloServlet.class.getName());

    // Una sola instancia atiende todos los hilos, por eso el contador es atómico
    private final AtomicInteger peticiones = new AtomicInteger();
    private String inicio;

    /** Tomcat lo llama una sola vez, antes de la primera petición. */
    @Override
    public void init() {
        inicio = Reloj.ahora();
        REGISTRO.info("[CicloServlet] init: instancia creada el " + inicio);
    }

    /** Se ejecuta en cada petición GET, sobre la misma instancia. */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        int numero = peticiones.incrementAndGet();
        REGISTRO.info("[CicloServlet] doGet: petición " + numero + " en el hilo " + Thread.currentThread().getName());

        respuesta.setContentType("text/plain;charset=UTF-8");
        respuesta.getWriter().printf("Servlet iniciado: %s%nPeticiones atendidas: %d%nInstancia: %s%n",
                inicio, numero, Integer.toHexString(System.identityHashCode(this)));
    }

    /** Tomcat lo llama al detener o redesplegar la aplicación. */
    @Override
    public void destroy() {
        REGISTRO.info("[CicloServlet] destroy: se atendieron " + peticiones.get() + " peticiones");
    }
}
