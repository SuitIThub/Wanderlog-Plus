#!/usr/bin/env bash
# Umzug, Prüfung (auf dem NEUEN Server): Sind die Daten unversehrt angekommen?
#
#   server/migrate-verify.sh [QUELLORDNER]     (Standard: ~/wlp-migration)
#
# Vergleicht das Volume wlp-data Datei für Datei (SHA-256, Größe, Besitzer, Rechte)
# mit dem Fingerabdruck, den migrate-export.sh auf dem alten Server erstellt hat,
# prüft jede SQLite-Datenbank (integrity_check, Fremdschlüssel, Zeilenzahl je
# Tabelle) und – falls der Server läuft – den Health-Endpunkt.
#
# Der Byte-Vergleich ist nur VOR dem ersten Start aussagekräftig (der Server
# schreibt danach in DB und Dateien). Läuft der Container, wird er für die
# Prüfung kurz gestoppt und danach wieder gestartet.
# Exit-Code 0 = alles in Ordnung, 1 = Abweichungen gefunden.
set -euo pipefail

cd "$(dirname "$(readlink -f "$0")")/.."   # Repo-Wurzel
src="$(readlink -f "${1:-$HOME/wlp-migration}")"
expected="$src/verify"
[ -f "$expected/manifest.txt" ] && [ -f "$expected/dbstats.txt" ] || {
  echo "Kein Fingerabdruck in $expected (von migrate-export.sh erzeugt) gefunden." >&2; exit 1; }

compose_files=(-f server/docker-compose.yml)
[ -f server/docker-compose.override.yml ] && compose_files+=(-f server/docker-compose.override.yml)
project="$(docker compose "${compose_files[@]}" config --format json | python3 -c 'import json,sys;print(json.load(sys.stdin)["name"])' 2>/dev/null || echo server)"
volume="${project}_wlp-data"
docker volume inspect "$volume" >/dev/null 2>&1 || { echo "Volume $volume fehlt." >&2; exit 1; }

fail=0
ok()  { echo "  OK    $*"; }
bad() { echo "  FEHLER $*"; fail=1; }

echo "==> 1/4 Archive (Prüfsummen der Übertragung)"
if [ -f "$src/SHA256SUMS" ]; then
  if (cd "$src" && sha256sum --quiet -c SHA256SUMS); then ok "Archive unbeschädigt übertragen"; else bad "Archive beschädigt"; fi
else
  echo "  –     $src/SHA256SUMS fehlt, übersprungen"
fi

was_running=0
if [ -n "$(docker compose "${compose_files[@]}" ps -q --status running server 2>/dev/null)" ]; then
  was_running=1
  echo "==> Server läuft – für die Prüfung kurz stoppen"
  docker compose "${compose_files[@]}" stop server >/dev/null
fi

echo "==> 2/4 Fingerabdruck des Volumes $volume erstellen (kann einige Minuten dauern)"
actual="$(mktemp -d)"
trap 'rm -rf "$actual"' EXIT
docker run --rm -v "$volume":/data:ro -v "$actual":/out \
  -v "$PWD/server/migrate-snapshot.sh":/snapshot.sh:ro -e OUT_OWNER="$(id -u):$(id -g)" alpine sh /snapshot.sh /out

echo "==> 3/4 Dateien vergleichen"
n_exp=$(grep -c '^F ' "$expected/manifest.txt" || true)
n_act=$(grep -c '^F ' "$actual/manifest.txt" || true)
if diff -q "$expected/manifest.txt" "$actual/manifest.txt" >/dev/null; then
  ok "alle $n_exp Dateien und Ordner identisch (Inhalt, Größe, Besitzer, Rechte)"
else
  bad "Abweichungen (erwartet $n_exp Dateien, vorhanden $n_act); erste Unterschiede (< alt, > neu):"
  diff "$expected/manifest.txt" "$actual/manifest.txt" | grep '^[<>]' | head -40 | sed 's/^/          /'
fi

echo "==> 4/4 Datenbank prüfen"
while IFS= read -r line; do
  case "$line" in
    *"integrity_check: ok") ok "${line#db }" ;;
    *integrity_check:*)     bad "${line#db }" ;;
    *"foreign_key_violations: 0") ok "${line#db }" ;;
    *foreign_key_violations:*)    bad "${line#db }" ;;
  esac
done < "$actual/dbstats.txt"
if diff -q "$expected/dbstats.txt" "$actual/dbstats.txt" >/dev/null; then
  ok "Zeilenzahl aller $(grep -c ' rows ' "$actual/dbstats.txt") Tabellen stimmt mit dem alten Server überein"
else
  bad "Datenbank-Kennzahlen weichen ab (< alt, > neu):"
  diff "$expected/dbstats.txt" "$actual/dbstats.txt" | grep '^[<>]' | sed 's/^/          /'
fi

if [ "$was_running" = 1 ]; then
  echo "==> Server wieder starten"
  docker compose "${compose_files[@]}" start server >/dev/null
fi

if [ -n "$(docker compose "${compose_files[@]}" ps -q --status running server 2>/dev/null)" ]; then
  echo "==> Health-Check"
  port="$(grep -E '^WLP_HOST_PORT=' server/.env | cut -d= -f2 || true)"
  for _ in $(seq 1 30); do
    curl -fs "http://localhost:${port:-8080}/api/health" >/dev/null && break
    sleep 2
  done
  if curl -fs "http://localhost:${port:-8080}/api/health" >/dev/null; then
    ok "http://localhost:${port:-8080}/api/health antwortet"
  else
    bad "Server antwortet nicht auf /api/health (Logs: docker compose -f server/docker-compose.yml logs server)"
  fi
fi

echo
if [ "$fail" = 0 ]; then echo "ERGEBNIS: Daten vollständig und unversehrt."; else echo "ERGEBNIS: Es gibt Abweichungen – siehe FEHLER oben."; fi
exit "$fail"
