// Middleware que protege las rutas privadas: exige un token JWT válido
// Autor: Fausto Rodrigo López Oviedo
const jwt = require('jsonwebtoken');

const PREFIJO_BEARER = 'Bearer ';

function verificarToken(req, res, next) {
    const encabezado = req.headers.authorization || '';
    if (!encabezado.startsWith(PREFIJO_BEARER)) {
        return res.status(401).json({ mensaje: 'Debe iniciar sesión' });
    }

    const token = encabezado.substring(PREFIJO_BEARER.length);
    try {
        // Guardamos los datos del usuario para que los usen los controladores
        req.usuario = jwt.verify(token, process.env.JWT_SECRETO);
        next();
    } catch (error) {
        return res.status(401).json({ mensaje: 'La sesión expiró, inicie sesión de nuevo' });
    }
}

module.exports = verificarToken;
