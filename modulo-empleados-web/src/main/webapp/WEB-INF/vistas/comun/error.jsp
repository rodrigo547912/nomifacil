<%-- Vista de error: se muestra cuando falla la conexión con la base de datos --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="co.edu.sena.nomifacil.util.HtmlUtil" %>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>

<section class="tarjeta">
    <h2>No se pudo completar la operación</h2>
    <p class="mensaje fallo">Error de base de datos: <%= HtmlUtil.escapar(request.getAttribute("detalleError")) %></p>
    <p>Revise que MySQL esté encendido en XAMPP (puerto 3307) y los datos del archivo db.properties.</p>
    <p><a class="boton" href="${pageContext.request.contextPath}/empleados">Volver a intentar</a></p>
</section>

<%@ include file="/WEB-INF/vistas/comun/pie.jspf" %>
