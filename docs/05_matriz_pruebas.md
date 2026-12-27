# Matriz de pruebas unitarias (RF-03)

Framework: **JUnit 5**. Base de datos de prueba: **H2 en modo MySQL** (misma
estructura que MySQL). Ejecución: `cd core && mvn test`.

**Resultado global de la última ejecución:**
`Tests run: 18, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS`

## 1. Productos y ubicaciones — RF-01

| ID    | Caso                                  | Entrada                                  | Resultado esperado                         | Resultado obtenido | Estado |
|-------|---------------------------------------|------------------------------------------|--------------------------------------------|--------------------|--------|
| PU-01 | Registrar producto válido             | SKU-1, nombre, stock 100, ubic. válida   | Se persiste y recibe ID; consulta coincide | Igual al esperado  | ✅ |
| PU-02 | SKU duplicado                         | Dos productos con SKU-1                   | `DuplicadoException`                        | Igual al esperado  | ✅ |
| PU-03 | Ubicación inexistente                 | ubicacion_id = 9999                       | `NoEncontradoException`                     | Igual al esperado  | ✅ |
| PU-04 | Campos incompletos (SKU vacío)        | SKU = "  "                                | `ValidationException`                       | Igual al esperado  | ✅ |
| PU-05 | Límite inferior inválido (stock < 0)  | stock = -1                                | `ValidationException`                       | Igual al esperado  | ✅ |
| PU-06 | Límite válido (stock = 0)             | stock = 0                                 | Se registra con stock 0                     | Igual al esperado  | ✅ |
| PU-07 | Actualizar stock y ubicación          | Cambia stock a 55 y de ubicación         | Datos actualizados en BD                    | Igual al esperado  | ✅ |
| PU-08 | Consultar SKU inexistente             | "NO-EXISTE"                               | `NoEncontradoException`                     | Igual al esperado  | ✅ |
| PU-09 | Listar por ubicación                  | 2 productos en A, 1 en B                  | Devuelve solo los 2 de A                    | Igual al esperado  | ✅ |

## 2. Usuarios y accesos — RF-02

| ID    | Caso                                   | Entrada                                   | Resultado esperado                     | Resultado obtenido | Estado |
|-------|----------------------------------------|-------------------------------------------|----------------------------------------|--------------------|--------|
| PU-10 | Admin registra usuario válido          | actor admin, clave de 9 car.              | Usuario creado, activo, clave con hash | Igual al esperado  | ✅ |
| PU-11 | Permisos insuficientes                 | actor sin `GESTION_USUARIOS`              | `AccesoDenegadoException`              | Igual al esperado  | ✅ |
| PU-12 | Username duplicado                     | crear "admin" otra vez                    | `DuplicadoException`                   | Igual al esperado  | ✅ |
| PU-13 | Datos inválidos: contraseña corta      | clave "123"                               | `ValidationException`                  | Igual al esperado  | ✅ |
| PU-14 | Datos inválidos: username vacío        | username "  "                             | `ValidationException`                  | Igual al esperado  | ✅ |
| PU-15 | Autenticación válida                   | admin / Admin123                          | Devuelve el usuario                    | Igual al esperado  | ✅ |
| PU-16 | Autenticación con clave incorrecta     | admin / incorrecta                        | Resultado vacío (login rechazado)      | Igual al esperado  | ✅ |
| PU-17 | Deshabilitar conserva trazabilidad     | deshabilitar "temp"                       | Registro persiste; no puede ingresar   | Igual al esperado  | ✅ |
| PU-18 | Cambiar rol                            | "ana" pasa a ADMINISTRADOR                | rol_id actualizado                     | Igual al esperado  | ✅ |

## 3. Cobertura respecto al flujo alterno de RF-03

El requerimiento RF-03 pide ejecutar casos **válidos, inválidos y de límite**:

- **Válidos**: PU-01, PU-06, PU-07, PU-09, PU-10, PU-15, PU-18.
- **Inválidos**: PU-02, PU-03, PU-04, PU-08, PU-11, PU-12, PU-13, PU-14, PU-16.
- **De límite**: PU-05 (stock −1, rechazado) y PU-06 (stock 0, aceptado).

## 4. Errores identificados durante el desarrollo y su corrección

| # | Error detectado al construir las pruebas                                  | Corrección aplicada                                                                 | Verificación |
|---|---------------------------------------------------------------------------|-------------------------------------------------------------------------------------|--------------|
| 1 | Las pruebas compartían una base H2 y los datos de un test afectaban a otro | Cada test crea una base en memoria con nombre único (`UUID`) en `TestBaseDatos`     | PU-01…PU-18 verdes de forma aislada |
| 2 | El control de acceso dependía del nombre del rol ("ADMINISTRADOR")         | Se cambió a verificación por **permiso** (`GESTION_USUARIOS`) vía `rol_permiso`      | PU-11 pasa con el actor "encargado" |
| 3 | Un stock negativo llegaba al INSERT y fallaba en la BD con error poco claro| Validación previa en `ProductoService` que lanza `ValidationException` legible       | PU-05 confirma el mensaje |

Todas las correcciones fueron **verificadas re-ejecutando** la suite completa
(`mvn test`) hasta obtener 18/18 en verde.
