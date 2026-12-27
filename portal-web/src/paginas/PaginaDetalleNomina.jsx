// Página de detalle de una nómina (HU-03): lee el id de la URL y pide GET /api/nominas/:id.
// El servidor solo devuelve la nómina si es del usuario que la pide (HU-05).
// Autor: Fausto Rodrigo López Oviedo
import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router';
import Plantilla from '../componentes/estructura/Plantilla.jsx';
import FilaValor from '../componentes/nominas/FilaValor.jsx';
import Cargando from '../componentes/comunes/Cargando.jsx';
import MensajeAlerta from '../componentes/comunes/MensajeAlerta.jsx';
import Boton from '../componentes/comunes/Boton.jsx';
import { useSesion } from '../hooks/useSesion.js';
import { useSesionVencida } from '../hooks/useSesionVencida.js';
import { consultarNomina } from '../servicios/servicioApi.js';
import { nombrePeriodo, fechaCorta } from '../utilidades/formato.js';
import estilos from './PaginaDetalleNomina.module.css';

function PaginaDetalleNomina() {
    const { idNomina } = useParams();
    const { token } = useSesion();
    const atenderError = useSesionVencida();
    const navegar = useNavigate();

    const [nomina, setNomina] = useState(null);
    const [cargando, setCargando] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        let activo = true;
        consultarNomina(idNomina, token)
            .then((datos) => {
                if (activo) {
                    setNomina(datos);
                }
            })
            .catch((errorApi) => {
                // Si alguien cambia el id por el de otra persona, el servidor responde "Nómina no encontrada"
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
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [idNomina, token]);

    return (
        <Plantilla titulo="Detalle de nómina">
            <div className={estilos.volver}>
                <Boton variante="secundario" texto="← Volver a mis nóminas" alHacerClic={() => navegar('/nominas')} />
            </div>

            {cargando && <Cargando texto="Consultando la nómina…" />}
            <MensajeAlerta tipo="error" texto={error} />

            {nomina && (
                <article className={estilos.tarjeta}>
                    <h2 className={estilos.periodo}>{nombrePeriodo(nomina.fechaInicio)}</h2>
                    <p className={estilos.rango}>
                        Del {fechaCorta(nomina.fechaInicio)} al {fechaCorta(nomina.fechaFin)}
                    </p>
                    <dl className={estilos.valores}>
                        <FilaValor etiqueta="Total devengado" valor={nomina.totalDevengado} />
                        <FilaValor etiqueta="Total deducciones" valor={nomina.totalDeducciones} tipo="deduccion" />
                        <FilaValor etiqueta="Neto a pagar" valor={nomina.netoAPagar} tipo="neto" />
                    </dl>
                    <p className={estilos.nota}>
                        El neto a pagar lo calcula el sistema: devengado menos deducciones.
                    </p>
                </article>
            )}
        </Plantilla>
    );
}

export default PaginaDetalleNomina;
