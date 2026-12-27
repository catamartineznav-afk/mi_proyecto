# Trazabilidad de requerimientos

Relaciona cada requerimiento funcional del caso con el código que lo implementa
y las pruebas que lo verifican. Fuente de los RF:
`Caso de Estudio – Etapa 1: "LogiTrack Solutions"`.

## RF-01 · Registro y consulta de productos

| Aspecto del requerimiento                     | Implementación                                   | Prueba(s)        |
|-----------------------------------------------|--------------------------------------------------|------------------|
| Registrar producto y ubicación                | `ProductoService.registrar`                      | PU-01, PU-06     |
| Consultar sin cambios                         | `ProductoService.consultarPorSku` / `listar`     | PU-01, PU-08, PU-09 |
| Actualizar datos o ubicación (flujo alterno)  | `ProductoService.actualizar`                     | PU-07            |
| Excepción: campos incompletos                 | `Validaciones.requiereTexto` → `ValidationException` | PU-04        |
| Excepción: identificador duplicado            | chequeo de SKU → `DuplicadoException`            | PU-02            |
| Excepción: ubicación inexistente              | `UbicacionRepository.existe` → `NoEncontradoException` | PU-03      |
| Persistencia relacional                       | `ProductoRepository` (JDBC) + `db/schema_mysql.sql` | PU-01, PU-07  |

## RF-02 · Gestión de usuarios y accesos

| Aspecto del requerimiento                     | Implementación                                   | Prueba(s)        |
|-----------------------------------------------|--------------------------------------------------|------------------|
| Registrar/actualizar usuario                  | `UsuarioService.registrar` / `cambiarRol`        | PU-10, PU-18     |
| Autenticación con permisos de administración  | `UsuarioService.autenticar` + chequeo de permiso | PU-15, PU-16     |
| Validar datos y permisos                      | `Validaciones` + `exigirGestionUsuarios`         | PU-13, PU-14     |
| Flujo alterno: deshabilitar sin perder traza  | `UsuarioService.deshabilitar` (`activo=false`)   | PU-17            |
| Excepción: usuario duplicado                  | chequeo de username → `DuplicadoException`       | PU-12            |
| Excepción: datos inválidos                    | `ValidationException`                            | PU-13, PU-14     |
| Excepción: permisos insuficientes             | `AccesoDenegadoException`                         | PU-11            |
| Persistencia en base de datos                 | `UsuarioRepository` (JDBC) + tablas `usuario`, `rol`, `permiso`, `rol_permiso` | PU-10, PU-17 |

## RF-03 · Pruebas unitarias de la solución

| Aspecto del requerimiento                     | Implementación                                   |
|-----------------------------------------------|--------------------------------------------------|
| Identificar funciones críticas                | Servicios de RF-01 y RF-02                        |
| Definir casos y resultados esperados          | `ProductoServiceTest`, `UsuarioServiceTest`       |
| Ejecutar pruebas                              | `mvn test` (JUnit 5 + H2)                          |
| Registrar resultados reales                   | `docs/05_matriz_pruebas.md`                        |
| Casos válidos, inválidos y de límite          | Ver sección 3 de la matriz de pruebas             |
| Corregir y volver a ejecutar                  | Ver sección 4 de la matriz de pruebas             |

## Correspondencia con la Rúbrica (Hito 2, Etapa 1)

| Criterio de la pauta                                             | Evidencia en el proyecto |
|------------------------------------------------------------------|--------------------------|
| **Condiciones del proceso**: programa el prototipo según requerimientos y estándares; identifica errores y realiza pruebas rigurosas | `core/` + `android-app/` + 18 pruebas unitarias; `docs/05_matriz_pruebas.md` |
| **Desempeño/acciones**: software con componentes gráficos; documentación interna y externa; pruebas unitarias | Activities y layouts Android; Javadoc + `docs/`; `ProductoServiceTest`/`UsuarioServiceTest` |
| **Cumplimiento de estándares**: lógica del software, necesidades de clientes internos/externos, estándares de código y documentación, calidad de código y arquitectura | `docs/02_arquitectura.md`, `docs/03_estandares.md`, `db/consultas.sql` (necesidades de negocio) |
