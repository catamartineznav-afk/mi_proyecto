# Manual de usuario — LogiTrack Solutions

Aplicación Android para gestionar productos, ubicaciones y accesos de los
centros de distribución.

## 1. Ingreso al sistema

1. Abrir la aplicación en el emulador.
2. En la pantalla **Ingresar**, escribir usuario y contraseña.
3. Pulsar **Ingresar**.

Usuarios de prueba:

| Usuario | Contraseña | Puede gestionar usuarios |
|---------|------------|--------------------------|
| `admin` | `Admin123` | Sí                       |
| `bodega`| `Bodega123`| No (solo inventario)     |

> Si las credenciales son incorrectas o el acceso está deshabilitado, aparece
> el mensaje *"Credenciales inválidas o acceso deshabilitado"*.

## 2. Menú principal

Tras el ingreso se muestran tres opciones:

- **Inventario (productos y ubicaciones)** → gestión de productos (RF-01).
- **Usuarios y accesos** → listado y gestión de usuarios (RF-02).
- **Cerrar sesión** → vuelve a la pantalla de ingreso.

## 3. Gestión de productos (RF-01)

### Consultar inventario
En **Inventario** se listan todos los productos con su SKU, nombre y stock.

### Registrar un producto
1. Pulsar **+ Nuevo producto**.
2. Completar:
   - **SKU**: identificador único (obligatorio).
   - **Nombre**: obligatorio.
   - **Descripción**: opcional.
   - **Stock**: número entero ≥ 0.
   - **ID de ubicación**: debe existir una ubicación con ese identificador.
3. Pulsar **Guardar**.

Mensajes posibles:

| Situación                         | Mensaje                                        |
|-----------------------------------|------------------------------------------------|
| Falta un campo obligatorio        | "El campo '…' es obligatorio."                 |
| SKU ya existente                  | "Ya existe un producto con el SKU '…'."        |
| Ubicación no existe               | "La ubicación indicada no existe."             |
| Stock negativo                    | "El campo 'stock' no puede ser negativo."      |
| Guardado correcto                 | "Producto guardado (id=…)"                     |

## 4. Gestión de usuarios y accesos (RF-02)

En **Usuarios y accesos** se listan los usuarios con su estado (activo/inactivo).

Operaciones disponibles para un administrador:

- **Crear usuario**: exige un nombre de usuario único, un rol y una contraseña
  de al menos 8 caracteres.
- **Deshabilitar acceso**: el usuario deja de poder ingresar, pero su registro
  se conserva (trazabilidad).
- **Cambiar rol**: ajusta los permisos del usuario.

> Si un usuario **sin** el permiso de gestión intenta estas acciones, el sistema
> responde *"Permisos insuficientes para gestionar usuarios."*

## 5. Cierre de sesión

Pulsar **Cerrar sesión** en el menú. La sesión se descarta y se vuelve a la
pantalla de ingreso.
