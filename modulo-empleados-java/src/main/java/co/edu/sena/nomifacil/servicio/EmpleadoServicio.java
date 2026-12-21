package co.edu.sena.nomifacil.servicio;

import co.edu.sena.nomifacil.dao.EmpleadoDAO;
import co.edu.sena.nomifacil.modelo.Empleado;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Reglas de negocio del módulo de empleados: valida los datos antes de
 * llamar al DAO y traduce los errores de la base de datos a mensajes claros.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class EmpleadoServicio {

    private static final int EDAD_MINIMA = 18;
    private static final String PATRON_DOCUMENTO = "\\d{5,20}";

    private final EmpleadoDAO empleadoDao;

    public EmpleadoServicio(EmpleadoDAO empleadoDao) {
        this.empleadoDao = empleadoDao;
    }

    public int registrarEmpleado(Empleado empleado) throws SQLException {
        validarEmpleado(empleado);
        if (empleadoDao.consultarPorDocumento(empleado.getDocumento()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un empleado con el documento "
                    + empleado.getDocumento());
        }
        return empleadoDao.insertar(empleado);
    }

    public List<Empleado> listarEmpleados() throws SQLException {
        return empleadoDao.consultarTodos();
    }

    public Optional<Empleado> buscarPorId(int idEmpleado) throws SQLException {
        return empleadoDao.consultarPorId(idEmpleado);
    }

    public Optional<Empleado> buscarPorDocumento(String documento) throws SQLException {
        return empleadoDao.consultarPorDocumento(documento);
    }

    public boolean actualizarEmpleado(Empleado empleado) throws SQLException {
        validarEmpleado(empleado);
        Optional<Empleado> otroEmpleado = empleadoDao.consultarPorDocumento(empleado.getDocumento());
        if (otroEmpleado.isPresent() && otroEmpleado.get().getIdEmpleado() != empleado.getIdEmpleado()) {
            throw new IllegalArgumentException("El documento " + empleado.getDocumento()
                    + " ya pertenece a otro empleado");
        }
        return empleadoDao.actualizar(empleado);
    }

    public boolean eliminarEmpleado(int idEmpleado) throws SQLException {
        try {
            return empleadoDao.eliminar(idEmpleado);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("No se puede eliminar: el empleado tiene usuario o nóminas registradas");
        }
    }

    private void validarEmpleado(Empleado empleado) {
        if (empleado.getDocumento() == null || !empleado.getDocumento().matches(PATRON_DOCUMENTO)) {
            throw new IllegalArgumentException("El documento debe tener solo números (entre 5 y 20 dígitos)");
        }
        if (estaVacio(empleado.getNombres()) || estaVacio(empleado.getApellidos())) {
            throw new IllegalArgumentException("Los nombres y los apellidos son obligatorios");
        }
        LocalDate fechaNacimiento = empleado.getFechaNacimiento();
        if (fechaNacimiento == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria");
        }
        if (fechaNacimiento.isAfter(LocalDate.now().minusYears(EDAD_MINIMA))) {
            throw new IllegalArgumentException("El empleado debe ser mayor de " + EDAD_MINIMA + " años");
        }
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
