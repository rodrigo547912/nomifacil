package co.edu.sena.nomifacil.dao;

import co.edu.sena.nomifacil.modelo.Empleado;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones CRUD sobre la tabla empleados.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public interface EmpleadoDAO {

    /** Inserta un empleado y devuelve el id que le asignó la base de datos. */
    int insertar(Empleado empleado) throws SQLException;

    /** Consulta todos los empleados ordenados por apellidos. */
    List<Empleado> consultarTodos() throws SQLException;

    /** Consulta un empleado por su id. */
    Optional<Empleado> consultarPorId(int idEmpleado) throws SQLException;

    /** Consulta un empleado por su número de documento. */
    Optional<Empleado> consultarPorDocumento(String documento) throws SQLException;

    /** Actualiza los datos de un empleado. Devuelve true si se modificó. */
    boolean actualizar(Empleado empleado) throws SQLException;

    /** Elimina un empleado por su id. Devuelve true si se eliminó. */
    boolean eliminar(int idEmpleado) throws SQLException;
}
