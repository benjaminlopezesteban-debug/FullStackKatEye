# Fase F8 — Panel Vendedor: Pedidos

| | |
|---|---|
| **Fase** | F8 |
| **Gate** | G8 |
| **Estado** | Cerrada (commit pendiente) |
| **Documento maestro** | `../../planificacion_desarrollo.md` |

## 1. Contexto

El vendedor necesita consultar los pedidos de la tienda sin acceder al panel de administración. La API ya expone `GET /api/v1/pedidos` para roles `ADMINISTRADOR` y `VENDEDOR`, pero el DTO actual no devuelve la fecha de creación: solo `expiraEn`. Sin ese dato no se puede ordenar ni filtrar por fecha real.

Esta fase agrega `creadoEn` al pedido y construye el dashboard tabular de pedidos del vendedor con filtros por número, fecha, usuario y correo.

## 2. Decisiones

- **D27:** los pedidos exponen `creadoEn` y se ordenan por esa fecha descendente.
- **D29:** los filtros del panel se resuelven en el cliente para este MVP, sin paginación.
- **D18:** el usuario realiza el commit al cerrar la fase.
- **D20:** al finalizar la fase debe existir `docs/memoria/mm_devFase8.md`.
- **D23:** el gate verifica G7 y deja evidencia en `.gates/gate-8.ok`.

## 3. Cambios a aplicar

### Backend

1. Crear la migración `V8__pedido_creado_en.sql`:
   - agregar `creado_en DATETIME(6)` nullable a `pedido`;
   - completar pedidos existentes desde el primer registro de `historial_estado_pedido` (o `expira_en` como respaldo);
   - dejar la columna como `NOT NULL` y agregar índice por `creado_en`.
2. Agregar `creadoEn` a la entidad `Pedido`, con getter y valor inicial en el constructor.
3. Agregar `creadoEn` a `PedidoResponse`.
4. Actualizar `PedidoRepository` y `PedidoService` para ordenar por `creadoEn DESC`.
5. Agregar pruebas de respuesta y orden del listado.
6. Regenerar `docs/openapi.yaml` y actualizar `docs/api-integracion.md`.

### Frontend

1. Crear `src/api/endpoints/pedidos.js` con `listarPedidos()`.
2. Crear `src/views/vendedor/PedidosVendedor.jsx`:
   - tabla con número, fecha, cliente, correo, estado y total;
   - orden descendente por fecha;
   - filtros por número, fecha, usuario y correo;
   - estados de carga, error y vacío.
3. Agregar handlers MSW para `GET /pedidos`.
4. Crear tests de renderizado, orden y filtros.
5. Agregar estilos mínimos de tabla si son necesarios.

### Documentación

1. Crear `docs/fases/F8-panel-vendedor.md`.
2. Crear `docs/memoria/mm_devFase8.md`.
3. Actualizar `docs/fases/INDICE.md`, `docs/ARQUITECTURA.md`, `docs/ERS-v2.md`, `docs/api-integracion.md` y `planificacion_desarrollo.md`.

### Gate

1. Crear `scripts/gate-8.sh` con prerrequisito G7, deuda, lint, tests de backend y frontend, cobertura, build y validación de OpenAPI.
2. Agregar `gate-8` al `Makefile` y al bucle de `gate-all`.

## 4. Consecuencias

- El vendedor puede consultar todos los pedidos desde su panel.
- La fecha de creación queda disponible para ordenar y filtrar.
- Los pedidos existentes se completan desde su historial; si un pedido no tiene historial, se usa `expira_en` y, como último respaldo, la fecha de migración.
- El listado no se pagina; se filtran los datos en el cliente.
- El backend sigue siendo la fuente de verdad de los pedidos y permisos.

## 5. Gate G8 — Evidencia

```bash
cd TiendaKatEye

scripts/gate-8.sh

mvn -q test -f KatEye-Back/katEye/pom.xml

cd KatEye-Front
npm run test:run -- PedidosVendedor
npm run test:coverage
npm run build
```

Resultado esperado:

- `PedidoResponse` incluye `creadoEn` y el listado se ordena por fecha descendente.
- El vendedor ve la tabla de pedidos y puede filtrar por número, fecha, usuario y correo.
- Un cliente no accede a `/vendedor/pedidos`.
- Tests de backend y frontend en verde.
- `docs/openapi.yaml` válido y actualizado; `docs/api-integracion.md` actualizado.
- `docs/memoria/mm_devFase8.md` existe y describe los archivos y acciones.
- Evidencia en `.gates/gate-8.ok`.

## 6. Registro de ejecución

- **Fecha:** 2026-11-30
- **Autor:** Benjamín López
- **Comandos ejecutados:** `scripts/gate-8.sh`; `mvn -q test -f KatEye-Back/katEye/pom.xml`; `npm run test:run -- PedidosVendedor`; `npm run test:coverage`; `npm run build`.
- **Resultado:** G8 OK. Backend en verde con 14 tests (1 omitido); frontend con 27 archivos y 144 tests; cobertura 90,24% líneas, 74,00% ramas, 83,27% funciones y 87,99% sentencias; OpenAPI válido y build OK. Evidencia en `.gates/gate-8.ok` (`2026-11-30T23:18:53Z`).
- **Desviaciones:** la migración usa `NOT NULL` sin valor por defecto después del backfill; no se agregó paginación ni filtros en servidor.
- **Memoria:** `docs/memoria/mm_devFase8.md`
- **Commit sugerido:** `feat: agrega panel de pedidos para vendedor`
- **Commit realizado:** pendiente (lo realiza el usuario)

## 7. Pendientes para la siguiente fase

- Implementar F9 (gestión de productos desde el panel administrador).
- Implementar F10 (pagos y usuarios con soft delete).
- Mantener `GET /pedidos` y `PedidoResponse.creadoEn` como contrato del panel vendedor.
- Confirmar que el vendedor no ve apartados de administración.
