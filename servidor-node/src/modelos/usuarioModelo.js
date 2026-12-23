// Consultas SQL de la tabla usuarios (inicio de sesión de la app)
// Autor: Fausto Rodrigo López Oviedo
const { conexionBD } = require('../config/conexion');

/**
 * Busca un usuario por su correo y trae los datos del empleado asociado.
 * @param {string} correo correo con el que el usuario inicia sesión
 * @returns {Promise<object|null>} usuario encontrado o null
 */
async function consultarPorCorreo(correo) {
    const [filas] = await conexionBD.execute(
        `SELECT u.id_usuario, u.id_empleado, u.correo, u.contrasena_hash, u.rol,
                e.nombres, e.apellidos, e.documento
         FROM usuarios u
         JOIN empleados e ON e.id_empleado = u.id_empleado
         WHERE u.correo = ?`,
        [correo]
    );
    return filas[0] || null;
}

module.exports = { consultarPorCorreo };
