#!/usr/bin/env bash
set -euo pipefail

API_URL="${API_URL:-http://localhost:8080/api/v1}"
ORIGEN="${ORIGEN:-http://localhost:5173}"

log() { printf '[smoke-cors] %s\n' "$*"; }

cabeceras="$(curl -sS -D - -o /dev/null \
  -X OPTIONS "$API_URL/productos" \
  -H "Origin: $ORIGEN" \
  -H "Access-Control-Request-Method: GET" \
  -H "Access-Control-Request-Headers: Authorization")"

if ! grep -qi "^HTTP/.* 200" <<< "$cabeceras"; then
  log "ERROR: el preflight no respondió 200"
  exit 1
fi

if ! grep -qi "^access-control-allow-origin: $ORIGEN" <<< "$cabeceras"; then
  log "ERROR: falta Access-Control-Allow-Origin para $ORIGEN"
  exit 1
fi

if ! grep -qi '^access-control-allow-credentials: true' <<< "$cabeceras"; then
  log "ERROR: falta Access-Control-Allow-Credentials: true"
  exit 1
fi

log "preflight CORS OK para $ORIGEN"
