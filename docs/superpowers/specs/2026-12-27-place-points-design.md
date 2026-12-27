# Punkte vor Ort aus Reels und von Hand — Design

Datum: 2026-12-27 · Branch `feat/reel-place-points` · Ziel-Version 0.95.0

## Ziel

Der Reel-Import ergänzt bei gespeicherten Orten bisher nur Text. Zeigt ein Reel eine Stelle an einem Ort (Eingang,
Aussichtspunkt, Stand), soll sie als Punkt vor Ort übernommen werden können. Außerdem soll man Punkte selbst anlegen.

## Ansätze

- **Eigenes Feld `SavedPlace.points` (gewählt):** getrennt von der Recherche (`dossier.pois`). Eine Recherche schreibt
  das ganze Dossier neu und läuft Minuten; was inzwischen angelegt wurde, bleibt so unberührt.
- In `dossier.pois` mit Herkunft-Markierung: ein Feld weniger, aber jede Stelle, die ein Dossier schreibt, müsste
  mischen, und gleichzeitige Änderungen gingen verloren.

## Verhalten

- `PlacePoints` (shared) führt beide Quellen zusammen: eigene zuerst, gleiche (Name oder Art und Lage) nur einmal.
- **Server:** `analyze` liefert je Ort `spots`; `locateSpots` sucht sie über den Ortsdienst, höchstens 3 km vom Ort. Ein
  Treffer auf den Ort selbst zählt als nicht gefunden. `ReelCandidate.reelPoints` trägt alle, ohne Position mit 0/0.
- **Auswertung:** jeder Punkt hat ein Häkchen; vorhandene sind gesperrt, bei „Nur erwähnt“ ist nichts vorausgewählt.
  Erst „Übernehmen“ schreibt. Ohne Position wird der Punkt eine Aussage (`place-facts`, bei neuen Orten „Gut zu wissen“).
- **Von Hand:** Suche oder langer Druck auf die Karte, dann Name, Art, Notiz. Eigene Punkte lassen sich ändern und
  löschen, die der Recherche nicht.

## Grenzen

- Legen beide Handys offline am selben Ort Punkte an, gewinnt beim Abgleich die spätere Liste (wie bei Tags und Links).
- Ältere Auswertungen enthalten keine Punkte.
