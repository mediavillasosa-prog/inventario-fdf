package ec.edu.uti.inventario.web;

import ec.edu.uti.inventario.modelo.Bien;
import ec.edu.uti.inventario.modelo.Categoria;
import ec.edu.uti.inventario.repositorio.CodigoDuplicadoException;
import ec.edu.uti.inventario.repositorio.RepositorioBienes;
import ec.edu.uti.inventario.servicio.ValidadorBien;
import ec.edu.uti.inventario.util.Reloj;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/bienes")
public class BienServlet extends HttpServlet {
    private static final String AVISO = "aviso";

    private final RepositorioBienes repositorio = RepositorioBienes.getInstancia();
    private final ValidadorBien validador = new ValidadorBien();

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        HttpSession sesion = peticion.getSession(false);
        if (sesion != null) {
            peticion.setAttribute(AVISO, sesion.getAttribute(AVISO));
            sesion.removeAttribute(AVISO);
        }
        peticion.setAttribute("bienes", repositorio.listar());
        peticion.setAttribute("categorias", RepositorioBienes.categorias().stream()
                .collect(Collectors.toMap(Categoria::getId, Categoria::getNombre)));
        peticion.setAttribute("ahora", Reloj.ahora());
        peticion.getRequestDispatcher("/WEB-INF/vistas/bienes.jsp").forward(peticion, respuesta);
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        Map<String, String> datos = new HashMap<>();
        peticion.getParameterMap().forEach((campo, valores) -> datos.put(campo, valores[0]));

        ValidadorBien.Resultado resultado = validador.validar(datos);
        if (!resultado.esValido()) {
            mostrarErrores(peticion, respuesta, HttpServletResponse.SC_BAD_REQUEST, resultado.errores());
            return;
        }
        try {
            Bien guardado = repositorio.agregar(resultado.bien());
            peticion.getSession().setAttribute(AVISO,
                    "Se registró " + guardado.getCodigo() + " - " + guardado.getNombre() + ".");
            respuesta.setStatus(HttpServletResponse.SC_SEE_OTHER);
            respuesta.setHeader("Location", peticion.getContextPath() + "/bienes");
        } catch (CodigoDuplicadoException error) {
            mostrarErrores(peticion, respuesta, HttpServletResponse.SC_CONFLICT, Map.of("codigo", error.getMessage()));
        }
    }

    private void mostrarErrores(HttpServletRequest peticion, HttpServletResponse respuesta, int estado,
                                Map<String, String> errores) throws ServletException, IOException {
        respuesta.setStatus(estado);
        peticion.setAttribute("errores", errores);
        peticion.getRequestDispatcher("/WEB-INF/vistas/errores.jsp").forward(peticion, respuesta);
    }
}
