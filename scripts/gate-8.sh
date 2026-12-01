#!/usr/bin/env bash
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"

STATE_DIR=".gates"
mkdir -p "$STATE_DIR"

log() { printf '[gate-8] %s\n' "$*"; }

if [ ! -f "$STATE_DIR/gate-7.ok" ]; then
  log "Ejecuta primero scripts/gate-7.sh"
  exit 2
fi

log "Revisando deuda técnica para F8"
scripts/check-deuda.sh 8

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
test -f KatEye-Back/katEye/src/main/resources/db/migration/V8__pedido_creado_en.sql
test -f KatEye-Front/src/views/vendedor/PedidosVendedor.jsx
test -f docs/memoria/mm_devFase8.md

date -u +"%Y-%m-%dT%H:%M:%SZ" > "$STATE_DIR/gate-8.ok"
log "G8 OK"
