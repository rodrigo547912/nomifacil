package co.edu.sena.nomifacil.util;

/**
 * Utilidades para mostrar texto en las páginas JSP de forma segura.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public final class HtmlUtil {

    private HtmlUtil() {
    }

    /**
     * Cambia los caracteres especiales de HTML para que un dato escrito
     * por el usuario no se ejecute como código en la página.
     */
    public static String escapar(Object valor) {
        if (valor == null) {
            return "";
        }
        String texto = valor.toString();
        StringBuilder resultado = new StringBuilder(texto.length());
        for (char caracter : texto.toCharArray()) {
            switch (caracter) {
                case '<' -> resultado.append("&lt;");
                case '>' -> resultado.append("&gt;");
                case '&' -> resultado.append("&amp;");
                case '"' -> resultado.append("&quot;");
                case '\'' -> resultado.append("&#39;");
                default -> resultado.append(caracter);
            }
        }
        return resultado.toString();
    }
}
