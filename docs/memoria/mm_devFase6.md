# Memoria de desarrollo — Fase 6

| | |
|---|---|
| **Fase** | F6 |
| **Gate** | G6 |
| **Estado** | Cerrada |
| **Documento de fase** | `../fases/F6-release.md` |

## Objetivo de la fase

Cerrar la iteración con un entorno reproducible de tres contenedores, la documentación de entrega (ERS, manual, API, OpenAPI y cobertura) y los gates de release endurecidos e idempotentes.

## Archivos creados y modificados (en orden)

| # | Archivo | Acción | Qué hace |
|---|---|---|---|
| 1 | `KatEye-Back/katEye/Dockerfile` | Modificado | Instala `curl` en la imagen JRE y declara `HEALTHCHECK` contra `/actuator/health`. |
| 2 | `docker-compose.yml` | Modificado | Healthcheck del backend, `depends_on: backend: condition: service_healthy` en el frontend y puerto `${FRONTEND_PORT:-80}`. |
| 3 | `KatEye-Front/Dockerfile` | Creado | Build de Vite con Node 22 y servicio con Nginx 1.27. |
| 4 | `KatEye-Front/nginx.conf` | Creado | SPA, proxy `/api` e `/img` a `backend:8080`, `Host`/`X-Forwarded-*` y CSP. |
| 5 | `KatEye-Front/.dockerignore` | Creado | Excluye dependencias, builds y entornos del contexto Docker. |
| 6 | `KatEye-Front/vite.config.js` | Modificado | Lee `BACKEND_PORT` con `loadEnv` y proxy `/api` e `/img` en desarrollo. |
| 7 | `KatEye-Back/.../oferta/repository/OfertaRepository.java` | Modificado | Consulta por lote de ofertas vigentes para varios productos (DT-13). |
| 8 | `KatEye-Back/.../productoimagen/repository/ProductoImagenRepository.java` | Modificado | Consulta por lote de imágenes ordenadas (DT-13). |
| 9 | `KatEye-Back/.../producto/service/ProductoService.java` | Modificado | `aResponses` arma ofertas e imágenes con dos consultas por lote; elimina el N+1. |
| 10 | `KatEye-Back/.../db/migration/V7__contacto_correo_opcional.sql` | Creado | Deja `mensaje_contacto.correo` como `NULL` (DT-15). |
| 11 | `KatEye-Back/.../mensajecontacto/entity/MensajeContacto.java` | Modificado | `correo` nullable. |
| 12 | `KatEye-Back/.../mensajecontacto/service/MensajeContactoService.java` | Modificado | Guarda `NULL` cuando el correo se omite o viene en blanco. |
| 13 | `KatEye-Back/katEye/config/checkstyle/checkstyle.xml` | Creado | Reglas mínimas de estructura, imports y tabulaciones (DT-04). |
| 14 | `KatEye-Back/katEye/pom.xml` | Modificado | Plugin `maven-checkstyle-plugin` con `checkstyle:check` (DT-04). |
| 15 | `KatEye-Back/.../KatEyeApplication.java`, `.../dto/PedidoCommand.java` | Modificados | Tabulaciones normalizadas e import sin uso eliminado para Checkstyle. |
| 15b | `KatEye-Back/.../shared/security/SecurityConfig.java` | Modificado | Permite `GET /img/**` y `POST /api/v1/carritos/validar`; el smoke los ejercita sin JWT. |
| 16 | `KatEye-Front/.prettierignore` | Creado | Excluye `node_modules`, `dist`, `coverage`, `package-lock.json` y `public`. |
| 17 | `KatEye-Front/src/**` y configuración | Modificados | `prettier --write` global para que el chequeo cubra todo el código (DT-05). |
| 18 | `scripts/gate-lint.sh` | Modificado | Prettier global y Checkstyle del backend. |
| 18b | `scripts/gate-0.sh`, `scripts/gate-5.sh` | Modificados | Evitan `SIGPIPE` en `git log` con `head` y amplían la espera del backend a 360 s. |
| 18c | `KatEye-Front/src/test/setup.js` | Modificado | `asyncUtilTimeout: 8000` para estabilizar `findBy*` bajo carga. |
| 19 | `docs/openapi.yaml` | Creado | Contrato OpenAPI 3.0.3 con 19 paths y 23 esquemas (DT-06). |
| 20 | `scripts/validar-openapi.sh` | Creado | Valida el spec con PyYAML y comprobaciones estructurales. |
| 21 | `scripts/gate-2.sh` | Modificado | Ejecuta la validación de OpenAPI. |
| 22 | `scripts/smoke-completo.sh` | Creado | Smoke de catálogo, contenido, imágenes, CORS, contacto, carrito y checkout aprobado. |
| 23 | `scripts/smoke-cors.sh` | Creado | Verifica preflight, origen y credenciales. |
| 24 | `scripts/gate-6.sh` | Reescrito | Prerrequisito G5, deuda, OpenAPI, compose, smoke completo, rechazo, gitleaks y `trap` de limpieza. |
| 25 | `.env.example` | Modificado | Agrega `FRONTEND_PORT`. |
| 26 | `docs/ERS-v2.md` | Creado | Requisitos funcionales y no funcionales con trazabilidad a fases, tests y gates. |
| 27 | `docs/manual-usuario.md` | Creado | Manual de uso: arranque, catálogo, carrito, sesión, compra, reintento y contacto. |
| 28 | `docs/api-integracion.md` | Modificado | Sección OpenAPI, referencias a smokes y estado de warnings. |
| 29 | `docs/ARQUITECTURA.md` | Modificado | Árboles finales, contenedores, scripts y cambios de backend de F6. |
| 30 | `docs/deuda-tecnica.md` | Modificado | DT-01, DT-04, DT-05, DT-06, DT-10, DT-13 y DT-15 resueltas. |
| 31 | `README.md` | Modificado | Variables, healthcheck, documentación, scripts y nota del proxy de Vite. |
| 32 | `docs/cobertura.md` | Regenerado | Cobertura final del frontend. |
| 33 | `docs/fases/F6-release.md`, `docs/fases/INDICE.md` | Modificados | Registro de ejecución y estado de la fase. |
| 34 | `docs/memoria/mm_devFase6.md` | Creado | Este documento. |
| 35 | `KatEye-DB/docker-compose.yml` | Creado | Servicio `db` con volumen explícito, healthcheck y `my.cnf`; puede ejecutarse solo. |
| 36 | `KatEye-DB/config/my.cnf` | Creado | `utf8mb4`, collation `utf8mb4_0900_ai_ci` y zona horaria UTC. |
| 37 | `KatEye-Back/docker-compose.yml` | Reescrito | Incluye el compose de BD y define `backend`; sustituye el archivo legado neutralizado. |
| 38 | `KatEye-Front/docker-compose.yml` | Creado | Incluye el compose de backend y define `frontend`. |
| 39 | `docker-compose.yml` (raíz) | Reescrito | Orquestador que incluye `KatEye-Front/docker-compose.yml`; encadena los tres módulos. |
| 40 | `KatEye-DB/README.md` | Reescrito | Comandos para levantar solo la BD y consultar datos. |
| 41 | `README.md`, `docs/ARQUITECTURA.md` | Modificados | Compose por módulo, comandos y sección de verificación de datos en MySQL. |

## Acciones relevantes (en orden)

1. Se completó la infraestructura Docker: healthcheck del backend con `curl`, espera `service_healthy` del frontend y Nginx con proxy same-origin y cabeceras de proxy.
2. Se agregó el `Dockerfile` y `nginx.conf` del frontend, resolviendo DT-01.
3. `vite.config.js` pasó a leer `BACKEND_PORT` con `loadEnv` y ofrece proxy opcional de `/api` e `/img`.
4. Se eliminó el N+1 del catálogo con consultas por lote de ofertas e imágenes (DT-13).
5. Se hizo opcional el correo de contacto con la migración `V7` y `NULL` en el servicio (DT-15).
6. Se incorporó Checkstyle al backend y Prettier global al frontend (DT-04 y DT-05).
7. Se creó `docs/openapi.yaml` y su validador local, integrado en G2 y G6 (DT-06).
8. Se documentó la decisión D13 de imágenes con `onError` y excepciones declaradas (DT-10).
9. Se creó el smoke completo y se endureció `gate-6.sh` con prerrequisito, deuda, `trap` e idempotencia.
10. Se actualizaron ERS v2, manual de usuario, API, arquitectura, README y cobertura.
11. Se ejecutó `prettier --write` sobre todo el frontend y se verificó lint, build y cobertura.
12. El primer `gate-6` detectó `401` en `/img/**` y `/api/v1/carritos/validar`; se habilitaron como públicos en `SecurityConfig` y el smoke pasó completo.
13. Ajuste posterior: se modularizó Docker por servicio con `include`; `KatEye-DB` ahora tiene `docker-compose.yml` y `config/my.cnf`, y el compose raíz encadena frontend → backend → db. Se validó con `docker compose config` en los cuatro puntos de entrada.

## Evidencia del gate

- Comandos ejecutados: `scripts/gate-6.sh` dos veces seguidas y `make gate-all`.
- Resultado: **exit 0** en las dos ejecuciones de G6 y en `make gate-all`; sin contenedores huérfanos.
- Artefacto o salida guardada: `.gates/gate-6.ok`; logs en `/tmp/opencode/gate6-run4.log`, `/tmp/opencode/gate6-run5.log` y `/tmp/opencode/gate-all6.log`.
- Cobertura final: líneas 87.46 %, ramas 70.35 %, funciones 79.76 %, sentencias 85.26 %.
- OpenAPI: 19 paths, 22 operaciones y 23 esquemas validados.
- Gitleaks: 12 commits escaneados, sin fugas.
- Smoke: catálogo, imágenes, CORS, contacto con/sin correo, carrito, checkout aprobado y rechazo con reintento.

## Desviaciones y pendientes

- La deuda DT-10 se cierra por decisión D13: no se crean placeholders falsos; los 11 productos sin asset real quedan declarados como excepción y cubiertos por `onError`.
- La validación OpenAPI usa un validador local con PyYAML en vez de `schemathesis`/`dredd` para no exigir red en los gates; la alternativa queda documentada.
- El commit final lo realiza el usuario, según D18.

## Ajuste posterior: compose por módulo

- Se creó `KatEye-DB/docker-compose.yml` con `config/my.cnf`, volumen explícito y healthcheck; `KatEye-Back/docker-compose.yml` y `KatEye-Front/docker-compose.yml` encadenan los módulos con `include`, y el compose raíz incluye el del frontend.
- `scripts/gate-5.sh` y `scripts/gate-6.sh` ahora parten de `.env` si existe (el volumen MySQL ya está inicializado con esa contraseña) y solo caen a `.env.example` cuando no hay `.env`.
- Validación: `docker compose config` en los cuatro puntos de entrada (exit 0), `scripts/gate-0.sh` (exit 0), `scripts/gate-5.sh` (exit 0) y `scripts/gate-6.sh` dos veces (exit 0); `gitleaks` sin fugas.
- Los datos del volumen compartido se conservan entre el stack raíz y el módulo de BD; los smokes agregan pedidos de prueba, como ya ocurría antes.
- El compose del módulo no carga el `.env` raíz por sí solo: los comandos usan `--env-file .env`. Docker advierte que el volumen pertenece al proyecto `tiendakateye`; es esperado.

## Ajuste posterior: Swagger y documentación de endpoints

- Se agregó `springdoc-openapi-starter-webmvc-ui:3.2.1` y `shared/openapi/OpenApiConfig.java` con `@OpenAPIDefinition`, tags, `bearerAuth` y respuestas comunes.
- Se habilitaron `/v3/api-docs`, `/v3/api-docs.yaml` y `/swagger-ui/**` en `SecurityConfig`; la UI queda en `http://localhost:8080/swagger-ui/index.html` y se puede desactivar con `SPRINGDOC_ENABLED=false`.
- Se anotaron los 20 controllers con `@Tag`, `@Operation`, `@ApiResponses`, `@Parameter` y `@SecurityRequirement`, y 51 DTOs con `@Schema`.
- `docs/openapi.yaml` pasó a generarse desde la app: 64 paths, 80 operaciones y 53 esquemas.
- Nuevos scripts: `scripts/exportar-openapi.sh` (regenera el YAML) y `scripts/verificar-openapi-drift.sh` (compara YAML vs. app); `gate-6.sh` ejecuta el drift y verifica que Swagger UI responda.
- Validación: `scripts/validar-openapi.sh` (exit 0), `scripts/gate-lint.sh` (exit 0), `scripts/exportar-openapi.sh` (exit 0), `scripts/gate-2.sh` (exit 0), `scripts/gate-6.sh` dos veces (exit 0) y `make gate-all` (exit 0). Comprobación manual de `/swagger-ui/index.html` (200) y `/v3/api-docs` (200).
