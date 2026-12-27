# To-dos: was wir auf der Reise machen wollen (0.92.0)

## Warum

Vorhaben wie „Melonpan probieren“ oder „Ekiben für die Fahrt kaufen“ sind kein Ort und kein fester Programmpunkt. Bisher
gibt es dafür keinen Platz: Notizen sind in der App nur lesbar, und in Tagesnotizen gehen solche Dinge unter.

## Ziele

- Eine gemeinsame Liste (Mehr → Reise → To-dos): Titel, abhaken, ausklappen; darin Beschreibung (Markdown), Bilder und
  Verknüpfungen zu Orten, Tagen, Unterkünften, Zügen und Flügen.
- Ein verknüpfter Punkt steht **auch beim Ziel**, im Bereich Notizen, und lässt sich dort abhaken und ausklappen.
- Im Notizbereich eines Ziels kann man einen Punkt direkt anlegen; er ist dann automatisch mit dem Ziel verknüpft.
- Der Chat kennt alle Punkte und schlägt neue, Änderungen und Abhaken als Karte vor.

## Nicht-Ziele / Anti-Ziele

- Keine Erinnerungen, Fälligkeiten, Zuständigkeiten.
- Der Chat ändert nie etwas ungefragt: Erst der Tipp auf die Karte schreibt.
- Löschen per Chat gibt es nicht.

## Ansätze (Chat)

- **Karte mit „Anlegen“ (gewählt):** wie bei Orten und Tagesplänen; nichts landet ungefragt in der Liste.
- **Direkt anlegen mit „Rückgängig“:** ein Tipp weniger, aber Missverständnisse stehen sofort bei beiden.

## Daten (shared)

- Neuer Typ `TODO` → `Todo(id, title, body, doneAt, sortKey, links)`. Erledigt heißt `doneAt != null` (ein Feld, damit
  Haken und Zeitpunkt beim Zusammenführen nicht auseinanderlaufen).
- `links: List<GuideTarget>` – die vorhandene Zielangabe der Guides (PLACE = gespeicherter Ort, DAY = Datum).
- Bilder sind Fotos (`Attachment`, `kind = photo`) mit `targetType = TODO`; Sync und Offline-Ansicht wie überall.
- Reihenfolge: offene nach `sortKey`, erledigte nach Zeitpunkt, neueste zuerst.
- Links auf gelöschte Ziele werden nicht angezeigt. Beim Zusammenlegen von Fahrten und bei „Verbindung ändern“ ziehen die
  Links auf die verbleibende Fahrt um (wie Anhänge beim Zusammenlegen).
- Löschen eines Punkts löscht auch seine Bilder.

## App

- To-dos-Seite: offene Punkte, „Erledigt (n)“ eingeklappt, „+“. Menü je Punkt: Bearbeiten, nach oben/unten, Löschen
  (mit Rückfrage).
- Bearbeiten im Bottom Sheet: Titel (Pflicht), Beschreibung, Verknüpfungen. Das Ziel wählt man mit der Suche der
  „@“-Erwähnungen, gefiltert nach Art. Bilder fügt man am gespeicherten Punkt hinzu.
- Abschnitt „To-dos“ auf Tag (Notizen), Ort (Notiz), Unterkunft, Zug und Flug (unter Notiz).

## Chat

- Die Liste mit ids, Status, Beschreibung und Verknüpfungen steht im zwischengespeicherten Teil des Prompts.
- Werkzeug `show_todo_cards`: Karten zum Anlegen, Ändern, Abhaken und Wieder-Öffnen. Unbekannte Ziele oder Punkte werden
  abgelehnt bzw. gemeldet.
- Die id eines angelegten Punkts wird aus Nachricht und Kartennummer abgeleitet: Tippt ihr beide auf dieselbe Karte,
  entsteht nur ein Punkt, und die Karte zeigt auf beiden Handys „Angelegt“.

## Umstellung

Erst den Server aktualisieren, dann beide Apps: Ein alter Server lehnt den neuen Typ ab. Eine alte App überspringt ihn.
