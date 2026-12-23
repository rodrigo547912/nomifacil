package co.edu.sena.nomifacil.datos;

/**
 * Recibe el resultado de una petición al servidor. Los dos métodos se
 * ejecutan en el hilo principal, así que pueden actualizar la pantalla.
 *
 * @param <T> tipo de dato que devuelve la petición
 * @author Fausto Rodrigo López Oviedo
 */
public interface RespuestaApi<T> {

    /** Código usado cuando no se pudo llegar al servidor. */
    int SIN_CONEXION = -1;

    /** Código HTTP cuando el token no sirve o ya venció. */
    int NO_AUTORIZADO = 401;

    void alTenerExito(T resultado);

    void alFallar(int codigoHttp, String mensaje);
}
