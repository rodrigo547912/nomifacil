package co.edu.sena.nomifacil.vista;

import co.edu.sena.nomifacil.modelo.Empleado;
import co.edu.sena.nomifacil.servicio.EmpleadoServicio;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Menú de consola del módulo de empleados de NomiFácil.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class MenuEmpleados {

    private static final int OPCION_REGISTRAR = 1;
    private static final int OPCION_LISTAR = 2;
    private static final int OPCION_BUSCAR = 3;
    private static final int OPCION_ACTUALIZAR = 4;
    private static final int OPCION_ELIMINAR = 5;
    private static final int OPCION_SALIR = 0;

    private final EmpleadoServicio empleadoServicio;
    private final Scanner lector;

    public MenuEmpleados(EmpleadoServicio empleadoServicio, Scanner lector) {
        this.empleadoServicio = empleadoServicio;
        this.lector = lector;
    }

    public void iniciar() {
        int opcionElegida;
        do {
            mostrarOpciones();
            opcionElegida = leerEntero("Elija una opción: ");
            try {
                ejecutarOpcion(opcionElegida);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Atención: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        } while (opcionElegida != OPCION_SALIR);
    }

    private void mostrarOpciones() {
        System.out.println();
        System.out.println("===== NomiFácil - Gestión de empleados =====");
        System.out.println("1. Registrar empleado");
        System.out.println("2. Consultar todos los empleados");
        System.out.println("3. Buscar empleado por documento");
        System.out.println("4. Actualizar empleado");
        System.out.println("5. Eliminar empleado");
        System.out.println("0. Salir");
    }

    private void ejecutarOpcion(int opcionElegida) throws SQLException {
        switch (opcionElegida) {
            case OPCION_REGISTRAR -> registrarEmpleado();
            case OPCION_LISTAR -> listarEmpleados();
            case OPCION_BUSCAR -> buscarEmpleado();
            case OPCION_ACTUALIZAR -> actualizarEmpleado();
            case OPCION_ELIMINAR -> eliminarEmpleado();
            case OPCION_SALIR -> System.out.println("Hasta pronto.");
            default -> System.out.println("Opción no válida.");
        }
    }

    private void registrarEmpleado() throws SQLException {
        System.out.println("--- Registrar empleado ---");
        Empleado nuevoEmpleado = new Empleado(
                leerTexto("Documento: "),
                leerTexto("Nombres: "),
                leerTexto("Apellidos: "),
                leerFecha("Fecha de nacimiento (AAAA-MM-DD): "));
        int idGenerado = empleadoServicio.registrarEmpleado(nuevoEmpleado);
        System.out.println("Empleado registrado con id " + idGenerado + ".");
    }

    private void listarEmpleados() throws SQLException {
        List<Empleado> listaEmpleados = empleadoServicio.listarEmpleados();
        if (listaEmpleados.isEmpty()) {
            System.out.println("No hay empleados registrados.");
            return;
        }
        System.out.printf("%-4s %-15s %-22s %-22s %s%n", "ID", "DOCUMENTO", "NOMBRES", "APELLIDOS", "NACIMIENTO");
        listaEmpleados.forEach(System.out::println);
        System.out.println("Total: " + listaEmpleados.size() + " empleado(s).");
    }

    private void buscarEmpleado() throws SQLException {
        String documento = leerTexto("Documento a buscar: ");
        Optional<Empleado> empleadoEncontrado = empleadoServicio.buscarPorDocumento(documento);
        empleadoEncontrado.ifPresentOrElse(
                empleado -> System.out.println("Encontrado: " + empleado),
                () -> System.out.println("No existe un empleado con ese documento."));
    }

    private void actualizarEmpleado() throws SQLException {
        int idEmpleado = leerEntero("Id del empleado a actualizar: ");
        Optional<Empleado> empleadoEncontrado = empleadoServicio.buscarPorId(idEmpleado);
        if (empleadoEncontrado.isEmpty()) {
            System.out.println("No existe un empleado con ese id.");
            return;
        }
        Empleado empleado = empleadoEncontrado.get();
        System.out.println("Datos actuales: " + empleado);
        System.out.println("Presione Enter para dejar el dato sin cambios.");
        empleado.setDocumento(leerTextoOpcional("Documento", empleado.getDocumento()));
        empleado.setNombres(leerTextoOpcional("Nombres", empleado.getNombres()));
        empleado.setApellidos(leerTextoOpcional("Apellidos", empleado.getApellidos()));
        String fechaTexto = leerTextoOpcional("Fecha de nacimiento", empleado.getFechaNacimiento().toString());
        empleado.setFechaNacimiento(convertirFecha(fechaTexto));
        if (empleadoServicio.actualizarEmpleado(empleado)) {
            System.out.println("Empleado actualizado correctamente.");
        }
    }

    private void eliminarEmpleado() throws SQLException {
        int idEmpleado = leerEntero("Id del empleado a eliminar: ");
        Optional<Empleado> empleadoEncontrado = empleadoServicio.buscarPorId(idEmpleado);
        if (empleadoEncontrado.isEmpty()) {
            System.out.println("No existe un empleado con ese id.");
            return;
        }
        System.out.println("Se eliminará: " + empleadoEncontrado.get());
        String confirmacion = leerTexto("¿Está seguro? (S/N): ");
        if (!confirmacion.equalsIgnoreCase("S")) {
            System.out.println("Eliminación cancelada.");
            return;
        }
        if (empleadoServicio.eliminarEmpleado(idEmpleado)) {
            System.out.println("Empleado eliminado correctamente.");
        }
    }

    private String leerTexto(String mensaje) {
        String texto;
        do {
            System.out.print(mensaje);
            texto = lector.nextLine().trim();
        } while (texto.isEmpty());
        return texto;
    }

    private String leerTextoOpcional(String campo, String valorActual) {
        System.out.print(campo + " [" + valorActual + "]: ");
        String texto = lector.nextLine().trim();
        return texto.isEmpty() ? valorActual : texto;
    }

    private int leerEntero(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Debe escribir un número entero.");
            }
        }
    }

    private LocalDate leerFecha(String mensaje) {
        while (true) {
            try {
                return convertirFecha(leerTexto(mensaje));
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private LocalDate convertirFecha(String fechaTexto) {
        try {
            return LocalDate.parse(fechaTexto);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha no válida, use el formato AAAA-MM-DD.");
        }
    }
}
