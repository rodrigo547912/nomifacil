// Rutas de nóminas (protegidas con token)
// Autor: Fausto Rodrigo López Oviedo
const express = require('express');
const verificarToken = require('../middleware/verificarToken');
const nominaControlador = require('../controladores/nominaControlador');

const enrutador = express.Router();

enrutador.use(verificarToken);                                // Todas exigen sesión iniciada
enrutador.get('/', nominaControlador.listarMisNominas);       // Mis nóminas
enrutador.get('/:id', nominaControlador.obtenerMiNomina);     // Detalle de una nómina

module.exports = enrutador;
