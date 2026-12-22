package co.edu.sena.nomifacil.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase encargada de abrir la conexión JDBC con la base de datos nomifacil.
 * Lee la URL, el usuario y la contraseña del archivo db.properties.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIGURACION = "/db.properties";

    private static String url;
    private static String usuario;
    private static String contrasena;

    static {
        cargarConfiguracion();
    }

    private ConexionBD() {
        // Clase de utilidad: no se crean objetos de ella
    }

    private static void cargarConfiguracion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontró el archivo " + ARCHIVO_CONFIGURACION);
            }
            propiedades.load(entrada);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la configuración de la base de datos", e);
        }
        url = propiedades.getProperty("db.url");
        usuario = propiedades.getProperty("db.usuario");
        contrasena = propiedades.getProperty("db.contrasena", "");
        cargarDriver(propiedades.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
    }

    /**
     * En una aplicación web el driver se registra a mano, porque el servidor
     * (Tomcat o Jetty) carga las librerías de WEB-INF/lib con otro cargador de clases.
     */
    private static void cargarDriver(String nombreDriver) {
        try {
            Class.forName(nombreDriver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontró el driver JDBC " + nombreDriver, e);
        }
    }

    /**
     * Abre una nueva conexión. Quien la usa debe cerrarla (try-with-resources).
     *
     * @return conexión activa con la base de datos nomifacil
     * @throws SQLException si el servidor no responde o los datos son incorrectos
     */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, contrasena);
    }

    /**
     * Comprueba si la base de datos responde.
     *
     * @return true si la conexión se pudo abrir
     */
    public static boolean probarConexion() {
        try (Connection conexion = obtenerConexion()) {
            return conexion.isValid(2);
        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return false;
        }
    }
}
