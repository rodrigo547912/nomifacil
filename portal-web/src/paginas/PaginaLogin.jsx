// Página de inicio de sesión (HU-01): valida el formulario y llama a POST /api/auth/login
// Autor: Fausto Rodrigo López Oviedo
import { useState } from 'react';
import { Navigate, useNavigate } from 'react-router';
import CampoTexto from '../componentes/comunes/CampoTexto.jsx';
import Boton from '../componentes/comunes/Boton.jsx';
import MensajeAlerta from '../componentes/comunes/MensajeAlerta.jsx';
import { useSesion } from '../hooks/useSesion.js';
import { iniciarSesionApi } from '../servicios/servicioApi.js';
import {
    validarLogin, sinErrores, LONGITUD_MAXIMA_CORREO, LONGITUD_MAXIMA_CONTRASENA
} from '../utilidades/validaciones.js';
import { ROL_ADMINISTRADOR } from '../utilidades/roles.js';
import estilos from './PaginaLogin.module.css';

/** El administrador entra a Empleados; el empleado, a sus nóminas. */
function rutaInicial(usuario) {
    return usuario.rol === ROL_ADMINISTRADOR ? '/empleados' : '/nominas';
}

function PaginaLogin() {
    const { usuario, aviso, iniciarSesion } = useSesion();
    const navegar = useNavigate();

    const [correo, setCorreo] = useState('');
    const [contrasena, setContrasena] = useState('');
    const [errores, setErrores] = useState({});
    const [cargando, setCargando] = useState(false);
    // Empieza con el aviso de la sesión, por ejemplo "Su sesión expiró. Inicie sesión de nuevo."
    const [mensaje, setMensaje] = useState(aviso);

    // Si ya hay sesión, no tiene sentido mostrar el login
    if (usuario) {
        return <Navigate to={rutaInicial(usuario)} replace />;
    }

    async function enviar(evento) {
        evento.preventDefault();
        setMensaje('');
        const erroresEncontrados = validarLogin(correo, contrasena);
        setErrores(erroresEncontrados);
        if (!sinErrores(erroresEncontrados)) {
            return;   // No se llama al servidor si los datos no son válidos
        }

        setCargando(true);
        try {
            const respuesta = await iniciarSesionApi(correo.trim(), contrasena);
            iniciarSesion(respuesta.token, respuesta.usuario);
            navegar(rutaInicial(respuesta.usuario), { replace: true });
        } catch (error) {
            // Ej.: "Correo o contraseña incorrectos" o "No se pudo conectar con el servidor"
            setMensaje(error.message);
            setCargando(false);
        }
    }

    return (
        <main className={estilos.fondo}>
            <section className={estilos.tarjeta} aria-labelledby="titulo-login">
                <div className={estilos.logo} aria-hidden="true">N</div>
                <h1 id="titulo-login" className={estilos.titulo}>NomiFácil</h1>
                <p className={estilos.subtitulo}>Consulta tu nómina desde el computador</p>

                <MensajeAlerta tipo="error" texto={mensaje} />

                <form onSubmit={enviar} noValidate>
                    <CampoTexto
                        id="correo"
                        etiqueta="Correo electrónico"
                        tipo="email"
                        valor={correo}
                        alCambiar={setCorreo}
                        error={errores.correo}
                        maxLength={LONGITUD_MAXIMA_CORREO}
                        autoComplete="username"
                    />
                    <CampoTexto
                        id="contrasena"
                        etiqueta="Contraseña"
                        tipo="password"
                        valor={contrasena}
                        alCambiar={setContrasena}
                        error={errores.contrasena}
                        maxLength={LONGITUD_MAXIMA_CONTRASENA}
                        autoComplete="current-password"
                    />
                    <div className={estilos.boton}>
                        <Boton tipo="submit" texto="Ingresar" cargando={cargando} />
                    </div>
                </form>
            </section>
        </main>
    );
}

export default PaginaLogin;
