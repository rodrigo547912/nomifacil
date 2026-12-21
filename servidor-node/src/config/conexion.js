// Conexión a la base de datos nomifacil (MySQL / MariaDB de XAMPP)
// Autor: Fausto Rodrigo López Oviedo
const mysql = require('mysql2/promise');

const conexionBD = mysql.createPool({
    host: process.env.DB_HOST || '127.0.0.1',
    port: Number(process.env.DB_PUERTO) || 3307,
    user: process.env.DB_USUARIO || 'root',
    password: process.env.DB_CONTRASENA || '',
    database: process.env.DB_NOMBRE || 'nomifacil',
    waitForConnections: true,
    connectionLimit: 10,
    dateStrings: true
});

async function probarConexion() {
    const conexion = await conexionBD.getConnection();
    conexion.release();
}

module.exports = { conexionBD, probarConexion };
