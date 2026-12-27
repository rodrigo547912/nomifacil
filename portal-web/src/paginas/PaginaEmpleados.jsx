// Página de gestión de empleados del administrador (HU-06):
// registrar, consultar, actualizar y eliminar con las rutas de /api/empleados
// Autor: Fausto Rodrigo López Oviedo
import { useEffect, useState } from 'react';
import Plantilla from '../componentes/estructura/Plantilla.jsx';
import FormularioEmpleado from '../componentes/empleados/FormularioEmpleado.jsx';
import TablaEmpleados from '../componentes/empleados/TablaEmpleados.jsx';
import Cargando from '../componentes/comunes/Cargando.jsx';
import MensajeAlerta from '../componentes/comunes/MensajeAlerta.jsx';
import {
    consultarEmpleados, registrarEmpleado, actualizarEmpleado, eliminarEmpleado
} from '../servicios/servicioApi.js';

function PaginaEmpleados() {
    const [empleados, setEmpleados] = useState([]);
    const [cargando, setCargando] = useState(true);
    const [empleadoEditado, setEmpleadoEditado] = useState(null);   // null = modo registrar
    const [mensaje, setMensaje] = useState({ tipo: 'exito', texto: '' });
    const [erroresServidor, setErroresServidor] = useState({});
    const [recarga, setRecarga] = useState(0);

    // Consulta todos los empleados al abrir la página y después de cada cambio
    useEffect(() => {
        let activo = true;
        consultarEmpleados()
            .then((datos) => {
                if (activo) {
                    setEmpleados(datos);
                }
            })
            .catch((error) => {
                if (activo) {
                    setMensaje({ tipo: 'error', texto: error.message });
                }
            })
            .finally(() => {
                if (activo) {
                    setCargando(false);
                }
            });
        return () => {
            activo = false;
        };
    }, [recarga]);

    function recargar() {
        setCargando(true);
        setRecarga((valor) => valor + 1);
    }

    /** Registra o actualiza. Devuelve true si el servidor guardó el empleado. */
    async function guardar(datos) {
        setErroresServidor({});
        try {
            const respuesta = empleadoEditado
                ? await actualizarEmpleado(empleadoEditado.id_empleado, datos)
                : await registrarEmpleado(datos);
            setMensaje({ tipo: 'exito', texto: respuesta.mensaje });   // "Empleado registrado"
            setEmpleadoEditado(null);
            recargar();
            return true;
        } catch (error) {
            // Ej.: "Ya existe un empleado con ese documento"
            setMensaje({ tipo: 'error', texto: error.message });
            setErroresServidor(error.errores ?? {});
            return false;
        }
    }

    async function eliminar(empleado) {
        const confirmado = window.confirm(
            `¿Seguro que desea eliminar a ${empleado.nombres} ${empleado.apellidos}?`
        );
        if (!confirmado) {
            return;
        }
        try {
            const respuesta = await eliminarEmpleado(empleado.id_empleado);
            setMensaje({ tipo: 'exito', texto: respuesta.mensaje });
            if (empleadoEditado?.id_empleado === empleado.id_empleado) {
                setEmpleadoEditado(null);
            }
            recargar();
        } catch (error) {
            // Ej.: "No se puede eliminar: el empleado tiene usuario o nóminas registradas"
            setMensaje({ tipo: 'error', texto: error.message });
        }
    }

    function editar(empleado) {
        setEmpleadoEditado(empleado);
        setErroresServidor({});
        setMensaje({ tipo: 'exito', texto: '' });
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    return (
        <Plantilla titulo="Gestión de empleados" alActualizar={recargar}>
            <MensajeAlerta tipo={mensaje.tipo} texto={mensaje.texto} />

            {/* key: al cambiar de empleado, React crea el formulario de nuevo con sus datos */}
            <FormularioEmpleado
                key={empleadoEditado?.id_empleado ?? 'nuevo'}
                empleado={empleadoEditado}
                alGuardar={guardar}
                alCancelar={() => setEmpleadoEditado(null)}
                erroresServidor={erroresServidor}
            />

            {cargando
                ? <Cargando texto="Consultando empleados…" />
                : <TablaEmpleados empleados={empleados} alEditar={editar} alEliminar={eliminar} />}
        </Plantilla>
    );
}

export default PaginaEmpleados;
