package co.edu.sena.nomifacil.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import co.edu.sena.nomifacil.R;
import co.edu.sena.nomifacil.datos.ClienteApi;
import co.edu.sena.nomifacil.datos.RespuestaApi;
import co.edu.sena.nomifacil.modelo.Nomina;
import co.edu.sena.nomifacil.util.AjusteVentana;
import co.edu.sena.nomifacil.util.Formato;
import co.edu.sena.nomifacil.util.GestorSesion;

/**
 * Muestra el detalle de una nómina: devengado, deducciones y neto a pagar.
 * Los datos se piden de nuevo al servidor (GET /api/nominas/{id}) para mostrar
 * siempre la información actualizada.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class DetalleNominaActivity extends AppCompatActivity {

    /** Nombre del dato que se envía desde la lista con el id de la nómina. */
    public static final String EXTRA_ID_NOMINA = "co.edu.sena.nomifacil.ID_NOMINA";

    private static final int ID_NO_VALIDO = -1;

    private ProgressBar progreso;
    private TextView textoError;
    private View tarjetaDetalle;
    private GestorSesion gestorSesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle_nomina);
        AjusteVentana.aplicarMargenesDelSistema(findViewById(R.id.raiz));

        gestorSesion = new GestorSesion(this);

        MaterialToolbar barraSuperior = findViewById(R.id.barra_superior);
        barraSuperior.setNavigationOnClickListener(vista -> finish());

        progreso = findViewById(R.id.progreso);
        textoError = findViewById(R.id.texto_error);
        tarjetaDetalle = findViewById(R.id.tarjeta_detalle);

        int idNomina = getIntent().getIntExtra(EXTRA_ID_NOMINA, ID_NO_VALIDO);
        if (idNomina == ID_NO_VALIDO) {
            finish();
            return;
        }
        cargarDetalle(idNomina);
    }

    private void cargarDetalle(int idNomina) {
        progreso.setVisibility(View.VISIBLE);
        ClienteApi.consultarNomina(gestorSesion.obtenerToken(), idNomina, new RespuestaApi<Nomina>() {
            @Override
            public void alTenerExito(Nomina nomina) {
                progreso.setVisibility(View.GONE);
                mostrarNomina(nomina);
            }

            @Override
            public void alFallar(int codigoHttp, String mensaje) {
                progreso.setVisibility(View.GONE);
                if (codigoHttp == RespuestaApi.NO_AUTORIZADO) {
                    volverAlLogin();
                    return;
                }
                textoError.setText(mensaje);
                textoError.setVisibility(View.VISIBLE);
            }
        });
    }

    private void mostrarNomina(Nomina nomina) {
        TextView textoPeriodo = findViewById(R.id.texto_periodo);
        TextView textoRango = findViewById(R.id.texto_rango);
        TextView textoDevengado = findViewById(R.id.texto_devengado);
        TextView textoDeducciones = findViewById(R.id.texto_deducciones);
        TextView textoNeto = findViewById(R.id.texto_neto);

        textoPeriodo.setText(Formato.nombrePeriodo(nomina.getFechaInicio()));
        textoRango.setText(getString(R.string.nominas_rango,
                Formato.fechaCorta(nomina.getFechaInicio()),
                Formato.fechaCorta(nomina.getFechaFin())));
        textoDevengado.setText(Formato.moneda(nomina.getTotalDevengado()));
        // Las deducciones se muestran con signo menos porque se restan
        textoDeducciones.setText(getString(R.string.detalle_valor_deduccion,
                Formato.moneda(nomina.getTotalDeducciones())));
        textoNeto.setText(Formato.moneda(nomina.getNetoAPagar()));

        tarjetaDetalle.setVisibility(View.VISIBLE);
    }

    /** El token venció: se borra la sesión y se vuelve a iniciar sesión. */
    private void volverAlLogin() {
        gestorSesion.cerrarSesion();
        Toast.makeText(this, R.string.error_sesion_expirada, Toast.LENGTH_LONG).show();
        Intent intencion = new Intent(this, LoginActivity.class);
        intencion.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intencion);
        finish();
    }
}
