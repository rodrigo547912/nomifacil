// Lógica de la pantalla de empleados: consume la API /api/empleados
// Autor: Fausto Rodrigo López Oviedo
const URL_API = '/api/empleados';

const formularioEmpleado = document.getElementById('formulario-empleado');
const inputId = document.getElementById('input-id');
const inputDocumento = document.getElementById('input-documento');
const inputNombres = document.getElementById('input-nombres');
const inputApellidos = document.getElementById('input-apellidos');
const inputFecha = document.getElementById('input-fecha');
const tituloFormulario = document.getElementById('titulo-formulario');
const btnGuardar = document.getElementById('btn-guardar');
const btnCancelar = document.getElementById('btn-cancelar');
const textoMensaje = document.getElementById('mensaje');
const tablaEmpleados = document.getElementById('tabla-empleados');
const listaVacia = document.getElementById('lista-vacia');

const camposFormulario = {
    documento: inputDocumento,
    nombres: inputNombres,
    apellidos: inputApellidos,
    fechaNacimiento: inputFecha
};

function mostrarMensaje(texto, esExito) {
    textoMensaje.textContent = texto;
    textoMensaje.className = 'mensaje ' + (esExito ? 'exito' : 'fallo');
}

function limpiarErrores() {
    Object.entries(camposFormulario).forEach(([nombreCampo, input]) => {
        input.classList.remove('invalido');
        document.getElementById('error-' + nombreCampo).textContent = '';
    });
}

function mostrarErrores(errores) {
    Object.entries(errores).forEach(([nombreCampo, textoError]) => {
        const input = camposFormulario[nombreCampo];
        if (input) {
            input.classList.add('invalido');
            document.getElementById('error-' + nombreCampo).textContent = textoError;
        }
    });
}

function crearCelda(texto) {
    const celda = document.createElement('td');
    celda.textContent = texto;
    return celda;
}

function crearBoton(texto, clase, accion) {
    const boton = document.createElement('button');
    boton.type = 'button';
    boton.textContent = texto;
    boton.className = clase;
    boton.addEventListener('click', accion);
    return boton;
}

async function cargarEmpleados() {
    try {
        const respuesta = await fetch(URL_API);
        const listaEmpleados = await respuesta.json();
        tablaEmpleados.innerHTML = '';
        listaVacia.hidden = listaEmpleados.length > 0;

        listaEmpleados.forEach((empleado) => {
            const fila = document.createElement('tr');
            fila.append(
                crearCelda(empleado.documento),
                crearCelda(empleado.nombres),
                crearCelda(empleado.apellidos),
                crearCelda(empleado.fecha_nacimiento)
            );
            const celdaAcciones = document.createElement('td');
            celdaAcciones.append(
                crearBoton('Editar', 'btn-editar', () => prepararEdicion(empleado)),
                crearBoton('Eliminar', 'btn-eliminar', () => eliminarEmpleado(empleado))
            );
            fila.append(celdaAcciones);
            tablaEmpleados.append(fila);
        });
    } catch (error) {
        mostrarMensaje('No se pudo cargar la lista de empleados', false);
    }
}

function prepararEdicion(empleado) {
    limpiarErrores();
    inputId.value = empleado.id_empleado;
    inputDocumento.value = empleado.documento;
    inputNombres.value = empleado.nombres;
    inputApellidos.value = empleado.apellidos;
    inputFecha.value = empleado.fecha_nacimiento;
    tituloFormulario.textContent = 'Actualizar empleado';
    btnGuardar.textContent = 'Guardar cambios';
    btnCancelar.hidden = false;
    textoMensaje.textContent = '';
    inputDocumento.focus();
}

function reiniciarFormulario() {
    formularioEmpleado.reset();
    inputId.value = '';
    limpiarErrores();
    tituloFormulario.textContent = 'Registrar empleado';
    btnGuardar.textContent = 'Registrar empleado';
    btnCancelar.hidden = true;
}

async function guardarEmpleado(evento) {
    evento.preventDefault();
    limpiarErrores();

    const idEmpleado = inputId.value;
    const datosEmpleado = {
        documento: inputDocumento.value.trim(),
        nombres: inputNombres.value.trim(),
        apellidos: inputApellidos.value.trim(),
        fechaNacimiento: inputFecha.value
    };
    const esEdicion = idEmpleado !== '';

    try {
        const respuesta = await fetch(esEdicion ? `${URL_API}/${idEmpleado}` : URL_API, {
            method: esEdicion ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datosEmpleado)
        });
        const resultado = await respuesta.json();

        if (!respuesta.ok) {
            if (resultado.errores) {
                mostrarErrores(resultado.errores);
            }
            mostrarMensaje(resultado.mensaje, false);
            return;
        }
        mostrarMensaje(resultado.mensaje, true);
        reiniciarFormulario();
        cargarEmpleados();
    } catch (error) {
        mostrarMensaje('No se pudo conectar con el servidor', false);
    }
}

async function eliminarEmpleado(empleado) {
    const confirmado = confirm(`¿Eliminar a ${empleado.nombres} ${empleado.apellidos}?`);
    if (!confirmado) {
        return;
    }
    try {
        const respuesta = await fetch(`${URL_API}/${empleado.id_empleado}`, { method: 'DELETE' });
        const resultado = await respuesta.json();
        mostrarMensaje(resultado.mensaje, respuesta.ok);
        if (respuesta.ok) {
            if (inputId.value === String(empleado.id_empleado)) {
                reiniciarFormulario();
            }
            cargarEmpleados();
        }
    } catch (error) {
        mostrarMensaje('No se pudo conectar con el servidor', false);
    }
}

formularioEmpleado.addEventListener('submit', guardarEmpleado);
btnCancelar.addEventListener('click', reiniciarFormulario);
cargarEmpleados();
