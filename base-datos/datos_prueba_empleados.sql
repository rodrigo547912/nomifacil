-- Datos de prueba para el módulo de empleados de NomiFácil
-- Se ejecuta en phpMyAdmin (127.0.0.1:3307) sobre la base nomifacil
USE nomifacil;

INSERT IGNORE INTO empleados (documento, nombres, apellidos, fecha_nacimiento) VALUES
('1085123456', 'Fausto Rodrigo', 'López Oviedo', '1990-05-14'),
('1004567890', 'Ana María', 'Burbano Rosero', '1995-11-02'),
('59876543', 'Carlos Andrés', 'Erazo Muñoz', '1988-03-21');

SELECT * FROM empleados;
