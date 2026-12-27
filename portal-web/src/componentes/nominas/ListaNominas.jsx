// Lista de nóminas: crea una TarjetaNomina por cada nómina que llega del servidor
// Autor: Fausto Rodrigo López Oviedo
import TarjetaNomina from './TarjetaNomina.jsx';
import estilos from './ListaNominas.module.css';

function ListaNominas({ nominas, alSeleccionar }) {
    if (nominas.length === 0) {
        return <p className={estilos.vacio}>Todavía no tiene nóminas registradas.</p>;
    }
    return (
        <ul className={estilos.lista}>
            {/* key: React usa idNomina para actualizar solo la tarjeta que cambia */}
            {nominas.map((nomina) => (
                <li key={nomina.idNomina}>
                    <TarjetaNomina nomina={nomina} alSeleccionar={alSeleccionar} />
                </li>
            ))}
        </ul>
    );
}

export default ListaNominas;
