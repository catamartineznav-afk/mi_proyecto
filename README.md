# LogiTrack — Sistema de Gestión de Inventario (Etapa 1)

Avance de solución informática para **LogiTrack Solutions**, desarrollado para la
asignatura **Integración de Competencias II (IGRV0165)** — Actividad 1.2:
*Integración de interfaz, datos y pruebas de software*.

Aplicación **Android (Java)** con **persistencia en MySQL** y **pruebas
unitarias (JUnit 5)**, que gestiona **productos**, **ubicaciones** y
**usuarios/accesos** con trazabilidad de movimientos de inventario.

> Entrega formativa (Hito 2 · Etapa 1). Cubre los requerimientos **RF-01**
> (productos y ubicaciones), **RF-02** (usuarios y accesos) y **RF-03**
> (pruebas unitarias) del caso general.

---

## 1. Funcionalidades (avance)

- **Inicio de sesión** con validación de credenciales y contraseña almacenada
  como *hash* (nunca en texto plano).
- **Control de acceso por rol**: Administrador, Encargado de inventario y
  Operador (el módulo de usuarios solo lo ve el administrador).
- **Gestión de productos**: alta, edición, baja lógica, búsqueda y unicidad de
  SKU.
- **Gestión de ubicaciones**: alta y listado con unicidad de código y capacidad.
- **Gestión de usuarios**: alta con asignación de rol y hash de contraseña.
- **Control de existencias y movimientos**: entradas, salidas (sin stock
  negativo), traslados, respeto de la capacidad y **trazabilidad** de cada
  operación.

## 2. Requisitos previos

- **Android Studio** (Koala o superior) con Android SDK 34.
- **JDK 17**.
- **MySQL 8.x** (solo para el modo de persistencia real).

## 3. Cómo ejecutar la aplicación

1. Abrir el proyecto en Android Studio (carpeta raíz del repositorio).
2. Dejar que Gradle sincronice (usa el *wrapper* incluido, Gradle 8.7).
3. Ejecutar en un emulador o dispositivo (API ≥ 24).

**Credenciales de prueba** (modo demostración en memoria):

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | Administrador |
| `encargado` | `bodega123` | Encargado de inventario |
| `operador` | `turno123` | Operador |

### Modo de persistencia
En [`app/.../ui/Contenedor.java`](app/src/main/java/cl/logitrack/inventario/ui/Contenedor.java):
- `USAR_MYSQL = false` → datos en memoria con datos de prueba (demostración sin
  servidor).
- `USAR_MYSQL = true` → persistencia real en MySQL. Ejecutar primero el script
  [`database/logitrack_schema.sql`](database/logitrack_schema.sql) y ajustar
  host/credenciales en `Contenedor.crearConexion()` (por defecto `10.0.2.2:3306`,
  el equipo anfitrión visto desde el emulador).

## 4. Cómo ejecutar las pruebas unitarias (RF-03)

```bash
./gradlew test
```

Informe HTML: `app/build/reports/tests/testDebugUnitTest/index.html`.
Resultado actual: **52 pruebas, 52 exitosas** (ver
[`docs/MATRIZ_PRUEBAS_UNITARIAS.md`](docs/MATRIZ_PRUEBAS_UNITARIAS.md)).

## 5. Estructura del proyecto

```
mi_proyecto/
├── app/
│   ├── src/main/java/cl/logitrack/inventario/
│   │   ├── model/        → entidades de dominio
│   │   ├── validation/   → validadores (reglas de formato)
│   │   ├── security/     → hash de contraseñas
│   │   ├── data/         → DAO (contratos), memoria/ y mysql/
│   │   ├── service/      → reglas de negocio
│   │   └── ui/           → Activities, adapters, sesión (Android)
│   ├── src/main/res/     → layouts, strings, tema, ícono
│   └── src/test/java/    → pruebas unitarias (JUnit 5)
├── database/
│   └── logitrack_schema.sql   → modelo normalizado + datos de prueba
├── docs/
│   ├── ARQUITECTURA.md
│   ├── MODELO_DATOS.md
│   ├── ESTANDARES_CODIGO.md
│   ├── MATRIZ_PRUEBAS_UNITARIAS.md
│   └── GUION_DEMOSTRACION.md
└── README.md
```

## 6. Correspondencia con la rúbrica (Hito 2 · Etapa 1)

| Evidencia solicitada | Dónde encontrarla |
|---|---|
| Interfaz con componente Android y funcionalidades | `app/src/main/java/.../ui/` + `app/src/main/res/layout/` |
| Persistencia en MySQL | `database/logitrack_schema.sql` + `data/mysql/` |
| Modelo de datos (diseño y normalización) | `docs/MODELO_DATOS.md` |
| Documentación de arquitectura, componentes y estándares | `docs/ARQUITECTURA.md`, `docs/ESTANDARES_CODIGO.md` |
| Pruebas unitarias (construcción y ejecución) | `app/src/test/java/` + `./gradlew test` |
| Matriz de pruebas unitarias | `docs/MATRIZ_PRUEBAS_UNITARIAS.md` |
| Guion de la demostración grabada | `docs/GUION_DEMOSTRACION.md` |

## 7. Notas académicas

- La conexión directa Android→MySQL vía JDBC se usa con fines académicos (la
  pauta pide persistencia en MySQL en entornos virtualizados). En un escenario
  productivo se recomendaría una capa API intermedia.
- Se emplean únicamente **datos y contraseñas de prueba**; no se versionan
  credenciales reales.
