-- =====================================================================
--  LogiTrack Solutions - Consultas pertinentes (RF-01 / RF-02)
--  Responden a necesidades de clientes internos (bodega) y externos.
-- =====================================================================
USE logitrack;

-- 1) Inventario completo con su ubicación legible
SELECT p.sku, p.nombre, p.stock, u.codigo AS ubicacion, u.descripcion
FROM   producto p
JOIN   ubicacion u ON u.id = p.ubicacion_id
ORDER  BY u.codigo, p.nombre;

-- 2) Productos de una ubicación específica
SELECT p.sku, p.nombre, p.stock
FROM   producto p
JOIN   ubicacion u ON u.id = p.ubicacion_id
WHERE  u.codigo = 'CD-A-01';

-- 3) Productos con stock bajo (alerta de reposición)
SELECT sku, nombre, stock
FROM   producto
WHERE  stock < 20
ORDER  BY stock ASC;

-- 4) Stock total almacenado por ubicación (ocupación)
SELECT u.codigo, u.capacidad,
       COALESCE(SUM(p.stock), 0) AS stock_total,
       u.capacidad - COALESCE(SUM(p.stock), 0) AS disponible
FROM   ubicacion u
LEFT   JOIN producto p ON p.ubicacion_id = u.id
GROUP  BY u.id, u.codigo, u.capacidad;

-- 5) Usuarios activos y su rol (control de accesos)
SELECT us.username, us.nombre, r.nombre AS rol, us.activo
FROM   usuario us
JOIN   rol r ON r.id = us.rol_id
ORDER  BY r.nombre, us.username;

-- 6) Permisos efectivos de cada usuario (trazabilidad de accesos)
SELECT us.username, r.nombre AS rol, pe.codigo AS permiso
FROM   usuario us
JOIN   rol r          ON r.id = us.rol_id
JOIN   rol_permiso rp ON rp.rol_id = r.id
JOIN   permiso pe     ON pe.id = rp.permiso_id
ORDER  BY us.username, pe.codigo;

-- 7) Verificar que un acceso deshabilitado conserva su trazabilidad
SELECT username, nombre, activo, creado_en, actualizado_en
FROM   usuario
WHERE  activo = FALSE;
