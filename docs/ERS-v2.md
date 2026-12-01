# ERS v2 — Especificación de Requisitos de Software

**Proyecto:** TiendaKatEye — tienda de cosméticos en línea
**Versión:** 2.4 (F7–F10 implementados)
**Fuente de verdad:** este repositorio unificado (`TiendaKatEye` / `FullStackKatEye`)
**Documentos relacionados:** [`planificacion_desarrollo.md`](../planificacion_desarrollo.md), [`ARQUITECTURA.md`](ARQUITECTURA.md), [`api-integracion.md`](api-integracion.md), [`manual-usuario.md`](manual-usuario.md), [`cobertura.md`](cobertura.md)

## 1. Introducción

### 1.1 Propósito

Definir los requisitos funcionales y no funcionales del sistema TiendaKatEye en su versión de entrega, de modo que cada requisito sea verificable mediante un test, un smoke o una revisión documental trazable a una fase y a un gate.

### 1.2 Alcance

TiendaKatEye es una aplicación web de comercio para una tienda de cosméticos. Incluye:

- catálogo de productos con categorías, ofertas e imágenes;
- contenido editorial (blog) e información institucional;
- registro, inicio y cierre de sesión con JWT;
- carrito persistente en el navegador, reconciliado con el catálogo;
- checkout real con reserva de stock, pago simulado aprobado o rechazado y reintento;
- formulario de contacto con correo opcional;
- consulta de pedido para invitados;
- panel de administración para productos, pagos y usuarios;
- panel de vendedor para consultar pedidos;
- entorno reproducible con `docker compose` y gates automatizados.

### 1.3 Definiciones

| Término | Significado |
|---|---|
| Producto | Artículo del catálogo con código, precio, stock, categoría e imagen. |
| Oferta | Precio promocional vigente entre `desde` y `hasta`; prevalece sobre el precio de lista. |
| Carrito | Colección local de ítems (`localStorage`, clave `kateye_carrito_v2`). |
| Checkout | Creación del pedido y reserva de stock en el backend. |
| Idempotencia | Reutilización segura de una operación mediante `Idempotency-Key`. |
| Pedido | Orden de compra con número único y estado. |
| Pago simulado | Resultado `APROBADA` o `RECHAZADA` decidido por el backend. |
| Reintento | Nuevo intento de pago sobre el mismo pedido rechazado. |
| Gate | Script que verifica la fase y deja evidencia en `.gates/gate-N.ok`. |
| Espejo | Repositorio independiente de progreso (`ProyectoWebKatEyes`, `backendProyectoKatEye`). |

## 2. Descripción general

### 2.1 Contexto

El sistema se compone de un frontend React + Vite servido por Nginx, un backend Spring Boot con Flyway y JWT, y MySQL 8.4. En producción todo se sirve same-origin: Nginx resuelve `/api/` e `/img/` contra el backend y conserva `Host` y `X-Forwarded-*`.

### 2.2 Actores

| Actor | Descripción | Requisitos que usa |
|---|---|---|
| Visitante | Usuario no autenticado que navega el catálogo, arma un carrito y puede comprar como invitado. | RF-01 a RF-20, RF-29 a RF-34 |
| Cliente registrado | Usuario con cuenta y JWT; puede consultar su perfil y sus pedidos. | RF-21 a RF-28, RF-35 |
| Vendedor | Usuario con rol `VENDEDOR`; consulta pedidos desde el panel y no accede a administración. | RF-39, RF-40 |
| Administrador | Usuario con rol `ADMINISTRADOR`; gestiona catálogo, contenido, mensajes, pagos, usuarios y roles desde la API y el panel. | RF-36 a RF-44 |
| Sistema de evaluación | Docente o revisor que ejecuta `docker compose` y `make gate-all`. | RNF-01 a RNF-12 |

### 2.3 Entorno operativo

- Docker Engine 24+ y Docker Compose v2.
- Navegador moderno con JavaScript habilitado.
- Para desarrollo sin Docker: Java 21, Node.js 20.19+/22.12+ y Maven 3.8+.
- `gitleaks` para el control de secretos.

### 2.4 Restricciones

- El esquema de base de datos lo administra Flyway; no se editan migraciones aplicadas.
- Los secretos (`JWT_SECRET`, contraseñas de MySQL) viven en `.env`, nunca en el repositorio.
- Las imágenes de producto se sirven desde `KatEye-Back/media/img/productos/`.
- El token JWT se guarda en `localStorage` (decisión D9); cookie `httpOnly` queda fuera de la iteración.

## 3. Requisitos funcionales

### 3.1 Catálogo

| ID | Requisito | Prioridad | Verificación |
|---|---|---|---|
| RF-01 | El visitante puede listar productos activos. | Alta | `GET /productos`, `Productos.test.jsx`, `ProductoContractTest` |
| RF-02 | El listado admite filtros por categoría y rango de precio. | Media | `GET /productos?categoriaId&precioMin&precioMax`, `Productos.test.jsx` |
| RF-03 | Cada producto expone código, nombre, descripción, precio, precio de oferta, precio final, stock, categoría e `imagenUrl`. | Alta | `Productos.test.jsx`, `ProductoContractTest` |
| RF-04 | El visitante puede abrir el detalle de un producto. | Alta | `GET /productos/{id}`, `DetalleProducto.test.jsx` |
| RF-05 | El detalle muestra hasta ocho productos relacionados de la misma categoría. | Media | `GET /productos/{id}/relacionados`, `DetalleProducto.test.jsx` |
| RF-06 | Si falta la imagen, la interfaz muestra un placeholder sin romper la vista. | Media | `onError`, `imagenes.js`, `scripts/check-imagenes.sh` |
| RF-07 | El visitante puede filtrar por categoría desde la navegación. | Media | `GET /categorias`, `Header.test.jsx` |

### 3.2 Contenido y ubicación

| ID | Requisito | Prioridad | Verificación |
|---|---|---|---|
| RF-08 | El visitante puede leer el listado de entradas de blog publicadas. | Media | `GET /blogs`, `Blogs.test.jsx` |
| RF-09 | El visitante puede abrir una entrada por `slug`. | Media | `GET /blogs/{slug}`, `Blog.test.jsx` |
| RF-10 | La imagen de blog se resuelve por nombre de archivo desde los assets del frontend. | Baja | `resolverImagen`, `imagenes.js` |
| RF-11 | El formulario de registro carga regiones y comunas desde la API. | Alta | `GET /regiones`, `GET /regiones/{codigo}/comunas`, `Registro.test.jsx` |

### 3.3 Sesión

| ID | Requisito | Prioridad | Verificación |
|---|---|---|---|
| RF-12 | El usuario puede registrarse con nombre, correo, contraseña, teléfono opcional, región y comuna. | Alta | `POST /auth/registro`, `SesionProvider.test.jsx`, `ValidacionRequestTest` |
| RF-13 | Solo se aceptan correos `@duoc.cl`, `@profesor.duoc.cl` y `@gmail.com` en el registro. | Alta | `ValidacionRequestTest`, `validaciones.test.js` |
| RF-14 | La contraseña debe tener entre 4 y 10 caracteres. | Alta | `ValidacionRequestTest`, `validaciones.test.js` |
| RF-15 | El usuario puede iniciar sesión y recibe un JWT con vigencia. | Alta | `POST /auth/login`, `IniciarSesion.test.jsx` |
| RF-16 | El usuario puede cerrar sesión y el token se elimina del navegador. | Alta | `POST /auth/logout`, `SesionProvider.test.jsx` |
| RF-17 | Al recargar, si hay token se consulta el perfil y un `401` cierra la sesión. | Alta | `GET /usuarios/me`, `SesionProvider.test.jsx`, `client.test.js` |

### 3.4 Contacto

| ID | Requisito | Prioridad | Verificación |
|---|---|---|---|
| RF-18 | El visitante puede enviar un mensaje de contacto con nombre y comentario. | Media | `POST /contacto`, `Contacto.test.jsx` |
| RF-19 | El correo de contacto es opcional; si se omite se guarda `NULL`. | Media | `MensajeContactoService`, migración `V7`, `Contacto.test.jsx` |
| RF-20 | Si se informa correo, debe pertenecer a los dominios permitidos. | Media | `ValidacionRequestTest` |

### 3.5 Carrito

| ID | Requisito | Prioridad | Verificación |
|---|---|---|---|
| RF-21 | El visitante puede agregar productos al carrito. | Alta | `CarritoProvider.jsx`, `carrito.test.js` |
| RF-22 | El carrito persiste entre recargas. | Alta | `localStorage` `kateye_carrito_v2`, `carrito.test.js` |
| RF-23 | La cantidad máxima por producto es `min(10, stock)`. | Alta | `carrito.test.js`, `carrito.js` |
| RF-24 | Al montar, el carrito se reconcilia con el catálogo y descarta ítems inválidos. | Alta | `GET /productos`, `carrito.test.js` |
| RF-25 | El carrito migra desde la clave legada sin perder ítems válidos. | Media | `carrito.test.js` |
| RF-26 | El backend puede validar ítems con precios y stock vigentes. | Media | `POST /carritos/validar` (warning G5) |

### 3.6 Checkout y pagos

| ID | Requisito | Prioridad | Verificación |
|---|---|---|---|
| RF-27 | El checkout exige `Idempotency-Key` y crea el pedido en `PENDIENTE_PAGO`. | Alta | `POST /checkout`, `Checkout.test.jsx`, `smoke-completo.sh` |
| RF-28 | El checkout reserva stock y descuenta solo cuando corresponde. | Alta | `PedidoService`, `smoke-completo.sh` |
| RF-29 | El carrito se vacía únicamente cuando `POST /checkout` responde 2xx. | Alta | `Checkout.test.jsx` |
| RF-30 | El pago simulado puede aprobar o rechazar el pedido. | Alta | `POST /pagos/simular`, `smoke-completo.sh`, `smoke-checkout.sh` |
| RF-31 | Un pago aprobado deja el pedido en `PAGADO`. | Alta | `smoke-completo.sh`, `PagoPedidoListener` |
| RF-32 | Un pago rechazado deja el pedido en `PAGO_RECHAZADO` sin borrarlo. | Alta | `smoke-checkout.sh`, `PagoPedidoListener` |
| RF-33 | El reintento opera sobre el mismo pedido y reabre el pago. | Alta | `POST /pagos/{numero}/reintentar`, `PagoFallido.test.jsx`, `smoke-checkout.sh` |
| RF-34 | El visitante puede consultar un pedido con número y correo. | Media | `GET /pedidos/{numero}/invitado`, `smoke-completo.sh` |

### 3.7 Administración y vendedor

| ID | Requisito | Prioridad | Verificación |
|---|---|---|---|
| RF-35 | El cliente autenticado puede consultar su perfil. | Media | `GET /usuarios/me`, `SesionProvider.test.jsx` |
| RF-36 | El administrador puede gestionar productos y stock. | Media | Endpoints `POST/PUT/PATCH/DELETE /productos`, seguridad por rol |
| RF-37 | El administrador puede gestionar categorías, ofertas y contenido. | Baja | Endpoints de catálogo y blogs, seguridad por rol |
| RF-38 | El administrador puede listar y responder mensajes de contacto. | Baja | `GET /contacto`, `PATCH /contacto/{id}/estado` |
| RF-39 | Solo administradores y vendedores acceden a sus paneles; un cliente recibe 403. | Alta | `RutaProtegida`, tests de rol, F7/G7 |
| RF-40 | El vendedor consulta pedidos con filtros por número, fecha, usuario y correo. | Media | `GET /pedidos`, `PedidosVendedor`, F8/G8 |
| RF-41 | El administrador lista, filtra, crea, edita y elimina productos con imagen por URL. | Media | Endpoints de productos e imágenes, `AdminProductos`, F9/G9 |
| RF-42 | El administrador consulta pagos con filtro por fecha, sin crear ni modificar. | Media | `GET /pagos`, `AdminPagos`, F10/G10 |
| RF-43 | El administrador busca usuarios y los desactiva sin borrar su historial. | Media | `DELETE /usuarios/{id}`, `AdminUsuarios`, F10/G10 |
| RF-44 | El administrador cambia el rol de usuarios registrados entre Cliente, Vendedor y Administrador, sin modificar su propio rol ni dejar la tienda sin administradores activos. | Media | `PATCH /usuarios/{id}/rol`, `AdminUsuarios`, F10/G10 |

## 4. Requisitos no funcionales

| ID | Requisito | Criterio verificable | Evidencia |
|---|---|---|---|
| RNF-01 | Reproducibilidad | `docker compose up --build` levanta `db`, `backend` y `frontend`; el frontend espera `backend` sano. | `docker-compose.yml`, `gate-6.sh` |
| RNF-02 | Salud del backend | `/actuator/health` responde y el healthcheck del contenedor usa `curl`. | `Dockerfile`, `docker-compose.yml` |
| RNF-03 | Same-origin en producción | Nginx resuelve `/api/` e `/img/`, conserva `Host`, `X-Forwarded-Proto` y `X-Forwarded-Host`. | `nginx.conf`, `smoke-completo.sh` |
| RNF-04 | CORS correcto en desarrollo | El preflight para `CORS_ORIGEN` devuelve `Access-Control-Allow-Origin` y credenciales. | `CorsIT`, `smoke-cors.sh` |
| RNF-05 | Seguridad de secretos | `.env` no se versiona; `gitleaks` no reporta hallazgos. | `gate-6.sh`, `gitleaks` |
| RNF-06 | Autenticación | Rutas protegidas exigen JWT válido; `401` limpia la sesión local. | `SecurityConfig`, `client.test.js` |
| RNF-07 | Integridad del dinero | Montos con `BigDecimal`; el total no se altera en el cliente. | `ProductoService`, `Checkout.test.jsx` |
| RNF-08 | Idempotencia | Repetir checkout o pago con la misma clave no duplica pedidos ni pagos. | `IdempotenciaService`, `ValidacionRequestTest` |
| RNF-09 | Rendimiento del catálogo | El listado no ejecuta consultas por producto (sin N+1). | `ProductoService.aResponses` |
| RNF-10 | Cobertura | Líneas ≥ 80 % y ramas ≥ 70 %; baseline actual 87.50 % / 70.35 %. | `docs/cobertura.md`, `vite.config.js` |
| RNF-11 | Estilo y linter | ESLint, Prettier global y Checkstyle terminan con exit 0. | `gate-lint.sh` |
| RNF-12 | Documentación y gates | ERS, manual, API, OpenAPI, cobertura y memoria por fase existen; `make gate-all` exit 0. | `make gate-all`, `gate-6.sh` |
| RNF-13 | Portabilidad | Configuración por variables de entorno; puertos `BACKEND_PORT` y `FRONTEND_PORT`. | `.env.example`, `vite.config.js` |
| RNF-14 | Observabilidad mínima | `actuator` expone `health` e `info`. | `application.yml` |

## 5. Modelo de datos

Entidades principales: `region`, `comuna`, `rol`, `usuario`, `recuperacion`, `intento_acceso`, `categoria`, `producto`, `producto_imagen`, `oferta`, `carrito`, `carrito_item`, `pedido`, `pedido_producto`, `historial_estado_pedido`, `movimiento_stock`, `transaccion_pago`, `venta`, `boleta`, `detalle_boleta`, `entradas_blog`, `mensaje_contacto` y `clave_idempotencia`.

Reglas destacadas:

- `producto.stock >= 0` y `carrito_item.cantidad BETWEEN 1 AND 10`.
- `pedido.estado` restringido por `CHECK` a los estados del flujo de compra.
- `pedido.idempotency_key` y `transaccion_pago.idempotency_key` únicas.
- `mensaje_contacto.correo` es `NULL` desde la migración `V7` cuando no se informa.
- Flyway es la única fuente de verdad del esquema (`ddl-auto: validate`).

## 6. Interfaces externas

- **HTTP:** contrato en [`api-integracion.md`](api-integracion.md) y [`openapi.yaml`](openapi.yaml).
- **Navegador:** SPA React con rutas de catálogo, blog, sesión, carrito, checkout y contacto.
- **Base de datos:** MySQL 8.4 en red interna `kateye-net`, sin puerto publicado.
- **Archivos:** imágenes de producto servidas por el backend desde el volumen `./KatEye-Back/media`.

## 7. Trazabilidad

| Fase | Gate | Requisitos cubiertos | Evidencia |
|---|---|---|---|
| F0 | G0 | RNF-01, RNF-05, RNF-13 | compose, gitleaks, historial importado |
| F1 | G1 | RNF-10, RNF-11 | Vitest, cobertura, ESLint |
| F2 | G2 | RF-01 a RF-07, RNF-04, RNF-09 | Axios, CORS, catálogo, imágenes |
| F3 | G3 | RF-08 a RF-11 | blogs, regiones/comunas, anti-mocks |
| F4 | G4 | RF-12 a RF-20, RF-35 | sesión, registro, contacto |
| F5 | G5 | RF-21 a RF-34, RNF-08 | carrito, checkout, pagos, reintento |
| F6 | G6 | RNF-01 a RNF-14 | Docker, OpenAPI, documentación, release |
| F7 | G7 | RF-39 | rutas protegidas, layout y 403 |
| F8 | G8 | RF-40 | panel de pedidos del vendedor y fecha de creación |
| F9 | G9 | RF-41 | gestión de productos con imagen por URL |
| F10 | G10 | RF-42, RF-43, RF-44 | pagos con fecha, soft delete y cambio de roles |

## 8. Fuera de alcance

- Cookie `httpOnly` para el token.
- Refresh token y revocación de sesión.
- Recuperación de contraseña en la interfaz.
- Rutas `/ofertas`, `/categorias` y `/mis-pedidos` como vistas dedicadas.
- Hardening de Nginx: resolver DNS dinámico, gzip y caché de assets.
- Pasarela de pago real; el pago es simulado por decisión del curso.

## 9. Glosario

- **JWT:** token firmado con `JWT_SECRET` que identifica al usuario.
- **DTO:** objeto de transferencia entre backend y frontend.
- **N+1:** patrón de consultas por elemento que se corrigió con carga por lotes.
- **Smoke:** prueba de extremo a extremo por HTTP contra el entorno Docker.
- **Gate:** verificación automatizada y bloqueante de una fase.
