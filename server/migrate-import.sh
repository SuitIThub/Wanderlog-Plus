#!/usr/bin/env bash
# Umzug, Schritt 2 (auf dem NEUEN Server, im frisch geklonten Repo):
#
#   server/migrate-import.sh [QUELLORDNER]     (Standard: ~/wlp-migration)
#
# Erwartet die von migrate-export.sh erzeugten Dateien, stellt Konfiguration und
# Volume wieder her und startet den Server per deploy.sh-Logik (ohne git pull).
set -euo pipefail

cd "$(dirname "$(readlink -f "$0")")/.."   # Repo-Wurzel
src="$(readlink -f "${1:-$HOME/wlp-migration}")"

echo "==> Prüfsummen prüfen"
(cd "$src" && sha256sum -c SHA256SUMS)

docker ps >/dev/null || { echo "Docker nicht ohne sudo nutzbar (sudo usermod -aG docker \"$USER\", neu einloggen)." >&2; exit 1; }

echo "==> Lokale Konfiguration (.env, override, Caddyfile) wiederherstellen"
for f in server/.env server/docker-compose.override.yml server/Caddyfile; do
  if [ -e "$f" ]; then echo "Abbruch: $f existiert schon – bitte prüfen/entfernen." >&2; exit 1; fi
done
tar -xzf "$src/wlp-config.tar.gz"
chmod 600 server/.env

compose_files=(-f server/docker-compose.yml)
[ -f server/docker-compose.override.yml ] && compose_files+=(-f server/docker-compose.override.yml)
project="$(docker compose "${compose_files[@]}" config --format json | python3 -c 'import json,sys;print(json.load(sys.stdin)["name"])' 2>/dev/null || echo server)"
volume="${project}_wlp-data"

if docker volume inspect "$volume" >/dev/null 2>&1; then
  echo "Abbruch: Volume $volume existiert schon. Zum Überschreiben erst: docker volume rm $volume" >&2
  exit 1
fi

echo "==> Volume $volume anlegen und Daten einspielen"
docker volume create \
  --label com.docker.compose.project="$project" \
  --label com.docker.compose.volume=wlp-data \
  "$volume" >/dev/null
docker run --rm -v "$volume":/data -v "$src":/in:ro alpine \
  tar --numeric-owner -xzf /in/wlp-data.tar.gz -C /data

echo "==> Daten prüfen (vor dem ersten Start, damit der Byte-Vergleich aussagekräftig ist)"
if ! server/migrate-verify.sh "$src"; then
  echo "Abbruch: Prüfung fehlgeschlagen, Server wurde NICHT gestartet." >&2
  exit 1
fi

echo "==> Server bauen und starten"
docker compose "${compose_files[@]}" up -d --build
docker compose "${compose_files[@]}" ps

port="$(grep -E '^WLP_HOST_PORT=' server/.env | cut -d= -f2 || true)"
echo "==> Auf Health-Check warten"
for _ in $(seq 1 60); do
  curl -fs "http://localhost:${port:-8080}/api/health" >/dev/null && { echo "==> Fertig. Server läuft auf Port ${port:-8080}."; exit 0; }
  sleep 3
done
echo "Server antwortet nicht auf /api/health – Logs: docker compose -f server/docker-compose.yml logs server" >&2
exit 1
