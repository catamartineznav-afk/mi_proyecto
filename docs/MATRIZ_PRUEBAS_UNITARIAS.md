# Matriz de Pruebas Unitarias — LogiTrack (Etapa 1)

**Asignatura:** Integración de Competencias II (IGRV0165)
**Actividad:** 1.2 — Integración de interfaz, datos y pruebas de software
**Requerimiento cubierto:** RF-03 (pruebas unitarias) sobre RF-01 y RF-02

## Resumen de ejecución

| Indicador | Valor |
|---|---|
| Framework | JUnit 5 (Jupiter) |
| Total de pruebas | **52** |
| Exitosas | **52** |
| Fallidas | **0** |
| Omitidas | 0 |
| Tiempo de ejecución | ~0,14 s |
| Comando | `./gradlew test` (Android Studio) · verificado también con `javac` + JUnit Console |

> La columna **Resultado observado** corresponde a la ejecución real de la suite.
> Todas las pruebas pasaron, por lo que la columna **Corrección** indica "No requiere".

---

## 1. Componente: `PasswordHasher` (seguridad — RF-02)

| Req. | Componente | Escenario | Resultado esperado | Resultado observado | Estado | Corrección |
|---|---|---|---|---|---|---|
| RF-02 | PasswordHasher | Hashear una contraseña | El hash difiere del texto plano y mide 64 hex | El hash no coincide con el texto plano | ✔ Aprobada | No requiere |
| RF-02 | PasswordHasher | Hashear dos veces la misma clave | Mismo hash (determinista) | Hashes idénticos | ✔ Aprobada | No requiere |
| RF-02 | PasswordHasher | Hashear claves distintas | Hashes distintos | Hashes distintos | ✔ Aprobada | No requiere |
| RF-02 | PasswordHasher | Verificar clave correcta | `true` | `true` | ✔ Aprobada | No requiere |
| RF-02 | PasswordHasher | Verificar clave incorrecta | `false` | `false` | ✔ Aprobada | No requiere |
| RF-02 | PasswordHasher | Hashear `null` | Lanza `IllegalArgumentException` | Excepción lanzada | ✔ Aprobada | No requiere |

## 2. Componente: `ProductoValidator` (validación — RF-01)

| Req. | Componente | Escenario | Resultado esperado | Resultado observado | Estado | Corrección |
|---|---|---|---|---|---|---|
| RF-01 | ProductoValidator | Producto válido | No lanza excepción | Sin excepción | ✔ Aprobada | No requiere |
| RF-01 | ProductoValidator | SKU vacío | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-01 | ProductoValidator | SKU con formato inválido | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-01 | ProductoValidator | Nombre menor a 3 caracteres | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-01 | ProductoValidator | Stock mínimo negativo | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-01 | ProductoValidator | Producto `null` | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |

## 3. Componente: `UbicacionValidator` (validación — RF-01)

| Req. | Componente | Escenario | Resultado esperado | Resultado observado | Estado | Corrección |
|---|---|---|---|---|---|---|
| RF-01 | UbicacionValidator | Ubicación válida | No lanza excepción | Sin excepción | ✔ Aprobada | No requiere |
| RF-01 | UbicacionValidator | Código vacío | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-01 | UbicacionValidator | Capacidad cero o negativa | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-01 | UbicacionValidator | Código con formato inválido | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |

## 4. Componente: `UsuarioValidator` (validación — RF-02)

| Req. | Componente | Escenario | Resultado esperado | Resultado observado | Estado | Corrección |
|---|---|---|---|---|---|---|
| RF-02 | UsuarioValidator | Usuario válido | No lanza excepción | Sin excepción | ✔ Aprobada | No requiere |
| RF-02 | UsuarioValidator | Username menor al mínimo | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-02 | UsuarioValidator | Username con espacios | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-02 | UsuarioValidator | Usuario sin rol | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-02 | UsuarioValidator | Contraseña menor al mínimo | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-02 | UsuarioValidator | Contraseña con largo suficiente | No lanza excepción | Sin excepción | ✔ Aprobada | No requiere |

## 5. Componente: `AutenticacionService` (acceso — RF-02)

| Req. | Componente | Escenario | Resultado esperado | Resultado observado | Estado | Corrección |
|---|---|---|---|---|---|---|
| RF-02 | AutenticacionService | Credenciales válidas | Devuelve el usuario con su rol | Usuario autenticado | ✔ Aprobada | No requiere |
| RF-02 | AutenticacionService | Contraseña incorrecta | `ServiceException` "Credenciales invalidas" | Excepción con ese mensaje | ✔ Aprobada | No requiere |
| RF-02 | AutenticacionService | Usuario inexistente | `ServiceException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-02 | AutenticacionService | Usuario deshabilitado | `ServiceException` "deshabilitado" | Excepción con ese mensaje | ✔ Aprobada | No requiere |
| RF-02 | AutenticacionService | Credenciales vacías | `ServiceException` | Excepción lanzada | ✔ Aprobada | No requiere |

## 6. Componente: `ProductoService` (negocio — RF-01)

| Req. | Componente | Escenario | Resultado esperado | Resultado observado | Estado | Corrección |
|---|---|---|---|---|---|---|
| RF-01 | ProductoService | Crear producto | Se asigna id y queda en el listado | Id asignado, 1 producto | ✔ Aprobada | No requiere |
| RF-01 | ProductoService | Normalización de SKU | SKU convertido a mayúsculas | `prod-010` → `PROD-010` | ✔ Aprobada | No requiere |
| RF-01 | ProductoService | SKU duplicado | `ServiceException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-01 | ProductoService | Datos inválidos al crear | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-01 | ProductoService | Actualizar producto | Cambios persistidos | Nombre actualizado | ✔ Aprobada | No requiere |
| RF-01 | ProductoService | Actualizar con SKU de otro | `ServiceException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-01 | ProductoService | Baja lógica | Sale del listado activo, queda inactivo | Listado vacío, `activo=false` | ✔ Aprobada | No requiere |
| RF-01 | ProductoService | Buscar por texto (nombre/SKU) | Devuelve coincidencias | 1 por "caja", 1 por "PALL" | ✔ Aprobada | No requiere |

## 7. Componente: `UbicacionService` (negocio — RF-01)

| Req. | Componente | Escenario | Resultado esperado | Resultado observado | Estado | Corrección |
|---|---|---|---|---|---|---|
| RF-01 | UbicacionService | Crear ubicación | Se asigna id y queda en el listado | Id asignado, 1 ubicación | ✔ Aprobada | No requiere |
| RF-01 | UbicacionService | Código duplicado | `ServiceException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-01 | UbicacionService | Normalización de código | Código a mayúsculas | `b-02` → `B-02` | ✔ Aprobada | No requiere |

## 8. Componente: `UsuarioService` (negocio — RF-02)

| Req. | Componente | Escenario | Resultado esperado | Resultado observado | Estado | Corrección |
|---|---|---|---|---|---|---|
| RF-02 | UsuarioService | Crear usuario | Contraseña guardada como hash (no texto plano) | Hash verificable, ≠ texto plano | ✔ Aprobada | No requiere |
| RF-02 | UsuarioService | Username duplicado | `ServiceException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-02 | UsuarioService | Contraseña muy corta | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-02 | UsuarioService | Usuario sin rol | `ValidationException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-02 | UsuarioService | Deshabilitar usuario | Sale del listado, queda inactivo | Listado vacío, `activo=false` | ✔ Aprobada | No requiere |

## 9. Componente: `InventarioService` (negocio crítico — RF-01)

| Req. | Componente | Escenario | Resultado esperado | Resultado observado | Estado | Corrección |
|---|---|---|---|---|---|---|
| RF-01 | InventarioService | Entrada de existencias | Aumenta el stock | 30 → stock 30 | ✔ Aprobada | No requiere |
| RF-01 | InventarioService | Entradas sucesivas | Acumulan stock | 30 + 20 = 50 | ✔ Aprobada | No requiere |
| RF-01 | InventarioService | Salida de existencias | Disminuye el stock | 30 − 10 = 20 | ✔ Aprobada | No requiere |
| RF-01 | InventarioService | Salida mayor al stock | `ServiceException` y stock sin cambios | Excepción; stock queda en 5 | ✔ Aprobada | No requiere |
| RF-01 | InventarioService | Cantidad ≤ 0 | `ServiceException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-01 | InventarioService | Traslado entre ubicaciones | Mueve stock, total se conserva | A:25 / B:15 / total 40 | ✔ Aprobada | No requiere |
| RF-01 | InventarioService | Traslado a la misma ubicación | `ServiceException` | Excepción lanzada | ✔ Aprobada | No requiere |
| RF-01 | InventarioService | Superar la capacidad | `ServiceException` "capacidad" | Excepción con ese mensaje | ✔ Aprobada | No requiere |
| RF-01 | InventarioService | Trazabilidad de operaciones | Cada operación registra un movimiento | 3 operaciones → 3 movimientos | ✔ Aprobada | No requiere |

---

## Procedimiento de verificación

**Opción A — Android Studio (recomendada para la entrega):**

```bash
./gradlew test
```

El informe HTML queda en `app/build/reports/tests/testDebugUnitTest/index.html`.

**Opción B — Verificación directa con JDK + JUnit Console** (sin Android SDK):

```bash
# 1) Compilar el dominio (sin la capa ui) y las pruebas
javac -d build/classes $(find app/src/main/java -name '*.java' ! -path '*/ui/*')
javac -cp build/classes:junit-standalone.jar -d build/test-classes $(find app/src/test/java -name '*.java')

# 2) Ejecutar
java -jar junit-standalone.jar execute -cp build/classes:build/test-classes --scan-classpath
```

Ambas vías ejercitan exactamente las mismas clases de prueba.
