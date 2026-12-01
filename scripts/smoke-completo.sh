#!/usr/bin/env bash
set -euo pipefail

API_URL="${API_URL:-http://localhost/api/v1}"
ASSETS_URL="${ASSETS_URL:-http://localhost}"
ORIGEN_CORS="${ORIGEN_CORS:-http://localhost:5173}"
STAMP="$(date +%s)-$$"
TMP_DIR="$(mktemp -d)"

cleanup() { rm -rf "$TMP_DIR"; }
trap cleanup EXIT

log() { printf '[smoke-completo] %s\n' "$*"; }

json() {
  node -e '
    const fs = require("fs");
    const data = JSON.parse(fs.readFileSync(0, "utf8"));
    const ruta = process.argv[1].split(".");
    let valor = data;
    for (const parte of ruta) {
      if (valor === null || valor === undefined) break;
      valor = valor[parte];
    }
    if (valor === undefined) process.exit(1);
    if (valor === null) { process.stdout.write("null"); }
    else if (typeof valor === "object") { process.stdout.write(JSON.stringify(valor)); }
    else { process.stdout.write(String(valor)); }
  ' "$1"
}

assert_no_vacio() {
  if [ -z "$2" ] || [ "$2" = "null" ] || [ "$2" = "[]" ]; then
    log "ERROR: $1 vacío"
    exit 1
  fi
  log "$1 OK"
}

log "Catálogo"
productos="$(curl -fsS "$API_URL/productos")"
PRODUCTO_ID="$(json '0.id' <<< "$productos")"
IMAGEN_URL="$(json '0.imagenUrl' <<< "$productos")"
assert_no_vacio "productos" "$PRODUCTO_ID"

DISPONIBLE_ID="$(node -e '
  const fs = require("fs");
  const data = JSON.parse(fs.readFileSync(0, "utf8"));
  const producto = data.filter((p) => p.activo && p.stock > 0).sort((a, b) => b.stock - a.stock)[0];
  if (!producto) process.exit(1);
  process.stdout.write(String(producto.id));
' <<< "$productos")"

detalle="$(curl -fsS "$API_URL/productos/$PRODUCTO_ID")"
assert_no_vacio "detalle de producto" "$(json 'codigo' <<< "$detalle")"

relacionados="$(curl -fsS "$API_URL/productos/$PRODUCTO_ID/relacionados")"
log "relacionados: $(json 'length' <<< "$relacionados" 2>/dev/null || echo 0)"

log "Contenido y ubicación"
categorias="$(curl -fsS "$API_URL/categorias")"
assert_no_vacio "categorías" "$(json '0.id' <<< "$categorias")"
blogs="$(curl -fsS "$API_URL/blogs")"
assert_no_vacio "blogs" "$(json '0.slug' <<< "$blogs")"
REGION="$(json '0.codigo' <<< "$(curl -fsS "$API_URL/regiones")")"
assert_no_vacio "regiones" "$REGION"
comunas="$(curl -fsS "$API_URL/regiones/$REGION/comunas")"
assert_no_vacio "comunas" "$(json '0.codigo' <<< "$comunas")"

log "Imágenes servidas por el backend"
codigo_imagen="$(node -e '
  const fs = require("fs");
  const data = JSON.parse(fs.readFileSync(0, "utf8"));
  const producto = data.find((p) => p.imagenUrl && /kat-00(2|4|5)\.jpg$/.test(p.imagenUrl));
  process.stdout.write(producto ? producto.imagenUrl : "/img/productos/kat-004.jpg");
' <<< "$productos")"
codigo_http="$(curl -sS -o /dev/null -w '%{http_code}' "$ASSETS_URL$codigo_imagen")"
if [ "$codigo_http" != "200" ]; then
  log "ERROR: la imagen $codigo_imagen respondió $codigo_http"
  exit 1
fi
log "imagen $codigo_imagen OK (200)"

log "Preflight CORS"
cabeceras="$(curl -sS -D - -o /dev/null \
  -X OPTIONS "$API_URL/productos" \
  -H "Origin: $ORIGEN_CORS" \
  -H "Access-Control-Request-Method: GET")"
if ! grep -qi "^access-control-allow-origin: $ORIGEN_CORS" <<< "$cabeceras"; then
  log "ERROR: el preflight no devolvió Access-Control-Allow-Origin para $ORIGEN_CORS"
  exit 1
fi
log "preflight CORS OK"

log "Contacto (con y sin correo)"
curl -fsS -X POST "$API_URL/contacto" \
  -H "Content-Type: application/json" \
  --data "{\"nombre\":\"Smoke Test\",\"correo\":\"smoke@gmail.com\",\"comentario\":\"Mensaje con correo $STAMP\"}" \
  >/dev/null
sin_correo="$(curl -fsS -X POST "$API_URL/contacto" \
  -H "Content-Type: application/json" \
  --data "{\"nombre\":\"Smoke Test\",\"comentario\":\"Mensaje sin correo $STAMP\"}")"
if [ "$(json 'correo' <<< "$sin_correo")" != "null" ]; then
  log "ERROR: el contacto sin correo debía guardar null"
  exit 1
fi
log "contacto OK"

log "Validación de carrito"
validacion="$(curl -fsS -X POST "$API_URL/carritos/validar" \
  -H "Content-Type: application/json" \
  --data "{\"items\":[{\"productoId\":$DISPONIBLE_ID,\"cantidad\":1}]}")"
assert_no_vacio "carrito validado" "$(json 'total' <<< "$validacion")"

log "Checkout aprobado"
cat > "$TMP_DIR/checkout.json" <<EOF
{"items":[{"productoId":$DISPONIBLE_ID,"cantidad":1}],"tipoEntrega":"RETIRO","contactoNombre":"Smoke Completo","contactoCorreo":"smoke@gmail.com","contactoTelefono":"912345678","metodoPago":"TARJETA"}
EOF

checkout="$(curl -fsS -X POST "$API_URL/checkout" \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: smoke-completo-checkout-$STAMP" \
  --data @"$TMP_DIR/checkout.json")"
PEDIDO_ID="$(json 'pedidoId' <<< "$checkout")"
NUMERO="$(json 'numero' <<< "$checkout")"
assert_no_vacio "pedido creado" "$NUMERO"

pago="$(curl -fsS -X POST "$API_URL/pagos/simular" \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: smoke-completo-pago-$STAMP" \
  --data "{\"pedidoId\":$PEDIDO_ID,\"metodo\":\"TARJETA\"}")"
ESTADO_PAGO="$(json 'estado' <<< "$pago")"
if [ "$ESTADO_PAGO" != "APROBADA" ]; then
  log "ERROR: se esperaba APROBADA y se obtuvo $ESTADO_PAGO"
  exit 1
fi
log "pago $NUMERO APROBADA"

pedido="$(curl -fsS "$API_URL/pedidos/$NUMERO/invitado?correo=smoke@gmail.com")"
ESTADO_PEDIDO="$(json 'estado' <<< "$pedido")"
if [ "$ESTADO_PEDIDO" != "PAGADO" ]; then
  log "ERROR: el pedido $NUMERO quedó en estado $ESTADO_PEDIDO"
  exit 1
fi
log "pedido $NUMERO en estado $ESTADO_PEDIDO"

log "smoke completo OK"
