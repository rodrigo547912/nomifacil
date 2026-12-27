// Funciones para llamar a la API REST del servidor Node.js de NomiFácil.
// Cumple la misma función que ClienteApi en la app Android.
// Autor: Fausto Rodrigo López Oviedo

// Las rutas empiezan por /api; Vite las envía al servidor (ver vite.config.js)
const URL_BASE = '/api';

const ESTADO_NO_AUTORIZADO = 401;
const MENSAJE_SIN_CONEXION = 'No se pudo conectar con el servidor. Revise que esté encendido.';

/** Error de la API con el código HTTP, para saber si la sesión venció (401). */
export class ErrorApi extends Error {
    constructor(mensaje, estado, errores = {}) {
        super(mensaje);
        this.name = 'ErrorApi';
        this.estado = estado;
        this.errores = errores;   // Errores por campo que devuelve el servidor (empleados)
    }

    get esSesionVencida() {
        return this.estado === ESTADO_NO_AUTORIZADO;
    }
}

/**
 * Hace una petición a la API y devuelve el JSON de la respuesta.
 * @param {string} ruta ruta después de /api, por ejemplo '/nominas'
 * @param {object} opciones metodo, cuerpo y token
 */
async function peticion(ruta, { metodo = 'GET', cuerpo, token } = {}) {
    const encabezados = { 'Content-Type': 'application/json' };
    if (token) {
        encabezados.Authorization = `Bearer ${token}`;   // El middleware verificarToken lo exige
    }

    let respuesta;
    try {
        respuesta = await fetch(URL_BASE + ruta, {
            method: metodo,
            headers: encabezados,
            body: cuerpo ? JSON.stringify(cuerpo) : undefined
        });
    } catch {
        throw new ErrorApi(MENSAJE_SIN_CONEXION, 0);
    }

    const datos = await respuesta.json().catch(() => ({}));
    if (!respuesta.ok) {
        throw new ErrorApi(datos.mensaje || 'Ocurrió un error, intente de nuevo', respuesta.status, datos.errores);
    }
    return datos;
}

// ---------- Inicio de sesión (HU-01) ----------
export function iniciarSesionApi(correo, contrasena) {
    return peticion('/auth/login', { metodo: 'POST', cuerpo: { correo, contrasena } });
}

// ---------- Nóminas del empleado (HU-02, HU-03, HU-05) ----------
export function consultarMisNominas(token) {
    return peticion('/nominas', { token });
}

export function consultarNomina(idNomina, token) {
    return peticion(`/nominas/${encodeURIComponent(idNomina)}`, { token });
}

// ---------- Empleados del administrador (HU-06) ----------
export function consultarEmpleados() {
    return peticion('/empleados');
}

export function registrarEmpleado(empleado) {
    return peticion('/empleados', { metodo: 'POST', cuerpo: empleado });
}

export function actualizarEmpleado(idEmpleado, empleado) {
    return peticion(`/empleados/${idEmpleado}`, { metodo: 'PUT', cuerpo: empleado });
}

export function eliminarEmpleado(idEmpleado) {
    return peticion(`/empleados/${idEmpleado}`, { metodo: 'DELETE' });
}
