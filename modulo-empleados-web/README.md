# NomiFácil – Módulo web de empleados (Servlets y JSP)

**Evidencia:** GA7-220501096-AA2-EV02. Módulos de software codificados y probados
**Aprendiz:** Fausto Rodrigo López Oviedo, ADSO, SENA, ficha 3186703
**Instructor:** Alexander Atehortúa Carvajal

En esta evidencia llevé a la web el módulo de empleados de NomiFácil, con **formularios HTML, un servlet y páginas JSP**. Es el mismo CRUD de la EV01 (insertar, consultar, actualizar y eliminar) sobre la tabla `empleados` de la base `nomifacil`, y reutiliza las clases de conexión JDBC, modelo, DAO y servicio.

## Arquitectura (MVC)

| Capa | Archivo | Qué hace |
|---|---|---|
| Controlador | `controlador/EmpleadoServlet.java` | Recibe las peticiones GET y POST de `/empleados` y decide qué vista mostrar |
| Filtro | `filtro/FiltroCodificacion.java` | Pone UTF-8 en todas las peticiones (tildes y ñ) |
| Servicio | `servicio/EmpleadoServicio.java` | Validaciones: documento numérico, campos obligatorios, mayor de 18 años, documento no repetido |
| Datos | `dao/EmpleadoDAO.java`, `dao/EmpleadoDAOImpl.java` | Sentencias SQL con `PreparedStatement` |
| Conexión | `conexion/ConexionBD.java` + `db.properties` | Conexión JDBC con MySQL de XAMPP (puerto 3307) |
| Modelo | `modelo/Empleado.java` | Entidad de la tabla `empleados` |
| Vistas | `WEB-INF/vistas/empleados/lista.jsp`, `formulario.jsp` | Páginas JSP con los formularios |

## Uso de los métodos GET y POST

| Método | URL / formulario | Operación |
|---|---|---|
| GET | `/empleados` | Consultar todos los empleados |
| GET | `/empleados?documento=...` (formulario de búsqueda) | Buscar por documento |
| GET | `/empleados?accion=nuevo` | Mostrar el formulario vacío |
| GET | `/empleados?accion=editar&idEmpleado=...` | Mostrar el formulario con los datos |
| POST | formulario con `accion=registrar` | Insertar |
| POST | formulario con `accion=actualizar` | Actualizar |
| POST | formulario con `accion=eliminar` | Eliminar |

Las consultas van por GET porque no cambian datos y se pueden guardar en la URL. Los cambios van por POST, y después de cada POST el servlet redirige a la lista (patrón Post/Redirect/Get) para que al recargar no se repita el envío.

## Elementos de JSP utilizados

| Elemento | Ejemplo | Dónde |
|---|---|---|
| Directiva `page` | `<%@ page contentType="text/html; charset=UTF-8" %>`, `<%@ page import="..." %>` | Todas las vistas |
| Directiva `include` | `<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>` | Encabezado, pie y mensajes |
| Declaración | `<%! private String nombreCompleto(Empleado e) { ... } %>` | `lista.jsp` |
| Scriptlet | `<% for (Empleado empleado : listaEmpleados) { %>` | `lista.jsp`, `formulario.jsp` |
| Expresión | `<%= empleado.getDocumento() %>` | Todas las vistas |
| Lenguaje de expresiones (EL) | `${pageContext.request.contextPath}`, `${tipoMensaje}` | Enlaces y mensajes |
| Comentario JSP | `<%-- ... --%>` | Todas las vistas |
| Objetos implícitos | `request`, `response`, `pageContext` | Vistas e `index.jsp` |

## Requisitos

- XAMPP con MySQL encendido en el puerto **3307** y la base `nomifacil` creada.
- JDK 17 o superior y Maven.
- No se usa el Tomcat que trae XAMPP, porque es una versión antigua (paquetes `javax`). Este proyecto usa Jakarta Servlet 6 (paquetes `jakarta`).

## Cómo ejecutarlo

**Opción 1, con Jetty desde Maven (no hay que instalar nada más):**

```bash
cd modulo-empleados-web
mvn jetty:run
```

Abrir http://localhost:8080/nomifacil. Para detenerlo: `Ctrl + C`.

**Opción 2, con Tomcat 10 u 11:**

```bash
mvn package
```

Copiar `target/nomifacil.war` en la carpeta `webapps` de Tomcat e iniciar Tomcat.
