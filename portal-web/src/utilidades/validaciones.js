// Validaciones de los formularios, con las mismas reglas que la app Android y el servidor
// Autor: Fausto Rodrigo López Oviedo

export const LONGITUD_MAXIMA_CORREO = 100;
export const LONGITUD_MAXIMA_CONTRASENA = 50;
export const LONGITUD_MAXIMA_NOMBRE = 80;      // Igual al tamaño de la columna en la base de datos
export const LONGITUD_MAXIMA_DOCUMENTO = 20;
export const EDAD_MINIMA = 18;

const PATRON_CORREO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const PATRON_DOCUMENTO = /^\d{5,20}$/;
// Solo letras (con tildes y ñ), espacios, apóstrofo y guion
const PATRON_NOMBRE = /^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ' -]+$/;

/** Valida el formulario de inicio de sesión. Devuelve un objeto con los errores por campo. */
export function validarLogin(correo, contrasena) {
    const errores = {};
    const correoLimpio = correo.trim();

    if (!PATRON_CORREO.test(correoLimpio)) {
        errores.correo = 'Escriba un correo válido';
    } else if (correoLimpio.length > LONGITUD_MAXIMA_CORREO) {
        errores.correo = `El correo no puede tener más de ${LONGITUD_MAXIMA_CORREO} caracteres`;
    }

    if (contrasena.length === 0) {
        errores.contrasena = 'Escriba su contraseña';
    } else if (contrasena.length > LONGITUD_MAXIMA_CONTRASENA) {
        errores.contrasena = `La contraseña no puede tener más de ${LONGITUD_MAXIMA_CONTRASENA} caracteres`;
    }
    return errores;
}

/** Valida los datos de un empleado antes de enviarlos a /api/empleados. */
export function validarEmpleado({ documento, nombres, apellidos, fechaNacimiento }) {
    const errores = {};

    if (!PATRON_DOCUMENTO.test(documento.trim())) {
        errores.documento = 'El documento debe tener solo números (entre 5 y 20 dígitos)';
    }
    if (!nombres.trim()) {
        errores.nombres = 'Los nombres son obligatorios';
    } else if (!PATRON_NOMBRE.test(nombres.trim())) {
        errores.nombres = 'Los nombres solo pueden tener letras y espacios';
    }
    if (!apellidos.trim()) {
        errores.apellidos = 'Los apellidos son obligatorios';
    } else if (!PATRON_NOMBRE.test(apellidos.trim())) {
        errores.apellidos = 'Los apellidos solo pueden tener letras y espacios';
    }

    if (!fechaNacimiento) {
        errores.fechaNacimiento = 'Escriba una fecha válida';
    } else {
        const fechaLimite = new Date();
        fechaLimite.setFullYear(fechaLimite.getFullYear() - EDAD_MINIMA);
        if (new Date(fechaNacimiento) > fechaLimite) {
            errores.fechaNacimiento = `El empleado debe ser mayor de ${EDAD_MINIMA} años`;
        }
    }
    return errores;
}

/** Indica si un objeto de errores no tiene ninguno. */
export function sinErrores(errores) {
    return Object.keys(errores).length === 0;
}
