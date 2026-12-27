// Página "Mis nóminas" (HU-02): pide GET /api/nominas y muestra la lista
// Autor: Fausto Rodrigo López Oviedo
import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router';
import Plantilla from '../componentes/estructura/Plantilla.jsx';
import ListaNominas from '../componentes/nominas/ListaNominas.jsx';
import Cargando from '../componentes/comunes/Cargando.jsx';
import MensajeAlerta from '../componentes/comunes/MensajeAlerta.jsx';
import Boton from '../componentes/comunes/Boton.jsx';
import { useSesion } from '../hooks/useSesion.js';
import { useSesionVencida } from '../hooks/useSesionVencida.js';
import { consultarMisNominas } from '../servicios/servicioApi.js';
import estilos from './PaginaMisNominas.module.css';

function PaginaMisNominas() {
    const { token, usuario } = useSesion();
    const atenderError = useSesionVencida();
    const navegar = useNavigate();

    const [nominas, setNominas] = useState([]);
    const [cargando, setCargando] = useState(true);
    const [error, setError] = useState('');
    const [recarga, setRecarga] = useState(0);   // Al cambiar, se vuelve a consultar

    // Consulta las nóminas al abrir la página y cada vez que el usuario pulsa Actualizar
    useEffect(() => {
        let activo = true;   // Evita cambiar el estado si el usuario ya salió de la página
        consultarMisNominas(token)
            .then((datos) => {
                if (activo) {
                    setNominas(datos);
                    setError('');
                }
            })
            .catch((errorApi) => {
                if (activo && !atenderError(errorApi)) {
                    setError(errorApi.message);
                }
            })
            .finally(() => {
                if (activo) {
                    setCargando(false);
                }
            });
        return () => {
            activo = false;
        };
        // atenderError se crea en cada render; solo se consulta de nuevo si cambia el token o la recarga
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [token, recarga]);

    function actualizar() {
        setCargando(true);
        setRecarga((valor) => valor + 1);
    }

    return (
        <Plantilla titulo="Mis nóminas" alActualizar={actualizar}>
            <p className={estilos.saludo}>Hola, {usuario.nombres}</p>
            {cargando && <Cargando texto="Consultando sus nóminas…" />}
            {!cargando && error && (
                <>
                    <MensajeAlerta tipo="error" texto={error} />
                    <Boton variante="secundario" texto="Reintentar" alHacerClic={actualizar} />
                </>
            )}
            {!cargando && !error && (
                <ListaNominas nominas={nominas} alSeleccionar={(idNomina) => navegar(`/nominas/${idNomina}`)} />
            )}
        </Plantilla>
    );
}

export default PaginaMisNominas;
