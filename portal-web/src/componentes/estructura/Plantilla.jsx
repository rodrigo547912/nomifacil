// Estructura común de las páginas privadas: barra arriba, contenido en el centro y pie abajo
// Autor: Fausto Rodrigo López Oviedo
import BarraSuperior from './BarraSuperior.jsx';
import PiePagina from './PiePagina.jsx';
import estilos from './Plantilla.module.css';

function Plantilla({ titulo, alActualizar, children }) {
    return (
        <div className={estilos.pagina}>
            <BarraSuperior titulo={titulo} alActualizar={alActualizar} />
            <main className={estilos.contenido}>{children}</main>
            <PiePagina />
        </div>
    );
}

export default Plantilla;
