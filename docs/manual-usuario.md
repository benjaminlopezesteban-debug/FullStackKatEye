# Manual de usuario — TiendaKatEye

Este manual explica cómo usar la tienda, desde el arranque del entorno hasta la compra, el pago y el contacto. Está pensado para el usuario final y para quien evalúa el proyecto.

## 1. Antes de empezar

### 1.1 Requisitos

- Docker Engine 24+ y Docker Compose v2.
- Un navegador moderno (Chrome, Firefox, Edge o Safari recientes).
- Opcional para desarrollo sin Docker: Java 21, Node.js 20.19+/22.12+ y Maven 3.8+.

### 1.2 Arranque del entorno

1. Copia el archivo de variables y define los valores obligatorios:

   ```bash
   cp .env.example .env
   ```

   Edita `.env` y completa al menos:

   ```bash
   SPRING_DATASOURCE_PASSWORD=<contraseña de la base>
   MYSQL_ROOT_PASSWORD=<contraseña root de MySQL>
   JWT_SECRET=<secreto largo>
   ```
   JWT_SECRET puede generarse en una página web, es una combinación alfanúmerica. 

2. Levanta los contenedores:

   ```bash
   docker compose up --build -d
   docker compose ps
   ```

3. Abre la tienda en <http://localhost>. La API queda disponible en <http://localhost/api/v1> y la salud del backend en <http://localhost:8080/actuator/health>.

4. Para detener el entorno:

   ```bash
   docker compose down
   ```

   Si necesitas borrar también los datos de MySQL:

   ```bash
   docker compose down -v
   ```

> Si el puerto 80 está ocupado, define `FRONTEND_PORT` en `.env` (por ejemplo `FRONTEND_PORT=8080`) y abre `http://localhost:8080`.

## 2. Roles de usuario

| Rol | Qué puede hacer |
|---|---|
| Visitante | Navegar el catálogo, leer el blog, armar un carrito, comprar como invitado y enviar mensajes de contacto. |
| Cliente registrado | Todo lo anterior, además de iniciar sesión y consultar su perfil y sus pedidos. |
| Vendedor | Acceder a `/vendedor`, consultar y filtrar pedidos; no puede gestionar usuarios, roles ni pagos. |
| Administrador | Gestionar catálogo, contenido y mensajes de contacto a través de la API con un token con rol `ADMINISTRADOR`. |

## 3. Navegación por la tienda

### 3.1 Inicio

La página de inicio muestra productos destacados, categorías y accesos al blog y a la información de la tienda.

### 3.2 Catálogo

- Entra a **Productos** desde el menú superior.
- Puedes filtrar por categoría y por rango de precio.
- Cada tarjeta muestra nombre, precio, precio de oferta si existe, stock e imagen.
- Si un producto no tiene imagen disponible, se muestra un placeholder sin afectar la navegación.

### 3.3 Detalle del producto

Haz clic en una tarjeta para abrir el detalle. Verás descripción, precio vigente, disponibilidad y una sección de **productos relacionados** de la misma categoría.

### 3.4 Blog e información

- **Blog:** lista de entradas publicadas; haz clic en una para leer su contenido.
- **Nosotros:** información institucional de KatEye.

## 4. Carrito de compras

1. En el detalle o en la tarjeta del producto, usa **Agregar al carrito**.
2. Abre el panel del carrito desde el ícono superior.
3. Puedes aumentar o disminuir cantidades. El máximo por producto es el menor entre 10 unidades y el stock disponible.
4. El carrito se guarda en tu navegador y se mantiene al recargar la página.
5. Al volver a la tienda, el carrito se reconcilia con el catálogo: se actualizan precios, se ajustan cantidades y se descartan productos que ya no están disponibles.

## 5. Registro e inicio de sesión

### 5.1 Crear una cuenta

1. Entra a **Registrarse**.
2. Completa nombre, correo, contraseña, teléfono (opcional), región y comuna.
3. El correo debe pertenecer a `@duoc.cl`, `@profesor.duoc.cl` o `@gmail.com`.
4. La contraseña debe tener entre 4 y 10 caracteres.
5. Al registrarte, la sesión se inicia automáticamente.

### 5.2 Iniciar sesión

1. Entra a **Iniciar sesión**.
2. Ingresa tu correo y contraseña.
3. Si las credenciales son correctas, verás tu nombre en la barra superior.

### 5.3 Cerrar sesión

Usa **Cerrar sesión** en el menú de usuario. El token se elimina del navegador. Si el token expira o el backend responde `401`, la sesión se cierra automáticamente.

## 6. Compra

### 6.1 Preparar el pedido

1. Agrega uno o más productos al carrito.
2. Abre el carrito y revisa cantidades y total.
3. Pulsa **Finalizar compra**.

### 6.2 Datos de contacto y entrega

- Completa nombre, correo y teléfono de contacto.
- Elige el tipo de entrega disponible en el formulario.
- Si corresponde despacho, selecciona región y comuna e ingresa la dirección.

### 6.3 Pago

1. Confirma el pedido. El sistema crea el pedido con estado **Pendiente de pago** y reserva el stock.
2. Se simula el pago. El resultado puede ser:
   - **Aprobado:** el pedido queda **Pagado** y verás la confirmación con el número de pedido.
   - **Rechazado:** el pedido queda **Pago rechazado** y se muestra la pantalla de pago fallido.
3. El carrito se vacía solo cuando el pedido se crea correctamente.

### 6.4 Reintentar un pago rechazado

En la pantalla de pago fallido, pulsa **Reintentar pago**. El sistema reabre el **mismo pedido** y vuelve a reservar el stock; no se crea un pedido nuevo.

> Para demostrar el rechazo de forma controlada, el entorno incluye un override que fuerza el resultado rechazado:
>
> ```bash
> docker compose -f docker-compose.yml -f docker-compose.rechazo.yml up -d backend
> ```
>
> Para volver al flujo aprobado:
>
> ```bash
> docker compose up -d backend
> ```

### 6.5 Consultar un pedido como invitado

Si compraste sin cuenta, guarda el número de pedido y el correo usado. Con ambos puedes consultar el estado del pedido desde la pantalla de confirmación o mediante la API:

```bash
curl "http://localhost/api/v1/pedidos/<numero>/invitado?correo=<correo>"
```

## 7. Contacto

1. Entra a **Contacto**.
2. Completa tu nombre y el comentario.
3. El correo es opcional; si lo informas, debe ser de un dominio permitido.
4. Envía el mensaje. El administrador podrá verlo y responderlo desde la administración.

## 8. Preguntas frecuentes

**No veo imágenes de algunos productos.**
Solo cuatro productos tienen imagen real en esta iteración; el resto usa el placeholder de la interfaz de forma intencional.

**El carrito aparece vacío al recargar.**
Verifica que el navegador permita `localStorage`. Si el catálogo falla, el carrito no puede reconciliarse y puede mostrarse vacío o con error.

**El backend no arranca.**
Revisa que `.env` tenga `JWT_SECRET`, `SPRING_DATASOURCE_PASSWORD` y `MYSQL_ROOT_PASSWORD`. Luego ejecuta `docker compose logs backend`.

**La página responde 403 por CORS en producción.**
Nginx debe conservar el `Host`; revisa `proxy_set_header Host $http_host` en `KatEye-Front/nginx.conf`.

**Quiero revisar la salud del sistema.**
Visita `http://localhost:8080/actuator/health` o ejecuta `docker compose ps` para ver el estado de los contenedores.

## 9. Privacidad y seguridad

- La contraseña nunca se guarda en el navegador; solo se conserva el token JWT en `localStorage`.
- El token expira según lo informado por el backend y se elimina ante un `401`.
- Los secretos del entorno viven en `.env`, que no se versiona.
- Las imágenes y la API se sirven same-origin en producción, lo que reduce la exposición a CORS y XSS.

## 10. Paneles de administración y vendedor (F7–F10 implementados)

> **Estado:** F7–F10 implementadas: rutas protegidas, panel de pedidos, productos, pagos, usuarios y cambio de roles.

- **Administrador:** accede a `/admin` y gestiona productos, consulta pagos y revisa, desactiva o cambia el rol de los usuarios.
- **Cambio de roles:** el desplegable permite Cliente, Vendedor y Administrador. No puedes cambiar tu propio rol ni desactivar tu cuenta, y la tienda siempre debe conservar un administrador activo.
- **Vendedor:** accede a `/vendedor` y consulta los pedidos de la tienda con filtros por número, fecha, usuario o correo.
- **Usuario vendedor de prueba:** `vendedor@kateye.cl` / `Vend123!`.
- **Cliente:** no accede a ninguno de los dos paneles; si intenta abrir una ruta protegida, recibe una vista 403.
- **Seguridad:** el backend sigue validando el rol en cada endpoint; el panel solo organiza la interfaz.
