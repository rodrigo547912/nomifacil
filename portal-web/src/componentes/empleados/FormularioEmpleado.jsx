// Formulario para registrar o actualizar un empleado.
// Si recibe un empleado, edita; si no, registra uno nuevo.
// Autor: Fausto Rodrigo López Oviedo
import { useState } from 'react';
import CampoTexto from '../comunes/CampoTexto.jsx';
import Boton from '../comunes/Boton.jsx';
import {
    validarEmpleado, sinErrores, LONGITUD_MAXIMA_NOMBRE, LONGITUD_MAXIMA_DOCUMENTO
} from '../../utilidades/validaciones.js';
import estilos from './FormularioEmpleado.module.css';

const DATOS_VACIOS = { documento: '', nombres: '', apellidos: '', fechaNacimiento: '' };

/** Pasa un empleado de la API (id_empleado, fecha_nacimiento) a los nombres del formulario. */
function aDatosFormulario(empleado) {
    if (!empleado) {
        return DATOS_VACIOS;
    }
    return {
        documento: empleado.documento,
        nombres: empleado.nombres,
        apellidos: empleado.apellidos,
        fechaNacimiento: empleado.fecha_nacimiento
    };
}

/**
 * @param {object|null} empleado empleado a editar, o null para registrar
 * @param {Function} alGuardar recibe los datos y devuelve una promesa
 * @param {Function} alCancelar vuelve al modo de registro
 */
function FormularioEmpleado({ empleado, alGuardar, alCancelar, erroresServidor = {} }) {
    const [datos, setDatos] = useState(() => aDatosFormulario(empleado));
    const [errores, setErrores] = useState({});
    const [guardando, setGuardando] = useState(false);
    const esEdicion = Boolean(empleado);

    /** Actualiza un campo sin perder los demás. */
    function cambiarCampo(campo, valor) {
        setDatos((anteriores) => ({ ...anteriores, [campo]: valor }));
    }

    async function enviar(evento) {
        evento.preventDefault();   // Evita que el navegador recargue la página
        const erroresEncontrados = validarEmpleado(datos);
        setErrores(erroresEncontrados);
        if (!sinErrores(erroresEncontrados)) {
            return;
        }

        setGuardando(true);
        const datosLimpios = {
            documento: datos.documento.trim(),
            nombres: datos.nombres.trim(),
            apellidos: datos.apellidos.trim(),
            fechaNacimiento: datos.fechaNacimiento
        };
        const guardado = await alGuardar(datosLimpios);
        setGuardando(false);
        if (guardado && !esEdicion) {
            setDatos(DATOS_VACIOS);   // Limpia el formulario después de registrar
        }
    }

    // Los errores del navegador tienen prioridad; si no hay, se muestran los del servidor
    const error = (campo) => errores[campo] || erroresServidor[campo];

    return (
        <form className={estilos.formulario} onSubmit={enviar} noValidate>
            <h2 className={estilos.titulo}>{esEdicion ? 'Actualizar empleado' : 'Registrar empleado'}</h2>
            <div className={estilos.rejilla}>
                <CampoTexto
                    id="documento"
                    etiqueta="Documento"
                    valor={datos.documento}
                    alCambiar={(valor) => cambiarCampo('documento', valor)}
                    error={error('documento')}
                    maxLength={LONGITUD_MAXIMA_DOCUMENTO}
                />
                <CampoTexto
                    id="nombres"
                    etiqueta="Nombres"
                    valor={datos.nombres}
                    alCambiar={(valor) => cambiarCampo('nombres', valor)}
                    error={error('nombres')}
                    maxLength={LONGITUD_MAXIMA_NOMBRE}
                />
                <CampoTexto
                    id="apellidos"
                    etiqueta="Apellidos"
                    valor={datos.apellidos}
                    alCambiar={(valor) => cambiarCampo('apellidos', valor)}
                    error={error('apellidos')}
                    maxLength={LONGITUD_MAXIMA_NOMBRE}
                />
                <CampoTexto
                    id="fechaNacimiento"
                    etiqueta="Fecha de nacimiento"
                    tipo="date"
                    valor={datos.fechaNacimiento}
                    alCambiar={(valor) => cambiarCampo('fechaNacimiento', valor)}
                    error={error('fechaNacimiento')}
                />
            </div>
            <div className={estilos.botones}>
                <Boton tipo="submit" texto={esEdicion ? 'Guardar cambios' : 'Registrar'} cargando={guardando} />
                {esEdicion && <Boton variante="secundario" texto="Cancelar" alHacerClic={alCancelar} />}
            </div>
        </form>
    );
}

export default FormularioEmpleado;
