# LogiTrack Solutions — Etapa 1

Solución informática para centralizar **productos, ubicaciones y accesos de
usuarios** de los centros de distribución de LogiTrack Solutions.

> Asignatura: **Integración de Competencias II** · Evaluación sumativa 1.3
> (Hito 2, Etapa 1 — especialidad). Entrega individual.

---

## 1. ¿Qué resuelve?

| Req.  | Nombre                               | Estado |
|-------|--------------------------------------|--------|
| RF-01 | Registro y consulta de productos / ubicaciones | ✅ Implementado y probado |
| RF-02 | Gestión de usuarios y accesos        | ✅ Implementado y probado |
| RF-03 | Pruebas unitarias de la solución     | ✅ 18 pruebas, 100 % en verde |

La solución está pensada como **aplicación Android** (captura de datos en
emulador) con **persistencia en MySQL**, y una **capa de lógica de negocio
reutilizable** (`logitrack-core`) que concentra las reglas y validaciones.

## 2. Estructura del repositorio

```
mi_proyecto/
├── README.md                     ← este archivo (documentación externa)
├── db/
│   ├── schema_mysql.sql          ← modelo de datos normalizado (MySQL)
│   ├── seed_mysql.sql            ← datos de prueba (sin credenciales reales)
│   └── consultas.sql             ← consultas pertinentes del caso
├── core/                         ← módulo Java: dominio, servicios, JDBC
│   ├── pom.xml
│   └── src/
│       ├── main/java/cl/logitrack/core/...
│       └── test/java/cl/logitrack/core/...   ← pruebas unitarias (JUnit 5)
├── android-app/                  ← aplicación Android (UI / emulador)
│   └── app/src/main/...          ← Activities + layouts + manifest
└── docs/
    ├── 01_modelo_datos.md
    ├── 02_arquitectura.md
    ├── 03_estandares.md
    ├── 04_manual_usuario.md
    ├── 05_matriz_pruebas.md
    └── 06_trazabilidad_requerimientos.md
```

## 3. Decisión de arquitectura clave

Android no permite acceder a MySQL en el hilo principal y un emulador no está
disponible en todo entorno de corrección. Por eso la **lógica de negocio vive
en `logitrack-core`**, un módulo Java puro **independiente de Android**:

- En **producción**, la app Android reutiliza ese módulo para hablar con **MySQL**.
- En **pruebas**, el mismo código corre contra **H2 en modo de compatibilidad
  MySQL**, cargando el mismo modelo de datos. Así las pruebas unitarias son
  **reproducibles sin instalar MySQL ni levantar el emulador**.

Detalle completo en [`docs/02_arquitectura.md`](docs/02_arquitectura.md).

## 4. Cómo ejecutar las pruebas unitarias (RF-03)

Requisitos: **JDK 17+** y **Maven**.

```bash
cd core
mvn test
```

Resultado esperado:

```
Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

La matriz de pruebas (esperado vs. observado) está en
[`docs/05_matriz_pruebas.md`](docs/05_matriz_pruebas.md).

## 5. Cómo desplegar la base de datos (MySQL)

```bash
mysql -u root -p < db/schema_mysql.sql
mysql -u root -p logitrack < db/seed_mysql.sql
```

Usuarios de prueba (contraseñas **de prueba**, nunca reales):

| Usuario | Contraseña | Rol                   |
|---------|------------|-----------------------|
| `admin` | `Admin123` | ADMINISTRADOR         |
| `bodega`| `Bodega123`| ENCARGADO_INVENTARIO  |

> Nota: en `seed_mysql.sql` las contraseñas se guardan como hash SHA-256. Para
> que coincidan exactamente con `Admin123`/`Bodega123`, recálcalas con la clase
> `PasswordHasher` o crea los usuarios desde la app; los valores del seed son
> ilustrativos del formato (hash hexadecimal de 64 caracteres).

## 6. Cómo abrir la app Android

1. Abrir la carpeta `android-app/` en **Android Studio**.
2. Generar el `.jar` del core (`cd core && mvn package`) y copiarlo en
   `android-app/app/libs/logitrack-core-1.0.0.jar`.
3. Ajustar la URL de MySQL en `ConexionLogiTrack.java` (desde el emulador, el
   host es `10.0.2.2`).
4. Ejecutar en un **emulador Android** (AVD).

El manual de uso paso a paso está en
[`docs/04_manual_usuario.md`](docs/04_manual_usuario.md).

---

Autora: **Catalina Martínez Navarro** · Estudiante de Ingeniería en Informática.
