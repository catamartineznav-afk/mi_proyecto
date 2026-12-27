-- Esquema equivalente a db/schema_mysql.sql para pruebas unitarias con H2
-- (modo de compatibilidad MySQL). Mantiene las mismas tablas, claves y
-- restricciones; se omiten las cláusulas ENGINE/CHARSET propias de MySQL.

DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS usuario;
DROP TABLE IF EXISTS rol_permiso;
DROP TABLE IF EXISTS permiso;
DROP TABLE IF EXISTS rol;
DROP TABLE IF EXISTS ubicacion;

CREATE TABLE ubicacion (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    codigo        VARCHAR(20)  NOT NULL UNIQUE,
    descripcion   VARCHAR(120) NOT NULL,
    capacidad     INT          NOT NULL DEFAULT 0,
    activo        BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_ubicacion_capacidad CHECK (capacidad >= 0)
);

CREATE TABLE rol (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nombre        VARCHAR(40)  NOT NULL UNIQUE,
    descripcion   VARCHAR(120) NOT NULL
);

CREATE TABLE permiso (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    codigo        VARCHAR(40)  NOT NULL UNIQUE,
    descripcion   VARCHAR(120) NOT NULL
);

CREATE TABLE rol_permiso (
    rol_id        INT NOT NULL,
    permiso_id    INT NOT NULL,
    PRIMARY KEY (rol_id, permiso_id),
    CONSTRAINT fk_rp_rol     FOREIGN KEY (rol_id)     REFERENCES rol(id)     ON DELETE CASCADE,
    CONSTRAINT fk_rp_permiso FOREIGN KEY (permiso_id) REFERENCES permiso(id) ON DELETE CASCADE
);

CREATE TABLE usuario (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(40)  NOT NULL UNIQUE,
    nombre         VARCHAR(80)  NOT NULL,
    password_hash  VARCHAR(64)  NOT NULL,
    activo         BOOLEAN      NOT NULL DEFAULT TRUE,
    rol_id         INT          NOT NULL,
    creado_en      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES rol(id)
);

CREATE TABLE producto (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    sku           VARCHAR(30)  NOT NULL UNIQUE,
    nombre        VARCHAR(100) NOT NULL,
    descripcion   VARCHAR(255),
    stock         INT          NOT NULL DEFAULT 0,
    ubicacion_id  INT          NOT NULL,
    creado_en     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_producto_ubicacion FOREIGN KEY (ubicacion_id) REFERENCES ubicacion(id),
    CONSTRAINT chk_producto_stock CHECK (stock >= 0)
);
