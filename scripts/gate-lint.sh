#!/usr/bin/env bash
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"

log() { printf '[gate-lint] %s\n' "$*"; }

if [ ! -d KatEye-Front/node_modules ]; then
  log "Instalando dependencias del frontend"
  (cd KatEye-Front && npm ci --no-audit --no-fund)
fi

log "ESLint (frontend)"
(
  cd KatEye-Front
  npx eslint "src/**/*.{js,jsx}" "eslint.config.js" "vite.config.js"
)

log "Prettier (todo el código y la configuración del frontend)"
(
  cd KatEye-Front
  npx prettier --check "src/**/*.{js,jsx,css}" "*.{js,json,html}"
)

log "Compilación y Checkstyle del backend"
mvn -q -DskipTests test-compile checkstyle:check -f KatEye-Back/katEye/pom.xml

log "gate-lint OK"
