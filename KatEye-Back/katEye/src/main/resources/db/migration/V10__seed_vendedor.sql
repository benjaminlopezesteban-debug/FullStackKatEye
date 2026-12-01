-- V10: usuario vendedor de prueba
-- Credenciales: vendedor@kateye.cl / Vend123! (cambiar en produccion)

INSERT IGNORE INTO usuario (nombre, correo, password_hash, telefono, region_codigo, comuna_codigo, rol_id, activo)
SELECT 'Vendedor KatEye',
       'vendedor@kateye.cl',
       '$2b$10$etNrc/F/3cssYzJMCU00outoOF3eenkmjfpcf6JqJHcv6Avbv7dkO',
       '+56900000001',
       '13',
       '13101',
       r.id,
       TRUE
FROM rol r
WHERE r.nombre = 'Vendedor';
