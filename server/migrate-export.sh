#!/usr/bin/env bash
# Umzug, Schritt 1 (auf dem ALTEN Server): Daten + lokale Konfiguration exportieren.
#
#   server/migrate-export.sh [ZIELORDNER]      (Standard: ~/wlp-migration)
#
# Stoppt den Server-Container, damit die SQLite-Datenbank (WAL) konsistent ist,
# packt das Volume wlp-data (DB, files/, vault/, place-photos/ …) und die nicht
# versionierten Dateien (.env, docker-compose.override.yml, Caddyfile) ein.
# Der Container bleibt danach GESTOPPT, damit keine Änderungen mehr auf dem alten
# Server landen, die beim Umzug verloren gingen. Wieder starten (falls nötig):
#   docker compose -f server/docker-compose.yml -f server/docker-compose.override.yml start
set -euo pipefail

cd "$(dirname "$(readlink -f "$0")")/.."   # Repo-Wurzel
out="${1:-$HOME/wlp-migration}"
mkdir -p "$out"
out="$(readlink -f "$out")"

compose_files=(-f server/docker-compose.yml)
[ -f server/docker-compose.override.yml ] && compose_files+=(-f server/docker-compose.override.yml)

project="$(docker compose "${compose_files[@]}" config --format json | python3 -c 'import json,sys;print(json.load(sys.stdin)["name"])' 2>/dev/null || echo server)"
volume="${project}_wlp-data"
docker volume inspect "$volume" >/dev/null || { echo "Volume $volume nicht gefunden." >&2; exit 1; }

echo "==> Server-Container stoppen (Projekt: $project)"
docker compose "${compose_files[@]}" stop server

echo "==> Fingerabdruck der Daten für die spätere Prüfung erstellen (kann einige Minuten dauern)"
rm -rf "$out/verify"
docker run --rm -v "$volume":/data:ro -v "$out":/out \
  -v "$PWD/server/migrate-snapshot.sh":/snapshot.sh:ro -e OUT_OWNER="$(id -u):$(id -g)" alpine sh /snapshot.sh /out/verify
echo "    $(grep -c '^F ' "$out/verify/manifest.txt") Dateien erfasst; Datenbank:"
grep -v ' rows ' "$out/verify/dbstats.txt" | sed 's/^/      /'
grep -q 'integrity_check: ok$' "$out/verify/dbstats.txt" || echo "    WARNUNG: integrity_check meldet schon auf dem ALTEN Server Probleme!"

echo "==> Volume $volume nach $out/wlp-data.tar.gz packen (kann dauern)"
docker run --rm -v "$volume":/data:ro -v "$out":/out alpine \
  tar --numeric-owner -czf /out/wlp-data.tar.gz -C /data .

echo "==> Lokale Konfiguration packen"
cfg=()
for f in server/.env server/docker-compose.override.yml server/Caddyfile; do
  [ -f "$f" ] && cfg+=("$f")
done
tar -czf "$out/wlp-config.tar.gz" "${cfg[@]}"
chmod 600 "$out/wlp-config.tar.gz"   # enthält API-Keys und Tokens

(cd "$out" && sha256sum wlp-data.tar.gz wlp-config.tar.gz verify/manifest.txt verify/dbstats.txt > SHA256SUMS)

echo
echo "==> Fertig. Dateien in $out:"
ls -lh "$out"
echo
echo "Der Container ist gestoppt. Nächster Schritt: den Ordner auf den neuen Server kopieren, z. B."
echo "  rsync -avP $out/ BENUTZER@NEUER-SERVER:~/wlp-migration/"
