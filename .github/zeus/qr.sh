#!/usr/bin/env bash
set -uo pipefail
RELOJ="${RELOJ:-Amazfit Active 3 Premium}"
H="$PWD/.github/zeus"
NOMBRE=$(node "$H/reloj.js" "$RELOJ")
echo "Reloj: $NOMBRE"
mkdir -p /tmp/qr
: > /tmp/qr/lista
ok=0
while IFS= read -r z; do
[ -f "$z" ] || continue
b=$(basename "$z" .zip)
w=$(mktemp -d)
unzip -q -o "$z" -d "$w"
a=$(find "$w" -maxdepth 3 -name app.json -not -path '*/node_modules/*' | head -1)
if [ -z "$a" ]; then echo "### ❌ $b: el zip no tiene app.json" >> "$GITHUB_STEP_SUMMARY"; continue; fi
p=$(dirname "$a")
out="/tmp/qr/$b.url"
rm -f "$out"
( cd "$p" && QR_OUT="$out" NODE_OPTIONS="--require $H/hook.js" timeout 300 zeus preview --target "$NOMBRE" < /dev/null ) 2>&1 | tee "/tmp/qr/$b.log"
if [ -s "$out" ]; then
npx --yes qrcode -w 600 -o "/tmp/qr/$b.png" "$(cat "$out")"
echo "$b" >> /tmp/qr/lista
ok=1
else
echo "### ❌ $b: zeus preview no dio QR" >> "$GITHUB_STEP_SUMMARY"
echo "Si el log habla de login o se quedó esperando, la sesión caducó: repite el paso del secreto ZEPP_SESION." >> "$GITHUB_STEP_SUMMARY"
echo '```' >> "$GITHUB_STEP_SUMMARY"; tail -n 30 "/tmp/qr/$b.log" | sed 's/\x1b\[[0-9;]*m//g' >> "$GITHUB_STEP_SUMMARY"; echo '```' >> "$GITHUB_STEP_SUMMARY"
fi
done < /tmp/qr/zips
[ "$ok" = 1 ]
