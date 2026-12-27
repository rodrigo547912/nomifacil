// Fila del detalle de nómina: etiqueta a la izquierda y valor en pesos a la derecha
// Autor: Fausto Rodrigo López Oviedo
import { moneda } from '../../utilidades/formato.js';
import estilos from './FilaValor.module.css';

/** @param {'normal'|'deduccion'|'neto'} tipo cambia el color: rojo para deducciones y verde para el neto */
function FilaValor({ etiqueta, valor, tipo = 'normal' }) {
    const texto = tipo === 'deduccion' ? `- ${moneda(valor)}` : moneda(valor);
    return (
        <div className={`${estilos.fila} ${estilos[tipo]}`}>
            <dt>{etiqueta}</dt>
            <dd>{texto}</dd>
        </div>
    );
}

export default FilaValor;
