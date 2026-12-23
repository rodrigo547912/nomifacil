// Servidor de NomiFácil: API de empleados, inicio de sesión y nóminas
// Autor: Fausto Rodrigo López Oviedo
require('dotenv').config({ quiet: true });

const path = require('path');
const express = require('express');
const { probarConexion } = require('./src/config/conexion');
const empleadoRutas = require('./src/rutas/empleadoRutas');
const autenticacionRutas = require('./src/rutas/autenticacionRutas');
const nominaRutas = require('./src/rutas/nominaRutas');

const app = express();
const PUERTO = Number(process.env.PUERTO) || 3000;

app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

app.use('/api/empleados', empleadoRutas);   // Módulo web de empleados (EV01)
app.use('/api/auth', autenticacionRutas);    // Inicio de sesión de la app Android (AA3-EV01)
app.use('/api/nominas', nominaRutas);        // Consulta de nóminas de la app Android (AA3-EV01)

app.use((req, res) => {
    res.status(404).json({ mensaje: 'Ruta no encontrada' });
});

async function iniciarServidor() {
    if (!process.env.JWT_SECRETO) {
        console.error('Falta la variable JWT_SECRETO en el archivo .env (vea .env.example)');
        process.exit(1);
    }
    try {
        await probarConexion();
        console.log('Conexión exitosa con la base de datos nomifacil');
    } catch (error) {
        console.error('No se pudo conectar con la base de datos:', error.message);
        console.error('Revise que MySQL esté encendido en XAMPP y los datos del archivo .env');
        process.exit(1);
    }
    app.listen(PUERTO, () => {
        console.log(`Servidor NomiFácil en http://localhost:${PUERTO}`);
    });
}

iniciarServidor();
