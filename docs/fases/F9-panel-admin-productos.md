# Fase F9 — Panel Administrador: Productos

| | |
|---|---|
| **Fase** | F9 |
| **Gate** | G9 |
| **Estado** | Cerrada (commit pendiente) |
| **Documento maestro** | `../../planificacion_desarrollo.md` |

## 1. Contexto

El administrador necesita gestionar el catálogo desde la interfaz. El backend ya expone los endpoints de productos e imágenes, pero el frontend solo consume el catálogo público.

Esta fase construye el dashboard de productos del panel administrador: listado, filtros por ID o nombre, creación, edición y eliminación. La imagen se ingresa como URL y se asocia mediante los endpoints existentes.

## 2. Decisiones

- **D28:** la imagen del producto se ingresa como URL; no se implementa subida de archivos.
- **D29:** los filtros se resuelven en el cliente para este MVP, sin paginación.
- **D18:** el usuario realiza el commit al cerrar la fase.
- **D20:** al finalizar la fase debe existir `docs/memoria/mm_devFase9.md`.
- **D23:** el gate verifica G8 y deja evidencia en `.gates/gate-9.ok`.
- El borrado de producto usa el endpoint existente, que desactiva el producto (soft delete).
- No se expone la edición de `activo` para evitar que un producto desaparezca del listado sin una acción explícita.

## 3. Cambios a aplicar

### Frontend

1. Extender `src/api/endpoints/productos.js`:
   - `crearProducto`;
   - `actualizarProducto`;
   - `eliminarProducto`;
   - `listarImagenesProducto`;
   - `agregarImagenProducto`;
   - `eliminarImagenProducto`.
2. Crear `src/views/admin/AdminProductos.jsx`:
   - tabla con ID, código, nombre, categoría, precio, stock y acciones;
   - filtros por ID y por nombre;
   - formulario de creación y edición con los campos de `ProductoRequest`;
   - selector de categoría desde `GET /categorias`;
   - campo de imagen por URL con vista previa;
   - eliminación con confirmación.
3. Al crear un producto:
   - crear primero el producto;
   - si se ingresó imagen, asociarla con `POST /productos/{id}/imagenes`.
4. Al editar un producto:
   - actualizar los datos;
   - si cambió la imagen, reemplazar la imagen de orden 0;
   - si se borró la URL, eliminar la imagen existente.
5. Agregar handlers MSW para productos e imágenes en los tests del panel.
6. Crear tests de listado, filtros, creación, edición, imagen y eliminación.
7. Agregar estilos mínimos de tabla y formulario si son necesarios.

### Documentación

1. Crear `docs/fases/F9-panel-admin-productos.md`.
2. Crear `docs/memoria/mm_devFase9.md`.
3. Actualizar `docs/fases/INDICE.md`, `docs/ARQUITECTURA.md`, `docs/ERS-v2.md` y `planificacion_desarrollo.md`.

### Gate

1. Crear `scripts/gate-9.sh` con prerrequisito G8, deuda, lint, tests de frontend, cobertura y build.
2. Agregar `gate-9` al `Makefile` y al bucle de `gate-all`.

## 4. Consecuencias

- El administrador puede gestionar el catálogo desde el panel.
- La imagen se resuelve por URL y no requiere almacenamiento nuevo.
- El listado solo muestra productos activos; un producto eliminado deja de aparecer.
- No se puede reactivar un producto desde la interfaz con el alcance actual.
- El backend sigue validando precios, stock, categoría y permisos.

## 5. Gate G9 — Evidencia

```bash
cd TiendaKatEye

scripts/gate-9.sh

cd KatEye-Front
npm run test:run -- AdminProductos
npm run test:coverage
npm run build
```

Resultado esperado:

- La tabla de productos muestra los datos del backend.
- Los filtros por ID y nombre funcionan.
- Crear, editar y eliminar productos funciona con MSW.
- La imagen por URL se guarda y se muestra en la vista previa.
- Un vendedor o cliente no accede a `/admin/productos`.
- Tests, cobertura y build en verde.
- `docs/memoria/mm_devFase9.md` existe y describe los archivos y acciones.
- Evidencia en `.gates/gate-9.ok`.

## 6. Registro de ejecución

- **Fecha:** 2026-11-30
- **Autor:** Benjamín López
- **Comandos ejecutados:** `scripts/gate-9.sh`; `npm run test:run -- AdminProductos`; `npm run test:coverage`; `npm run build`.
- **Resultado:** G9 OK. 28 archivos de test y 151 tests en verde; cobertura 90,57% líneas, 74,56% ramas, 84,66% funciones y 88,81% sentencias; OpenAPI válido y build OK. Evidencia en `.gates/gate-9.ok` (`2026-11-30T23:21:42Z`).
- **Desviaciones:** el backend ya tenía los endpoints; no se modificó. La imagen se reemplaza eliminando las imágenes existentes y agregando la nueva en orden 0. El borrado sigue siendo soft delete y no se puede reactivar desde la interfaz.
- **Memoria:** `docs/memoria/mm_devFase9.md`
- **Commit sugerido:** `feat: agrega gestión de productos al panel administrador`
- **Commit realizado:** pendiente (lo realiza el usuario)

## 7. Pendientes para la siguiente fase

- Implementar F10 (pagos y usuarios con soft delete).
- Mantener la imagen por URL y el borrado lógico sin agregar subida de archivos.
- Revisar que los endpoints de productos sigan siendo la fuente de verdad de precios, stock y permisos.
