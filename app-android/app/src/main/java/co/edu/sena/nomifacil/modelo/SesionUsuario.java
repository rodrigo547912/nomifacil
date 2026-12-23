package co.edu.sena.nomifacil.modelo;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Datos del usuario que inició sesión y el token que entrega el servidor.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class SesionUsuario {

    private final String token;
    private final int idEmpleado;
    private final String nombres;
    private final String apellidos;
    private final String correo;

    public SesionUsuario(String token, int idEmpleado, String nombres, String apellidos, String correo) {
        this.token = token;
        this.idEmpleado = idEmpleado;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
    }

    /**
     * Crea la sesión a partir de la respuesta JSON de POST /api/auth/login.
     */
    public static SesionUsuario desdeJson(JSONObject respuesta) throws JSONException {
        JSONObject usuario = respuesta.getJSONObject("usuario");
        return new SesionUsuario(
                respuesta.getString("token"),
                usuario.getInt("idEmpleado"),
                usuario.getString("nombres"),
                usuario.getString("apellidos"),
                usuario.getString("correo"));
    }

    public String getToken() {
        return token;
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getCorreo() {
        return correo;
    }
}
