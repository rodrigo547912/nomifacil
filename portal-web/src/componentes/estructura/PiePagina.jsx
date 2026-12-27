// Pie de página con el nombre del sistema y el año
// Autor: Fausto Rodrigo López Oviedo
import estilos from './PiePagina.module.css';

const ANIO_ACTUAL = new Date().getFullYear();

function PiePagina() {
    return (
        <footer className={estilos.pie}>
            NomiFácil © {ANIO_ACTUAL} · Proyecto formativo ADSO, SENA
        </footer>
    );
}

export default PiePagina;
