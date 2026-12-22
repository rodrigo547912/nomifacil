<%-- Vista: lista de empleados (consulta, búsqueda y eliminación) --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="co.edu.sena.nomifacil.modelo.Empleado" %>
<%@ page import="co.edu.sena.nomifacil.util.HtmlUtil" %>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>

<%!
    // Declaración JSP: método disponible en toda la página
    private String nombreCompleto(Empleado empleado) {
        return HtmlUtil.escapar(empleado.getNombres() + " " + empleado.getApellidos());
    }
%>

<%
    // Scriptlet: se recibe la lista que el servlet dejó en la petición
    @SuppressWarnings("unchecked")
    List<Empleado> listaEmpleados = (List<Empleado>) request.getAttribute("listaEmpleados");
    String documentoBuscado = (String) request.getAttribute("documentoBuscado");
%>

<section class="tarjeta">
    <h2>Buscar empleado</h2>
    <%-- Formulario con método GET: la búsqueda queda en la URL --%>
    <form class="buscador" action="${pageContext.request.contextPath}/empleados" method="get">
        <input type="text" name="documento" placeholder="Número de documento" inputmode="numeric"
               value="<%= HtmlUtil.escapar(documentoBuscado) %>">
        <button type="submit">Buscar</button>
        <a class="boton secundario" href="${pageContext.request.contextPath}/empleados">Ver todos</a>
    </form>
</section>

<section class="tarjeta">
    <div class="titulo-con-boton">
        <h2>Empleados registrados (<%= listaEmpleados.size() %>)</h2>
        <a class="boton" href="${pageContext.request.contextPath}/empleados?accion=nuevo">+ Nuevo empleado</a>
    </div>

    <%@ include file="/WEB-INF/vistas/comun/mensaje.jspf" %>

    <% if (listaEmpleados.isEmpty()) { %>
        <p class="vacio">
            <%= documentoBuscado != null
                    ? "No existe un empleado con el documento " + HtmlUtil.escapar(documentoBuscado) + "."
                    : "No hay empleados registrados." %>
        </p>
    <% } else { %>
        <div class="tabla-contenedor">
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Documento</th>
                        <th>Nombre completo</th>
                        <th>Nacimiento</th>
                        <th>Acciones</th>
                    </tr>
                </thead>
                <tbody>
                <% for (Empleado empleado : listaEmpleados) { %>
                    <tr>
                        <td><%= empleado.getIdEmpleado() %></td>
                        <td><%= HtmlUtil.escapar(empleado.getDocumento()) %></td>
                        <td><%= nombreCompleto(empleado) %></td>
                        <td><%= empleado.getFechaNacimiento() %></td>
                        <td class="acciones">
                            <%-- Enlace GET para abrir el formulario de edición --%>
                            <a class="boton editar"
                               href="${pageContext.request.contextPath}/empleados?accion=editar&amp;idEmpleado=<%= empleado.getIdEmpleado() %>">Editar</a>
                            <%-- Formulario POST para eliminar --%>
                            <form action="${pageContext.request.contextPath}/empleados" method="post"
                                  data-nombre="<%= nombreCompleto(empleado) %>"
                                  onsubmit="return confirm('¿Eliminar a ' + this.dataset.nombre + '?');">
                                <input type="hidden" name="accion" value="eliminar">
                                <input type="hidden" name="idEmpleado" value="<%= empleado.getIdEmpleado() %>">
                                <button type="submit" class="eliminar">Eliminar</button>
                            </form>
                        </td>
                    </tr>
                <% } %>
                </tbody>
            </table>
        </div>
    <% } %>
</section>

<%@ include file="/WEB-INF/vistas/comun/pie.jspf" %>
