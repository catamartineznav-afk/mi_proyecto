# Guion de la Demostración Grabada — LogiTrack (Etapa 1)

**Asignatura:** Integración de Competencias II (IGRV0165)
**Actividad 1.2** — la pauta solicita *"grabar una demostración del avance que
permita reconocer la lógica de las funcionalidades, persistencia y resultados de
pruebas"*. Duración sugerida: **5 a 8 minutos**.

> Consejo: graba con el emulador de Android Studio abierto y muestra también el
> código y la base de datos cuando se indique. Habla en primera persona
> explicando *qué* haces y *por qué*.

## Bloque 0 — Presentación (30 s)
- Nombre, asignatura y caso ("LogiTrack Solutions", Etapa 1, RF-01 a RF-03).
- Enuncia qué mostrarás: interfaz, persistencia y pruebas.

## Bloque 1 — Arquitectura (1 min)
- Abre el proyecto en Android Studio y muestra la estructura de paquetes
  (`model`, `validation`, `security`, `data`, `service`, `ui`).
- Explica en una frase la idea: *la lógica y las pruebas no dependen de Android
  ni de MySQL, sino de interfaces DAO*.

## Bloque 2 — Interfaz y funcionalidades (2 min) · RF-01 / RF-02
1. Ejecuta la app en el emulador. Aparece el **login**.
2. Ingresa con `admin` / `admin123`. Comenta que la contraseña viaja a
   `AutenticacionService` y se compara contra el **hash**.
3. En el menú, entra a **Productos**:
   - Muestra el listado (datos de prueba).
   - Crea un producto nuevo (ej. SKU `PROD-010`, "Pallet madera"). Muestra que
     aparece en la lista.
   - Intenta crear otro con el **mismo SKU** → aparece el mensaje de error
     (regla de unicidad).
4. Entra a **Ubicaciones** y agrega una (ej. `C-03-01`, capacidad 100).
5. Cierra sesión e ingresa como `operador` / `turno123`: muestra que el botón
   **Usuarios** **no** aparece (control de acceso por rol, RF-02).

## Bloque 3 — Persistencia (1 a 2 min) · RF-01
- **Opción A (MySQL real):** con `Contenedor.USAR_MYSQL = true`, muestra en el
  gestor de base de datos (MySQL Workbench / DBeaver) las tablas y cómo, tras
  crear un producto en la app, aparece la fila en la tabla `producto`.
- **Opción B (demostración en memoria):** explica el modelo de datos con
  `database/logitrack_schema.sql` abierto, señalando la normalización
  (categoría, existencia como relación N:M, movimientos para trazabilidad).
- En ambos casos, muestra el script SQL y el diagrama del `docs/MODELO_DATOS.md`.

## Bloque 4 — Pruebas unitarias (1 a 2 min) · RF-03
1. Abre la carpeta `app/src/test/java` y muestra las clases de prueba.
2. Ejecuta `./gradlew test` (o clic derecho → *Run tests*).
3. Muestra el resultado: **52 pruebas, 52 exitosas**.
4. Abre 1 o 2 pruebas representativas y explícalas, por ejemplo:
   - `InventarioServiceTest` → "no permite dejar el stock negativo".
   - `UsuarioServiceTest` → "la contraseña se guarda como hash, no en texto
     plano".
5. Relaciona lo mostrado con la **matriz** de `docs/MATRIZ_PRUEBAS_UNITARIAS.md`.

## Bloque 5 — Cierre (30 s)
- Resume qué quedó cubierto (RF-01, RF-02, RF-03) y qué ajustarías para la
  actividad 1.3.
- Agradece y finaliza.

## Checklist antes de grabar
- [ ] Emulador funcionando y app instalada.
- [ ] Datos de prueba cargados (modo memoria) **o** MySQL con el script aplicado.
- [ ] Pruebas en verde (`./gradlew test`).
- [ ] Documentos abiertos para mostrar (modelo de datos y matriz).
- [ ] Audio claro; no muestres contraseñas reales (usa solo las de prueba).
