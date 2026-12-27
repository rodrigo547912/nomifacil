// Hook que atiende los errores de la API: si la sesión venció (401), cierra la sesión con un aviso
// Autor: Fausto Rodrigo López Oviedo
import { useSesion } from './useSesion.js';

export const MENSAJE_SESION_VENCIDA = 'Su sesión expiró. Inicie sesión de nuevo.';

/**
 * Devuelve una función que recibe el error de la API.
 * Retorna true si era una sesión vencida (RutaProtegida lleva al login); false si es otro error.
 */
export function useSesionVencida() {
    const { cerrarSesion } = useSesion();

    return function atenderError(error) {
        if (error.esSesionVencida) {
            cerrarSesion(MENSAJE_SESION_VENCIDA);
            return true;
        }
        return false;
    };
}
