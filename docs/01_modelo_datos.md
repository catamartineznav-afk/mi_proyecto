# Modelo de datos (normalizado)

Script fuente: [`db/schema_mysql.sql`](../db/schema_mysql.sql).
Motor: **MySQL 8.x / InnoDB**, codificación `utf8mb4`.

## 1. Diagrama entidad–relación (resumen)

```
          ┌───────────────┐          ┌──────────────┐
          │   ubicacion   │          │     rol      │
          │───────────────│          │──────────────│
          │ id (PK)       │          │ id (PK)      │
          │ codigo (UQ)   │          │ nombre (UQ)  │
          │ descripcion   │          │ descripcion  │
          │ capacidad     │          └──────┬───────┘
          │ activo        │                 │ 1
          └──────┬────────┘                 │
                 │ 1                         │ N
                 │                   ┌───────┴────────┐        ┌──────────────┐
                 │ N                 │  rol_permiso   │  N   1 │   permiso    │
          ┌──────┴────────┐         │────────────────│────────│──────────────│
          │   producto    │         │ rol_id (PK,FK) │        │ id (PK)      │
          │───────────────│         │ permiso_id(PK,FK)       │ codigo (UQ)  │
          │ id (PK)       │         └────────────────┘        │ descripcion  │
          │ sku (UQ)      │                                   └──────────────┘
          │ nombre        │                 ┌──────────────┐
          │ descripcion   │          1    N │   usuario    │
          │ stock         │         rol ────│──────────────│
          │ ubicacion_id  │────────┐        │ id (PK)      │
          │ (FK→ubicacion)│        │        │ username (UQ)│
          └───────────────┘        └───────▶│ nombre       │
                                            │ password_hash│
                                            │ activo       │
                                            │ rol_id (FK)  │
                                            └──────────────┘
```

## 2. Tablas

| Tabla         | Propósito                                             | RF   |
|---------------|-------------------------------------------------------|------|
| `ubicacion`   | Lugares físicos del centro de distribución            | RF-01|
| `producto`    | Artículos y su ubicación                              | RF-01|
| `usuario`     | Credenciales y acceso a la solución                   | RF-02|
| `rol`         | Perfil de acceso                                      | RF-02|
| `permiso`     | Acción concreta autorizable                           | RF-02|
| `rol_permiso` | Relación N:M entre rol y permiso                      | RF-02|

## 3. Justificación de la normalización

- **1FN**: todos los atributos son atómicos; no hay listas ni campos repetidos
  (los permisos de un rol no se guardan como texto separado por comas, sino en
  la tabla `rol_permiso`).
- **2FN**: todas las tablas tienen clave primaria simple salvo `rol_permiso`,
  cuya clave compuesta `(rol_id, permiso_id)` no tiene atributos dependientes
  parciales.
- **3FN**: no hay dependencias transitivas. El rol de un usuario se referencia
  por `rol_id` (FK) y no se duplica el nombre del rol ni sus permisos dentro de
  `usuario`. La descripción legible de la ubicación vive solo en `ubicacion`.

Resultado: **esquema en 3FN**, sin redundancia de datos y con integridad
referencial garantizada por claves foráneas.

## 4. Integridad y reglas en la base

- `UNIQUE` en `producto.sku`, `ubicacion.codigo`, `usuario.username`,
  `rol.nombre`, `permiso.codigo` → impide identificadores duplicados (RF-01/02).
- `FOREIGN KEY` `producto.ubicacion_id → ubicacion.id` con `ON DELETE RESTRICT`
  → no se puede borrar una ubicación con productos (evita huérfanos).
- `CHECK (stock >= 0)` y `CHECK (capacidad >= 0)` → validación de límite en el
  propio motor, además de la validación en la capa de servicio.
- `usuario.activo` permite **deshabilitar un acceso sin borrar el registro**,
  conservando la trazabilidad (requerido en el flujo alterno de RF-02).

## 5. Índices

- `idx_producto_ubicacion` y `idx_producto_nombre`: aceleran las consultas por
  ubicación y por nombre (ver `db/consultas.sql`).
- `idx_usuario_rol`: apoya el reporte de usuarios por rol.
