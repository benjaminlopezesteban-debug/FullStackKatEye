# Fase F7 — Base de paneles y control de acceso

| | |
|---|---|
| **Fase** | F7 |
| **Gate** | G7 |
| **Estado** | Cerrada (commit pendiente) |
| **Documento maestro** | `../../planificacion_desarrollo.md` |

## 1. Contexto

El frontend ya integra sesión JWT y conoce el rol del usuario, pero no existe una vista para el personal de la tienda. `App.jsx` solo tiene una ruta comodín con el texto “Esta página aún no se ha migrado” y no hay ningún guard de roles.

Esta fase crea la base compartida de los paneles de administración y vendedor: rutas protegidas, layout con panel lateral izquierdo, dashboard central y enlace de acceso desde el Header. No implementa todavía los módulos funcionales de productos, pagos, usuarios o pedidos.

## 2. Decisiones

- **D24:** los paneles usan rutas separadas `/admin` y `/vendedor`, con validación de rol en el frontend.
- **D25:** ambos paneles comparten un layout simple con sidebar izquierdo y contenido central, usando Bootstrap y los tokens existentes.
- **D18:** el usuario realiza el commit al cerrar la fase.
- **D20:** al finalizar la fase debe existir `docs/memoria/mm_devFase7.md`.
- **D23:** el gate es idempotente, verifica el gate anterior y deja evidencia en `.gates/gate-7.ok`.
- La seguridad real sigue en el backend; el guard del frontend solo evita mostrar rutas y mejora la experiencia.

## 3. Cambios a aplicar

### Frontend

1. Agregar las rutas anidadas:
   - `/admin` → `/admin/productos`, `/admin/pagos`, `/admin/usuarios`.
   - `/vendedor` → `/vendedor/pedidos`.
2. Crear `src/components/RutaProtegida.jsx`:
   - esperar `cargando` de `useSesion`;
   - redirigir a `/iniciar-sesion` si no hay sesión;
   - mostrar 403 si el rol no corresponde.
3. Crear `src/components/PanelLayout.jsx`:
   - sidebar con los apartados según el rol;
   - `<Outlet />` para el dashboard central;
   - navegación responsive con Bootstrap.
4. Crear `src/views/AccesoDenegado.jsx` con mensaje 403 y enlace al inicio.
5. Crear `src/utils/roles.js` para normalizar `"Administrador"`, `"Vendedor"` y sus variantes en mayúsculas.
6. Modificar `src/components/Header.jsx` para mostrar el enlace **Panel** solo a usuarios staff:
   - Administrador → `/admin/productos`.
   - Vendedor → `/vendedor/pedidos`.
7. Agregar estilos mínimos en `src/index.css` para el layout del panel.
8. Crear tests de `RutaProtegida`, `PanelLayout` y del enlace del Header.

### Documentación

1. Crear `docs/fases/F7-base-paneles.md`.
2. Crear `docs/memoria/mm_devFase7.md`.
3. Actualizar `docs/fases/INDICE.md`, `docs/ARQUITECTURA.md`, `docs/ERS-v2.md` y `planificacion_desarrollo.md`.

### Gate

1. Crear `scripts/gate-7.sh` con:
   - `set -euo pipefail` y `cd` a la raíz;
   - prerrequisito de G6;
   - `scripts/check-deuda.sh 7`;
   - `scripts/gate-lint.sh`;
   - tests de frontend con cobertura;
   - `npm run build`.
2. Agregar `gate-7` al `Makefile` y al bucle de `gate-all`.
3. Actualizar `scripts/install-hooks.sh` para aceptar fases de más de un dígito.

## 4. Consecuencias

- Los paneles quedan accesibles solo para los roles autorizados.
- Un cliente autenticado que intente entrar recibe una vista 403.
- La recarga de una ruta protegida no redirige mientras la sesión se está hidratando.
- Todavía no hay módulos funcionales; F8, F9 y F10 completan las vistas.

## 5. Gate G7 — Evidencia

```bash
cd TiendaKatEye

scripts/gate-7.sh

cd KatEye-Front
npm run test:run -- roles RutaProtegida PanelLayout Header App
npm run test:coverage
npm run build
```

Resultado esperado:

- `/admin` y `/vendedor` redirigen a login sin sesión.
- Un cliente autenticado recibe 403 en ambas rutas.
- Administrador y vendedor ven solo los apartados de su rol.
- El Header muestra **Panel** únicamente a staff.
- `scripts/gate-lint.sh` y `npm run build` terminan con exit 0.
- La cobertura se mantiene sobre los umbrales vigentes.
- `docs/memoria/mm_devFase7.md` existe y describe los archivos y acciones.
- Evidencia en `.gates/gate-7.ok`.

## 6. Registro de ejecución

- **Fecha:** 2026-11-30
- **Autor:** Benjamín López
- **Comandos ejecutados:** `scripts/gate-7.sh`; `npm run test:run -- roles RutaProtegida PanelLayout Header App`; `npm run test:coverage`; `npm run build`.
- **Resultado:** G7 OK. 26 archivos de test y 132 tests en verde; cobertura 89,71% líneas, 72,42% ramas, 82,59% funciones y 87,61% sentencias; lint, Checkstyle y build OK. Evidencia en `.gates/gate-7.ok`.
- **Desviaciones:** se agregaron `App.test.jsx` y vistas provisionales para los módulos de F8–F10; no se implementaron módulos funcionales ni cambios de backend.
- **Memoria:** `docs/memoria/mm_devFase7.md`
- **Commit sugerido:** `feat: agrega base de paneles y acceso por rol`
- **Commit realizado:** pendiente (lo realiza el usuario)

## 7. Pendientes para la siguiente fase

- Implementar en F8 el panel de pedidos del vendedor y `pedido.creado_en`.
- Reemplazar las vistas provisionales de productos, pagos y usuarios en F9 y F10.
- Mantener el backend como autoridad de permisos en cada módulo.
- Confirmar que la recarga de una ruta protegida conserva la sesión.
