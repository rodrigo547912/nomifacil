package co.edu.sena.nomifacil;

import co.edu.sena.nomifacil.conexion.ConexionBD;
import co.edu.sena.nomifacil.dao.EmpleadoDAOImpl;
import co.edu.sena.nomifacil.servicio.EmpleadoServicio;
import co.edu.sena.nomifacil.vista.MenuEmpleados;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Punto de entrada del módulo de empleados de NomiFácil.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class App {

    public static void main(String[] args) {
        System.out.println("Conectando con la base de datos nomifacil...");
        if (!ConexionBD.probarConexion()) {
            System.out.println("Revise que MySQL esté encendido en XAMPP y los datos de db.properties.");
            return;
        }
        System.out.println("Conexión exitosa.");

        EmpleadoServicio empleadoServicio = new EmpleadoServicio(new EmpleadoDAOImpl());
        try (Scanner lector = new Scanner(System.in, StandardCharsets.UTF_8)) {
            new MenuEmpleados(empleadoServicio, lector).iniciar();
        }
    }
}
