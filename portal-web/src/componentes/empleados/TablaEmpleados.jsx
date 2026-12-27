// Tabla de empleados con los botones Editar y Eliminar (solo administrador)
// Autor: Fausto Rodrigo López Oviedo
import { fechaCorta } from '../../utilidades/formato.js';
import estilos from './TablaEmpleados.module.css';

function TablaEmpleados({ empleados, alEditar, alEliminar }) {
    if (empleados.length === 0) {
        return <p className={estilos.vacio}>No hay empleados registrados.</p>;
    }
    return (
        <div className={estilos.contenedor}>
            <table className={estilos.tabla}>
                <caption className="solo-lector">Empleados registrados en NomiFácil</caption>
                <thead>
                    <tr>
                        <th scope="col">Documento</th>
                        <th scope="col">Nombres</th>
                        <th scope="col">Apellidos</th>
                        <th scope="col">Fecha de nacimiento</th>
                        <th scope="col">Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    {/* La API devuelve las columnas con los nombres de la base de datos (id_empleado...) */}
                    {empleados.map((empleado) => (
                        <tr key={empleado.id_empleado}>
                            <td>{empleado.documento}</td>
                            <td>{empleado.nombres}</td>
                            <td>{empleado.apellidos}</td>
                            <td>{fechaCorta(empleado.fecha_nacimiento)}</td>
                            <td className={estilos.acciones}>
                                <button
                                    type="button"
                                    className={estilos.editar}
                                    aria-label={`Editar a ${empleado.nombres} ${empleado.apellidos}`}
                                    onClick={() => alEditar(empleado)}
                                >
                                    Editar
                                </button>
                                <button
                                    type="button"
                                    className={estilos.eliminar}
                                    aria-label={`Eliminar a ${empleado.nombres} ${empleado.apellidos}`}
                                    onClick={() => alEliminar(empleado)}
                                >
                                    Eliminar
                                </button>
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}

export default TablaEmpleados;
