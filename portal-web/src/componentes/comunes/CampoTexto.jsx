// Campo de formulario reutilizable: etiqueta, campo, mensaje de error y contador de caracteres
// Autor: Fausto Rodrigo López Oviedo
import estilos from './CampoTexto.module.css';

function CampoTexto({ id, etiqueta, tipo = 'text', valor, alCambiar, error, maxLength, autoComplete }) {
    const idError = `${id}-error`;

    return (
        <div className={estilos.campo}>
            <label htmlFor={id} className={estilos.etiqueta}>{etiqueta}</label>
            <input
                id={id}
                type={tipo}
                value={valor}
                maxLength={maxLength}
                autoComplete={autoComplete}
                className={error ? `${estilos.entrada} ${estilos.entradaError}` : estilos.entrada}
                aria-invalid={error ? 'true' : 'false'}
                aria-describedby={error ? idError : undefined}
                onChange={(evento) => alCambiar(evento.target.value)}
            />
            <div className={estilos.ayuda}>
                {/* El error se queda visible mientras el usuario escribe (mejora M-01 de las pruebas) */}
                <span id={idError} className={estilos.error}>{error}</span>
                {maxLength && <span aria-hidden="true">{valor.length}/{maxLength}</span>}
            </div>
        </div>
    );
}

export default CampoTexto;
