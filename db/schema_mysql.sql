-- =====================================================================
--  LogiTrack Solutions - Etapa 1
--  Esquema relacional normalizado (3FN) para MySQL 8.x
--  Autor: Catalina Martínez Navarro
--  Cubre: RF-01 (productos/ubicaciones), RF-02 (usuarios/accesos)
-- =====================================================================

CREATE DATABASE IF NOT EXISTS logitrack
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE logitrack;

-- Orden de borrado respeta dependencias de claves foráneas
DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS usuario;
DROP TABLE IF EXISTS rol_permiso;
DROP TABLE IF EXISTS permiso;
DROP TABLE IF EXISTS rol;
DROP TABLE IF EXISTS ubicacion;

-- ---------------------------------------------------------------------
-- UBICACION: lugares físicos dentro de los centros de distribución
-- ---------------------------------------------------------------------
CREATE TABLE ubicacion (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    codigo        VARCHAR(20)  NOT NULL UNIQUE,     -- p.ej. "CD-A-01"
    descripcion   VARCHAR(120) NOT NULL,
    capacidad     INT          NOT NULL DEFAULT 0,  -- unidades máximas
    activo        BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_ubicacion_capacidad CHECK (capacidad >= 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ROL: perfil de acceso (Administrador, Encargado de inventario, ...)
-- ---------------------------------------------------------------------
CREATE TABLE rol (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nombre        VARCHAR(40)  NOT NULL UNIQUE,
    descripcion   VARCHAR(120) NOT NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- PERMISO: acción concreta que un rol puede ejecutar
-- ---------------------------------------------------------------------
CREATE TABLE permiso (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    codigo        VARCHAR(40)  NOT NULL UNIQUE,     -- p.ej. "GESTION_USUARIOS"
    descripcion   VARCHAR(120) NOT NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ROL_PERMISO: relación N:M entre rol y permiso (normaliza accesos)
-- ---------------------------------------------------------------------
CREATE TABLE rol_permiso (
    rol_id        INT NOT NULL,
    permiso_id    INT NOT NULL,
    PRIMARY KEY (rol_id, permiso_id),
    CONSTRAINT fk_rp_rol     FOREIGN KEY (rol_id)     REFERENCES rol(id)     ON DELETE CASCADE,
    CONSTRAINT fk_rp_permiso FOREIGN KEY (permiso_id) REFERENCES permiso(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- USUARIO: credenciales y acceso a la solución (RF-02)
--   * El acceso se deshabilita con activo=FALSE (no se elimina) para
--     conservar la trazabilidad exigida en el requerimiento.
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(40)  NOT NULL UNIQUE,
    nombre         VARCHAR(80)  NOT NULL,
    password_hash  VARCHAR(64)  NOT NULL,           -- SHA-256 en hexadecimal
    activo         BOOLEAN      NOT NULL DEFAULT TRUE,
    rol_id         INT          NOT NULL,
    creado_en      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES rol(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- PRODUCTO: artículos y su ubicación en bodega (RF-01)
-- ---------------------------------------------------------------------
CREATE TABLE producto (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    sku           VARCHAR(30)  NOT NULL UNIQUE,     -- identificador único
    nombre        VARCHAR(100) NOT NULL,
    descripcion   VARCHAR(255),
    stock         INT          NOT NULL DEFAULT 0,
    ubicacion_id  INT          NOT NULL,
    creado_en     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_producto_ubicacion FOREIGN KEY (ubicacion_id)
        REFERENCES ubicacion(id) ON DELETE RESTRICT,
    CONSTRAINT chk_producto_stock CHECK (stock >= 0)
) ENGINE=InnoDB;

-- Índices de apoyo a las consultas más frecuentes
CREATE INDEX idx_producto_ubicacion ON producto(ubicacion_id);
CREATE INDEX idx_producto_nombre     ON producto(nombre);
CREATE INDEX idx_usuario_rol         ON usuario(rol_id);
