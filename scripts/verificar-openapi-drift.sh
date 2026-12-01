#!/usr/bin/env bash
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"

URL="${1:-http://localhost:18080/v3/api-docs.yaml}"
SPEC="${2:-docs/openapi.yaml}"
GENERADO="$(mktemp)"
trap 'rm -f "$GENERADO"' EXIT

if [ ! -f "$SPEC" ]; then
  printf 'ERROR: falta %s\n' "$SPEC" >&2
  exit 1
fi

curl -fsS "$URL" > "$GENERADO"

python3 - "$SPEC" "$GENERADO" <<'PY'
import sys

try:
    import yaml
except ImportError:
    raise SystemExit("ERROR: se requiere PyYAML para comparar OpenAPI")

commit, generado = sys.argv[1], sys.argv[2]
with open(commit, encoding="utf-8") as archivo:
    a = yaml.safe_load(archivo)
with open(generado, encoding="utf-8") as archivo:
    b = yaml.safe_load(archivo)

metodos = {"get", "post", "put", "patch", "delete", "options", "head", "trace"}


def normalizar(ruta):
    for prefijo in ("/api/v1", "/api"):
        if ruta.startswith(prefijo):
            return ruta[len(prefijo):] or "/"
    return ruta


def operaciones(spec):
    resultado = set()
    for ruta, contenido in (spec.get("paths") or {}).items():
        if not isinstance(contenido, dict):
            continue
        for metodo in contenido:
            if metodo.lower() in metodos:
                resultado.add(f"{metodo.upper()} {normalizar(ruta)}")
    return resultado


a_ops = operaciones(a)
b_ops = operaciones(b)

faltan = sorted(a_ops - b_ops)
sobran = sorted(b_ops - a_ops)
if faltan or sobran:
    if faltan:
        print("ERROR: operaciones en el YAML que no genera la app:")
        for op in faltan:
            print("  -", op)
    if sobran:
        print("ERROR: operaciones generadas por la app que faltan en el YAML:")
        for op in sobran:
            print("  -", op)
    raise SystemExit(1)

print(f"OpenAPI sin drift: {len(a_ops)} operaciones coinciden.")
PY
