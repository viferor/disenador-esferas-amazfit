#!/usr/bin/env bash
set -euo pipefail
R="${GITHUB_REPOSITORY}"
N="${GITHUB_RUN_NUMBER}"
F=$(date -u -d '+7 days' '+%Y-%m-%d %H:%M UTC')
git config user.name github-actions[bot]
git config user.email 41898282+github-actions[bot]@users.noreply.github.com
W=$(mktemp -d)
if git fetch -q origin qr 2>/dev/null; then git worktree add -q "$W" FETCH_HEAD; git -C "$W" checkout -q -B qr; else git worktree add -q --detach "$W"; git -C "$W" checkout -q --orphan qr; git -C "$W" rm -rqf . ; fi
mkdir -p "$W/img"
{ echo "# QR para instalar en el reloj"; echo; echo "Zepp > Perfil > reloj > Modo desarrollador > + > Scan. Caduca: $F."; echo; } > "$W/README.md"
while IFS= read -r b; do
f=$(printf %s "$b" | tr -c 'A-Za-z0-9_-' '_')
cp "/tmp/qr/$b.png" "$W/img/$N-$f.png"
{ echo "## $b (ejecución $N)"; echo; echo "![QR](img/$N-$f.png)"; echo; } >> "$W/README.md"
{ echo "## $b"; echo; echo "Caduca: $F"; echo; echo "![QR](https://raw.githubusercontent.com/$R/qr/img/$N-$f.png)"; echo; echo "[Abrir QR](https://github.com/$R/blob/qr/img/$N-$f.png) · [Página de QR](https://github.com/$R/tree/qr)"; echo; echo '`'"$(cat "/tmp/qr/$b.url")"'`'; echo; } >> "$GITHUB_STEP_SUMMARY"
done < /tmp/qr/lista
ls -1t "$W/img"/*.png 2>/dev/null | tail -n +21 | xargs -r rm -f
git -C "$W" add -A
git -C "$W" commit -qm "QR ejecución $N"
git -C "$W" push -q origin qr
