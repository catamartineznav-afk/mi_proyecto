# Modelo de Datos — LogiTrack (Etapa 1)

**Asignatura:** Integración de Competencias II (IGRV0165)
**Requerimiento:** RF-01 (productos, ubicaciones) y RF-02 (usuarios)
**Motor:** MySQL 8.x · Script: [`database/logitrack_schema.sql`](../database/logitrack_schema.sql)

## 1. Diagrama entidad-relación (textual)

```
          ┌───────────┐          ┌─────────────┐
          │ categoria │          │   usuario   │
          └─────┬─────┘          └──────┬──────┘
                │ 1                      │ 1
                │                        │
                │ N                      │ N
          ┌─────▼─────┐           ┌──────▼──────┐
          │ producto  │           │ movimiento  │
          └─────┬─────┘           └──────┬──────┘
                │ 1                       │ N
                │                 (origen/destino)
                │ N                       │
          ┌─────▼───────┐          ┌──────▼──────┐
          │ existencia  │ N ─────1 │  ubicacion  │
          └─────────────┘          └─────────────┘
```

Relaciones:
- `producto` **N:1** `categoria` (una categoría agrupa muchos productos).
- `existencia` resuelve la relación **N:M** entre `producto` y `ubicacion`
  (un producto puede estar en varias ubicaciones y una ubicación aloja varios
  productos). Clave única `(producto_id, ubicacion_id)`.
- `movimiento` **N:1** con `producto`, `usuario` y (0..1) con `ubicacion` como
  origen y destino, según el tipo (ENTRADA / SALIDA / TRASLADO).

## 2. Diccionario de datos

### categoria
| Columna | Tipo | Restricción | Descripción |
|---|---|---|---|
| id | INT | PK, AUTO_INCREMENT | Identificador |
| nombre | VARCHAR(60) | UNIQUE, NOT NULL | Nombre de la categoría |

### usuario (RF-02)
| Columna | Tipo | Restricción | Descripción |
|---|---|---|---|
| id | INT | PK, AUTO_INCREMENT | Identificador |
| nombre | VARCHAR(120) | NOT NULL | Nombre de la persona |
| username | VARCHAR(40) | UNIQUE, NOT NULL | Identificador de acceso |
| password_hash | CHAR(64) | NOT NULL | Hash SHA-256 de la contraseña |
| rol | ENUM | NOT NULL | ADMINISTRADOR / ENCARGADO_INVENTARIO / OPERADOR |
| activo | TINYINT(1) | DEFAULT 1 | Habilitación (baja lógica) |
| creado_en | TIMESTAMP | DEFAULT NOW | Fecha de creación |

### ubicacion (RF-01)
| Columna | Tipo | Restricción | Descripción |
|---|---|---|---|
| id | INT | PK, AUTO_INCREMENT | Identificador |
| codigo | VARCHAR(15) | UNIQUE, NOT NULL | Código (ej. A-01-01) |
| descripcion | VARCHAR(150) | — | Detalle de ubicación |
| zona | VARCHAR(50) | — | Zona/sector del centro |
| capacidad | INT | CHECK > 0 | Capacidad máxima (unidades) |
| activo | TINYINT(1) | DEFAULT 1 | Habilitación (baja lógica) |

### producto (RF-01)
| Columna | Tipo | Restricción | Descripción |
|---|---|---|---|
| id | INT | PK, AUTO_INCREMENT | Identificador |
| sku | VARCHAR(20) | UNIQUE, NOT NULL | Identificador de negocio |
| nombre | VARCHAR(120) | NOT NULL | Nombre del producto |
| descripcion | VARCHAR(255) | — | Detalle |
| categoria_id | INT | FK → categoria | Categoría (opcional) |
| unidad_medida | VARCHAR(10) | DEFAULT 'UN' | Unidad |
| stock_minimo | INT | CHECK ≥ 0 | Umbral de reposición |
| activo | TINYINT(1) | DEFAULT 1 | Habilitación (baja lógica) |

### existencia (RF-01)
| Columna | Tipo | Restricción | Descripción |
|---|---|---|---|
| id | INT | PK, AUTO_INCREMENT | Identificador |
| producto_id | INT | FK → producto, NOT NULL | Producto |
| ubicacion_id | INT | FK → ubicacion, NOT NULL | Ubicación |
| cantidad | INT | CHECK ≥ 0 | Stock en esa ubicación |
| — | — | UNIQUE (producto_id, ubicacion_id) | Una fila por par producto/ubicación |

### movimiento (RF-01 — trazabilidad)
| Columna | Tipo | Restricción | Descripción |
|---|---|---|---|
| id | INT | PK, AUTO_INCREMENT | Identificador |
| producto_id | INT | FK → producto, NOT NULL | Producto movido |
| ubicacion_origen_id | INT | FK → ubicacion, NULL | Origen (SALIDA/TRASLADO) |
| ubicacion_destino_id | INT | FK → ubicacion, NULL | Destino (ENTRADA/TRASLADO) |
| tipo | ENUM | NOT NULL | ENTRADA / SALIDA / TRASLADO |
| cantidad | INT | CHECK > 0 | Cantidad movida |
| usuario_id | INT | FK → usuario, NOT NULL | Responsable |
| fecha | TIMESTAMP | DEFAULT NOW | Momento del movimiento |

## 3. Justificación de la normalización (hasta 3FN)

- **1FN:** todos los atributos son atómicos; no hay listas ni campos repetidos
  (p. ej. el stock por ubicación no se guarda como columnas múltiples sino en
  filas de `existencia`).
- **2FN:** cada tabla tiene clave primaria simple (`id`); los atributos dependen
  completamente de ella. La relación N:M producto–ubicación se extrae a
  `existencia` para evitar dependencias parciales.
- **3FN:** no hay dependencias transitivas. El nombre de la categoría se
  almacena una sola vez en `categoria` y los productos la referencian por
  `categoria_id`, evitando redundancia e inconsistencias.

## 4. Integridad y reglas en la base de datos

- **Claves foráneas** con acciones `ON DELETE` adecuadas (`CASCADE` en
  existencias, `SET NULL` en la categoría del producto).
- **Restricciones CHECK** replican reglas de negocio (capacidad > 0,
  cantidad > 0, stock ≥ 0) como segunda línea de defensa frente a la validación
  de la aplicación.
- **Índices** sobre `producto.nombre`, `movimiento.fecha` y
  `existencia.producto_id` para acelerar las consultas frecuentes.

## 5. Correspondencia modelo ↔ clases Java

| Tabla | Clase de dominio | DAO (interfaz) |
|---|---|---|
| categoria | `model.Categoria` | — |
| usuario | `model.Usuario` | `data.UsuarioDao` |
| ubicacion | `model.Ubicacion` | `data.UbicacionDao` |
| producto | `model.Producto` | `data.ProductoDao` |
| existencia | `model.Existencia` | `data.ExistenciaDao` |
| movimiento | `model.Movimiento` | `data.MovimientoDao` |
