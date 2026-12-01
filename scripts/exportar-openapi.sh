#!/usr/bin/env bash
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"

SPEC="docs/openapi.yaml"
KEEP=0
if [ "${1:-}" = "--keep" ]; then
  KEEP=1
fi

log() { printf '[openapi] %s\n' "$*"; }

env_base=".env.example"
if [ -f .env ]; then
  env_base=".env"
fi

tmp_env="$(mktemp)"
sed \
  -e 's/^JWT_SECRET=.*/JWT_SECRET=openapi-secret-0123456789abcdef0123456789abcdef/' \
  -e 's/^BACKEND_PORT=.*/BACKEND_PORT=18080/' \
  -e 's/^FRONTEND_PORT=.*/FRONTEND_PORT=18081/' \
  "$env_base" > "$tmp_env"

compose=(docker compose --env-file "$tmp_env" -f docker-compose.yml)

cleanup() {
  if [ "$KEEP" -eq 0 ]; then
    log "Deteniendo db y backend"
    "${compose[@]}" down --remove-orphans >/dev/null 2>&1 || true
  fi
  rm -f "$tmp_env"
}
trap cleanup EXIT

log "Levantando db y backend"
"${compose[@]}" up --build -d db backend

log "Esperando al backend"
for intento in $(seq 1 180); do
  if curl -fsS "http://localhost:18080/actuator/health" >/dev/null 2>&1; then
    break
  fi
  if [ "$intento" -eq 180 ]; then
    log "ERROR: el backend no respondió a tiempo"
    exit 1
  fi
  sleep 2
done

log "Descargando el contrato generado"
curl -fsS "http://localhost:18080/v3/api-docs.yaml" > "$SPEC"
scripts/validar-openapi.sh

log "Contrato actualizado en $SPEC"
if [ "$KEEP" -eq 1 ]; then
  log "El entorno queda levantado (--keep)"
fi
