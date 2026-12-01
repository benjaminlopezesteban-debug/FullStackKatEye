# Memoria de desarrollo — Fase 7

| | |
|---|---|
| **Fase** | F7 |
| **Gate** | G7 |
| **Estado** | Cerrada (commit pendiente) |
| **Documento de fase** | `../fases/F7-base-paneles.md` |

## Objetivo de la fase

Crear la base compartida de los paneles de administración y vendedor: rutas protegidas por rol, layout con sidebar y dashboard central, enlace de acceso desde el Header y vista 403. No incluye todavía los módulos funcionales.

## Archivos creados y modificados (en orden)

| # | Archivo | Acción | Qué hace |
|---|---|---|---|
| 1 | `KatEye-Front/src/utils/roles.js` | Creado | Normaliza `Administrador`/`Vendedor` y expone helpers de rol, staff y ruta del panel. |
| 2 | `KatEye-Front/src/components/RutaProtegida.jsx` | Creado | Espera la hidratación, redirige a login sin sesión y muestra 403 si el rol no corresponde. |
| 3 | `KatEye-Front/src/components/PanelLayout.jsx` | Creado | Sidebar por rol, encabezado del panel y `<Outlet />` central. |
| 4 | `KatEye-Front/src/views/AccesoDenegado.jsx` | Creado | Vista 403 con enlace de regreso al inicio. |
| 5 | `KatEye-Front/src/App.jsx` | Modificado | Agrega rutas `/admin` y `/vendedor`, redirecciones iniciales y vistas provisionales F8–F10. |
| 6 | `KatEye-Front/src/components/Header.jsx` | Modificado | Muestra el enlace **Panel** solo a administradores y vendedores. |
| 7 | `KatEye-Front/src/index.css` | Modificado | Estilos del sidebar, contenido, placeholder y vista 403. |
| 8 | `KatEye-Front/src/test/roles.test.js` | Creado | Prueba normalización y helpers de rol. |
| 9 | `KatEye-Front/src/test/RutaProtegida.test.jsx` | Creado | Prueba carga, redirección, 403 y acceso por rol. |
| 10 | `KatEye-Front/src/test/PanelLayout.test.jsx` | Creado | Prueba menús por rol, enlace activo y contenido central. |
| 11 | `KatEye-Front/src/test/App.test.jsx` | Creado | Prueba las rutas de panel de extremo a extremo con contextos simulados. |
| 12 | `KatEye-Front/src/test/Header.test.jsx` | Modificado | Agrega casos del enlace **Panel** para staff y no staff. |
| 13 | `scripts/gate-7.sh` | Creado | Gate de F7: deuda, lint, cobertura, build y evidencia `.gates/gate-7.ok`. |
| 14 | `Makefile` | Modificado | Agrega targets `gate-7`…`gate-10` y extiende `gate-all` hasta G7. |
| 15 | `scripts/check-deuda.sh` | Modificado | Acepta fases 0–10 y objetivos `F0`…`F10`. |
| 16 | `scripts/install-hooks.sh` | Modificado | Acepta ramas `fase-N` de más de un dígito. |
| 17 | `scripts/generar-cobertura.sh` | Modificado | Actualiza la referencia de gates y regenera `docs/cobertura.md`. |
| 18 | `docs/fases/F7-base-paneles.md` | Modificado | Registra el cierre y la evidencia real de G7. |
| 19 | `docs/memoria/mm_devFase7.md` | Modificado | Esta memoria con archivos, acciones y evidencia. |
| 20 | `docs/fases/INDICE.md` | Modificado | Marca F7 como cerrada y actualiza el estado de gates. |
| 21 | `docs/ARQUITECTURA.md` | Modificado | Versión 1.3 con archivos y rutas de F7; F8–F10 la actualizan a 1.4, 1.5 y 1.6. |
| 22 | `docs/cobertura.md` | Regenerado | Cobertura real posterior a F7. |
| 23 | `docs/ERS-v2.md` | Modificado | Agrega RF-39 a RF-43 y trazabilidad de F7–F10. |
| 24 | `planificacion_desarrollo.md` | Modificado | Incorpora D24–D29 y las fases F7–F10. |
| 25 | `docs/memoria/PLANTILLA.md` | Modificado | Extiende la plantilla de memoria hasta F10. |
| 26 | `docs/api-integracion.md` | Modificado | Documenta los endpoints previstos para F8 y F10. |
| 27 | `docs/manual-usuario.md` | Modificado | Registra el estado de F7 y los módulos pendientes. |
| 28 | `docs/fases/F6-release.md` | Modificado | Enlaza los paneles pendientes con F7–F10. |

## Acciones relevantes (en orden)

1. Se creó `roles.js` para normalizar roles en mayúsculas y resolver la ruta del panel.
2. Se implementó `RutaProtegida` con estados de carga, redirección a login y 403.
3. Se implementó `PanelLayout` con menús distintos para administrador y vendedor.
4. Se creó la vista `AccesoDenegado`.
5. Se agregaron las rutas anidadas `/admin/*` y `/vendedor/*` en `App.jsx`, con placeholders para F8–F10.
6. Se agregó el enlace **Panel** al Header solo para staff.
7. Se agregaron estilos de panel y se mantuvieron los tokens existentes.
8. Se agregaron tests de roles, guard, layout, rutas y Header.
9. Se creó `gate-7.sh`, se actualizaron `Makefile`, `check-deuda.sh` e `install-hooks.sh`.
10. Se ejecutó G7 con lint, Checkstyle, cobertura y build en verde.
11. Se actualizaron los documentos de fase, índice, arquitectura y cobertura.

## Evidencia del gate

- Comando ejecutado: `scripts/gate-7.sh`.
- Resultado: **G7 OK**.
- Artefacto: `.gates/gate-7.ok` con fecha `2026-11-30T23:09:05Z`.
- Tests: 26 archivos y 132 tests en verde.
- Cobertura: 89,71% líneas, 72,42% ramas, 82,59% funciones y 87,61% sentencias.
- Lint, Prettier, Checkstyle y `npm run build` en verde.

## Desviaciones y pendientes

- **Desviación:** `App.jsx` incluye vistas provisionales para productos, pagos, usuarios y pedidos; F8–F10 las reemplazan.
- **Desviación:** se agregó `App.test.jsx` para cubrir las rutas nuevas y sostener la cobertura.
- **Pendiente:** implementar F8 (panel de pedidos y `pedido.creado_en`).
- **Pendiente:** implementar F9 y F10 con sus módulos y gates.
- **Commit:** pendiente; lo realiza el usuario.
