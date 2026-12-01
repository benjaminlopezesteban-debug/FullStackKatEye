#!/usr/bin/env bash
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"

SPEC="docs/openapi.yaml"

if [ ! -f "$SPEC" ]; then
  printf 'ERROR: falta %s\n' "$SPEC" >&2
  exit 1
fi

python3 - "$SPEC" <<'PY'
import sys

try:
    import yaml
except ImportError:
    raise SystemExit("ERROR: se requiere PyYAML (pip install pyyaml) para validar OpenAPI")

ruta = sys.argv[1]
with open(ruta, encoding="utf-8") as archivo:
    spec = yaml.safe_load(archivo)

if not isinstance(spec, dict):
    raise SystemExit("ERROR: el documento OpenAPI no es un objeto YAML")

version = str(spec.get("openapi", ""))
if not version.startswith("3."):
    raise SystemExit(f"ERROR: se esperaba OpenAPI 3.x y se encontró '{version}'")

info = spec.get("info") or {}
for campo in ("title", "version"):
    if not info.get(campo):
        raise SystemExit(f"ERROR: falta info.{campo}")

paths = spec.get("paths")
if not isinstance(paths, dict) or not paths:
    raise SystemExit("ERROR: el documento no declara paths")


def normalizar(ruta):
    for prefijo in ("/api/v1", "/api"):
        if ruta.startswith(prefijo):
            return ruta[len(prefijo):] or "/"
    return ruta


normalizadas = {normalizar(ruta) for ruta in paths}

requeridos = {
    "/productos",
    "/productos/{id}",
    "/productos/{id}/relacionados",
    "/categorias",
    "/blogs",
    "/blogs/{slug}",
    "/regiones",
    "/regiones/{codigo}/comunas",
    "/auth/registro",
    "/auth/login",
    "/auth/logout",
    "/usuarios/me",
    "/contacto",
    "/carritos/validar",
    "/checkout",
    "/pagos/simular",
    "/pagos/{numero}/reintentar",
    "/pedidos",
    "/pedidos/{numero}/invitado",
    "/pagos",
    "/roles",
    "/usuarios",
    "/usuarios/{id}/rol",
}
faltantes = sorted(requeridos - normalizadas)
if faltantes:
    raise SystemExit("ERROR: faltan paths en OpenAPI: " + ", ".join(faltantes))

metodos = {"get", "post", "put", "patch", "delete", "options", "head", "trace"}
operaciones = 0
sin_metadatos = []
for ruta, contenido in paths.items():
    if not isinstance(contenido, dict):
        raise SystemExit(f"ERROR: {ruta} no declara operaciones")
    for metodo, operacion in contenido.items():
        if metodo.lower() not in metodos:
            continue
        operaciones += 1
        if not isinstance(operacion, dict):
            raise SystemExit(f"ERROR: {metodo.upper()} {ruta} no es un objeto")
        if "responses" not in operacion:
            raise SystemExit(f"ERROR: {metodo.upper()} {ruta} no declara responses")
        for campo in ("operationId", "summary", "description", "tags"):
            if not operacion.get(campo):
                sin_metadatos.append(f"{metodo.upper()} {ruta} ({campo})")

if sin_metadatos:
    raise SystemExit("ERROR: operaciones sin metadatos: " + "; ".join(sin_metadatos))

componentes = spec.get("components") or {}
esquemas = componentes.get("schemas") or {}
if not esquemas:
    raise SystemExit("ERROR: el documento no declara components.schemas")

for nombre, esquema in esquemas.items():
    if not isinstance(esquema, dict):
        raise SystemExit(f"ERROR: el esquema {nombre} no es un objeto")

print(f"OpenAPI OK: {len(paths)} paths, {operaciones} operaciones, {len(esquemas)} esquemas.")
PY

printf 'Validación OpenAPI OK (%s)\n' "$SPEC"
