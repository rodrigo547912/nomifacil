package co.edu.sena.nomifacil.datos;

import android.os.Handler;
import android.os.Looper;

import co.edu.sena.nomifacil.modelo.Nomina;
import co.edu.sena.nomifacil.modelo.SesionUsuario;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Cliente HTTP que se comunica con el servidor Node.js de NomiFácil.
 * Android no permite usar la red en el hilo principal, por eso cada
 * petición se ejecuta en un hilo aparte y el resultado se devuelve
 * al hilo principal con un Handler.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public final class ClienteApi {

    /**
     * Dirección del servidor. 10.0.2.2 es el computador visto desde el emulador.
     * Para un celular real se cambia por la IP del computador, por ejemplo http://192.168.1.10:3000/api
     */
    public static final String URL_BASE = "http://10.0.2.2:3000/api";

    private static final int TIEMPO_ESPERA_MS = 10_000;
    private static final String MENSAJE_SIN_CONEXION =
            "No se pudo conectar con el servidor. Revise que esté encendido.";
    private static final String MENSAJE_RESPUESTA_INVALIDA = "El servidor envió una respuesta no válida.";

    private static final ExecutorService EJECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler HILO_PRINCIPAL = new Handler(Looper.getMainLooper());

    private ClienteApi() {
        // Clase de utilidad: no se crean objetos de ella
    }

    /** POST /api/auth/login: inicia sesión con correo y contraseña. */
    public static void iniciarSesion(String correo, String contrasena, RespuestaApi<SesionUsuario> respuesta) {
        EJECUTOR.execute(() -> {
            try {
                JSONObject cuerpo = new JSONObject();
                cuerpo.put("correo", correo);
                cuerpo.put("contrasena", contrasena);
                RespuestaHttp respuestaHttp = enviarPeticion("POST", "/auth/login", null, cuerpo.toString());
                if (respuestaHttp.esExitosa()) {
                    SesionUsuario sesion = SesionUsuario.desdeJson(new JSONObject(respuestaHttp.cuerpo));
                    publicarExito(respuesta, sesion);
                } else {
                    publicarFallo(respuesta, respuestaHttp.codigo, leerMensaje(respuestaHttp.cuerpo));
                }
            } catch (IOException e) {
                publicarFallo(respuesta, RespuestaApi.SIN_CONEXION, MENSAJE_SIN_CONEXION);
            } catch (JSONException e) {
                publicarFallo(respuesta, RespuestaApi.SIN_CONEXION, MENSAJE_RESPUESTA_INVALIDA);
            }
        });
    }

    /** GET /api/nominas: consulta las nóminas del empleado que inició sesión. */
    public static void listarNominas(String token, RespuestaApi<List<Nomina>> respuesta) {
        EJECUTOR.execute(() -> {
            try {
                RespuestaHttp respuestaHttp = enviarPeticion("GET", "/nominas", token, null);
                if (respuestaHttp.esExitosa()) {
                    List<Nomina> listaNominas = Nomina.listaDesdeJson(new JSONArray(respuestaHttp.cuerpo));
                    publicarExito(respuesta, listaNominas);
                } else {
                    publicarFallo(respuesta, respuestaHttp.codigo, leerMensaje(respuestaHttp.cuerpo));
                }
            } catch (IOException e) {
                publicarFallo(respuesta, RespuestaApi.SIN_CONEXION, MENSAJE_SIN_CONEXION);
            } catch (JSONException e) {
                publicarFallo(respuesta, RespuestaApi.SIN_CONEXION, MENSAJE_RESPUESTA_INVALIDA);
            }
        });
    }

    /** GET /api/nominas/{id}: consulta el detalle de una nómina. */
    public static void consultarNomina(String token, int idNomina, RespuestaApi<Nomina> respuesta) {
        EJECUTOR.execute(() -> {
            try {
                RespuestaHttp respuestaHttp = enviarPeticion("GET", "/nominas/" + idNomina, token, null);
                if (respuestaHttp.esExitosa()) {
                    publicarExito(respuesta, Nomina.desdeJson(new JSONObject(respuestaHttp.cuerpo)));
                } else {
                    publicarFallo(respuesta, respuestaHttp.codigo, leerMensaje(respuestaHttp.cuerpo));
                }
            } catch (IOException e) {
                publicarFallo(respuesta, RespuestaApi.SIN_CONEXION, MENSAJE_SIN_CONEXION);
            } catch (JSONException e) {
                publicarFallo(respuesta, RespuestaApi.SIN_CONEXION, MENSAJE_RESPUESTA_INVALIDA);
            }
        });
    }

    // ===================== Métodos de apoyo =====================

    /**
     * Envía una petición HTTP y devuelve el código y el cuerpo de la respuesta.
     *
     * @param metodo GET o POST
     * @param ruta   ruta después de URL_BASE, por ejemplo /nominas
     * @param token  token JWT, o null si la ruta no lo necesita
     * @param cuerpo texto JSON que se envía, o null si no hay cuerpo
     */
    private static RespuestaHttp enviarPeticion(String metodo, String ruta, String token, String cuerpo)
            throws IOException {
        HttpURLConnection conexion = (HttpURLConnection) new URL(URL_BASE + ruta).openConnection();
        try {
            conexion.setRequestMethod(metodo);
            conexion.setConnectTimeout(TIEMPO_ESPERA_MS);
            conexion.setReadTimeout(TIEMPO_ESPERA_MS);
            conexion.setRequestProperty("Accept", "application/json");
            if (token != null) {
                conexion.setRequestProperty("Authorization", "Bearer " + token);
            }
            if (cuerpo != null) {
                conexion.setDoOutput(true);
                conexion.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                try (OutputStream salida = conexion.getOutputStream()) {
                    salida.write(cuerpo.getBytes(StandardCharsets.UTF_8));
                }
            }

            int codigo = conexion.getResponseCode();
            // Con códigos de error (400, 401, 404...) el cuerpo se lee de getErrorStream()
            InputStream entrada = codigo >= HttpURLConnection.HTTP_BAD_REQUEST
                    ? conexion.getErrorStream()
                    : conexion.getInputStream();
            return new RespuestaHttp(codigo, leerTexto(entrada));
        } finally {
            conexion.disconnect();
        }
    }

    private static String leerTexto(InputStream entrada) throws IOException {
        if (entrada == null) {
            return "";
        }
        StringBuilder texto = new StringBuilder();
        try (BufferedReader lector = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                texto.append(linea);
            }
        }
        return texto.toString();
    }

    /** Saca el campo "mensaje" que el servidor envía cuando hay un error. */
    private static String leerMensaje(String cuerpo) {
        try {
            return new JSONObject(cuerpo).optString("mensaje", MENSAJE_RESPUESTA_INVALIDA);
        } catch (JSONException e) {
            return MENSAJE_RESPUESTA_INVALIDA;
        }
    }

    private static <T> void publicarExito(RespuestaApi<T> respuesta, T resultado) {
        HILO_PRINCIPAL.post(() -> respuesta.alTenerExito(resultado));
    }

    private static <T> void publicarFallo(RespuestaApi<T> respuesta, int codigo, String mensaje) {
        HILO_PRINCIPAL.post(() -> respuesta.alFallar(codigo, mensaje));
    }

    /** Código HTTP y cuerpo de una respuesta del servidor. */
    private static final class RespuestaHttp {
        private final int codigo;
        private final String cuerpo;

        RespuestaHttp(int codigo, String cuerpo) {
            this.codigo = codigo;
            this.cuerpo = cuerpo;
        }

        boolean esExitosa() {
            return codigo >= HttpURLConnection.HTTP_OK && codigo < HttpURLConnection.HTTP_MULT_CHOICE;
        }
    }
}
