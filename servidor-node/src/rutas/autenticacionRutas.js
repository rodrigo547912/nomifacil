// Rutas de autenticación
// Autor: Fausto Rodrigo López Oviedo
const express = require('express');
const autenticacionControlador = require('../controladores/autenticacionControlador');

const enrutador = express.Router();

enrutador.post('/login', autenticacionControlador.iniciarSesion);   // Iniciar sesión

module.exports = enrutador;
