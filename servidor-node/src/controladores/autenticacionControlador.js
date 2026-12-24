// Controlador de inicio de sesión de la app NomiFácil
// Autor: Fausto Rodrigo López Oviedo
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const usuarioModelo = require('../modelos/usuarioModelo');

const DURACION_TOKEN = '8h';
const PATRON_CORREO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const MENSAJE_CREDENCIALES = 'Correo o contraseña incorrectos';
const LONGITUD_MAXIMA_CORREO = 100;      // Igual al límite del campo en la app
const LONGITUD_MAXIMA_CONTRASENA = 50;

async function iniciarSesion(req, res) {
    const correo = String(req.body.correo || '').trim().toLowerCase();
    const contrasena = String(req.body.contrasena || '');

    if (!PATRON_CORREO.test(correo) || contrasena.length === 0) {
        return res.status(400).json({ mensaje: 'Escriba un correo válido y su contraseña' });
    }
    // Validación de longitud: se repite en el servidor por si alguien llama la API sin usar la app
    if (correo.length > LONGITUD_MAXIMA_CORREO || contrasena.length > LONGITUD_MAXIMA_CONTRASENA) {
        return res.status(400).json({ mensaje: 'El correo o la contraseña superan la longitud permitida' });
    }

    try {
        const usuario = await usuarioModelo.consultarPorCorreo(correo);
        // Se usa el mismo mensaje si el correo no existe o si la contraseña falla,
        // para no revelar qué correos están registrados
        const contrasenaValida = usuario !== null
            && await bcrypt.compare(contrasena, usuario.contrasena_hash);
        if (!contrasenaValida) {
            return res.status(401).json({ mensaje: MENSAJE_CREDENCIALES });
        }

        const token = jwt.sign(
            { idUsuario: usuario.id_usuario, idEmpleado: usuario.id_empleado, rol: usuario.rol },
            process.env.JWT_SECRETO,
            { expiresIn: DURACION_TOKEN }
        );

        res.json({
            token,
            usuario: {
                idEmpleado: usuario.id_empleado,
                nombres: usuario.nombres,
                apellidos: usuario.apellidos,
                correo: usuario.correo,
                rol: usuario.rol
            }
        });
    } catch (error) {
        console.error(error);
        res.status(500).json({ mensaje: 'Error interno del servidor' });
    }
}

module.exports = { iniciarSesion };
