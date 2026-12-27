// Botón reutilizable con variantes y estado de carga
// Autor: Fausto Rodrigo López Oviedo
import estilos from './Boton.module.css';

/**
 * @param {'principal'|'secundario'|'peligro'} variante color del botón
 * @param {boolean} cargando si es true, el botón se desactiva para evitar envíos repetidos
 */
function Boton({ texto, variante = 'principal', cargando = false, tipo = 'button', alHacerClic, deshabilitado = false }) {
    return (
        <button
            type={tipo}
            className={`${estilos.boton} ${estilos[variante]}`}
            disabled={cargando || deshabilitado}
            aria-busy={cargando}
            onClick={alHacerClic}
        >
            {cargando ? 'Cargando…' : texto}
        </button>
    );
}

export default Boton;
