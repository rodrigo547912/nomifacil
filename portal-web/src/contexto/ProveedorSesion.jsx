// Proveedor de la sesión: guarda el token y el usuario y los comparte con todos los componentes.
// Cumple la misma función que GestorSesion en la app Android.
// Autor: Fausto Rodrigo López Oviedo
import { useState } from 'react';
import ContextoSesion from './ContextoSesion.js';

// Clave con la que se guarda la sesión en el navegador
const CLAVE_SESION = 'nomifacil_sesion';

/** Lee la sesión guardada; si no hay o el navegador no deja leerla, devuelve null. */
function leerSesionGuardada() {
    try {
        const texto = sessionStorage.getItem(CLAVE_SESION);
        return texto ? JSON.parse(texto) : null;
    } catch {
        return null;
    }
}

function ProveedorSesion({ children }) {
    // sessionStorage: la sesión se borra al cerrar la pestaña, más seguro en computadores compartidos
    const [sesion, setSesion] = useState(leerSesionGuardada);
    // Aviso para mostrar en el login, por ejemplo cuando la sesión venció
    const [aviso, setAviso] = useState('');

    /** Guarda el token y el usuario que devuelve POST /api/auth/login. */
    function iniciarSesion(token, usuario) {
        const nuevaSesion = { token, usuario };
        setSesion(nuevaSesion);
        setAviso('');
        try {
            sessionStorage.setItem(CLAVE_SESION, JSON.stringify(nuevaSesion));
        } catch {
            // Si el navegador no deja guardar, la sesión sigue en memoria mientras la página esté abierta
        }
    }

    /**
     * Borra la sesión (HU-04 Cerrar sesión o token vencido).
     * Al quedar sin sesión, RutaProtegida envía al usuario al login.
     * @param {string} mensaje aviso opcional que se muestra en el login
     */
    function cerrarSesion(mensaje = '') {
        setSesion(null);
        setAviso(mensaje);
        try {
            sessionStorage.removeItem(CLAVE_SESION);
        } catch {
            // No hay nada más que hacer: la sesión ya se borró de la memoria
        }
    }

    const valor = {
        token: sesion?.token ?? null,
        usuario: sesion?.usuario ?? null,
        aviso,
        iniciarSesion,
        cerrarSesion
    };

    return <ContextoSesion.Provider value={valor}>{children}</ContextoSesion.Provider>;
}

export default ProveedorSesion;
