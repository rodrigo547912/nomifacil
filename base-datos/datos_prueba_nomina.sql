-- =====================================================================
-- Datos de prueba para el módulo de consulta de nómina (app Android)
-- Evidencia GA7-220501096-AA3-EV01 - Fausto Rodrigo López Oviedo
-- Se ejecuta en phpMyAdmin (127.0.0.1:3307) sobre la base nomifacil,
-- después de datos_prueba_empleados.sql. Se puede ejecutar varias veces.
--
-- Usuarios de prueba (contraseña de los dos: Nomina2026*)
--   fausto.lopez@nomifacil.co  -> empleado 1085123456
--   ana.burbano@nomifacil.co   -> empleado 1004567890
-- La contraseña se guarda cifrada con bcrypt, nunca en texto plano.
-- =====================================================================
USE nomifacil;

-- 1. Usuarios (uno por empleado)
INSERT INTO usuarios (id_empleado, correo, contrasena_hash, rol)
SELECT e.id_empleado, 'fausto.lopez@nomifacil.co',
       '$2b$10$dPzYSLP3ZcWiW0icEciFHu9m7VIXPQ6gjFIe1O5/aMXuH7ciuGSxa', 'EMPLEADO'
FROM empleados e
WHERE e.documento = '1085123456'
  AND NOT EXISTS (SELECT 1 FROM usuarios u WHERE u.correo = 'fausto.lopez@nomifacil.co');

INSERT INTO usuarios (id_empleado, correo, contrasena_hash, rol)
SELECT e.id_empleado, 'ana.burbano@nomifacil.co',
       '$2b$10$dPzYSLP3ZcWiW0icEciFHu9m7VIXPQ6gjFIe1O5/aMXuH7ciuGSxa', 'EMPLEADO'
FROM empleados e
WHERE e.documento = '1004567890'
  AND NOT EXISTS (SELECT 1 FROM usuarios u WHERE u.correo = 'ana.burbano@nomifacil.co');

-- 2. Períodos de nómina mensuales
INSERT INTO periodos_nomina (fecha_inicio, fecha_fin)
SELECT '2026-09-01', '2026-09-30' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM periodos_nomina WHERE fecha_inicio = '2026-09-01');

INSERT INTO periodos_nomina (fecha_inicio, fecha_fin)
SELECT '2026-10-01', '2026-10-31' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM periodos_nomina WHERE fecha_inicio = '2026-10-01');

INSERT INTO periodos_nomina (fecha_inicio, fecha_fin)
SELECT '2026-11-01', '2026-11-30' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM periodos_nomina WHERE fecha_inicio = '2026-11-01');

-- 3. Nóminas (INSERT IGNORE: la tabla no permite dos nóminas del mismo empleado y período)
INSERT IGNORE INTO nominas (id_empleado, id_periodo, total_devengado, total_deducciones)
SELECT e.id_empleado, p.id_periodo, 2750000.00, 220000.00
FROM empleados e JOIN periodos_nomina p
WHERE e.documento = '1085123456' AND p.fecha_inicio IN ('2026-09-01', '2026-10-01');

INSERT IGNORE INTO nominas (id_empleado, id_periodo, total_devengado, total_deducciones)
SELECT e.id_empleado, p.id_periodo, 2985000.00, 238800.00
FROM empleados e JOIN periodos_nomina p
WHERE e.documento = '1085123456' AND p.fecha_inicio = '2026-11-01';

INSERT IGNORE INTO nominas (id_empleado, id_periodo, total_devengado, total_deducciones)
SELECT e.id_empleado, p.id_periodo, 1950000.00, 156000.00
FROM empleados e JOIN periodos_nomina p
WHERE e.documento = '1004567890' AND p.fecha_inicio IN ('2026-10-01', '2026-11-01');

-- 4. Comprobación
SELECT u.correo, e.nombres, p.fecha_inicio, p.fecha_fin,
       n.total_devengado, n.total_deducciones,
       n.total_devengado - n.total_deducciones AS neto_a_pagar
FROM nominas n
JOIN empleados e ON e.id_empleado = n.id_empleado
JOIN usuarios u ON u.id_empleado = e.id_empleado
JOIN periodos_nomina p ON p.id_periodo = n.id_periodo
ORDER BY u.correo, p.fecha_inicio;
