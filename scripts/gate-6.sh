#!/usr/bin/env bash
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"

STATE_DIR=".gates"
mkdir -p "$STATE_DIR"

log() { printf '[gate-6] %s\n' "$*"; }

if [ ! -f "$STATE_DIR/gate-5.ok" ]; then
  log "Ejecuta primero scripts/gate-5.sh"
  exit 2
fi

log "Revisando deuda técnica para F6"
scripts/check-deuda.sh 6

log "Reconciliando imágenes de producto"
scripts/check-imagenes.sh

log "Validando docs/openapi.yaml"
scripts/validar-openapi.sh

# El volumen MySQL se comparte con el entorno local. Si existe .env, se usa su
# contraseña (la del volumen ya inicializado); si no, se parte de .env.example.
env_base=".env.example"
if [ -f .env ]; then
  env_base=".env"
fi

tmp_env="$(mktemp)"
sed \
  -e 's/^JWT_SECRET=.*/JWT_SECRET=gate6-secret-0123456789abcdef0123456789abcdef/' \
  -e 's/^BACKEND_PORT=.*/BACKEND_PORT=18080/' \
  -e 's/^FRONTEND_PORT=.*/FRONTEND_PORT=18081/' \
  "$env_base" > "$tmp_env"

compose=(docker compose --env-file "$tmp_env" -f docker-compose.yml)
compose_rechazo=(docker compose --env-file "$tmp_env" -f docker-compose.yml -f docker-compose.rechazo.yml)

cleanup() {
  log "Limpiando contenedores y huérfanos"
  "${compose[@]}" down --remove-orphans >/dev/null 2>&1 || true
  "${compose_rechazo[@]}" down --remove-orphans >/dev/null 2>&1 || true
  rm -f "$tmp_env"
}
trap cleanup EXIT

esperar_backend() {
  local puerto="$1"
  for intento in $(seq 1 180); do
    if curl -fsS "http://localhost:${puerto}/actuator/health" >/dev/null 2>&1; then
      return 0
    fi
    sleep 2
  done
  log "ERROR: el backend no respondió a tiempo en el puerto ${puerto}"
  return 1
}

esperar_frontend() {
  local url="$1"
  for intento in $(seq 1 60); do
    if curl -fsS "$url" >/dev/null 2>&1; then
      return 0
    fi
    sleep 2
  done
  log "ERROR: el frontend no respondió a tiempo en ${url}"
  return 1
}

log "Validando docker-compose.yml"
"${compose[@]}" config >/dev/null

log "Levantando el entorno completo (db, backend y frontend)"
"${compose[@]}" up --build -d

log "Esperando al backend y al frontend"
esperar_backend 18080
esperar_frontend "http://localhost:18081/api/v1/productos"

log "Verificando que docs/openapi.yaml no tenga drift con la app"
scripts/verificar-openapi-drift.sh "http://localhost:18080/v3/api-docs.yaml" docs/openapi.yaml

log "Verificando Swagger UI"
curl -fsSL -o /dev/null "http://localhost:18080/swagger-ui/index.html"

log "Ejecutando smoke completo a través de Nginx"
API_URL="http://localhost:18081/api/v1" \
  ASSETS_URL="http://localhost:18081" \
  scripts/smoke-completo.sh

log "Verificando preflight CORS"
API_URL="http://localhost:18081/api/v1" scripts/smoke-cors.sh

log "Deteniendo el entorno aprobado"
"${compose[@]}" down --remove-orphans

log "Levantando el override de pago rechazado"
"${compose_rechazo[@]}" up --build -d db backend
esperar_backend 18080

log "Ejecutando smoke de pago rechazado y reintento"
API_URL="http://localhost:18080/api/v1" scripts/smoke-checkout.sh

log "Deteniendo el override de pago rechazado"
"${compose_rechazo[@]}" down --remove-orphans

log "Ejecutando gitleaks"
gitleaks detect --source . --no-banner --redact

log "Verificando documentación de cierre"
test -f docs/openapi.yaml
test -f docs/ERS-v2.md
test -f docs/manual-usuario.md
test -f docs/api-integracion.md
test -f docs/cobertura.md
test -f docs/memoria/mm_devFase6.md

date -u +"%Y-%m-%dT%H:%M:%SZ" > "$STATE_DIR/gate-6.ok"
log "G6 OK"
