# Memoria de desarrollo — Fase 8

| | |
|---|---|
| **Fase** | F8 |
| **Gate** | G8 |
| **Estado** | Cerrada (commit pendiente) |
| **Documento de fase** | `../fases/F8-panel-vendedor.md` |

## Objetivo de la fase

Construir el panel de pedidos del vendedor y agregar la fecha de creación del pedido en la API para permitir orden y filtros por fecha. El panel muestra una tabla con número, fecha, usuario, cliente, correo, estado y total.

## Archivos creados y modificados (en orden)

| # | Archivo | Acción | Qué hace |
|---|---|---|---|
| 1 | `KatEye-Back/.../db/migration/V8__pedido_creado_en.sql` | Creado | Agrega `pedido.creado_en`, lo completa desde el historial y crea el índice por fecha. |
| 2 | `KatEye-Back/.../pedido/entity/Pedido.java` | Modificado | Agrega `creadoEn`, lo inicializa en el constructor y expone el getter. |
| 3 | `KatEye-Back/.../pedido/dto/PedidoResponse.java` | Modificado | Expone `creadoEn` en la respuesta de pedidos. |
| 4 | `KatEye-Back/.../pedido/repository/PedidoRepository.java` | Modificado | Ordena por `creadoEn DESC` e `id DESC` para listado general y por usuario. |
| 5 | `KatEye-Back/.../pedido/service/PedidoService.java` | Modificado | Usa el nuevo orden y mapea `creadoEn` en `PedidoResponse`. |
| 6 | `KatEye-Back/.../pedido/entity/PedidoTest.java` | Creado | Verifica que el constructor registre `creadoEn` y el estado inicial. |
| 7 | `KatEye-Back/.../pedido/service/PedidoServiceListarTest.java` | Creado | Verifica el listado, el orden por fecha y la exposición de `creadoEn`. |
| 8 | `docs/openapi.yaml` | Modificado | Agrega `creadoEn` al esquema `PedidoResponse`. |
| 9 | `KatEye-Front/src/api/endpoints/pedidos.js` | Creado | Expone `listarPedidos()` contra `GET /pedidos`. |
| 10 | `KatEye-Front/src/views/vendedor/PedidosVendedor.jsx` | Creado | Tabla de pedidos con filtros por número, fecha, usuario y correo. |
| 11 | `KatEye-Front/src/App.jsx` | Modificado | Reemplaza el placeholder de pedidos por `PedidosVendedor`. |
| 12 | `KatEye-Front/src/index.css` | Modificado | Estilos de filtros y tabla del panel. |
| 13 | `KatEye-Front/src/test/mocks/handlers.js` | Modificado | Agrega el handler MSW de `GET /pedidos`. |
| 14 | `KatEye-Front/src/test/PedidosVendedor.test.jsx` | Creado | Prueba listado, filtros, limpieza, estado vacío, error y `fechaLocal`. |
| 15 | `scripts/gate-8.sh` | Creado | Gate de F8: deuda, lint, tests backend/frontend, cobertura, OpenAPI, build y evidencia. |
| 16 | `Makefile` | Modificado | Activa `gate-8` y extiende `gate-all` hasta G8. |
| 17 | `docs/fases/F8-panel-vendedor.md` | Modificado | Registra el cierre y la evidencia real de G8. |
| 18 | `docs/memoria/mm_devFase8.md` | Modificado | Esta memoria con archivos, acciones y evidencia. |
| 19 | `docs/fases/INDICE.md` | Modificado | Marca F8 como cerrada y actualiza el bucle de gates. |
| 20 | `docs/ARQUITECTURA.md` | Modificado | Versión 1.4 con migración V8, panel de pedidos y pruebas; F9 y F10 la actualizan a 1.5 y 1.6. |
| 21 | `docs/ERS-v2.md` | Modificado | Versión 2.2 con F7 y F8 implementados. |
| 22 | `docs/api-integracion.md` | Modificado | Agrega `GET /pedidos`, `creadoEn` y la cobertura de G8. |
| 23 | `docs/manual-usuario.md` | Modificado | Registra el panel de pedidos como implementado. |
| 24 | `docs/cobertura.md` | Regenerado | Cobertura real posterior a F8. |
| 25 | `scripts/validar-openapi.sh` | Modificado | Exige `GET /pedidos` en el contrato OpenAPI. |

## Acciones relevantes (en orden)

1. Se creó la migración `V8` con backfill desde el primer estado del historial y respaldo en `expira_en`.
2. Se agregó `creadoEn` a la entidad, al DTO y al mapeo del servicio.
3. Se cambió el orden de los listados a fecha descendente y se agregó el desempate por ID.
4. Se agregaron pruebas unitarias de entidad, listado y mapeo de `creadoEn`.
5. Se creó el endpoint frontend `listarPedidos()` y el panel `PedidosVendedor`.
6. Se implementaron filtros combinables por número, fecha, usuario y correo.
7. Se agregaron estados de carga, error y vacío, y estilos de tabla/filtros.
8. Se agregaron handlers MSW y 11 pruebas del panel.
9. Se actualizaron OpenAPI y la documentación de integración.
10. Se creó `gate-8.sh`, se activó en `Makefile` y se ejecutó con éxito.
11. Se actualizaron los documentos de fase, índice, arquitectura, ERS, manual y cobertura.

## Evidencia del gate

- Comando ejecutado: `scripts/gate-8.sh`.
- Resultado: **G8 OK**.
- Artefacto: `.gates/gate-8.ok` con fecha `2026-11-30T23:18:53Z`.
- Backend: 14 tests, 0 fallos, 1 omitido.
- Frontend: 27 archivos de test y 144 tests en verde.
- Cobertura: 90,24% líneas, 74,00% ramas, 83,27% funciones y 87,99% sentencias.
- OpenAPI: 64 paths, 80 operaciones y 53 esquemas válidos.
- Lint, Prettier, Checkstyle y `npm run build` en verde.

## Desviaciones y pendientes

- **Desviación:** la migración deja `creado_en` como `NOT NULL` sin valor por defecto después del backfill; los pedidos nuevos lo reciben desde el constructor.
- **Desviación:** no se agregó paginación ni filtros de servidor; se mantiene la decisión D29 de filtrado en cliente.
- **Pendiente:** implementar F9 (productos del panel administrador).
- **Pendiente:** implementar F10 (pagos y usuarios con soft delete).
- **Commit:** pendiente; lo realiza el usuario.
