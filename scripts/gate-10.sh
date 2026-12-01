#!/usr/bin/env bash
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"

STATE_DIR=".gates"
mkdir -p "$STATE_DIR"

log() { printf '[gate-10] %s\n' "$*"; }

if [ ! -f "$STATE_DIR/gate-9.ok" ]; then
  log "Ejecuta primero scripts/gate-9.sh"
  exit 2
fi

log "Revisando deuda técnica para F10"
scripts/check-deuda.sh 10

log "Ejecutando gate-lint"
scripts/gate-lint.sh

log "Ejecutando tests del backend"
mvn -q test -f KatEye-Back/katEye/pom.xml

log "Ejecutando tests del frontend con cobertura"
(
  cd KatEye-Front
  npm run test:coverage
)

log "Regenerando docs/cobertura.md"
scripts/generar-cobertura.sh

log "Validando docs/openapi.yaml"
scripts/validar-openapi.sh

log "Compilando el frontend"
(
  cd KatEye-Front
  npm run build >/dev/null
)

log "Verificando artefactos de la fase"
test -f KatEye-Back/katEye/src/main/resources/db/migration/V9__pago_fecha.sql
test -f KatEye-Back/katEye/src/main/resources/db/migration/V10__seed_vendedor.sql
test -f KatEye-Front/src/views/admin/AdminPagos.jsx
test -f KatEye-Front/src/views/admin/AdminUsuarios.jsx
test -f docs/memoria/mm_devFase10.md

date -u +"%Y-%m-%dT%H:%M:%SZ" > "$STATE_DIR/gate-10.ok"
log "G10 OK"
