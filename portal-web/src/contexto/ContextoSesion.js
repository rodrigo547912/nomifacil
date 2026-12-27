// Contexto de React que guarda la sesión del usuario (token y datos)
// Autor: Fausto Rodrigo López Oviedo
import { createContext } from 'react';

// Se crea en un archivo aparte para que ProveedorSesion y useSesion lo compartan
const ContextoSesion = createContext(null);

export default ContextoSesion;
