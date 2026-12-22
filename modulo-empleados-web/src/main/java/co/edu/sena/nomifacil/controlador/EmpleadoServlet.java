package co.edu.sena.nomifacil.controlador;

import co.edu.sena.nomifacil.dao.EmpleadoDAOImpl;
import co.edu.sena.nomifacil.modelo.Empleado;
import co.edu.sena.nomifacil.servicio.EmpleadoServicio;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/**
 * Servlet controlador del módulo de empleados de NomiFácil.
 * <ul>
 *   <li>GET: consultar la lista, buscar por documento y mostrar los formularios.</li>
 *   <li>POST: registrar, actualizar y eliminar empleados.</li>
 * </ul>
 *
 * @author Fausto Rodrigo López Oviedo
 */
@WebServlet(name = "EmpleadoServlet", urlPatterns = {"/empleados"})
public class EmpleadoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VISTA_LISTA = "/WEB-INF/vistas/empleados/lista.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/vistas/empleados/formulario.jsp";
    private static final String VISTA_ERROR = "/WEB-INF/vistas/comun/error.jsp";

    private static final String ATRIBUTO_MENSAJE = "mensaje";
    private static final String ATRIBUTO_TIPO_MENSAJE = "tipoMensaje";

    private transient EmpleadoServicio empleadoServicio;

    @Override
    public void init() {
        empleadoServicio = new EmpleadoServicio(new EmpleadoDAOImpl());
    }

    // ===================== Métodos GET =====================

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = obtenerAccion(peticion, "listar");
        try {
            switch (accion) {
                case "nuevo" -> mostrarFormularioNuevo(peticion, respuesta);
                case "editar" -> mostrarFormularioEditar(peticion, respuesta);
                default -> listarEmpleados(peticion, respuesta);
            }
        } catch (SQLException e) {
            mostrarError(peticion, respuesta, e);
        }
    }

    private void listarEmpleados(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        String documentoBuscado = textoLimpio(peticion.getParameter("documento"));
        List<Empleado> listaEmpleados;
        if (documentoBuscado.isEmpty()) {
            listaEmpleados = empleadoServicio.listarEmpleados();
        } else {
            listaEmpleados = empleadoServicio.buscarPorDocumento(documentoBuscado)
                    .map(List::of)
                    .orElse(List.of());
            peticion.setAttribute("documentoBuscado", documentoBuscado);
        }
        moverMensajeDeSesion(peticion);
        peticion.setAttribute("listaEmpleados", listaEmpleados);
        peticion.getRequestDispatcher(VISTA_LISTA).forward(peticion, respuesta);
    }

    private void mostrarFormularioNuevo(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        peticion.setAttribute("empleado", new Empleado());
        peticion.setAttribute("esEdicion", false);
        peticion.getRequestDispatcher(VISTA_FORMULARIO).forward(peticion, respuesta);
    }

    private void mostrarFormularioEditar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Optional<Empleado> empleadoEncontrado = empleadoServicio.buscarPorId(leerId(peticion));
        if (empleadoEncontrado.isEmpty()) {
            redirigirConMensaje(peticion, respuesta, "No existe el empleado que quiere editar", "fallo");
            return;
        }
        peticion.setAttribute("empleado", empleadoEncontrado.get());
        peticion.setAttribute("esEdicion", true);
        peticion.getRequestDispatcher(VISTA_FORMULARIO).forward(peticion, respuesta);
    }

    // ===================== Métodos POST =====================

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = obtenerAccion(peticion, "");
        try {
            switch (accion) {
                case "registrar" -> registrarEmpleado(peticion, respuesta);
                case "actualizar" -> actualizarEmpleado(peticion, respuesta);
                case "eliminar" -> eliminarEmpleado(peticion, respuesta);
                default -> respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida");
            }
        } catch (SQLException e) {
            mostrarError(peticion, respuesta, e);
        }
    }

    private void registrarEmpleado(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Empleado empleado = leerEmpleadoDelFormulario(peticion);
        try {
            validarFecha(empleado);
            empleadoServicio.registrarEmpleado(empleado);
            redirigirConMensaje(peticion, respuesta,
                    "Empleado " + empleado.getNombres() + " registrado correctamente", "exito");
        } catch (IllegalArgumentException e) {
            volverAlFormulario(peticion, respuesta, empleado, false, e.getMessage());
        }
    }

    private void actualizarEmpleado(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Empleado empleado = leerEmpleadoDelFormulario(peticion);
        empleado.setIdEmpleado(leerId(peticion));
        try {
            validarFecha(empleado);
            if (empleadoServicio.actualizarEmpleado(empleado)) {
                redirigirConMensaje(peticion, respuesta, "Empleado actualizado correctamente", "exito");
            } else {
                redirigirConMensaje(peticion, respuesta, "No existe el empleado que quiere actualizar", "fallo");
            }
        } catch (IllegalArgumentException e) {
            volverAlFormulario(peticion, respuesta, empleado, true, e.getMessage());
        }
    }

    private void eliminarEmpleado(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, IOException {
        try {
            if (empleadoServicio.eliminarEmpleado(leerId(peticion))) {
                redirigirConMensaje(peticion, respuesta, "Empleado eliminado correctamente", "exito");
            } else {
                redirigirConMensaje(peticion, respuesta, "No existe el empleado que quiere eliminar", "fallo");
            }
        } catch (IllegalStateException e) {
            redirigirConMensaje(peticion, respuesta, e.getMessage(), "fallo");
        }
    }

    // ===================== Métodos de apoyo =====================

    private Empleado leerEmpleadoDelFormulario(HttpServletRequest peticion) {
        Empleado empleado = new Empleado();
        empleado.setDocumento(textoLimpio(peticion.getParameter("documento")));
        empleado.setNombres(textoLimpio(peticion.getParameter("nombres")));
        empleado.setApellidos(textoLimpio(peticion.getParameter("apellidos")));
        try {
            empleado.setFechaNacimiento(LocalDate.parse(textoLimpio(peticion.getParameter("fechaNacimiento"))));
        } catch (DateTimeParseException e) {
            empleado.setFechaNacimiento(null);
        }
        return empleado;
    }

    private void validarFecha(Empleado empleado) {
        if (empleado.getFechaNacimiento() == null) {
            throw new IllegalArgumentException("Escriba una fecha de nacimiento válida");
        }
    }

    private void volverAlFormulario(HttpServletRequest peticion, HttpServletResponse respuesta,
                                    Empleado empleado, boolean esEdicion, String mensajeError)
            throws ServletException, IOException {
        peticion.setAttribute("empleado", empleado);
        peticion.setAttribute("esEdicion", esEdicion);
        peticion.setAttribute(ATRIBUTO_MENSAJE, mensajeError);
        peticion.setAttribute(ATRIBUTO_TIPO_MENSAJE, "fallo");
        peticion.getRequestDispatcher(VISTA_FORMULARIO).forward(peticion, respuesta);
    }

    /** Patrón Post/Redirect/Get: después de un POST se redirige para no repetir el envío al recargar. */
    private void redirigirConMensaje(HttpServletRequest peticion, HttpServletResponse respuesta,
                                     String mensaje, String tipoMensaje) throws IOException {
        HttpSession sesion = peticion.getSession();
        sesion.setAttribute(ATRIBUTO_MENSAJE, mensaje);
        sesion.setAttribute(ATRIBUTO_TIPO_MENSAJE, tipoMensaje);
        respuesta.sendRedirect(peticion.getContextPath() + "/empleados");
    }

    private void moverMensajeDeSesion(HttpServletRequest peticion) {
        HttpSession sesion = peticion.getSession(false);
        if (sesion != null && sesion.getAttribute(ATRIBUTO_MENSAJE) != null) {
            peticion.setAttribute(ATRIBUTO_MENSAJE, sesion.getAttribute(ATRIBUTO_MENSAJE));
            peticion.setAttribute(ATRIBUTO_TIPO_MENSAJE, sesion.getAttribute(ATRIBUTO_TIPO_MENSAJE));
            sesion.removeAttribute(ATRIBUTO_MENSAJE);
            sesion.removeAttribute(ATRIBUTO_TIPO_MENSAJE);
        }
    }

    private void mostrarError(HttpServletRequest peticion, HttpServletResponse respuesta, SQLException e)
            throws ServletException, IOException {
        log("Error de base de datos", e);
        peticion.setAttribute("detalleError", e.getMessage());
        peticion.getRequestDispatcher(VISTA_ERROR).forward(peticion, respuesta);
    }

    private String obtenerAccion(HttpServletRequest peticion, String accionPorDefecto) {
        String accion = peticion.getParameter("accion");
        return accion == null || accion.isBlank() ? accionPorDefecto : accion.trim();
    }

    private int leerId(HttpServletRequest peticion) {
        try {
            return Integer.parseInt(textoLimpio(peticion.getParameter("idEmpleado")));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String textoLimpio(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
