// Componente raíz: define las rutas del portal y comparte la sesión con toda la aplicación
// Autor: Fausto Rodrigo López Oviedo
import { BrowserRouter, Routes, Route, Navigate } from 'react-router';
import ProveedorSesion from './contexto/ProveedorSesion.jsx';
import RutaProtegida from './componentes/estructura/RutaProtegida.jsx';
import PaginaLogin from './paginas/PaginaLogin.jsx';
import PaginaMisNominas from './paginas/PaginaMisNominas.jsx';
import PaginaDetalleNomina from './paginas/PaginaDetalleNomina.jsx';
import PaginaEmpleados from './paginas/PaginaEmpleados.jsx';

function App() {
    return (
        <ProveedorSesion>
            <BrowserRouter>
                <Routes>
                    {/* Ruta pública: inicio de sesión (HU-01) */}
                    <Route path="/login" element={<PaginaLogin />} />

                    {/* Rutas privadas del empleado (HU-02, HU-03 y HU-05) */}
                    <Route
                        path="/nominas"
                        element={<RutaProtegida><PaginaMisNominas /></RutaProtegida>}
                    />
                    <Route
                        path="/nominas/:idNomina"
                        element={<RutaProtegida><PaginaDetalleNomina /></RutaProtegida>}
                    />

                    {/* Ruta privada solo para el administrador (HU-06) */}
                    <Route
                        path="/empleados"
                        element={<RutaProtegida soloAdministrador><PaginaEmpleados /></RutaProtegida>}
                    />

                    {/* Cualquier otra dirección lleva a las nóminas (o al login si no hay sesión) */}
                    <Route path="*" element={<Navigate to="/nominas" replace />} />
                </Routes>
            </BrowserRouter>
        </ProveedorSesion>
    );
}

export default App;
