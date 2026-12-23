// Autor: Jesus Yair Mediavilla Sosa
// Fecha: 22/12/2026
package ec.edu.uti.inventario.filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;

import java.io.IOException;

/** Fija UTF-8 en todas las peticiones para que las tildes y eñes se lean bien. */
@WebFilter("/*")
public class CodificacionFilter implements Filter {

    /** Debe ejecutarse antes del primer getParameter; después ya no tiene efecto. */
    @Override
    public void doFilter(ServletRequest peticion, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        peticion.setCharacterEncoding("UTF-8");
        cadena.doFilter(peticion, respuesta);
    }
}
