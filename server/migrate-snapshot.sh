#!/bin/sh
# Hilfsskript für migrate-export.sh / migrate-verify.sh – läuft IM alpine-Container,
# nicht direkt aufrufen. Erwartet das Daten-Volume unter /data (read-only genügt)
# und schreibt nach $1:
#   manifest.txt  – jede Datei/jeder Ordner mit Besitzer, Rechten, Größe, SHA-256
#   dbstats.txt   – SQLite integrity_check und Zeilenzahl jeder Tabelle je Datenbank
set -eu
out="$1"
mkdir -p "$out"
cd /data

LC_ALL=C
export LC_ALL

{
  find . -type d | sort | while IFS= read -r p; do
    echo "D $(stat -c '%u:%g %a' "$p") $p"
  done
  find . -type l | sort | while IFS= read -r p; do
    echo "L $(stat -c '%u:%g' "$p") $(readlink "$p") $p"
  done
  find . -type f | sort | while IFS= read -r p; do
    echo "F $(stat -c '%u:%g %a %s' "$p") $(sha256sum "$p" | cut -d' ' -f1) $p"
  done
} > "$out/manifest.txt"

apk add --no-cache sqlite >/dev/null
tmp="$(mktemp -d)"
: > "$out/dbstats.txt"
find . -type f \( -name '*.db' -o -name '*.sqlite' -o -name '*.sqlite3' \) | sort | while IFS= read -r db; do
  # Auf einer Kopie arbeiten (Volume bleibt unangetastet); die WAL-Datei mitnehmen,
  # damit noch nicht zurückgeschriebene Änderungen mitgezählt werden.
  rm -f "$tmp"/copy*
  cp "$db" "$tmp/copy.db"
  [ -f "$db-wal" ] && cp "$db-wal" "$tmp/copy.db-wal"
  echo "db $db integrity_check: $(sqlite3 "$tmp/copy.db" 'PRAGMA integrity_check;' | tr '\n' ' ' | sed 's/ $//')" >> "$out/dbstats.txt"
  echo "db $db foreign_key_violations: $(sqlite3 "$tmp/copy.db" 'PRAGMA foreign_key_check;' | wc -l)" >> "$out/dbstats.txt"
  sqlite3 "$tmp/copy.db" "SELECT name FROM sqlite_master WHERE type='table' ORDER BY name;" | while IFS= read -r t; do
    q=$(printf '%s' "$t" | sed 's/"/""/g')
    echo "db $db rows $t: $(sqlite3 "$tmp/copy.db" "SELECT count(*) FROM \"$q\";")" >> "$out/dbstats.txt"
  done
done
rm -rf "$tmp"
# Ergebnis dem aufrufenden Benutzer überlassen (Container läuft als root).
[ -n "${OUT_OWNER:-}" ] && chown -R "$OUT_OWNER" "$out" || true
