# Documentación de Arquitectura — LogiTrack (Etapa 1)

**Asignatura:** Integración de Competencias II (IGRV0165)
**Caso:** LogiTrack Solutions — Modelo A
**Requerimientos:** RF-01 (productos/ubicaciones), RF-02 (usuarios/accesos), RF-03 (pruebas)

## 1. Visión general

Aplicación **Android (Java)** para la gestión de inventario de los centros de
distribución de LogiTrack Solutions. Integra **interfaz gráfica**, **persistencia
en MySQL** y **pruebas unitarias**, respondiendo a la necesidad del caso de
unificar la información (hoy dispersa en archivos independientes) y mejorar la
trazabilidad.

## 2. Arquitectura por capas

El proyecto sigue una arquitectura en capas con dependencias dirigidas hacia el
dominio. Cada capa solo conoce a la inferior a través de interfaces:

```
┌──────────────────────────────────────────────────────────────┐
│  UI (Android)  cl.logitrack.inventario.ui                      │
│  Activities, Adapters, SessionManager, Contenedor              │
└───────────────┬────────────────────────────────────────────────┘
                │ usa
┌───────────────▼────────────────────────────────────────────────┐
│  Servicios  cl.logitrack.inventario.service                     │
│  AutenticacionService, ProductoService, UbicacionService,       │
│  UsuarioService, InventarioService  (reglas de negocio)         │
└───────────────┬────────────────────────────────────────────────┘
                │ depende de interfaces
┌───────────────▼────────────────────────────────────────────────┐
│  Acceso a datos (DAO)  cl.logitrack.inventario.data             │
│  Interfaces: ProductoDao, UbicacionDao, UsuarioDao,             │
│  ExistenciaDao, MovimientoDao                                    │
│   ├── memoria/  (InMemory*  — pruebas y demostración)           │
│   └── mysql/    (MySql*     — persistencia JDBC real)           │
└───────────────┬────────────────────────────────────────────────┘
                │ opera sobre
┌───────────────▼────────────────────────────────────────────────┐
│  Modelo de dominio  cl.logitrack.inventario.model               │
│  Producto, Ubicacion, Usuario, Categoria, Existencia,           │
│  Movimiento, Rol, TipoMovimiento                                 │
│  + validation/  (validadores)   + security/ (PasswordHasher)    │
└──────────────────────────────────────────────────────────────┘
```

### Principio clave
La capa de **servicios** y las **pruebas** no dependen de Android ni de MySQL,
sino de las **interfaces DAO**. Esto permite:
- Ejecutar las pruebas unitarias en la JVM, sin emulador ni base de datos.
- Cambiar la implementación de persistencia (memoria ↔ MySQL) sin tocar la
  lógica de negocio ni la interfaz (patrón **DAO** + **Factory**, ver
  `data/Repositorios.java`).

## 3. Componentes principales

| Componente | Paquete | Responsabilidad |
|---|---|---|
| Modelos | `model` | Entidades del dominio (POJOs). |
| Validadores | `validation` | Reglas de formato/obligatoriedad (RF-01, RF-02). |
| Seguridad | `security` | Hash de contraseñas (`PasswordHasher`). |
| DAO (contratos) | `data` | Interfaces de persistencia. |
| DAO (memoria) | `data.memoria` | Implementación para pruebas/demostración. |
| DAO (MySQL) | `data.mysql` | Implementación JDBC con `PreparedStatement`. |
| Servicios | `service` | Reglas de negocio y coordinación. |
| UI | `ui` | Activities, adaptadores, sesión y contenedor de dependencias. |

### Servicios y reglas destacadas
- **AutenticacionService:** valida credenciales contra el hash y el estado
  `activo`; no distingue entre "usuario inexistente" y "clave incorrecta".
- **InventarioService:** impide stock negativo, respeta la capacidad de la
  ubicación y registra cada operación como `Movimiento` (trazabilidad).
- **ProductoService / UbicacionService:** normalizan y garantizan unicidad de
  SKU y código.
- **UsuarioService:** transforma la contraseña a hash antes de persistir.

## 4. Flujo de una operación (ejemplo: crear producto)

1. `ProductoFormActivity` captura los datos del formulario.
2. Invoca `ProductoService.crear(producto)` en un hilo en segundo plano
   (`ui.util.Ejecutor`), obligatorio para no bloquear la interfaz.
3. El servicio normaliza, valida (`ProductoValidator`) y verifica unicidad del
   SKU consultando el `ProductoDao`.
4. El DAO (memoria o MySQL) persiste el registro.
5. El resultado o el mensaje de error se entrega de vuelta al hilo de UI.

## 5. Tecnologías y versiones

| Elemento | Versión |
|---|---|
| Lenguaje | Java 17 |
| Android Gradle Plugin | 8.5.2 |
| Gradle | 8.7 (wrapper incluido) |
| compileSdk / targetSdk | 34 |
| minSdk | 24 |
| Base de datos | MySQL 8.x |
| Conector | mysql-connector-j 8.4.0 |
| Pruebas | JUnit 5 (Jupiter) 5.11.3 |
| UI | AndroidX AppCompat, Material 3, RecyclerView |

## 6. Configuración del origen de datos

En `ui/Contenedor.java`:
- `USAR_MYSQL = false` → repositorios en memoria con datos de prueba
  (`DatosDemo`). Útil para la demostración sin servidor.
- `USAR_MYSQL = true` → usa `ConexionMySql` (host `10.0.2.2` para el emulador
  apuntando al equipo anfitrión; ajustar credenciales al entorno virtualizado).

## 7. Seguridad aplicada

- Contraseñas almacenadas como **hash SHA-256** con sal de aplicación; nunca en
  texto plano.
- Todas las consultas JDBC usan **`PreparedStatement`** (previene inyección SQL).
- **Control de acceso por rol**: el módulo de usuarios solo es visible para el
  rol `ADMINISTRADOR`.
- Datos de prueba y credenciales de ejemplo; no se versionan credenciales reales
  (`.gitignore` excluye `local.properties` y `secrets.properties`).
