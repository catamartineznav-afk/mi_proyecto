# Estándares de código y documentación

## 1. Estándar de código (Java)

Se sigue la convención oficial de Java (Oracle Code Conventions), aplicada de
forma consistente en todo el proyecto:

| Elemento             | Convención                         | Ejemplo                     |
|----------------------|------------------------------------|-----------------------------|
| Paquetes             | minúsculas, dominio invertido      | `cl.logitrack.core.service` |
| Clases / interfaces  | `PascalCase`                       | `ProductoService`           |
| Métodos y variables  | `camelCase`                        | `registrarProducto`         |
| Constantes           | `MAYÚSCULAS_CON_GUION_BAJO`        | `PERMISO_GESTION_USUARIOS`  |
| Indentación          | 4 espacios, sin tabulaciones       | —                           |
| Llaves               | apertura en la misma línea         | `if (x) {`                  |
| Codificación         | UTF-8                              | —                           |

Reglas adicionales aplicadas:

- **Una responsabilidad por clase** (SRP): repositorios solo acceden a datos;
  los servicios contienen las reglas.
- **Sin "números mágicos"**: los largos máximos y mínimos se expresan como
  argumentos con nombre en `Validaciones`.
- **Manejo de recursos** con *try-with-resources* en todo acceso JDBC
  (`Connection`, `PreparedStatement`, `ResultSet`) para evitar fugas.
- **Consultas parametrizadas** (`PreparedStatement`) en el 100 % de los accesos
  → previene inyección SQL.

## 2. Estándar de documentación

### Documentación interna (en el código)

- **Javadoc** en cada clase pública y en los métodos de servicio, indicando
  propósito y, cuando aplica, las excepciones que lanza (`@throws`).
- Comentarios de línea solo donde aportan contexto (decisiones de diseño),
  nunca repitiendo lo que el código ya dice.
- Referencias cruzadas al requerimiento correspondiente (RF-01 / RF-02 / RF-03).

### Documentación externa (carpeta `docs/` y `README.md`)

| Documento                         | Contenido                              |
|-----------------------------------|----------------------------------------|
| `README.md`                       | Visión general, instalación y ejecución|
| `docs/01_modelo_datos.md`         | Modelo relacional normalizado + ER     |
| `docs/02_arquitectura.md`         | Arquitectura y decisiones de diseño    |
| `docs/03_estandares.md`           | Este documento                         |
| `docs/04_manual_usuario.md`       | Manual de uso de la aplicación         |
| `docs/05_matriz_pruebas.md`       | Matriz de pruebas unitarias            |
| `docs/06_trazabilidad_requerimientos.md` | RF ↔ código ↔ prueba            |

## 3. Estándar de base de datos

- Nombres de tablas y columnas en **minúsculas con guion bajo** (`snake_case`).
- Claves primarias siempre llamadas `id`.
- Claves foráneas con el patrón `<tabla>_id`.
- Restricciones nombradas (`fk_...`, `chk_...`) para facilitar el mantenimiento.

## 4. Estándar de control de versiones

- Rama de desarrollo dedicada.
- Mensajes de *commit* descriptivos en infinitivo (p. ej. "Agregar validación
  de stock negativo").
