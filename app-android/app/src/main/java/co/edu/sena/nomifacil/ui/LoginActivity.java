package co.edu.sena.nomifacil.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import co.edu.sena.nomifacil.R;
import co.edu.sena.nomifacil.datos.ClienteApi;
import co.edu.sena.nomifacil.datos.RespuestaApi;
import co.edu.sena.nomifacil.modelo.SesionUsuario;
import co.edu.sena.nomifacil.util.AjusteVentana;
import co.edu.sena.nomifacil.util.GestorSesion;

/**
 * Pantalla de inicio de sesión. El empleado ingresa con su correo y contraseña;
 * el servidor valida los datos y devuelve un token que se guarda en el celular.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout capaCorreo;
    private TextInputLayout capaContrasena;
    private TextInputEditText campoCorreo;
    private TextInputEditText campoContrasena;
    private MaterialButton botonIngresar;
    private ProgressBar progreso;
    private TextView textoError;

    private GestorSesion gestorSesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        gestorSesion = new GestorSesion(this);

        // Si ya hay una sesión guardada se entra directo a las nóminas
        if (gestorSesion.haySesionActiva()) {
            abrirNominas();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        AjusteVentana.aplicarMargenesDelSistema(findViewById(R.id.raiz));
        enlazarVistas();
    }

    private void enlazarVistas() {
        capaCorreo = findViewById(R.id.capa_correo);
        capaContrasena = findViewById(R.id.capa_contrasena);
        campoCorreo = findViewById(R.id.campo_correo);
        campoContrasena = findViewById(R.id.campo_contrasena);
        botonIngresar = findViewById(R.id.boton_ingresar);
        progreso = findViewById(R.id.progreso);
        textoError = findViewById(R.id.texto_error);

        botonIngresar.setOnClickListener(vista -> intentarIngresar());

        // Permite ingresar con la tecla "Listo" del teclado
        campoContrasena.setOnEditorActionListener((vista, accion, evento) -> {
            if (accion == EditorInfo.IME_ACTION_DONE) {
                intentarIngresar();
                return true;
            }
            return false;
        });
    }

    /** Valida los campos en el celular antes de llamar al servidor. */
    private void intentarIngresar() {
        String correo = textoDe(campoCorreo).trim();
        String contrasena = textoDe(campoContrasena);

        capaCorreo.setError(null);
        capaContrasena.setError(null);
        textoError.setVisibility(View.GONE);

        boolean datosValidos = true;
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            capaCorreo.setError(getString(R.string.error_correo_invalido));
            datosValidos = false;
        }
        if (contrasena.isEmpty()) {
            capaContrasena.setError(getString(R.string.error_contrasena_vacia));
            datosValidos = false;
        }
        if (!datosValidos) {
            return;
        }

        mostrarCargando(true);
        ClienteApi.iniciarSesion(correo, contrasena, new RespuestaApi<SesionUsuario>() {
            @Override
            public void alTenerExito(SesionUsuario sesion) {
                gestorSesion.guardarSesion(sesion);
                abrirNominas();
            }

            @Override
            public void alFallar(int codigoHttp, String mensaje) {
                mostrarCargando(false);
                textoError.setText(mensaje);
                textoError.setVisibility(View.VISIBLE);
            }
        });
    }

    private void mostrarCargando(boolean estaCargando) {
        progreso.setVisibility(estaCargando ? View.VISIBLE : View.GONE);
        botonIngresar.setEnabled(!estaCargando);
    }

    /** Abre la lista de nóminas y cierra esta pantalla para que "Atrás" no vuelva al login. */
    private void abrirNominas() {
        startActivity(new Intent(this, NominasActivity.class));
        finish();
    }

    private static String textoDe(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString();
    }
}
