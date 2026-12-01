#!/usr/bin/env bash
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"

STATE_DIR=".gates"
mkdir -p "$STATE_DIR"

log() { printf '[gate-9] %s\n' "$*"; }

if [ ! -f "$STATE_DIR/gate-8.ok" ]; then
  log "Ejecuta primero scripts/gate-8.sh"
  exit 2
fi

log "Revisando deuda técnica para F9"
scripts/check-deuda.sh 9

log "Ejecutando gate-lint"
scripts/gate-lint.sh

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
test -f KatEye-Front/src/views/admin/AdminProductos.jsx
test -f docs/memoria/mm_devFase9.md

date -u +"%Y-%m-%dT%H:%M:%SZ" > "$STATE_DIR/gate-9.ok"
log "G9 OK"
