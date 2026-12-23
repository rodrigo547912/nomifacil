package co.edu.sena.nomifacil.util;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Desde Android 15 la app se dibuja detrás de la barra de estado y de navegación.
 * Este método agrega el espacio necesario para que nada quede tapado,
 * incluido el teclado cuando está abierto.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public final class AjusteVentana {

    private AjusteVentana() {
    }

    public static void aplicarMargenesDelSistema(View vistaRaiz) {
        ViewCompat.setOnApplyWindowInsetsListener(vistaRaiz, (vista, margenes) -> {
            Insets barras = margenes.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            vista.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
