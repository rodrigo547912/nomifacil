// Rutas REST del módulo de empleados
// Autor: Fausto Rodrigo López Oviedo
const express = require('express');
const empleadoControlador = require('../controladores/empleadoControlador');

const enrutador = express.Router();

enrutador.get('/', empleadoControlador.listarEmpleados);          // Consultar todos
enrutador.get('/:id', empleadoControlador.obtenerEmpleado);       // Consultar uno
enrutador.post('/', empleadoControlador.registrarEmpleado);        // Insertar
enrutador.put('/:id', empleadoControlador.actualizarEmpleado);    // Actualizar
enrutador.delete('/:id', empleadoControlador.eliminarEmpleado);   // Eliminar

module.exports = enrutador;
