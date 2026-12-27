# Estándares de Código — LogiTrack (Etapa 1)

**Asignatura:** Integración de Competencias II (IGRV0165)

Este documento declara los estándares aplicados al desarrollo, en línea con el
criterio de evaluación *"aplica estándares de documentación de procesos y
códigos establecidos y resguarda la calidad del código y la arquitectura"*.

## 1. Convenciones de nomenclatura (Java / Google Java Style)

| Elemento | Convención | Ejemplo |
|---|---|---|
| Paquetes | minúsculas, separadas por punto | `cl.logitrack.inventario.service` |
| Clases / Interfaces | `PascalCase` | `InventarioService`, `ProductoDao` |
| Métodos / variables | `camelCase` | `registrarEntrada`, `stockMinimo` |
| Constantes | `MAYUSCULAS_CON_GUION_BAJO` | `USAR_MYSQL`, `PATRON_SKU` |
| Enums (valores) | `MAYUSCULAS` | `ADMINISTRADOR`, `ENTRADA` |

## 2. Estructura de paquetes (separación por responsabilidad)

```
cl.logitrack.inventario
├── model        → entidades del dominio (POJOs)
├── validation   → validadores de reglas de formato
├── security     → utilidades de seguridad (hash)
├── data         → contratos DAO + factory (Repositorios)
│   ├── memoria  → implementaciones en memoria
│   └── mysql    → implementaciones JDBC
├── service      → reglas de negocio
└── ui           → capa Android (activities, adapters, util)
```

## 3. Documentación del código

- **Documentación interna:** todas las clases y métodos públicos llevan
  comentarios **Javadoc** en español, indicando propósito, parámetros,
  retornos, excepciones y el requerimiento (RF) que atienden.
- **Documentación externa:** este repositorio incluye `README.md` y la carpeta
  `docs/` (arquitectura, modelo de datos, matriz de pruebas, guion de
  demostración).

## 4. Buenas prácticas aplicadas

- **Programación contra interfaces:** la lógica depende de `*Dao`, no de
  implementaciones concretas (bajo acoplamiento, alta testeabilidad).
- **Validación centralizada:** las reglas viven en `validation/` y en los
  servicios, no dispersas en la interfaz.
- **Manejo de errores por capas:** `ValidationException` (datos),
  `ServiceException` (regla de negocio) y `DataAccessException` (persistencia).
- **Inmutabilidad defensiva:** los DAO en memoria devuelven copias para no
  exponer su estado interno.
- **Seguridad:** `PreparedStatement` en todo el acceso JDBC; contraseñas con
  hash; control de acceso por rol.
- **Concurrencia en Android:** las operaciones de datos se ejecutan fuera del
  hilo principal (`ui.util.Ejecutor`).
- **Codificación:** archivos en UTF-8; textos de interfaz externalizados en
  `res/values/strings.xml` (no "hardcodeados").

## 5. Estándares de la base de datos

- Nombres de tablas y columnas en `snake_case` y en singular (`producto`,
  `password_hash`).
- Claves foráneas con prefijo `fk_`, únicas con `uq_`, checks con `ck_`.
- Cotejamiento `utf8mb4_spanish_ci` para soporte correcto de acentos y ñ.

## 6. Control de versiones

- Rama de desarrollo dedicada; mensajes de commit descriptivos.
- `.gitignore` excluye artefactos de compilación (`build/`), configuración local
  (`local.properties`) y cualquier archivo de credenciales.
