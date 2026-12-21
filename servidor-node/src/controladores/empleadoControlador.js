// Controlador del módulo de empleados: valida los datos y responde en JSON
// Autor: Fausto Rodrigo López Oviedo
const empleadoModelo = require('../modelos/empleadoModelo');

const EDAD_MINIMA = 18;
const PATRON_DOCUMENTO = /^\d{5,20}$/;
const PATRON_FECHA = /^\d{4}-\d{2}-\d{2}$/;

function validarEmpleado(datos) {
    const errores = {};
    const documento = String(datos.documento || '').trim();
    const nombres = String(datos.nombres || '').trim();
    const apellidos = String(datos.apellidos || '').trim();
    const fechaNacimiento = String(datos.fechaNacimiento || '').trim();

    if (!PATRON_DOCUMENTO.test(documento)) {
        errores.documento = 'El documento debe tener solo números (entre 5 y 20 dígitos)';
    }
    if (!nombres) {
        errores.nombres = 'Los nombres son obligatorios';
    }
    if (!apellidos) {
        errores.apellidos = 'Los apellidos son obligatorios';
    }
    if (!PATRON_FECHA.test(fechaNacimiento) || Number.isNaN(Date.parse(fechaNacimiento))) {
        errores.fechaNacimiento = 'Escriba una fecha válida';
    } else {
        const fechaLimite = new Date();
        fechaLimite.setFullYear(fechaLimite.getFullYear() - EDAD_MINIMA);
        if (new Date(fechaNacimiento) > fechaLimite) {
            errores.fechaNacimiento = `El empleado debe ser mayor de ${EDAD_MINIMA} años`;
        }
    }

    return { errores, empleado: { documento, nombres, apellidos, fechaNacimiento } };
}

function responderErrorBD(res, error) {
    if (error.code === 'ER_DUP_ENTRY') {
        return res.status(409).json({ mensaje: 'Ya existe un empleado con ese documento' });
    }
    if (error.code === 'ER_ROW_IS_REFERENCED_2' || error.code === 'ER_ROW_IS_REFERENCED') {
        return res.status(409).json({ mensaje: 'No se puede eliminar: el empleado tiene usuario o nóminas registradas' });
    }
    console.error(error);
    return res.status(500).json({ mensaje: 'Error interno del servidor' });
}

async function listarEmpleados(req, res) {
    try {
        res.json(await empleadoModelo.consultarTodos());
    } catch (error) {
        responderErrorBD(res, error);
    }
}

async function obtenerEmpleado(req, res) {
    try {
        const empleado = await empleadoModelo.consultarPorId(req.params.id);
        if (!empleado) {
            return res.status(404).json({ mensaje: 'Empleado no encontrado' });
        }
        res.json(empleado);
    } catch (error) {
        responderErrorBD(res, error);
    }
}

async function registrarEmpleado(req, res) {
    const { errores, empleado } = validarEmpleado(req.body);
    if (Object.keys(errores).length > 0) {
        return res.status(400).json({ mensaje: 'Datos no válidos', errores });
    }
    try {
        const idEmpleado = await empleadoModelo.insertar(empleado);
        res.status(201).json({ mensaje: 'Empleado registrado', idEmpleado });
    } catch (error) {
        responderErrorBD(res, error);
    }
}

async function actualizarEmpleado(req, res) {
    const { errores, empleado } = validarEmpleado(req.body);
    if (Object.keys(errores).length > 0) {
        return res.status(400).json({ mensaje: 'Datos no válidos', errores });
    }
    try {
        const fueActualizado = await empleadoModelo.actualizar(req.params.id, empleado);
        if (!fueActualizado) {
            return res.status(404).json({ mensaje: 'Empleado no encontrado' });
        }
        res.json({ mensaje: 'Empleado actualizado' });
    } catch (error) {
        responderErrorBD(res, error);
    }
}

async function eliminarEmpleado(req, res) {
    try {
        const fueEliminado = await empleadoModelo.eliminar(req.params.id);
        if (!fueEliminado) {
            return res.status(404).json({ mensaje: 'Empleado no encontrado' });
        }
        res.json({ mensaje: 'Empleado eliminado' });
    } catch (error) {
        responderErrorBD(res, error);
    }
}

module.exports = {
    listarEmpleados,
    obtenerEmpleado,
    registrarEmpleado,
    actualizarEmpleado,
    eliminarEmpleado
};
