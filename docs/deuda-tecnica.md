# Deuda técnica — TiendaKatEye

> Registro vivo. Cada desviación detectada en una fase se anota aquí con su **fase objetivo**. Al abrir y cerrar una fase se ejecuta `scripts/check-deuda.sh <fase>`; si hay deuda **Abierta** cuya fase objetivo ya venció, el gate de esa fase falla. Cerrar una deuda exige cambiarla a **Resuelta** y dejar la evidencia en la memoria de la fase.

| ID | Origen | Descripción | Impacto | Fase objetivo | Estado |
|---|---|---|---|---|---|
| DT-01 | F0 | Falta `Dockerfile` y `nginx.conf` del frontend; el compose declara `build: ./KatEye-Front`. | Se agregaron `KatEye-Front/Dockerfile`, `nginx.conf` y `.dockerignore`; el frontend espera `backend` sano. | F6 | Resuelta |
| DT-02 | F1 | Cobertura por debajo de líneas 80 / ramas 70. | Se alcanzaron líneas 87.5 % y ramas 70.35 % en F5; umbrales 87/70/79/85. | F6 | Resuelta |
| DT-03 | F1 | `src/App.test.js` (andamiaje CRA) quedaba excluido de Vitest; se retiró junto con el andamiaje CRA. | Se pierde un test del `App.js` legado, que no es la app real. | F3 | Resuelta |
| DT-04 | F1 | El “linter” del backend es `mvn test-compile`; no hay Spotless/Checkstyle. | Se agregó Checkstyle (estructura, imports y tabulaciones) y `gate-lint.sh` lo ejecuta. | F6 | Resuelta |
| DT-05 | F1 | Prettier solo revisa archivos nuevos y de configuración. | `gate-lint.sh` ejecuta `prettier --check` sobre todo `src/`, la configuración y `index.html`. | F6 | Resuelta |
| DT-06 | F2 | No se generó `docs/openapi.yaml`; la matriz de contract tests es la referencia. | Se agregó springdoc 3.2.1 con Swagger UI y `OpenApiConfig`; `docs/openapi.yaml` se genera desde los 20 controllers (80 operaciones) y `scripts/validar-openapi.sh` lo valida en G2 y G6. | F6 | Resuelta |
| DT-07 | F2 | `SesionProvider` y `usuarios.js` estaban simulados. | Se reemplazaron por `/auth/*` y `/usuarios/me` en F4. | F4 | Resuelta |
| DT-08 | F2 | El carrito guardaba un snapshot sin reconciliar con el catálogo. | En F5 se reconcilia al montar, usa precio/stock vigentes y migra a `kateye_carrito_v2`; el snapshot queda como caché local. | F5 | Resuelta |
| DT-09 | F2 | El Header usaba categorías legadas; ahora consume `GET /categorias` y enlaza por slug. | La navegación por categoría del backend se completa en F3. | F3 | Resuelta |
| DT-10 | F2 | Solo 4 productos tienen imagen real; 11 se cubren con `onError`. | Por decisión D13 no se crean placeholders falsos; `check-imagenes.sh` exige que cada faltante esté declarado como excepción. | F6 | Resuelta |
| DT-11 | F2 | `Inicio` no tenía test propio; se agregó `Inicio.test.jsx` con MSW. | Menor cobertura de la vista de inicio. | F3 | Resuelta |
| DT-12 | F2 | Los espejos `mi-proyecto` y `KatEyeBackEnd` conservaban cambios de F1 sin commitear. | Riesgo de deriva entre monorepo y espejos. | F3 | Resuelta |
| DT-13 | F2 | `ProductoService.listar` resuelve oferta e imagen por producto (N+1). | `aResponses` carga ofertas e imágenes por lote con `findVigentesPorProductos` y `findByProductoIdIn...`. | F6 | Resuelta |
| DT-14 | F3 | El checkout y los pagos del frontend estaban simulados. | Se reemplazaron por `/checkout`, `/pagos/simular` y `/pagos/{numero}/reintentar` en F5. | F5 | Resuelta |
| DT-15 | F4 | `mensaje_contacto.correo` sigue `NOT NULL`; el correo opcional se guarda como cadena vacía. | La migración `V7` deja la columna `NULL` y el servicio guarda `NULL` cuando no se informa correo. | F6 | Resuelta |
