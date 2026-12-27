// Configuración de Vite para el portal web de NomiFácil
// Autor: Fausto Rodrigo López Oviedo
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Dirección del servidor Node.js que tiene la API (servidor-node)
const URL_SERVIDOR_API = 'http://localhost:3000';

export default defineConfig({
    plugins: [react()],
    server: {
        port: 5173,
        // El proxy envía las peticiones /api al servidor Node.js.
        // Así el navegador no bloquea las llamadas por CORS y no hay que cambiar el servidor.
        proxy: {
            '/api': URL_SERVIDOR_API
        }
    }
});
