# Carpeta `libs/`

Aquí debe colocarse el artefacto de la capa de negocio compartida:

```
logitrack-core-1.0.0.jar
```

Para generarlo desde el módulo `core/`:

```bash
cd ../../../core
mvn package
cp target/logitrack-core-1.0.0.jar ../android-app/app/libs/
```

Este `.jar` contiene los servicios, validaciones y repositorios ya probados
con JUnit (ver `docs/05_matriz_pruebas.md`), de modo que la aplicación Android
reutiliza exactamente la misma lógica verificada.
