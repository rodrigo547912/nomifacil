// Barra azul superior con el nombre del sistema, el título de la página y el menú del usuario
// Autor: Fausto Rodrigo López Oviedo
import MenuUsuario from './MenuUsuario.jsx';
import estilos from './BarraSuperior.module.css';

function BarraSuperior({ titulo, alActualizar }) {
    return (
        <header className={estilos.barra}>
            <div className={estilos.marca}>
                <span className={estilos.logo} aria-hidden="true">N</span>
                <span className={estilos.nombre}>NomiFácil</span>
            </div>
            <h1 className={estilos.titulo}>{titulo}</h1>
            <MenuUsuario alActualizar={alActualizar} />
        </header>
    );
}

export default BarraSuperior;
