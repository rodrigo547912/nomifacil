<%-- Vista: formulario para registrar o actualizar un empleado (método POST) --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="co.edu.sena.nomifacil.modelo.Empleado" %>
<%@ page import="co.edu.sena.nomifacil.util.HtmlUtil" %>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>

<%
    Empleado empleado = (Empleado) request.getAttribute("empleado");
    boolean esEdicion = Boolean.TRUE.equals(request.getAttribute("esEdicion"));
    String fechaNacimiento = empleado.getFechaNacimiento() == null ? "" : empleado.getFechaNacimiento().toString();
%>

<section class="tarjeta">
    <h2><%= esEdicion ? "Actualizar empleado" : "Registrar empleado" %></h2>

    <%@ include file="/WEB-INF/vistas/comun/mensaje.jspf" %>

    <form action="${pageContext.request.contextPath}/empleados" method="post">
        <input type="hidden" name="accion" value="<%= esEdicion ? "actualizar" : "registrar" %>">
        <% if (esEdicion) { %>
            <input type="hidden" name="idEmpleado" value="<%= empleado.getIdEmpleado() %>">
        <% } %>

        <div class="campo">
            <label for="documento">Documento</label>
            <input type="text" id="documento" name="documento" required pattern="\d{5,20}"
                   inputmode="numeric" title="Solo números, entre 5 y 20 dígitos"
                   placeholder="1085123456" value="<%= HtmlUtil.escapar(empleado.getDocumento()) %>">
        </div>

        <div class="fila">
            <div class="campo">
                <label for="nombres">Nombres</label>
                <input type="text" id="nombres" name="nombres" required maxlength="80"
                       placeholder="Fausto Rodrigo" value="<%= HtmlUtil.escapar(empleado.getNombres()) %>">
            </div>
            <div class="campo">
                <label for="apellidos">Apellidos</label>
                <input type="text" id="apellidos" name="apellidos" required maxlength="80"
                       placeholder="López Oviedo" value="<%= HtmlUtil.escapar(empleado.getApellidos()) %>">
            </div>
        </div>

        <div class="campo">
            <label for="fechaNacimiento">Fecha de nacimiento</label>
            <input type="date" id="fechaNacimiento" name="fechaNacimiento" required
                   value="<%= fechaNacimiento %>">
        </div>

        <div class="botones">
            <button type="submit"><%= esEdicion ? "Guardar cambios" : "Registrar empleado" %></button>
            <a class="boton secundario" href="${pageContext.request.contextPath}/empleados">Cancelar</a>
        </div>
    </form>
</section>

<%@ include file="/WEB-INF/vistas/comun/pie.jspf" %>
