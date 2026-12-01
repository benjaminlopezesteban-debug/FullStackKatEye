# API e integración — TiendaKatEye

> Documento vivo. Se reestructura en F6 y se actualiza cada vez que cambia un endpoint o se añade un contract test. La fuente de verdad del contrato es el backend Spring Boot; el frontend consume únicamente este contrato.

## 1. Contrato

- **Base URL:** `/api/v1` (`VITE_API_URL` en desarrollo: `http://localhost:8080/api/v1`).
- **Autenticación:** `Authorization: Bearer <JWT>` en los endpoints protegidos.
- **Idempotencia:** `Idempotency-Key` obligatoria en `POST /checkout`, `POST /pagos/simular` y `POST /pagos/{numero}/reintentar`. Cada operación usa su propia clave; el reintento reutiliza la clave solo si falla la red y genera otra tras un rechazo definitivo.
- **Formato de error:** `ErrorResponse` con `timestamp`, `estado`, `error`, `mensaje` y `ruta`.
- **Imágenes:** la API entrega `imagenUrl` en `ProductoResponse`; el frontend no reconstruye la URL.

| Endpoint | Método | Request | Response OK | Errores |
|---|---|---|---|---|
| `/productos` | GET | Query opcional `categoriaId`, `precioMin`, `precioMax` | `200` `List<ProductoResponse>` | `400` filtros inválidos |
| `/productos/{id}` | GET | Path `id` | `200` `ProductoResponse` | `404` producto no encontrado |
| `/productos/{id}/relacionados` | GET | Path `id` | `200` `List<ProductoResponse>` | `404` producto no encontrado |
| `/productos` | POST | `ProductoRequest` | `201` `ProductoResponse` | `400` validación, `403`, `409` código duplicado |
| `/productos/{id}` | PUT | Path `id`, `ProductoRequest` | `200` `ProductoResponse` | `400`, `403`, `404` |
| `/productos/{id}` | DELETE | Path `id` | `204` | `403`, `404` |
| `/productos/{id}/imagenes` | GET | Path `id` | `200` `List<ProductoImagenResponse>` | `404` |
| `/productos/{id}/imagenes` | POST | Path `id`, `ProductoImagenRequest` | `201` `ProductoImagenResponse` | `400`, `403`, `404` |
| `/productos/{id}/imagenes/{imagenId}` | DELETE | Path `id`, `imagenId` | `204` | `403`, `404` |
| `/categorias` | GET | — | `200` `List<CategoriaResponse>` | `500` |
| `/blogs` | GET | — | `200` `List<EntradaBlogResponse>` | `500` |
| `/blogs/{slug}` | GET | Path `slug` | `200` `EntradaBlogResponse` | `404` entrada no encontrada |
| `/regiones` | GET | — | `200` `List<RegionResponse>` | `500` |
| `/regiones/{codigo}/comunas` | GET | Path `codigo` | `200` `List<ComunaResponse>` | `404` región no encontrada |
| `/auth/registro` | POST | `RegistroRequest` | `201` `TokenResponse` | `400` validación, `409` correo duplicado |
| `/auth/login` | POST | `LoginRequest` | `200` `TokenResponse` | `401` credenciales inválidas |
| `/auth/logout` | POST | Bearer JWT | `200` `{ mensaje }` | `401` no autenticado |
| `/usuarios/me` | GET | Bearer JWT | `200` `UsuarioResponse` | `401` no autenticado |
| `/usuarios` | GET | Bearer JWT | `200` `List<UsuarioResponse>` | `403` rol insuficiente |
| `/roles` | GET | Bearer JWT | `200` `List<RolResponse>` | `403` rol insuficiente |
| `/usuarios/{id}/rol` | PATCH | `AsignarRolRequest` | `200` `UsuarioResponse` | `400`, `403`, `404`, `409` |
| `/usuarios/{id}` | DELETE | Path `id` | `204` | `403`, `404`, `409` |
| `/contacto` | POST | `MensajeContactoRequest` (correo opcional) | `201` `MensajeContactoResponse` | `400` validación |
| `/carritos/validar` | POST | Ítems del carrito | `200` carrito validado con precios del backend | `400` ítem inválido, `409` stock |
| `/checkout` | POST | `CheckoutRequest` + `Idempotency-Key` | `201` `CheckoutResponse` (pedido creado) | `400` validación, `409` stock/idempotencia |
| `/pagos` | GET | Bearer JWT | `200` `List<PagoResponse>` con `fecha`, ordenado por fecha desc | `403` rol insuficiente |
| `/pagos/simular` | POST | `PagoRequest` + `Idempotency-Key` | `201` `PagoResponse` aprobado/rechazado | `400` validación, `404` pedido |
| `/pagos/{numero}/reintentar` | POST | Path `numero`, query `correo` opcional, `Idempotency-Key` | `201` `PagoResponse` | `404` pedido/pago, `409` estado inválido |
| `/pedidos` | GET | Bearer JWT | `200` `List<PedidoResponse>` ordenado por `creadoEn` desc | `403` rol insuficiente |
| `/pedidos/{numero}` | GET | Path `numero`, Bearer JWT o `correo` de invitado | `200` `PedidoResponse` | `404` pedido no encontrado |

### Imágenes de blog

`EntradaBlogResponse.imagen` es un **nombre de archivo** (por ejemplo `Crema Hidratante Facial.jpg`), no una URL. El frontend lo resuelve con `resolverImagen` desde `src/assets/` y usa `IMG_PLACEHOLDER` si el archivo no existe. La URL de producto sí viene resuelta en `ProductoResponse.imagenUrl`.

## 2. Matriz de contract tests

| Endpoint | Método | Request | Response OK | Errores | Test que lo cubre | Gate que lo exige |
|---|---|---|---|---|---|---|
| `/productos` | GET | `categoriaId`, `precioMin`, `precioMax` | `List<ProductoResponse>` con `imagenUrl` | `400` | `Productos.test.jsx`, `productos.contract.test.js` y `ProductoContractTest` | G2 / G3 |
| `/productos/{id}` | GET | `id` | `ProductoResponse` | `404` | `DetalleProducto.test.jsx` y `ProductoContractTest` | G2 |
| `/productos/{id}/relacionados` | GET | `id` | `List<ProductoResponse>` | `404` | `DetalleProducto.test.jsx` | G2 |
| `/productos` | POST | `ProductoRequest` | `ProductoResponse` | `400`, `403`, `409` | `AdminProductos.test.jsx` | G9 |
| `/productos/{id}` | PUT | `ProductoRequest` | `ProductoResponse` | `400`, `403`, `404` | `AdminProductos.test.jsx` | G9 |
| `/productos/{id}` | DELETE | `id` | `204` | `403`, `404` | `AdminProductos.test.jsx` | G9 |
| `/productos/{id}/imagenes` | GET | `id` | `List<ProductoImagenResponse>` | `404` | `AdminProductos.test.jsx` | G9 |
| `/productos/{id}/imagenes` | POST | `ProductoImagenRequest` | `ProductoImagenResponse` | `400`, `403`, `404` | `AdminProductos.test.jsx` | G9 |
| `/productos/{id}/imagenes/{imagenId}` | DELETE | `id`, `imagenId` | `204` | `403`, `404` | `AdminProductos.test.jsx` | G9 |
| `/categorias` | GET | — | `List<CategoriaResponse>` | `500` | `Productos.test.jsx` | G2 / G3 |
| `/blogs` | GET | — | `List<EntradaBlogResponse>` | `500` | `Blogs.test.jsx` | G3 |
| `/blogs/{slug}` | GET | `slug` | `EntradaBlogResponse` | `404` | `Blog.test.jsx` | G3 |
| `/regiones` | GET | — | `List<RegionResponse>` | `500` | `Registro.test.jsx` | G3 |
| `/regiones/{codigo}/comunas` | GET | `codigo` | `List<ComunaResponse>` | `404` | `Registro.test.jsx` | G3 |
| `/auth/registro` | POST | `RegistroRequest` | `TokenResponse` | `400`, `409` | `SesionProvider.test.jsx` y `ValidacionRequestTest` | G4 |
| `/auth/login` | POST | `LoginRequest` | `TokenResponse` | `400`, `401` | `IniciarSesion.test.jsx`, `SesionProvider.test.jsx` y `ValidacionRequestTest` | G4 |
| `/auth/logout` | POST | Bearer JWT | `{ mensaje }` | `401` | `SesionProvider.test.jsx` | G4 |
| `/usuarios/me` | GET | Bearer JWT | `UsuarioResponse` | `401` | `SesionProvider.test.jsx` | G4 |
| `/usuarios` | GET | Bearer JWT | `List<UsuarioResponse>` | `403` | `AdminUsuarios.test.jsx` | G10 |
| `/roles` | GET | Bearer JWT | `List<RolResponse>` | `403` | `AdminUsuarios.test.jsx` | G10 |
| `/usuarios/{id}/rol` | PATCH | `AsignarRolRequest` | `UsuarioResponse` | `400`, `403`, `404`, `409` | `AdminUsuarios.test.jsx` y `UsuarioServiceTest` | G10 |
| `/usuarios/{id}` | DELETE | `id` | `204` | `403`, `404`, `409` | `AdminUsuarios.test.jsx` y `UsuarioServiceTest` | G10 |
| `/contacto` | POST | `MensajeContactoRequest` (correo opcional) | `MensajeContactoResponse` | `400` | `Contacto.test.jsx`, `ValidacionRequestTest` y `smoke-completo.sh` | G4 / G6 |
| `/carritos/validar` | POST | Ítems | Carrito validado | `400`, `409` | No usado por el frontend actual (carrito local) | G5 (warning) |
| `/checkout` | POST | `CheckoutRequest` + `Idempotency-Key` | `CheckoutResponse` | `400`, `409` | `Checkout.test.jsx`, `smoke-completo.sh` y `smoke-checkout.sh` | G5 / G6 |
| `/pagos` | GET | Bearer JWT | `List<PagoResponse>` | `403` | `AdminPagos.test.jsx` y `PagoServiceListarTest` | G10 |
| `/pagos/simular` | POST | `PagoRequest` + `Idempotency-Key` | `PagoResponse` | `400`, `404` | `Checkout.test.jsx`, `smoke-completo.sh` y `smoke-checkout.sh` | G5 / G6 |
| `/pagos/{numero}/reintentar` | POST | `numero` + `Idempotency-Key` | `PagoResponse` | `404`, `409` | `Checkout.test.jsx` y `smoke-checkout.sh` | G5 / G6 |
| `/pedidos` | GET | Bearer JWT | `List<PedidoResponse>` | `403` | `PedidosVendedor.test.jsx` | G8 |
| `/pedidos/{numero}` | GET | `numero` | `PedidoResponse` | `404` | `smoke-completo.sh` (variante invitado) | G5 / G6 |

Reglas:

- Un endpoint sin test aparece como **warning** en G2 o G5, no como fallo, hasta que se cubra.
- Los contract tests usan el cliente HTTP real del frontend contra el backend en modo test o un mock server tipado por OpenAPI; no dependen de MSW.
- MSW sigue siendo válido en tests unitarios de componentes, pero nunca en `src/` de runtime.

## 3. CORS

- **Orígenes permitidos:** `CORS_ORIGEN` (por defecto `http://localhost:5173`; admite lista separada por comas).
- **Métodos:** `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS`.
- **Cabeceras:** `*`.
- **Credenciales:** `allowCredentials = true`.
- **Preflight:** `OPTIONS` sobre `/api/v1/**` responde `200` con `Access-Control-Allow-Origin` para el origen permitido; un origen desconocido recibe `403`.
- **Test que lo cubre:** `CorsIT` (backend), exigido por G2.
- **Producción:** same-origin mediante Nginx; se conservan `Host` y `X-Forwarded-*`.

Verificación manual:

```bash
curl -i -X OPTIONS http://localhost:8080/api/v1/productos \
  -H "Origin: http://localhost:5173" \
  -H "Access-Control-Request-Method: GET"
```

## 4. Sesión y JWT

- **Dominios:** el registro acepta `@duoc.cl`, `@profesor.duoc.cl` y `@gmail.com`. El login acepta además `@kateye.cl` para la cuenta administradora sembrada.
- **Almacenamiento:** token en `localStorage` con la clave `kateye_token` (decisión D9). No se guarda la contraseña ni el perfil completo.
- **Expiración:** `TokenResponse.expiraEn` informa la vigencia en segundos; el backend firma con `JWT_SECRET`.
- **401:** el interceptor de `src/api/client.js` borra el token y emite `kateye:sesion-expirada`; `SesionProvider` limpia el usuario.
- **Hidratación:** al abrir la app, si hay token se consulta `GET /usuarios/me`; un 401 cierra la sesión local.
- **Mitigación de XSS:** React escapa el contenido, no se usa `dangerouslySetInnerHTML` con datos del backend, Nginx aplica CSP y el token no viaja en la URL.
- **Fuera de esta iteración:** cookie `httpOnly`, refresh token y revocación de sesión.

## 5. Flujo de compra

1. `POST /checkout` crea el pedido en `PENDIENTE_PAGO`, reserva stock y devuelve `pedidoId` y `numero`.
2. El carrito se vacía **solo** cuando `POST /checkout` responde 2xx.
3. `POST /pagos/simular` decide el resultado: `APROBADA` deja el pedido pagado; `RECHAZADA` lo deja en `PAGO_RECHAZADO` sin borrar el pedido.
4. Ante rechazo, `POST /pagos/{numero}/reintentar` reabre el mismo pedido y reserva stock otra vez; no se crea un pedido nuevo.
5. `docker-compose.rechazo.yml` fuerza `KATEYE_PAGO_SIMULADO_RESULTADO=RECHAZADA` para demostrar el rechazo y el reintento.
6. `scripts/smoke-checkout.sh` verifica el flujo rechazado y el reintento contra el backend en Docker.

## 6. OpenAPI y Swagger UI

El contrato legible por máquina está en [`openapi.yaml`](openapi.yaml) (OpenAPI 3.1.0) y se **genera desde la aplicación** con springdoc. Documenta las 82 operaciones de los 20 controllers: CRUD y lógica de negocio de catálogo, contenido, ubicación, usuarios, carrito, checkout, pagos, pedidos y facturación.

- **Swagger UI (desarrollo):** `http://localhost:8080/swagger-ui/index.html` (o `/swagger-ui.html`, que redirige). Permite probar los endpoints con el token JWT. No se expone por Nginx; queda accesible solo en el backend.
- **Contrato JSON:** `http://localhost:8080/v3/api-docs`.
- **Regeneración:** `scripts/exportar-openapi.sh` levanta `db` y `backend`, descarga `/v3/api-docs.yaml` y actualiza `docs/openapi.yaml`. Usa `--keep` si quieres dejar el entorno levantado.
- **Validación:** `scripts/validar-openapi.sh` parsea el YAML con PyYAML y exige versión 3.x, `info`, `paths` requeridos y, en cada operación, `operationId`, `summary`, `description`, `tags` y `responses`. Se ejecuta en `gate-2.sh` y en `gate-6.sh`.
- **Drift:** `scripts/verificar-openapi-drift.sh` compara las operaciones del YAML commiteado con las que genera la app; `gate-6.sh` falla si hay diferencias.
- **Desactivar la UI:** `SPRINGDOC_ENABLED=false` en el entorno del backend (por ejemplo, en un despliegue de producción).
- **Endpoints sin test automatizado:** `/carritos/validar` queda como **warning** explícito en la matriz; el frontend actual usa carrito local reconciliado con `/productos`. Los endpoints administrativos de F9/F10 se cubren con pruebas de componente y MSW (`AdminProductos.test.jsx`, `AdminPagos.test.jsx` y `AdminUsuarios.test.jsx`), no con contract tests contra el backend.
- **Fuente de verdad:** el backend Spring Boot; cualquier cambio de DTO o controller debe regenerar el YAML y actualizar la matriz de la sección 2.

## 7. Endpoints y campos implementados en F8/F9/F10

> **Estado:** F8, F9 y F10 implementados. La sección resume los cambios de contrato y los endpoints usados por los paneles.

| Fase | Endpoint o campo | Cambio | Permiso |
|---|---|---|---|
| F8 | `PedidoResponse.creadoEn` | Implementado: fecha de creación del pedido; permite ordenar y filtrar por fecha. | `ADMINISTRADOR`, `VENDEDOR` |
| F8 | `GET /api/v1/pedidos` | Implementado: lista pedidos para staff, ordenados por fecha descendente. | `ADMINISTRADOR`, `VENDEDOR` |
| F9 | CRUD e imágenes de productos | Implementado: el panel usa los endpoints existentes; la imagen se administra por URL. | `ADMINISTRADOR` |
| F10 | `PagoResponse.fecha` | Implementado: fecha de la transacción de pago. | `ADMINISTRADOR` |
| F10 | `GET /api/v1/pagos` | Implementado: lista transacciones ordenadas por fecha descendente. | `ADMINISTRADOR` |
| F10 | `DELETE /api/v1/usuarios/{id}` | Implementado: desactiva al usuario (`activo=false`); no borra la fila. | `ADMINISTRADOR` |
| F10 | `PATCH /api/v1/usuarios/{id}/rol` | Implementado con guardas de rol propio y último administrador. | `ADMINISTRADOR` |
| F10 | `JwtAuthFilter` | Implementado: valida usuario activo y usa el rol actual de la base. | `ADMINISTRADOR`, `VENDEDOR`, `CLIENTE` |
| F10 | `V10__seed_vendedor.sql` | Implementado: `vendedor@kateye.cl / Vend123!`. | Prueba manual |

Reglas:

- Los filtros de los paneles se resuelven en el cliente para este MVP.
- Los pagos no se crean, modifican ni eliminan desde el panel administrador.
- El usuario desactivado no puede iniciar sesión ni reutilizar un token vigente.
- No se permite cambiar el rol propio, desactivar la propia cuenta ni dejar la tienda sin administradores activos.
- Los cambios de rol se aplican en la siguiente petición autenticada porque `JwtAuthFilter` consulta el rol actual.
