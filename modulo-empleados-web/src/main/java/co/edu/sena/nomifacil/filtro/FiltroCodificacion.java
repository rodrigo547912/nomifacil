package co.edu.sena.nomifacil.filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import java.io.IOException;

/**
 * Hace que todas las peticiones y respuestas usen UTF-8,
 * para que las tildes y la ñ de los formularios lleguen bien a la base de datos.
 *
 * @author Fausto Rodrigo López Oviedo
 */
@WebFilter("/*")
public class FiltroCodificacion implements Filter {

    private static final String CODIFICACION = "UTF-8";

    @Override
    public void doFilter(ServletRequest peticion, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        peticion.setCharacterEncoding(CODIFICACION);
        respuesta.setCharacterEncoding(CODIFICACION);
        cadena.doFilter(peticion, respuesta);
    }
}
