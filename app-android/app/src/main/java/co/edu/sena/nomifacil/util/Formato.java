package co.edu.sena.nomifacil.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Da formato colombiano al dinero y a las fechas que muestra la app.
 * Las fechas llegan del servidor como texto AAAA-MM-DD.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public final class Formato {

    private static final Locale COLOMBIA = Locale.forLanguageTag("es-CO");

    private static final String[] NOMBRES_MESES = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    private static final String[] MESES_CORTOS = {
        "ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"
    };

    private Formato() {
    }

    /** Ejemplo: 2746200 -> "$ 2.746.200" */
    public static String moneda(BigDecimal valor) {
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(COLOMBIA);
        formatoMoneda.setMaximumFractionDigits(0);
        formatoMoneda.setMinimumFractionDigits(0);
        return formatoMoneda.format(valor);
    }

    /** Ejemplo: "2026-11-01" -> "Noviembre 2026" */
    public static String nombrePeriodo(String fechaInicio) {
        String[] partes = fechaInicio.split("-");
        int indiceMes = Integer.parseInt(partes[1]) - 1;
        return NOMBRES_MESES[indiceMes] + " " + partes[0];
    }

    /** Ejemplo: "2026-11-30" -> "30 nov 2026" */
    public static String fechaCorta(String fecha) {
        String[] partes = fecha.split("-");
        int indiceMes = Integer.parseInt(partes[1]) - 1;
        int dia = Integer.parseInt(partes[2]);
        return dia + " " + MESES_CORTOS[indiceMes] + " " + partes[0];
    }
}
