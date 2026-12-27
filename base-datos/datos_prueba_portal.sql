-- =====================================================================
-- Usuario administrador para el portal web de NomiFácil (React)
-- Evidencia GA7-220501096-AA4-EV03 - Fausto Rodrigo López Oviedo
-- Se ejecuta en phpMyAdmin (127.0.0.1:3307) sobre la base nomifacil,
-- después de datos_prueba_empleados.sql y datos_prueba_nomina.sql.
--
-- Administrador de prueba (contraseña: Nomina2026*)
--   carlos.erazo@nomifacil.co  -> empleado 59876543, rol ADMINISTRADOR
-- La contraseña se guarda cifrada con bcrypt, nunca en texto plano.
-- =====================================================================
USE nomifacil;

INSERT INTO usuarios (id_empleado, correo, contrasena_hash, rol)
SELECT e.id_empleado, 'carlos.erazo@nomifacil.co',
       '$2b$10$dPzYSLP3ZcWiW0icEciFHu9m7VIXPQ6gjFIe1O5/aMXuH7ciuGSxa', 'ADMINISTRADOR'
FROM empleados e
WHERE e.documento = '59876543'
  AND NOT EXISTS (SELECT 1 FROM usuarios u WHERE u.correo = 'carlos.erazo@nomifacil.co');

-- Comprobación
SELECT u.correo, u.rol, e.nombres, e.apellidos
FROM usuarios u
JOIN empleados e ON e.id_empleado = u.id_empleado
ORDER BY u.rol, u.correo;
