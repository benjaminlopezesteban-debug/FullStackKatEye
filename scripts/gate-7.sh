#!/usr/bin/env bash
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"

STATE_DIR=".gates"
mkdir -p "$STATE_DIR"

log() { printf '[gate-7] %s\n' "$*"; }

if [ ! -f "$STATE_DIR/gate-6.ok" ]; then
  log "Ejecuta primero scripts/gate-6.sh"
  exit 2
fi

log "Revisando deuda técnica para F7"
scripts/check-deuda.sh 7

log "Ejecutando gate-lint"
scripts/gate-lint.sh

log "Ejecutando tests del frontend con cobertura"
(
  cd KatEye-Front
  npm run test:coverage
)

log "Regenerando docs/cobertura.md"
scripts/generar-cobertura.sh

log "Compilando el frontend"
(
  cd KatEye-Front
  npm run build >/dev/null
)

log "Verificando documentación de la fase"
test -f docs/memoria/mm_devFase7.md

date -u +"%Y-%m-%dT%H:%M:%SZ" > "$STATE_DIR/gate-7.ok"
log "G7 OK"
