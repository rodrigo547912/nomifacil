// Indicador de carga mientras llegan los datos del servidor (como el ProgressBar de Android)
// Autor: Fausto Rodrigo López Oviedo
import estilos from './Cargando.module.css';

function Cargando({ texto = 'Cargando…' }) {
    return (
        <div className={estilos.contenedor} role="status">
            <span className={estilos.circulo} aria-hidden="true" />
            <span>{texto}</span>
        </div>
    );
}

export default Cargando;
