// Protege las páginas privadas: solo deja pasar si hay una sesión activa (HU-05)
// Autor: Fausto Rodrigo López Oviedo
import { Navigate } from 'react-router';
import { useSesion } from '../../hooks/useSesion.js';
import { ROL_ADMINISTRADOR } from '../../utilidades/roles.js';

function RutaProtegida({ children, soloAdministrador = false }) {
    const { usuario } = useSesion();

    if (!usuario) {
        return <Navigate to="/login" replace />;     // Sin sesión: al login
    }
    if (soloAdministrador && usuario.rol !== ROL_ADMINISTRADOR) {
        return <Navigate to="/nominas" replace />;   // Empleado sin permiso: a sus nóminas
    }
    return children;
}

export default RutaProtegida;
