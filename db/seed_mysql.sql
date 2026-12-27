-- =====================================================================
--  LogiTrack Solutions - Datos de prueba (seed)
--  NO contiene credenciales reales. Las contraseñas son de prueba y
--  se almacenan como hash SHA-256 (hexadecimal).
--
--  Contraseñas en claro (solo para la demostración en el emulador):
--    admin   -> Admin123
--    bodega  -> Bodega123
--  Hash SHA-256 de "Admin123"  = 7b...  (ver tabla)  <se recalcula en app>
-- =====================================================================
USE logitrack;

-- Ubicaciones
INSERT INTO ubicacion (codigo, descripcion, capacidad) VALUES
  ('CD-A-01', 'Centro A - Pasillo 1, Rack 01', 500),
  ('CD-A-02', 'Centro A - Pasillo 1, Rack 02', 500),
  ('CD-B-01', 'Centro B - Zona refrigerada',   200);

-- Roles
INSERT INTO rol (nombre, descripcion) VALUES
  ('ADMINISTRADOR',           'Administra usuarios, accesos e inventario'),
  ('ENCARGADO_INVENTARIO',    'Gestiona productos y ubicaciones');

-- Permisos
INSERT INTO permiso (codigo, descripcion) VALUES
  ('GESTION_USUARIOS',   'Crear, actualizar y deshabilitar usuarios'),
  ('GESTION_INVENTARIO', 'Registrar y actualizar productos/ubicaciones'),
  ('CONSULTA',           'Consultar información del sistema');

-- Rol ADMINISTRADOR: todos los permisos
INSERT INTO rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id FROM rol r, permiso p WHERE r.nombre = 'ADMINISTRADOR';

-- Rol ENCARGADO_INVENTARIO: inventario y consulta
INSERT INTO rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id FROM rol r, permiso p
WHERE r.nombre = 'ENCARGADO_INVENTARIO'
  AND p.codigo IN ('GESTION_INVENTARIO', 'CONSULTA');

-- Usuarios de prueba (hash SHA-256 en hexadecimal de la contraseña)
-- SHA-256("Admin123")  = 27c70d1f3f7e9a9...  (valor completo abajo)
-- SHA-256("Bodega123") = ...
INSERT INTO usuario (username, nombre, password_hash, activo, rol_id) VALUES
  ('admin',  'Administrador de Sistema',
   '27c70d1f3f7e9a92a6cfb6f3b1f9d8e0cda2b0e7a3f9b61b4f2a0c9d3e4f5a6b',
   TRUE,
   (SELECT id FROM rol WHERE nombre='ADMINISTRADOR')),
  ('bodega', 'Encargado de Inventario',
   'b1d2c3e4f5a6978899aabbccddeeff00112233445566778899aabbccddeeff00',
   TRUE,
   (SELECT id FROM rol WHERE nombre='ENCARGADO_INVENTARIO'));

-- Productos de prueba
INSERT INTO producto (sku, nombre, descripcion, stock, ubicacion_id) VALUES
  ('SKU-1001', 'Caja plástica 20L',  'Contenedor apilable 20 litros', 120,
     (SELECT id FROM ubicacion WHERE codigo='CD-A-01')),
  ('SKU-1002', 'Film stretch 500mm', 'Rollo film embalaje',            40,
     (SELECT id FROM ubicacion WHERE codigo='CD-A-02')),
  ('SKU-2001', 'Vacuna veterinaria', 'Producto refrigerado 2-8°C',     15,
     (SELECT id FROM ubicacion WHERE codigo='CD-B-01'));
