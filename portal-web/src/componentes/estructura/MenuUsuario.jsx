// Menú del usuario: nombre, navegación, Actualizar y Cerrar sesión (HU-04)
// Autor: Fausto Rodrigo López Oviedo
import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router';
import { useSesion } from '../../hooks/useSesion.js';
import { ROL_ADMINISTRADOR } from '../../utilidades/roles.js';
import estilos from './MenuUsuario.module.css';

function MenuUsuario({ alActualizar }) {
    const { usuario, cerrarSesion } = useSesion();
    const navegar = useNavigate();
    const [abierto, setAbierto] = useState(false);
    const refMenu = useRef(null);

    // Cierra el menú al hacer clic por fuera o al pulsar Escape
    useEffect(() => {
        if (!abierto) {
            return undefined;
        }
        function alClicFuera(evento) {
            if (refMenu.current && !refMenu.current.contains(evento.target)) {
                setAbierto(false);
            }
        }
        function alPulsarTecla(evento) {
            if (evento.key === 'Escape') {
                setAbierto(false);
            }
        }
        document.addEventListener('mousedown', alClicFuera);
        document.addEventListener('keydown', alPulsarTecla);
        return () => {
            document.removeEventListener('mousedown', alClicFuera);
            document.removeEventListener('keydown', alPulsarTecla);
        };
    }, [abierto]);

    function irA(ruta) {
        setAbierto(false);
        navegar(ruta);
    }

    function actualizar() {
        setAbierto(false);
        alActualizar();
    }

    function salir() {
        cerrarSesion();
        navegar('/login', { replace: true });
    }

    const esAdministrador = usuario.rol === ROL_ADMINISTRADOR;

    return (
        <div className={estilos.contenedor} ref={refMenu}>
            <button
                type="button"
                className={estilos.botonMenu}
                aria-haspopup="true"
                aria-expanded={abierto}
                onClick={() => setAbierto(!abierto)}
            >
                {usuario.nombres} ▾
            </button>

            {/* Fondo blanco y letras oscuras: así no se repite el defecto D-01 de contraste de la app */}
            {abierto && (
                <ul className={estilos.lista}>
                    <li><button type="button" onClick={() => irA('/nominas')}>Mis nóminas</button></li>
                    {esAdministrador && (
                        <li><button type="button" onClick={() => irA('/empleados')}>Empleados</button></li>
                    )}
                    {alActualizar && (
                        <li><button type="button" onClick={actualizar}>Actualizar</button></li>
                    )}
                    <li><button type="button" className={estilos.salir} onClick={salir}>Cerrar sesión</button></li>
                </ul>
            )}
        </div>
    );
}

export default MenuUsuario;
