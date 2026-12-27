# NomiFácil – Portal web en React

**Evidencia:** GA7-220501096-AA4-EV03. Componente front-end del proyecto formativo
**Aprendiz:** Fausto Rodrigo López Oviedo, ADSO, SENA, ficha 3186703
**Instructor:** Alexander Atehortúa Carvajal

Portal web de NomiFácil hecho con **React 19**, **Vite** y **React Router**. El empleado consulta sus nóminas desde el computador y el administrador gestiona los empleados. Usa la misma API del `servidor-node` que usa la app Android, y los componentes son los que definí en la evidencia AA4-EV02.

## Historias de usuario que cumple

| Historia | Página o componente |
|---|---|
| HU-01 Iniciar sesión | `PaginaLogin` (validaciones de correo, contraseña y longitud) |
| HU-02 Consultar mis nóminas | `PaginaMisNominas`, `ListaNominas`, `TarjetaNomina` |
| HU-03 Ver el detalle | `PaginaDetalleNomina`, `FilaValor` |
| HU-04 Cerrar sesión | `MenuUsuario` |
| HU-05 Ver solo mi información | `RutaProtegida` y el token que envía `servicioApi` |
| HU-06 Gestionar empleados (administrador) | `PaginaEmpleados`, `FormularioEmpleado`, `TablaEmpleados` |

## Cómo ejecutarlo

1. Encender MySQL en XAMPP (puerto 3307) y ejecutar en phpMyAdmin, en orden: `base-datos/datos_prueba_empleados.sql`, `datos_prueba_nomina.sql` y `datos_prueba_portal.sql`.
2. Encender el servidor (en una terminal):
   ```bash
   cd servidor-node
   npm start
   ```
3. Encender el portal (en otra terminal):
   ```bash
   cd portal-web
   npm install
   npm run dev
   ```
4. Abrir http://localhost:5173

Vite envía las peticiones `/api` al servidor en `http://localhost:3000` (ver `vite.config.js`).

### Usuarios de prueba (contraseña `Nomina2026*`)

| Correo | Rol |
|---|---|
| fausto.lopez@nomifacil.co | Empleado |
| ana.burbano@nomifacil.co | Empleado |
| carlos.erazo@nomifacil.co | Administrador |

### Otros comandos

```bash
npm run lint    # revisa el código con ESLint
npm run build   # genera la versión final en la carpeta dist
```

## Estructura

```
portal-web/
├── index.html
├── package.json
├── vite.config.js            (proxy /api al servidor Node.js)
├── eslint.config.js          (reglas de codificación)
└── src/
    ├── main.jsx              (punto de entrada)
    ├── App.jsx               (rutas)
    ├── estilos/global.css    (colores de NomiFácil)
    ├── contexto/             (ContextoSesion, ProveedorSesion)
    ├── hooks/                (useSesion, useSesionVencida)
    ├── servicios/servicioApi.js
    ├── utilidades/           (formato, validaciones, roles)
    ├── paginas/              (PaginaLogin, PaginaMisNominas, PaginaDetalleNomina, PaginaEmpleados)
    └── componentes/
        ├── estructura/       (Plantilla, BarraSuperior, MenuUsuario, PiePagina, RutaProtegida)
        ├── comunes/          (CampoTexto, Boton, MensajeAlerta, Cargando)
        ├── nominas/          (ListaNominas, TarjetaNomina, FilaValor)
        └── empleados/        (TablaEmpleados, FormularioEmpleado)
```

## Estándares de codificación

- Componentes en **PascalCase**, un componente por archivo `.jsx`, con su archivo de estilos `.module.css`.
- Funciones, variables, hooks y archivos de utilidades en **camelCase**; los hooks empiezan por `use`.
- Constantes en **MAYÚSCULAS** con guion bajo (`LONGITUD_MAXIMA_CORREO`, `ROL_ADMINISTRADOR`).
- Los eventos que recibe un componente empiezan por `al` (`alCambiar`, `alSeleccionar`, `alGuardar`).
- Solo componentes funcionales con hooks, sangría de 4 espacios y comentario con el autor en cada archivo.
- `ESLint` revisa el código (`npm run lint`): `===`, `const`, reglas de los hooks de React.
