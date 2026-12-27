// Punto de entrada del portal web de NomiFácil: monta la aplicación React en la página
// Autor: Fausto Rodrigo López Oviedo
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App.jsx';
import './estilos/global.css';

createRoot(document.getElementById('raiz')).render(
    <StrictMode>
        <App />
    </StrictMode>
);
