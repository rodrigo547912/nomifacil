package co.edu.sena.nomifacil.util;

import android.content.Context;
import android.content.SharedPreferences;

import co.edu.sena.nomifacil.modelo.SesionUsuario;

/**
 * Guarda la sesión en el celular (SharedPreferences) para que el empleado
 * no tenga que escribir su contraseña cada vez que abre la app.
 * La contraseña nunca se guarda; solo el token que entrega el servidor.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class GestorSesion {

    private static final String ARCHIVO_PREFERENCIAS = "sesion_nomifacil";
    private static final String CLAVE_TOKEN = "token";
    private static final String CLAVE_ID_EMPLEADO = "id_empleado";
    private static final String CLAVE_NOMBRES = "nombres";
    private static final String CLAVE_APELLIDOS = "apellidos";
    private static final String CLAVE_CORREO = "correo";

    private final SharedPreferences preferencias;

    public GestorSesion(Context contexto) {
        preferencias = contexto.getSharedPreferences(ARCHIVO_PREFERENCIAS, Context.MODE_PRIVATE);
    }

    public void guardarSesion(SesionUsuario sesion) {
        preferencias.edit()
                .putString(CLAVE_TOKEN, sesion.getToken())
                .putInt(CLAVE_ID_EMPLEADO, sesion.getIdEmpleado())
                .putString(CLAVE_NOMBRES, sesion.getNombres())
                .putString(CLAVE_APELLIDOS, sesion.getApellidos())
                .putString(CLAVE_CORREO, sesion.getCorreo())
                .apply();
    }

    public boolean haySesionActiva() {
        return preferencias.getString(CLAVE_TOKEN, null) != null;
    }

    public String obtenerToken() {
        return preferencias.getString(CLAVE_TOKEN, null);
    }

    public String obtenerNombres() {
        return preferencias.getString(CLAVE_NOMBRES, "");
    }

    public void cerrarSesion() {
        preferencias.edit().clear().apply();
    }
}
