// Consultas SQL de la tabla empleados (insertar, consultar, actualizar y eliminar)
// Autor: Fausto Rodrigo López Oviedo
const { conexionBD } = require('../config/conexion');

const COLUMNAS = 'id_empleado, documento, nombres, apellidos, fecha_nacimiento';

async function consultarTodos() {
    const [filas] = await conexionBD.query(
        `SELECT ${COLUMNAS} FROM empleados ORDER BY apellidos, nombres`
    );
    return filas;
}

async function consultarPorId(idEmpleado) {
    const [filas] = await conexionBD.execute(
        `SELECT ${COLUMNAS} FROM empleados WHERE id_empleado = ?`,
        [idEmpleado]
    );
    return filas[0] || null;
}

async function insertar(empleado) {
    const [resultado] = await conexionBD.execute(
        'INSERT INTO empleados (documento, nombres, apellidos, fecha_nacimiento) VALUES (?, ?, ?, ?)',
        [empleado.documento, empleado.nombres, empleado.apellidos, empleado.fechaNacimiento]
    );
    return resultado.insertId;
}

async function actualizar(idEmpleado, empleado) {
    const [resultado] = await conexionBD.execute(
        'UPDATE empleados SET documento = ?, nombres = ?, apellidos = ?, fecha_nacimiento = ? WHERE id_empleado = ?',
        [empleado.documento, empleado.nombres, empleado.apellidos, empleado.fechaNacimiento, idEmpleado]
    );
    return resultado.affectedRows > 0;
}

async function eliminar(idEmpleado) {
    const [resultado] = await conexionBD.execute(
        'DELETE FROM empleados WHERE id_empleado = ?',
        [idEmpleado]
    );
    return resultado.affectedRows > 0;
}

module.exports = { consultarTodos, consultarPorId, insertar, actualizar, eliminar };
