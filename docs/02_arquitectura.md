# Arquitectura y decisiones de diseño

## 1. Visión general (arquitectura en capas)

```
┌──────────────────────────────────────────────────────────┐
│  Capa de presentación — Android (emulador)                 │
│  LoginActivity · MenuActivity · ProductoForm/List ·        │
│  UsuarioList  (componentes gráficos: EditText, Button,     │
│  ListView, Toast)                                          │
└───────────────┬────────────────────────────────────────────┘
                │ usa (en hilo en segundo plano)
┌───────────────▼────────────────────────────────────────────┐
│  Capa de negocio — logitrack-core (Java puro)               │
│  ProductoService · UsuarioService                           │
│  (validaciones, reglas de los RF, control de permisos)      │
└───────────────┬────────────────────────────────────────────┘
                │ usa
┌───────────────▼────────────────────────────────────────────┐
│  Capa de persistencia — Repositorios JDBC                   │
│  ProductoRepository · UbicacionRepository · UsuarioRepository│
│  + Database (proveedor de conexión)                         │
└───────────────┬────────────────────────────────────────────┘
                │ JDBC
     ┌──────────▼───────────┐        ┌──────────────────────┐
     │  MySQL (producción)  │        │  H2 MySQL (pruebas)   │
     └──────────────────────┘        └──────────────────────┘
```

## 2. Separación de responsabilidades

| Paquete                         | Responsabilidad |
|---------------------------------|-----------------|
| `cl.logitrack.core.model`       | Entidades de dominio (POJOs) |
| `cl.logitrack.core.repository`  | Acceso a datos (JDBC), sin reglas de negocio |
| `cl.logitrack.core.service`     | Reglas de negocio, validaciones, control de acceso |
| `cl.logitrack.core.util`        | Validaciones y hashing reutilizables |
| `cl.logitrack.core.exception`   | Excepciones de dominio (traducen los errores de los RF) |
| `cl.logitrack.core.db`          | Proveedor de conexión (abstrae el motor) |
| `cl.logitrack.android.ui`       | Pantallas (Activities) y captura de datos |
| `cl.logitrack.android.data`     | Puente entre la UI y los servicios del core |

## 3. Decisiones de diseño (y por qué)

1. **Lógica de negocio independiente de Android.**
   Android no puede acceder a MySQL en el hilo de UI, y el framework dificulta
   las pruebas automatizadas. Al aislar las reglas en `logitrack-core` (Java
   estándar), la lógica es **testeable con JUnit** y la UI queda delgada.

2. **Mismo código sobre MySQL y H2.**
   Los repositorios usan SQL compatible con ambos motores. En producción
   apuntan a MySQL; en pruebas, a **H2 en `MODE=MySQL`** cargando
   `schema_h2.sql` (equivalente a `schema_mysql.sql`). Esto permite probar el
   acceso a datos real —no simulado— sin un servidor MySQL.

3. **Excepciones de dominio en lugar de códigos de error.**
   Cada excepción del caso se modela con una clase: `ValidationException`
   (campos incompletos / datos inválidos), `DuplicadoException` (identificador
   duplicado), `NoEncontradoException` (ubicación/usuario inexistente),
   `AccesoDenegadoException` (permisos insuficientes) y `PersistenciaException`
   (falla de persistencia / conexión no disponible). La UI solo muestra el
   mensaje.

4. **Control de acceso basado en permisos (no en el nombre del rol).**
   `UsuarioService` consulta la tabla `rol_permiso` y exige el permiso
   `GESTION_USUARIOS`. Añadir un rol nuevo no obliga a tocar el código.

5. **Deshabilitar en vez de eliminar.**
   Los accesos se desactivan con `activo = false`, preservando la trazabilidad
   (histórico de quién existió y cuándo), tal como pide el flujo alterno de RF-02.

6. **Contraseñas con hash.**
   Nunca se almacena la contraseña en claro; se guarda su hash SHA-256. Para
   producción real se recomienda bcrypt/Argon2 (documentado como mejora).

## 4. Flujo de una operación (ejemplo: registrar producto)

```
Usuario (emulador)
  → ProductoFormActivity captura SKU, nombre, stock, ubicación
  → ConexionLogiTrack.ejecutor() (hilo en segundo plano)
     → ProductoService.registrar(...)
        · valida campos y stock ≥ 0        (ValidationException)
        · verifica SKU no duplicado         (DuplicadoException)
        · verifica ubicación existente      (NoEncontradoException)
        → ProductoRepository.insertar(...)  → INSERT en MySQL
  → runOnUiThread muestra confirmación (Toast)
```

## 5. Posibles mejoras (trabajo futuro)

- Reemplazar el acceso JDBC directo por una **API REST** intermedia (patrón
  recomendado para Android ↔ MySQL).
- Hashing con sal y costo (bcrypt/Argon2).
- Paginación en los listados y búsqueda incremental.
