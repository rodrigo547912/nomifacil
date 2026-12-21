package co.edu.sena.nomifacil.modelo;

import java.time.LocalDate;

/**
 * Representa un registro de la tabla empleados de NomiFácil.
 *
 * @author Fausto Rodrigo López Oviedo
 */
public class Empleado {

    private int idEmpleado;
    private String documento;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;

    public Empleado() {
    }

    public Empleado(String documento, String nombres, String apellidos, LocalDate fechaNacimiento) {
        this.documento = documento;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
    }

    public Empleado(int idEmpleado, String documento, String nombres, String apellidos,
                    LocalDate fechaNacimiento) {
        this(documento, nombres, apellidos, fechaNacimiento);
        this.idEmpleado = idEmpleado;
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    @Override
    public String toString() {
        return String.format("%-4d %-15s %-22s %-22s %s",
                idEmpleado, documento, nombres, apellidos, fechaNacimiento);
    }
}
