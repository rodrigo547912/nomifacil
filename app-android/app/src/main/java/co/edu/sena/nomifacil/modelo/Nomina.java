package co.edu.sena.nomifacil.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Nómina de un empleado en un período. El neto a pagar llega calculado
 * desde el servidor; la app solo lo muestra.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class Nomina {

    private final int idNomina;
    private final String fechaInicio;
    private final String fechaFin;
    private final BigDecimal totalDevengado;
    private final BigDecimal totalDeducciones;
    private final BigDecimal netoAPagar;

    public Nomina(int idNomina, String fechaInicio, String fechaFin, BigDecimal totalDevengado,
                  BigDecimal totalDeducciones, BigDecimal netoAPagar) {
        this.idNomina = idNomina;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.totalDevengado = totalDevengado;
        this.totalDeducciones = totalDeducciones;
        this.netoAPagar = netoAPagar;
    }

    /** Crea una nómina a partir de un objeto JSON de la API. */
    public static Nomina desdeJson(JSONObject json) throws JSONException {
        return new Nomina(
                json.getInt("idNomina"),
                json.getString("fechaInicio"),
                json.getString("fechaFin"),
                leerValor(json, "totalDevengado"),
                leerValor(json, "totalDeducciones"),
                leerValor(json, "netoAPagar"));
    }

    /** Convierte el arreglo JSON de GET /api/nominas en una lista. */
    public static List<Nomina> listaDesdeJson(JSONArray arreglo) throws JSONException {
        List<Nomina> listaNominas = new ArrayList<>();
        for (int indice = 0; indice < arreglo.length(); indice++) {
            listaNominas.add(desdeJson(arreglo.getJSONObject(indice)));
        }
        return listaNominas;
    }

    // Se usa BigDecimal porque el dinero no se debe manejar con double
    private static BigDecimal leerValor(JSONObject json, String campo) throws JSONException {
        return new BigDecimal(json.getString(campo));
    }

    public int getIdNomina() {
        return idNomina;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public BigDecimal getTotalDevengado() {
        return totalDevengado;
    }

    public BigDecimal getTotalDeducciones() {
        return totalDeducciones;
    }

    public BigDecimal getNetoAPagar() {
        return netoAPagar;
    }
}
