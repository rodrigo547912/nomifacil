// Hook propio para usar la sesión en cualquier componente con una sola línea
// Autor: Fausto Rodrigo López Oviedo
import { useContext } from 'react';
import ContextoSesion from '../contexto/ContextoSesion.js';

/** Devuelve { token, usuario, aviso, iniciarSesion, cerrarSesion }. */
export function useSesion() {
    const sesion = useContext(ContextoSesion);
    if (sesion === null) {
        throw new Error('useSesion debe usarse dentro de ProveedorSesion');
    }
    return sesion;
}
