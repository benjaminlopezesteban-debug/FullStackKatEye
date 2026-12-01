# Fase F10 — Panel Administrador: Pagos, Usuarios y Roles

| | |
|---|---|
| **Fase** | F10 |
| **Gate** | G10 |
| **Estado** | Cerrada (commit pendiente) |
| **Documento maestro** | `../../planificacion_desarrollo.md` |

## 1. Contexto

El administrador necesita revisar los pagos realizados y gestionar usuarios. La API no ofrecía un listado general de pagos ni un endpoint para desactivar usuarios, y `PagoResponse` no incluía fecha. Tampoco existía en el panel una forma de promover usuarios registrados a vendedores o administradores.

Esta fase agrega el soporte de backend y construye los dashboards de pagos y usuarios. Pagos queda estrictamente en modo lectura. Usuarios permite revisar, buscar, filtrar, desactivar y cambiar el rol mediante un desplegable. Además se agrega un vendedor de prueba para validar el panel de pedidos.

## 2. Decisiones

- **D26:** eliminar un usuario significa desactivarlo (`activo=false`), no borrar la fila.
- **D27:** los pagos exponen `fecha` y se consultan con `GET /api/v1/pagos`.
- **D29:** los filtros se resuelven en el cliente para este MVP, sin paginación.
- **D18:** el usuario realiza el commit al cerrar la fase.
- **D20:** al finalizar la fase debe existir `docs/memoria/mm_devFase10.md`.
- **D23:** el gate verifica G9 y deja evidencia en `.gates/gate-10.ok`.
- El administrador no puede crear usuarios ni crear, modificar o eliminar pagos.
- El desplegable de roles muestra los tres roles: `Cliente`, `Vendedor` y `Administrador`.
- El administrador no puede cambiar su propio rol ni desactivar su propia cuenta.
- Se impide desactivar o quitar el rol al último administrador activo.
- El token JWT se valida contra el usuario y el rol actuales de la base; un usuario inactivo no puede reutilizar su token.

## 3. Cambios aplicados

### Backend — Pagos

1. Migración `V9__pago_fecha.sql`:
   - agregar `fecha DATETIME(6)` a `transaccion_pago`;
   - completar pagos existentes desde `pedido.creado_en` como aproximación;
   - dejar `fecha` como `NOT NULL` y agregar índice por fecha.
2. Agregar `fecha` a `TransaccionPago` y `PagoResponse`.
3. Agregar `findAllByOrderByFechaDescIdDesc()` a `PagoRepository`.
4. Agregar `PagoService.listar()`.
5. Agregar `GET /api/v1/pagos` en `PagoController`, solo para `ADMINISTRADOR`.
6. Agregar prueba de listado, fecha y orden.

### Backend — Usuarios y roles

1. Agregar `desactivar()` a `Usuario`.
2. Agregar `UsuarioService.eliminar(id)` con guardas de autoeliminación y último administrador activo.
3. Agregar `DELETE /api/v1/usuarios/{id}` en `UsuarioController`, solo para `ADMINISTRADOR`.
4. Extender `UsuarioService.asignarRol(id, rolId)`:
   - impedir el cambio del propio rol;
   - impedir quitar el rol al último administrador activo;
   - mantener el endpoint existente `PATCH /usuarios/{id}/rol`.
5. Actualizar `JwtAuthFilter` para:
   - cargar el usuario y su rol desde la base;
   - rechazar usuarios inactivos;
   - usar el rol actual, no solo el rol del token.
6. Agregar consultas `findByIdConRol` y `contarActivosPorRol` al repositorio.
7. Agregar pruebas de rol, soft delete, autoeliminación, último administrador y token inválido.
8. Actualizar la descripción de `GET /roles` para reflejar los tres roles disponibles.

### Seed de vendedor

1. Migración `V10__seed_vendedor.sql`:
   - usuario `vendedor@kateye.cl`;
   - contraseña de prueba `Vend123!`;
   - rol `Vendedor`, región `13` y comuna `13101`;
   - `INSERT IGNORE` para mantener la migración idempotente.

### Frontend

1. Extender `src/api/endpoints/pagos.js` con `listarPagosAdmin()`.
2. Extender `src/api/endpoints/usuarios.js` con `listarUsuarios()`, `listarRoles()`, `asignarRolUsuario(id, rolId)` y `eliminarUsuario(id)`.
3. Crear `src/views/admin/AdminPagos.jsx`:
   - tabla solo lectura con ID, pedido, fecha, monto, estado, código y referencia;
   - filtro por fecha;
   - sin acciones de creación, edición o eliminación.
4. Crear `src/views/admin/AdminUsuarios.jsx`:
   - tabla con ID, nombre, correo, rol y estado;
   - búsqueda por ID, nombre o correo;
   - filtro por rol;
   - desplegable de rol por usuario con los tres roles;
   - cambio de rol mediante `PATCH /usuarios/{id}/rol`;
   - desactivación con confirmación;
   - acciones bloqueadas para la cuenta propia, el último administrador activo y usuarios inactivos.
5. Conectar `/admin/pagos` y `/admin/usuarios` en `App.jsx`.
6. Agregar handlers MSW para pagos, usuarios, roles, cambio de rol y desactivación.
7. Crear tests de pagos, usuarios, búsqueda, filtros, roles, guardas y soft delete.

### Documentación

1. Actualizar `docs/fases/F10-panel-admin-pagos-usuarios.md`.
2. Actualizar `docs/memoria/mm_devFase10.md`.
3. Actualizar `docs/fases/INDICE.md`, `docs/ARQUITECTURA.md`, `docs/ERS-v2.md`, `docs/api-integracion.md`, `docs/manual-usuario.md`, `docs/openapi.yaml` y `docs/cobertura.md`.

### Gate

1. Crear `scripts/gate-10.sh` con prerrequisito G9, deuda, lint, tests de backend y frontend, cobertura, OpenAPI y build.
2. Activar `gate-10` en `Makefile` y extender `gate-all` hasta G10.

## 4. Consecuencias

- El administrador puede revisar todos los pagos con su fecha.
- El administrador puede buscar usuarios, desactivarlos y cambiar su rol sin borrar su historial.
- Un usuario desactivado no puede iniciar sesión ni seguir usando un token vigente.
- Un cambio de rol se refleja en la siguiente petición del usuario, porque el filtro JWT consulta el rol actual.
- No se puede desactivar al propio administrador, cambiar su propio rol, ni dejar la tienda sin administradores activos.
- Los pagos permanecen inmutables desde la interfaz.
- El listado de pagos resuelve el número de pedido con consultas adicionales; es aceptable para el volumen académico.
- El seed permite probar `/vendedor/pedidos` con `vendedor@kateye.cl / Vend123!`.

## 5. Gate G10 — Evidencia

```bash
cd TiendaKatEye

scripts/gate-10.sh

mvn -q test -f KatEye-Back/katEye/pom.xml

cd KatEye-Front
npm run test:run -- AdminPagos AdminUsuarios
npm run test:coverage
npm run build
```

Resultado esperado:

- `GET /api/v1/pagos` responde solo a administradores e incluye `fecha`.
- `DELETE /api/v1/usuarios/{id}` desactiva al usuario y no borra su historial.
- Un usuario desactivado no puede autenticarse ni reutilizar un token.
- El dashboard de pagos no ofrece acciones de escritura.
- El dashboard de usuarios permite buscar, filtrar, cambiar rol y desactivar.
- Las acciones sobre la cuenta propia y el último administrador activo están bloqueadas.
- Tests de backend y frontend en verde.
- `docs/openapi.yaml` válido y actualizado; `docs/api-integracion.md` actualizado.
- `docs/memoria/mm_devFase10.md` existe y describe los archivos y acciones.
- Evidencia en `.gates/gate-10.ok`.

## 6. Registro de ejecución

- **Fecha:** 2026-11-30
- **Autor:** Benjamín López
- **Comandos ejecutados:** `scripts/gate-10.sh`; `mvn -q test -f KatEye-Back/katEye/pom.xml`; `npm run test:run -- AdminPagos AdminUsuarios`; `npm run test:coverage`; `npm run build`.
- **Resultado:** G10 OK. Backend con 23 tests (1 omitido); frontend con 30 archivos y 165 tests; cobertura 91,25% líneas, 75,90% ramas, 85,95% funciones y 89,38% sentencias; OpenAPI válido y build OK. Evidencia en `.gates/gate-10.ok` (`2026-11-30T23:57:59Z`).
- **Desviaciones:** el endpoint `PATCH /usuarios/{id}/rol` ya existía; se reutilizó y se le agregaron guardas. `AuthService.login` ya rechazaba usuarios inactivos; el cambio principal fue hacer que `JwtAuthFilter` consulte el rol y estado actuales.
- **Memoria:** `docs/memoria/mm_devFase10.md`
- **Commit sugerido:** `feat: agrega pagos, usuarios y roles al panel administrador`
- **Commit realizado:** pendiente (lo realiza el usuario)

## 7. Pendientes para la siguiente fase

- Cerrar Anexo 2 y Anexo 4 de la evaluación.
- Verificar manualmente el login del vendedor con `vendedor@kateye.cl / Vend123!`.
- Revisar que los pagos sigan siendo solo lectura.
- Mantener las guardas de último administrador y autoeliminación.
