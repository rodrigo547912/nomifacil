// Consultas SQL de la tabla nominas (consulta desde la app Android)
// Autor: Fausto Rodrigo López Oviedo
const { conexionBD } = require('../config/conexion');

// El neto a pagar lo calcula el servidor; la app solo lo muestra
const COLUMNAS_NOMINA = `
    n.id_nomina, p.fecha_inicio, p.fecha_fin,
    n.total_devengado, n.total_deducciones,
    (n.total_devengado - n.total_deducciones) AS neto_a_pagar`;

/**
 * Consulta las nóminas de un empleado, de la más reciente a la más antigua.
 * @param {number} idEmpleado empleado dueño de las nóminas
 */
async function consultarPorEmpleado(idEmpleado) {
    const [filas] = await conexionBD.execute(
        `SELECT ${COLUMNAS_NOMINA}
         FROM nominas n
         JOIN periodos_nomina p ON p.id_periodo = n.id_periodo
         WHERE n.id_empleado = ?
         ORDER BY p.fecha_inicio DESC`,
        [idEmpleado]
    );
    return filas;
}

/**
 * Consulta una nómina solo si pertenece al empleado que la pide.
 * Así un empleado no puede ver la nómina de otro cambiando el id.
 */
async function consultarDetalle(idNomina, idEmpleado) {
    const [filas] = await conexionBD.execute(
        `SELECT ${COLUMNAS_NOMINA}
         FROM nominas n
         JOIN periodos_nomina p ON p.id_periodo = n.id_periodo
         WHERE n.id_nomina = ? AND n.id_empleado = ?`,
        [idNomina, idEmpleado]
    );
    return filas[0] || null;
}

module.exports = { consultarPorEmpleado, consultarDetalle };
