package co.edu.sena.nomifacil.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import co.edu.sena.nomifacil.R;
import co.edu.sena.nomifacil.datos.ClienteApi;
import co.edu.sena.nomifacil.datos.RespuestaApi;
import co.edu.sena.nomifacil.modelo.Nomina;
import co.edu.sena.nomifacil.util.AjusteVentana;
import co.edu.sena.nomifacil.util.GestorSesion;

import java.util.List;

/**
 * Pantalla principal: muestra las nóminas del empleado que inició sesión,
 * de la más reciente a la más antigua.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class NominasActivity extends AppCompatActivity {

    private RecyclerView listaNominas;
    private ProgressBar progreso;
    private View contenedorMensaje;
    private TextView textoMensaje;
    private MaterialButton botonReintentar;

    private NominaAdapter nominaAdapter;
    private GestorSesion gestorSesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nominas);
        AjusteVentana.aplicarMargenesDelSistema(findViewById(R.id.raiz));

        gestorSesion = new GestorSesion(this);
        enlazarVistas();
        cargarNominas();
    }

    private void enlazarVistas() {
        MaterialToolbar barraSuperior = findViewById(R.id.barra_superior);
        barraSuperior.inflateMenu(R.menu.menu_nominas);
        barraSuperior.setOnMenuItemClickListener(opcion -> {
            if (opcion.getItemId() == R.id.accion_actualizar) {
                cargarNominas();
                return true;
            }
            if (opcion.getItemId() == R.id.accion_cerrar_sesion) {
                cerrarSesion(false);
                return true;
            }
            return false;
        });

        TextView textoSaludo = findViewById(R.id.texto_saludo);
        textoSaludo.setText(getString(R.string.nominas_saludo, gestorSesion.obtenerNombres()));

        listaNominas = findViewById(R.id.lista_nominas);
        progreso = findViewById(R.id.progreso);
        contenedorMensaje = findViewById(R.id.contenedor_mensaje);
        textoMensaje = findViewById(R.id.texto_mensaje);
        botonReintentar = findViewById(R.id.boton_reintentar);
        botonReintentar.setOnClickListener(vista -> cargarNominas());

        nominaAdapter = new NominaAdapter(this::abrirDetalle);
        listaNominas.setAdapter(nominaAdapter);
    }

    /** Pide las nóminas al servidor (GET /api/nominas) con el token guardado. */
    private void cargarNominas() {
        progreso.setVisibility(View.VISIBLE);
        contenedorMensaje.setVisibility(View.GONE);

        ClienteApi.listarNominas(gestorSesion.obtenerToken(), new RespuestaApi<List<Nomina>>() {
            @Override
            public void alTenerExito(List<Nomina> nominas) {
                progreso.setVisibility(View.GONE);
                nominaAdapter.actualizarNominas(nominas);
                if (nominas.isEmpty()) {
                    mostrarMensaje(getString(R.string.nominas_vacio), false);
                }
            }

            @Override
            public void alFallar(int codigoHttp, String mensaje) {
                progreso.setVisibility(View.GONE);
                if (codigoHttp == RespuestaApi.NO_AUTORIZADO) {
                    cerrarSesion(true);
                } else {
                    mostrarMensaje(mensaje, true);
                }
            }
        });
    }

    private void mostrarMensaje(String mensaje, boolean permitirReintento) {
        textoMensaje.setText(mensaje);
        botonReintentar.setVisibility(permitirReintento ? View.VISIBLE : View.GONE);
        contenedorMensaje.setVisibility(View.VISIBLE);
    }

    private void abrirDetalle(Nomina nomina) {
        Intent intencion = new Intent(this, DetalleNominaActivity.class);
        intencion.putExtra(DetalleNominaActivity.EXTRA_ID_NOMINA, nomina.getIdNomina());
        startActivity(intencion);
    }

    /**
     * Borra la sesión del celular y vuelve al inicio de sesión.
     *
     * @param porExpiracion true si el servidor rechazó el token
     */
    private void cerrarSesion(boolean porExpiracion) {
        gestorSesion.cerrarSesion();
        if (porExpiracion) {
            Toast.makeText(this, R.string.error_sesion_expirada, Toast.LENGTH_LONG).show();
        }
        Intent intencion = new Intent(this, LoginActivity.class);
        intencion.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intencion);
        finish();
    }
}
