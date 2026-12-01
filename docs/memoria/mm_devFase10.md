# Memoria de desarrollo — Fase 10

| | |
|---|---|
| **Fase** | F10 |
| **Gate** | G10 |
| **Estado** | Cerrada (commit pendiente) |
| **Documento de fase** | `../fases/F10-panel-admin-pagos-usuarios.md` |

## Objetivo de la fase

Construir los dashboards de pagos y usuarios del panel administrador. Pagos queda en modo lectura con filtro por fecha; usuarios permite revisar, buscar, filtrar, desactivar y cambiar el rol entre Cliente, Vendedor y Administrador. La fase agrega el listado de pagos con fecha, el soft delete y las guardas de roles en el backend, además de un vendedor de prueba.

## Archivos creados y modificados (en orden)

| # | Archivo | Acción | Qué hace |
|---|---|---|---|
| 1 | `KatEye-Back/.../db/migration/V9__pago_fecha.sql` | Creado | Agrega `transaccion_pago.fecha`, backfill desde el pedido e índice. |
| 2 | `KatEye-Back/.../pagos/pago/entity/TransaccionPago.java` | Modificado | Agrega `fecha`, la inicializa y expone el getter. |
| 3 | `KatEye-Back/.../pagos/pago/dto/PagoResponse.java` | Modificado | Expone `fecha` en la respuesta. |
| 4 | `KatEye-Back/.../pagos/pago/repository/PagoRepository.java` | Modificado | Agrega listado ordenado por fecha descendente. |
| 5 | `KatEye-Back/.../pagos/pago/service/PagoService.java` | Modificado | Agrega `listar()` y mapea `fecha`. |
| 6 | `KatEye-Back/.../pagos/pago/controller/PagoController.java` | Modificado | Agrega `GET /api/v1/pagos` para administradores. |
| 7 | `KatEye-Back/.../pagos/pago/service/PagoServiceListarTest.java` | Creado | Verifica listado, fecha y orden por fecha. |
| 8 | `KatEye-Back/.../usuarios/usuario/entity/Usuario.java` | Modificado | Agrega `desactivar()`. |
| 9 | `KatEye-Back/.../usuarios/usuario/repository/UsuarioRepository.java` | Modificado | Agrega `findByIdConRol` y conteo de administradores activos. |
| 10 | `KatEye-Back/.../usuarios/usuario/service/UsuarioService.java` | Modificado | Agrega soft delete y guardas de rol propio, autoeliminación y último admin. |
| 11 | `KatEye-Back/.../usuarios/usuario/controller/UsuarioController.java` | Modificado | Agrega `DELETE /api/v1/usuarios/{id}`. |
| 12 | `KatEye-Back/.../shared/security/JwtAuthFilter.java` | Modificado | Valida usuario activo y usa el rol actual de la base. |
| 13 | `KatEye-Back/.../usuarios/rol/controller/RolController.java` | Modificado | Documenta los tres roles disponibles. |
| 14 | `KatEye-Back/.../usuarios/usuario/service/UsuarioServiceTest.java` | Creado | Prueba guardas de rol y soft delete. |
| 15 | `KatEye-Back/.../shared/security/JwtAuthFilterTest.java` | Creado | Prueba rechazo de inactivos y rol actual desde la base. |
| 16 | `KatEye-Back/.../db/migration/V10__seed_vendedor.sql` | Creado | Crea `vendedor@kateye.cl` con contraseña `Vend123!`. |
| 17 | `docs/openapi.yaml` | Modificado | Agrega `GET /pagos`, `PagoResponse.fecha` y `DELETE /usuarios/{id}`. |
| 18 | `KatEye-Front/src/api/endpoints/pagos.js` | Modificado | Agrega `listarPagosAdmin()`. |
| 19 | `KatEye-Front/src/api/endpoints/usuarios.js` | Modificado | Agrega listar usuarios/roles, asignar rol y eliminar usuario. |
| 20 | `KatEye-Front/src/views/admin/AdminPagos.jsx` | Creado | Tabla de pagos solo lectura con filtro por fecha. |
| 21 | `KatEye-Front/src/views/admin/AdminUsuarios.jsx` | Creado | Tabla de usuarios con búsqueda, filtro, cambio de rol y desactivación. |
| 22 | `KatEye-Front/src/App.jsx` | Modificado | Conecta `/admin/pagos` y `/admin/usuarios`. |
| 23 | `KatEye-Front/src/test/mocks/handlers.js` | Modificado | Agrega handlers por defecto de pagos, usuarios y roles. |
| 24 | `KatEye-Front/src/test/AdminPagos.test.jsx` | Creado | Prueba listado, filtro, ausencia de escritura y error. |
| 25 | `KatEye-Front/src/test/AdminUsuarios.test.jsx` | Creado | Prueba listado, búsqueda, filtros, roles, guardas y soft delete. |
| 26 | `scripts/gate-10.sh` | Creado | Gate de F10 con backend, frontend, cobertura, OpenAPI, build y evidencia. |
| 27 | `Makefile` | Modificado | Activa `gate-10` y extiende `gate-all` hasta G10. |
| 28 | `scripts/validar-openapi.sh` | Modificado | Exige `/pagos`, `/roles`, `/usuarios` y `/usuarios/{id}/rol`. |
| 29 | `docs/fases/F10-panel-admin-pagos-usuarios.md` | Modificado | Registra el cierre, roles, seed y evidencia real de G10. |
| 30 | `docs/memoria/mm_devFase10.md` | Modificado | Esta memoria con archivos, acciones y evidencia. |
| 31 | `docs/fases/INDICE.md` | Modificado | Marca F10 como cerrada y actualiza `gate-all` hasta G10. |
| 32 | `docs/ARQUITECTURA.md` | Modificado | Versión 1.6 con pagos, usuarios, roles, migraciones V9/V10 y gate-10. |
| 33 | `docs/ERS-v2.md` | Modificado | Versión 2.4 con F7–F10 implementados. |
| 34 | `docs/api-integracion.md` | Modificado | Documenta pagos, usuarios, roles y matriz G10. |
| 35 | `docs/manual-usuario.md` | Modificado | Documenta pagos, usuarios, roles y credenciales del vendedor. |
| 36 | `docs/cobertura.md` | Regenerado | Cobertura real posterior a F10. |

## Acciones relevantes (en orden)

1. Se agregó la migración de fecha de pago y su backfill aproximado.
2. Se expuso `fecha` en la entidad, el DTO, el repositorio y el servicio de pagos.
3. Se agregó `GET /pagos` restringido a administradores.
4. Se agregó el soft delete de usuarios y las guardas de autoeliminación y último administrador.
5. Se reutilizó `PATCH /usuarios/{id}/rol` y se agregaron guardas de rol propio y último administrador.
6. Se actualizó `JwtAuthFilter` para consultar usuario activo y rol actual en cada petición autenticada.
7. Se agregó el seed `vendedor@kateye.cl / Vend123!`.
8. Se crearon los paneles de pagos y usuarios, con filtros y cambio de rol.
9. Se bloquearon en frontend las acciones sobre la cuenta propia, el último admin y usuarios inactivos.
10. Se agregaron tests de backend y frontend para pagos, roles, guardas y soft delete.
11. Se creó `gate-10.sh`, se activó en `Makefile` y se ejecutó con éxito.
12. Se actualizaron OpenAPI, documentación, manual, arquitectura, ERS y cobertura.

## Evidencia del gate

- Comando ejecutado: `scripts/gate-10.sh`.
- Resultado: **G10 OK**.
- Artefacto: `.gates/gate-10.ok` con fecha `2026-11-30T23:57:59Z`.
- Backend: 23 tests, 0 fallos, 1 omitido.
- Frontend: 30 archivos de test y 165 tests en verde.
- Cobertura: 91,25% líneas, 75,90% ramas, 85,95% funciones y 89,38% sentencias.
- OpenAPI: 65 paths, 82 operaciones y 53 esquemas válidos.
- Lint, Prettier, Checkstyle y `npm run build` en verde.

## Desviaciones y pendientes

- **Desviación:** `PATCH /usuarios/{id}/rol` ya existía; se reutilizó y se le agregaron guardas.
- **Desviación:** `AuthService.login` ya rechazaba usuarios inactivos; el cambio principal fue en `JwtAuthFilter` para usar el rol y estado actuales.
- **Desviación:** el seed usa la contraseña de prueba `Vend123!` y debe cambiarse en producción.
- **Pendiente:** cerrar Anexo 2 y Anexo 4 de la evaluación.
- **Commit:** pendiente; lo realiza el usuario.
