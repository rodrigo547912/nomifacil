package co.edu.sena.nomifacil.dao;

import co.edu.sena.nomifacil.conexion.ConexionBD;
import co.edu.sena.nomifacil.modelo.Empleado;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de {@link EmpleadoDAO}.
 * Todas las sentencias usan PreparedStatement para evitar inyección SQL.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class EmpleadoDAOImpl implements EmpleadoDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO empleados (documento, nombres, apellidos, fecha_nacimiento) VALUES (?, ?, ?, ?)";
    private static final String SQL_CONSULTAR_TODOS =
            "SELECT id_empleado, documento, nombres, apellidos, fecha_nacimiento "
            + "FROM empleados ORDER BY apellidos, nombres";
    private static final String SQL_CONSULTAR_POR_ID =
            "SELECT id_empleado, documento, nombres, apellidos, fecha_nacimiento "
            + "FROM empleados WHERE id_empleado = ?";
    private static final String SQL_CONSULTAR_POR_DOCUMENTO =
            "SELECT id_empleado, documento, nombres, apellidos, fecha_nacimiento "
            + "FROM empleados WHERE documento = ?";
    private static final String SQL_ACTUALIZAR =
            "UPDATE empleados SET documento = ?, nombres = ?, apellidos = ?, fecha_nacimiento = ? "
            + "WHERE id_empleado = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM empleados WHERE id_empleado = ?";

    @Override
    public int insertar(Empleado empleado) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR,
                     Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(sentencia, empleado);
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    int idGenerado = llaves.getInt(1);
                    empleado.setIdEmpleado(idGenerado);
                    return idGenerado;
                }
            }
        }
        throw new SQLException("La base de datos no devolvió el id del nuevo empleado");
    }

    @Override
    public List<Empleado> consultarTodos() throws SQLException {
        List<Empleado> listaEmpleados = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_CONSULTAR_TODOS);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                listaEmpleados.add(mapearEmpleado(resultado));
            }
        }
        return listaEmpleados;
    }

    @Override
    public Optional<Empleado> consultarPorId(int idEmpleado) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_CONSULTAR_POR_ID)) {
            sentencia.setInt(1, idEmpleado);
            return ejecutarConsultaUnica(sentencia);
        }
    }

    @Override
    public Optional<Empleado> consultarPorDocumento(String documento) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_CONSULTAR_POR_DOCUMENTO)) {
            sentencia.setString(1, documento);
            return ejecutarConsultaUnica(sentencia);
        }
    }

    @Override
    public boolean actualizar(Empleado empleado) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            asignarParametros(sentencia, empleado);
            sentencia.setInt(5, empleado.getIdEmpleado());
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idEmpleado) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setInt(1, idEmpleado);
            return sentencia.executeUpdate() > 0;
        }
    }

    private void asignarParametros(PreparedStatement sentencia, Empleado empleado) throws SQLException {
        sentencia.setString(1, empleado.getDocumento());
        sentencia.setString(2, empleado.getNombres());
        sentencia.setString(3, empleado.getApellidos());
        sentencia.setDate(4, Date.valueOf(empleado.getFechaNacimiento()));
    }

    private Optional<Empleado> ejecutarConsultaUnica(PreparedStatement sentencia) throws SQLException {
        try (ResultSet resultado = sentencia.executeQuery()) {
            if (resultado.next()) {
                return Optional.of(mapearEmpleado(resultado));
            }
            return Optional.empty();
        }
    }

    private Empleado mapearEmpleado(ResultSet resultado) throws SQLException {
        return new Empleado(
                resultado.getInt("id_empleado"),
                resultado.getString("documento"),
                resultado.getString("nombres"),
                resultado.getString("apellidos"),
                resultado.getDate("fecha_nacimiento").toLocalDate());
    }
}
