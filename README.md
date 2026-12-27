# NomiFácil – Módulo de gestión de empleados

**Evidencias:**
- GA7-220501096-AA2-EV01. Codificación de módulos del software (Java con JDBC y Node.js)
- GA7-220501096-AA2-EV02. Módulos de software codificados y probados (web con Servlets y JSP)
- GA7-220501096-AA3-EV01. Codificación de módulos stand-alone, web y móvil (app Android de consulta de nómina)
- GA7-220501096-AA4-EV03. Componente front-end del proyecto formativo (portal web en React)

**Aprendiz:** Fausto Rodrigo López Oviedo, Tecnología en Análisis y Desarrollo de Software (ADSO), SENA, ficha 3186703
**Instructor:** Alexander Atehortúa Carvajal
**Repositorio:** https://github.com/rodrigo547912/nomifacil

NomiFácil es una aplicación para consultar la nómina. Su arquitectura tiene tres partes: la app Android en Java (cliente), un servidor en Node.js y la base de datos MySQL/MariaDB de XAMPP.
En esta evidencia codifiqué el módulo de **empleados**, con insertar, consultar, actualizar y eliminar (CRUD), sobre la tabla `empleados` de la base `nomifacil`.
En la EV02 llevé el mismo módulo a la web con **Servlets y JSP**, en la carpeta `modulo-empleados-web`.
En la AA3-EV01 hice la **app Android** de consulta de nómina (carpeta `app-android`), conectada al servidor Node.js con inicio de sesión.
En la AA4-EV03 hice el **portal web en React** (carpeta `portal-web`), que usa la misma API para consultar la nómina desde el computador y gestionar empleados.

## Estructura

```
nomifacil/
├── app-android/                         (app Android de consulta de nómina, AA3-EV01)
├── base-datos/
│   ├── NomiFacil.sql                    (script de la base de datos, ya estaba en el repositorio)
│   ├── datos_prueba_empleados.sql       (3 empleados de prueba)
│   ├── datos_prueba_nomina.sql          (usuarios, períodos y nóminas de prueba)
│   └── datos_prueba_portal.sql          (usuario administrador del portal web)
├── modulo-empleados-java/               (módulo en Java con JDBC)
│   ├── pom.xml
│   └── src/main/
│       ├── java/co/edu/sena/nomifacil/
│       │   ├── App.java                 (clase principal)
│       │   ├── conexion/ConexionBD.java (conexión JDBC)
│       │   ├── modelo/Empleado.java     (entidad)
│       │   ├── dao/EmpleadoDAO.java     (interfaz CRUD)
│       │   ├── dao/EmpleadoDAOImpl.java (CRUD con PreparedStatement)
│       │   ├── servicio/EmpleadoServicio.java (validaciones)
│       │   └── vista/MenuEmpleados.java (menú de consola)
│       └── resources/db.properties      (datos de conexión)
├── modulo-empleados-web/                (módulo web con Servlets y JSP, EV02)
├── portal-web/                          (portal web en React, AA4-EV03)
└── servidor-node/                       (servidor Node.js + Express)
    ├── app.js
    ├── package.json
    ├── .env.example
    ├── src/config/conexion.js
    ├── src/modelos/empleadoModelo.js
    ├── src/controladores/empleadoControlador.js
    ├── src/rutas/empleadoRutas.js
    └── public/ (index.html, css/style.css, js/app.js)
```

## Estándares de codificación aplicados

| Elemento | Estándar | Ejemplos |
|---|---|---|
| Paquetes (Java) | minúsculas, dominio invertido | `co.edu.sena.nomifacil.dao` |
| Clases e interfaces | PascalCase, sustantivos | `Empleado`, `EmpleadoDAOImpl`, `ConexionBD` |
| Métodos y funciones | camelCase, verbo + objeto | `insertar()`, `consultarPorDocumento()`, `registrarEmpleado()` |
| Variables | camelCase, nombres descriptivos | `idEmpleado`, `listaEmpleados`, `fechaNacimiento` |
| Constantes | MAYÚSCULAS con guion bajo | `SQL_INSERTAR`, `EDAD_MINIMA`, `URL_API` |
| Archivos JS | camelCase | `empleadoControlador.js`, `empleadoRutas.js` |
| Tablas y columnas SQL | minúsculas con guion bajo | `empleados`, `id_empleado`, `fecha_nacimiento` |

Además: sangría de 4 espacios, comentarios de documentación con el autor, consultas parametrizadas (`?`) para evitar inyección SQL y cierre automático de conexiones con try-with-resources.

## Requisitos

- XAMPP con MySQL encendido en el puerto **3307** y la base `nomifacil` creada (`base-datos/NomiFacil.sql`).
- Para Java: JDK 17 o superior y VS Code con *Extension Pack for Java* (o Maven).
- Para Node.js: Node.js LTS.

## Cómo ejecutar el módulo Java (JDBC)

**Opción 1, VS Code:** abrir la carpeta `modulo-empleados-java`, esperar que la extensión de Java descargue el driver `mysql-connector-j` del `pom.xml`, abrir `App.java` y pulsar **Run**.

**Opción 2, Maven:**

```bash
cd modulo-empleados-java
mvn compile exec:java
```

Si MySQL tiene otro puerto o contraseña, se cambian en `src/main/resources/db.properties`.

## Cómo ejecutar el servidor Node.js

```bash
cd servidor-node
npm install
cp .env.example .env
npm start
```

Abrir http://localhost:3000.

### Rutas de la API

| Método | Ruta | Operación |
|---|---|---|
| POST | `/api/auth/login` | Iniciar sesión (app Android) |
| GET | `/api/nominas` | Mis nóminas (requiere token) |
| GET | `/api/nominas/:id` | Detalle de una nómina (requiere token) |
| GET | `/api/empleados` | Consultar todos |
| GET | `/api/empleados/:id` | Consultar uno |
| POST | `/api/empleados` | Insertar |
| PUT | `/api/empleados/:id` | Actualizar |
| DELETE | `/api/empleados/:id` | Eliminar |

## Cómo ejecutar el módulo web (Servlets y JSP)

```bash
cd modulo-empleados-web
mvn jetty:run
```

Abrir http://localhost:8080/nomifacil. El detalle está en `modulo-empleados-web/README.md`.

## Cómo ejecutar la app Android

Ver `app-android/README.md`.

## Cómo ejecutar el portal web (React)

Ver `portal-web/README.md`.
