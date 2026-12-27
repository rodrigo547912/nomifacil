// Tarjeta de una nómina: período, fechas y neto a pagar (mismo diseño que la app Android)
// Autor: Fausto Rodrigo López Oviedo
import { nombrePeriodo, fechaCorta, moneda } from '../../utilidades/formato.js';
import estilos from './TarjetaNomina.module.css';

function TarjetaNomina({ nomina, alSeleccionar }) {
    // Es un botón para que también se pueda abrir con el teclado (Tab y Enter)
    return (
        <button type="button" className={estilos.tarjeta} onClick={() => alSeleccionar(nomina.idNomina)}>
            <div>
                <h3 className={estilos.periodo}>{nombrePeriodo(nomina.fechaInicio)}</h3>
                <p className={estilos.rango}>
                    Del {fechaCorta(nomina.fechaInicio)} al {fechaCorta(nomina.fechaFin)}
                </p>
            </div>
            <div className={estilos.neto}>
                <small>Neto a pagar</small>
                <strong>{moneda(nomina.netoAPagar)}</strong>
            </div>
        </button>
    );
}

export default TarjetaNomina;
