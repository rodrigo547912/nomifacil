package co.edu.sena.nomifacil.ui;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import co.edu.sena.nomifacil.R;
import co.edu.sena.nomifacil.modelo.Nomina;
import co.edu.sena.nomifacil.util.Formato;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador que convierte cada nómina en una tarjeta de la lista (RecyclerView).
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class NominaAdapter extends RecyclerView.Adapter<NominaAdapter.NominaViewHolder> {

    /** Avisa a la pantalla cuando el usuario toca una nómina. */
    public interface AlSeleccionarNomina {
        void alSeleccionar(Nomina nomina);
    }

    private final List<Nomina> listaNominas = new ArrayList<>();
    private final AlSeleccionarNomina alSeleccionarNomina;

    public NominaAdapter(AlSeleccionarNomina alSeleccionarNomina) {
        this.alSeleccionarNomina = alSeleccionarNomina;
    }

    /** Cambia los datos de la lista y la vuelve a dibujar. */
    @SuppressLint("NotifyDataSetChanged")
    public void actualizarNominas(List<Nomina> nuevasNominas) {
        listaNominas.clear();
        listaNominas.addAll(nuevasNominas);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NominaViewHolder onCreateViewHolder(@NonNull ViewGroup padre, int tipoVista) {
        View vista = LayoutInflater.from(padre.getContext()).inflate(R.layout.item_nomina, padre, false);
        return new NominaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull NominaViewHolder contenedor, int posicion) {
        Nomina nomina = listaNominas.get(posicion);
        contenedor.textoPeriodo.setText(Formato.nombrePeriodo(nomina.getFechaInicio()));
        contenedor.textoRango.setText(contenedor.itemView.getContext().getString(
                R.string.nominas_rango,
                Formato.fechaCorta(nomina.getFechaInicio()),
                Formato.fechaCorta(nomina.getFechaFin())));
        contenedor.textoNeto.setText(Formato.moneda(nomina.getNetoAPagar()));
        contenedor.itemView.setOnClickListener(vista -> alSeleccionarNomina.alSeleccionar(nomina));
    }

    @Override
    public int getItemCount() {
        return listaNominas.size();
    }

    /** Guarda las vistas de una tarjeta para no buscarlas cada vez. */
    public static class NominaViewHolder extends RecyclerView.ViewHolder {
        final TextView textoPeriodo;
        final TextView textoRango;
        final TextView textoNeto;

        NominaViewHolder(@NonNull View vista) {
            super(vista);
            textoPeriodo = vista.findViewById(R.id.texto_periodo);
            textoRango = vista.findViewById(R.id.texto_rango);
            textoNeto = vista.findViewById(R.id.texto_neto);
        }
    }
}
