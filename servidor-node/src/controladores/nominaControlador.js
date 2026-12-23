// Controlador de consulta de nóminas: cada empleado ve solo las suyas
// Autor: Fausto Rodrigo López Oviedo
const nominaModelo = require('../modelos/nominaModelo');

/** Convierte una fila de la base de datos al formato JSON que usa la app. */
function aRespuesta(fila) {
    return {
        idNomina: fila.id_nomina,
        fechaInicio: fila.fecha_inicio,
        fechaFin: fila.fecha_fin,
        totalDevengado: Number(fila.total_devengado),
        totalDeducciones: Number(fila.total_deducciones),
        netoAPagar: Number(fila.neto_a_pagar)
    };
}

async function listarMisNominas(req, res) {
    try {
        const filas = await nominaModelo.consultarPorEmpleado(req.usuario.idEmpleado);
        res.json(filas.map(aRespuesta));
    } catch (error) {
        console.error(error);
        res.status(500).json({ mensaje: 'Error interno del servidor' });
    }
}

async function obtenerMiNomina(req, res) {
    const idNomina = Number.parseInt(req.params.id, 10);
    if (Number.isNaN(idNomina)) {
        return res.status(400).json({ mensaje: 'Identificador de nómina no válido' });
    }
    try {
        const fila = await nominaModelo.consultarDetalle(idNomina, req.usuario.idEmpleado);
        if (!fila) {
            return res.status(404).json({ mensaje: 'Nómina no encontrada' });
        }
        res.json(aRespuesta(fila));
    } catch (error) {
        console.error(error);
        res.status(500).json({ mensaje: 'Error interno del servidor' });
    }
}

module.exports = { listarMisNominas, obtenerMiNomina };
