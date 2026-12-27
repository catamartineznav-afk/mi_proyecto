-- =====================================================================
--  LogiTrack Solutions — Base de datos de inventario (Etapa 1)
--  Asignatura: Integracion de Competencias II (IGRV0165)
--  Motor: MySQL 8.x
--  Requerimientos cubiertos: RF-01 (productos/ubicaciones), RF-02 (usuarios)
--
--  Modelo normalizado hasta 3FN:
--   - categoria   : evita repetir el nombre de categoria en cada producto.
--   - producto    : catalogo de productos (SKU unico).
--   - ubicacion   : espacios de almacenamiento (codigo unico).
--   - usuario     : accesos al sistema (contrasena como hash, nunca en claro).
--   - existencia  : resuelve la relacion N:M producto<->ubicacion (stock).
--   - movimiento  : trazabilidad de entradas, salidas y traslados.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS logitrack
    CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE logitrack;

-- Para reejecutar el script de forma idempotente durante el desarrollo.
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS movimiento;
DROP TABLE IF EXISTS existencia;
DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS categoria;
DROP TABLE IF EXISTS ubicacion;
DROP TABLE IF EXISTS usuario;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- Tabla: categoria
-- ---------------------------------------------------------------------
CREATE TABLE categoria (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nombre  VARCHAR(60) NOT NULL,
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla: usuario  (RF-02)
--   La contrasena se guarda como hash SHA-256 (64 caracteres hex).
--   El rol se restringe mediante ENUM a los valores de negocio validos.
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(120) NOT NULL,
    username       VARCHAR(40)  NOT NULL,
    password_hash  CHAR(64)     NOT NULL,
    rol            ENUM('ADMINISTRADOR','ENCARGADO_INVENTARIO','OPERADOR') NOT NULL,
    activo         TINYINT(1)   NOT NULL DEFAULT 1,
    creado_en      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_usuario_username UNIQUE (username)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla: ubicacion  (RF-01)
-- ---------------------------------------------------------------------
CREATE TABLE ubicacion (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    codigo      VARCHAR(15) NOT NULL,
    descripcion VARCHAR(150),
    zona        VARCHAR(50),
    capacidad   INT NOT NULL,
    activo      TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_ubicacion_codigo UNIQUE (codigo),
    CONSTRAINT ck_ubicacion_capacidad CHECK (capacidad > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla: producto  (RF-01)
-- ---------------------------------------------------------------------
CREATE TABLE producto (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    sku           VARCHAR(20) NOT NULL,
    nombre        VARCHAR(120) NOT NULL,
    descripcion   VARCHAR(255),
    categoria_id  INT NULL,
    unidad_medida VARCHAR(10) NOT NULL DEFAULT 'UN',
    stock_minimo  INT NOT NULL DEFAULT 0,
    activo        TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_producto_sku UNIQUE (sku),
    CONSTRAINT ck_producto_stock_min CHECK (stock_minimo >= 0),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id)
        REFERENCES categoria (id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla: existencia  (RF-01) — stock de un producto en una ubicacion
--   La combinacion (producto_id, ubicacion_id) es unica.
-- ---------------------------------------------------------------------
CREATE TABLE existencia (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    producto_id  INT NOT NULL,
    ubicacion_id INT NOT NULL,
    cantidad     INT NOT NULL DEFAULT 0,
    CONSTRAINT uq_existencia UNIQUE (producto_id, ubicacion_id),
    CONSTRAINT ck_existencia_cantidad CHECK (cantidad >= 0),
    CONSTRAINT fk_existencia_producto FOREIGN KEY (producto_id)
        REFERENCES producto (id) ON DELETE CASCADE,
    CONSTRAINT fk_existencia_ubicacion FOREIGN KEY (ubicacion_id)
        REFERENCES ubicacion (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla: movimiento  (RF-01) — trazabilidad
--   ENTRADA  : ubicacion_origen_id NULL, ubicacion_destino_id con valor.
--   SALIDA   : ubicacion_origen_id con valor, ubicacion_destino_id NULL.
--   TRASLADO : ambos con valor.
-- ---------------------------------------------------------------------
CREATE TABLE movimiento (
    id                    INT AUTO_INCREMENT PRIMARY KEY,
    producto_id           INT NOT NULL,
    ubicacion_origen_id   INT NULL,
    ubicacion_destino_id  INT NULL,
    tipo                  ENUM('ENTRADA','SALIDA','TRASLADO') NOT NULL,
    cantidad              INT NOT NULL,
    usuario_id            INT NOT NULL,
    fecha                 TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_movimiento_cantidad CHECK (cantidad > 0),
    CONSTRAINT fk_mov_producto FOREIGN KEY (producto_id)
        REFERENCES producto (id),
    CONSTRAINT fk_mov_origen FOREIGN KEY (ubicacion_origen_id)
        REFERENCES ubicacion (id),
    CONSTRAINT fk_mov_destino FOREIGN KEY (ubicacion_destino_id)
        REFERENCES ubicacion (id),
    CONSTRAINT fk_mov_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id)
) ENGINE=InnoDB;

-- Indices de apoyo a consultas frecuentes.
CREATE INDEX idx_producto_nombre ON producto (nombre);
CREATE INDEX idx_movimiento_fecha ON movimiento (fecha);
CREATE INDEX idx_existencia_producto ON existencia (producto_id);

-- =====================================================================
--  DATOS DE PRUEBA  (no utilizar en produccion)
--  Los hash corresponden a las contrasenas de prueba generadas por la
--  clase PasswordHasher (SHA-256 con sal de aplicacion "LogiTrack::2026::").
--   admin     -> admin123
--   encargado -> bodega123
--   operador  -> turno123
-- =====================================================================
INSERT INTO categoria (nombre) VALUES
    ('Embalaje'), ('Almacenamiento'), ('Insumos');

INSERT INTO usuario (nombre, username, password_hash, rol, activo) VALUES
    ('Administrador LogiTrack', 'admin',
        'cba40a12f680c138cca1f5d6d29bd777f4fcb52deb49a2e1e216b46fa8742023', 'ADMINISTRADOR', 1),
    ('Encargado Bodega', 'encargado',
        '4b3207c3a5c2701a2c352e2233ec260d12dbeaf9b14250cfcbf2d5d674508107', 'ENCARGADO_INVENTARIO', 1),
    ('Operador Turno 1', 'operador',
        'a0c11d25960c093f872e12481da925b955a88238ebfe4252b6920984fdf35c6e', 'OPERADOR', 1);

INSERT INTO ubicacion (codigo, descripcion, zona, capacidad, activo) VALUES
    ('A-01-01', 'Pasillo A, rack 01, nivel 01', 'Zona A', 200, 1),
    ('A-01-02', 'Pasillo A, rack 01, nivel 02', 'Zona A', 200, 1),
    ('B-02-01', 'Pasillo B, rack 02, nivel 01', 'Zona B', 150, 1);

INSERT INTO producto (sku, nombre, descripcion, categoria_id, unidad_medida, stock_minimo, activo) VALUES
    ('PROD-001', 'Caja plastica 60L', 'Caja apilable', 1, 'UN', 10, 1),
    ('PROD-002', 'Pallet madera', 'Pallet 1200x1000', 2, 'UN', 5, 1),
    ('PROD-003', 'Film stretch 500mm', 'Rollo embalaje', 1, 'UN', 20, 1);

-- Existencias iniciales.
INSERT INTO existencia (producto_id, ubicacion_id, cantidad) VALUES
    (1, 1, 80),
    (2, 2, 30),
    (3, 3, 50);

-- Movimientos de entrada correspondientes a las existencias iniciales.
INSERT INTO movimiento (producto_id, ubicacion_origen_id, ubicacion_destino_id, tipo, cantidad, usuario_id) VALUES
    (1, NULL, 1, 'ENTRADA', 80, 1),
    (2, NULL, 2, 'ENTRADA', 30, 1),
    (3, NULL, 3, 'ENTRADA', 50, 1);

-- Usuario de aplicacion con privilegios minimos (ajustar la clave en el entorno).
-- CREATE USER 'logitrack_app'@'%' IDENTIFIED BY 'cambia_esta_clave';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON logitrack.* TO 'logitrack_app'@'%';
-- FLUSH PRIVILEGES;
