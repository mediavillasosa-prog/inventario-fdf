package ec.edu.uti.inventario.web;

import ec.edu.uti.inventario.util.Reloj;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

@WebServlet("/ciclo")
public class CicloServlet extends HttpServlet {
    private static final Logger REGISTRO = Logger.getLogger(CicloServlet.class.getName());

    private final AtomicInteger peticiones = new AtomicInteger();
    private String inicio;

    @Override
    public void init() {
        inicio = Reloj.ahora();
        REGISTRO.info("[CicloServlet] init: instancia creada el " + inicio);
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        int numero = peticiones.incrementAndGet();
        REGISTRO.info("[CicloServlet] doGet: petición " + numero + " en el hilo " + Thread.currentThread().getName());

        respuesta.setContentType("text/plain;charset=UTF-8");
        respuesta.getWriter().printf("Servlet iniciado: %s%nPeticiones atendidas: %d%nInstancia: %s%n",
                inicio, numero, Integer.toHexString(System.identityHashCode(this)));
    }

    @Override
    public void destroy() {
        REGISTRO.info("[CicloServlet] destroy: se atendieron " + peticiones.get() + " peticiones");
    }
}
