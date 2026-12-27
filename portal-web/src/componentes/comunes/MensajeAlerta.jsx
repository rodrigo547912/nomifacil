// Mensaje de éxito o de error en un solo formato
// Autor: Fausto Rodrigo López Oviedo
import estilos from './MensajeAlerta.module.css';

function MensajeAlerta({ tipo = 'error', texto }) {
    if (!texto) {
        return null;   // Sin texto no se dibuja nada
    }
    // role="alert" hace que el lector de pantalla lea el mensaje apenas aparece
    return (
        <div role="alert" className={`${estilos.alerta} ${estilos[tipo]}`}>
            {texto}
        </div>
    );
}

export default MensajeAlerta;
