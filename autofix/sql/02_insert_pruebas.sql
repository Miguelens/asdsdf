-- =============================================================
-- AutoFix - DATOS DE PRUEBA (1 auto y 1 furgón)
-- =============================================================
-- Docker lo ejecuta automáticamente después de 01_crear_autofix.sql
-- (solo la primera vez que se crea el volumen).
--
-- Costos esperados:
--   Auto   Toyota Yaris, garantía vigente sí -> $25.000
--   Furgón Toyota 2.0 ton (> 1,5)            -> $43.750
-- =============================================================

USE autofix;

INSERT INTO auto (marca, anio_fabricacion, kilometraje, modelo, garantia_vigente, garantia_activa)
VALUES ('Toyota', 2022, 18000, 'Yaris', TRUE, TRUE);

INSERT INTO furgon (marca, anio_fabricacion, kilometraje, capacidad_ton)
VALUES ('Toyota', 2020, 45000, 2.00);

-- Verificación (cada tabla por separado, sin JOIN)
SELECT * FROM auto;
SELECT * FROM furgon;
