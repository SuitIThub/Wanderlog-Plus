# Changelog

Jede Version bekommt hier einen Abschnitt `## <versionName>`. Die GitHub-Action übernimmt ihn als Release-Text, und die
App zeigt ihn beim Update an. Fehlt der Abschnitt, stehen dort die Commit-Titel seit dem letzten Release.

## 0.95.0

- **Punkte vor Ort aus Reels:** Zeigt ein Reel eine bestimmte Stelle an einem Ort (Eingang, Aussichtspunkt, versteckte Ecke, Stand), schlägt die Auswertung sie als „Punkt vor Ort“ vor – auch für Orte, die ihr schon gespeichert habt. Jeder Punkt lässt sich einzeln abwählen und landet erst mit „Übernehmen“ am Ort und auf seiner Karte. Findet sich keine Position, kommt der Punkt als Text in die Recherche.
- **Eigene Punkte vor Ort:** Im Ort unter „Recherche“ und auf der großen Karte legt „Punkt hinzufügen“ (auf der Karte das Plus) selbst einen Punkt an: suchen oder lange auf die Karte drücken, dann Name, Art und Notiz. Mit dem Stift lässt er sich ändern oder löschen.
- **Bleiben erhalten:** Eigene Punkte und Punkte aus Reels überstehen „Neu recherchieren“. Legt ihr beide ohne Netz am selben Ort Punkte an, sind nach dem Abgleich alle da. Steht derselbe Punkt auch in der Recherche, erscheint er nur einmal. Auch der Chat kennt die Punkte vor Ort.
- **Nach dem Update nichts mehr verpassen:** Eine ältere App überspringt beim Abgleich, was sie noch nicht kennt. Nach einem Update liest die App jetzt einmal alles neu vom Server. So tauchen auch To-dos auf, die auf einem Handy mit alter Version gefehlt haben.
- **Wichtig:** Punkte vor Ort sind ein neuer gemeinsamer Datentyp – erst den Server neu bauen (`docker compose up -d --build`), dann die App auf beiden Handys aktualisieren. Reels, die vorher ausgewertet wurden, enthalten noch keine Punkte.

## 0.94.0

- **To-dos für die Reise (für euch beide):** Unter „Mehr → Reise → To-dos“ sammelt ihr, was ihr unterwegs machen wollt. Jeder Punkt lässt sich abhaken und ausklappen; darin stehen Beschreibung, Bilder und Verknüpfungen zu Orten, Tagen, Unterkünften, Zügen und Flügen. Tippt man eine Verknüpfung an, öffnet sich das Ziel. Erledigte Punkte stehen eingeklappt unter der Liste.
- **To-dos bei den Notizen:** Verknüpfte Punkte erscheinen auch am Tag, Ort, an der Unterkunft, am Zug oder Flug, jeweils bei den Notizen. „To-do hinzufügen“ legt dort einen neuen Punkt an, der gleich damit verknüpft ist.
- **To-dos im Chat:** Der Chat kennt die Liste („Was ist in Kyoto noch offen?“) und schlägt neue Punkte, Änderungen und Abhaken als Karte vor. Gespeichert wird erst, wenn du die Karte antippst.
- **Wichtig:** To-dos sind ein neuer gemeinsamer Datentyp – erst den Server neu bauen (`docker compose up -d --build`), dann die App auf beiden Handys aktualisieren.

## 0.93.0

- **Reel-Orte auf der Karte:** In der Reel-Auswertung hat jeder Ort mit Position den Knopf „Auf der Karte“. Er öffnet eine Vollbildkarte mit dem Ort als Pin und den Punkten aus der Recherche, darunter Adresse und Lage zur Route. Liegt der Pin falsch, öffnet „Falsch? Position ändern“ die Ortssuche; danach zeigt die Karte die neue Position. Orte ohne Position haben weiter „Position suchen“, das direkt die Ortssuche mit Karte öffnet.

## 0.92.0

- **Sitzplan für die Boeing 777-300ER von China Airlines:** Die App zeichnet den Plan nach der Sitzplankarte der Airline. Business hat die Reihen 10–23 (ohne 13, 1-2-1), Premium Economy die Reihen 30–37 (2-4-2) und Economy die Reihen 40–72 (ohne 44, 3-4-3), mit Notausgängen und den schmaleren Reihen am Kabinenende. Eure Plätze sind hervorgehoben. Den Plan wählst du beim Bearbeiten des Flugs unter „Sitzplan“ aus.

## 0.91.0

- **Verständlicherer Hinweis zu eingeplanten Orten:** Aus „Kaum noch Zustimmung“ wird „Eingeplant, aber wenig Zuspruch“. Ein Satz erklärt, was dahintersteckt: Der Ort steht schon im Plan, hat bei der Bewertung aber weniger als 2 Punkte (👍 = 1, 👍👍 = 2, 👎 = −2). Bei jedem Ort steht jetzt auch sein Punktestand, etwa „1 Punkt: daniel 👍“.

## 0.90.0

- Verbesserungen am Bild-Upload.

## 0.89.0

- **Reels günstiger und ausführlicher (Server):** Reels und Videos wertet jetzt Qwen 3.8 Omni Flash aus (`WLP_AI_MODEL`, Standard `qwen/qwen3.8-omni-flash`). Im Vergleich mit Gemini 3.5 Flash Lite und 3.8 Flash hat es die meisten Details aus Bild, Ton und Beschreibung geholt, und eine Auswertung kostet weniger als die Hälfte. Dafür dauert sie länger, bis etwa anderthalb Minuten.
- Buchungsbestätigungen von Unterkünften liest ein eigenes Modell (`WLP_DOC_MODEL`, Standard `google/gemini-3.5-flash-lite`).

## 0.88.0

- **Reel-Import erneut versuchen:** Schlägt die Auswertung eines Reels oder Posts fehl, gibt es in der Auswertung und in der Liste „Reels auswerten“ den Button „Erneut versuchen“. Er startet eine neue Auswertung mit demselben Link. Ein hochgeladenes Video hebt der Server nicht auf; in dem Fall steht dort, dass man es noch einmal an die App teilen soll.

## 0.87.0

- **Aktuelle KI-Modelle (Server):** Gemini 2.5 Flash gibt es bei OpenRouter nicht mehr. Reels und Videos laufen jetzt auf Gemini 3.8 Flash (`WLP_AI_MODEL`, Standard `google/gemini-3.8-flash`). Das Textmodell hat jetzt die korrekte OpenRouter-ID `anthropic/claude-sonnet-5.5` (`WLP_TEXT_MODEL`).

## 0.86.0

- **Updates kommen über den Browser:** „Herunterladen“ im Update-Dialog öffnet die neue Version im Browser. Nach dem Download tippst du auf die Benachrichtigung und installierst wie gewohnt. Die App installiert selbst nichts mehr und braucht deshalb keine Berechtigung mehr, andere Apps zu installieren. Diese Berechtigung war ein Grund, warum Google Play Protect die App als potenziell schädlich markiert hat. Beim ersten Mal fragt Android, ob der Browser Apps installieren darf.
- Früher heruntergeladene Update-Dateien werden beim Start gelöscht.

## 0.85.0

- **Guides werden auf Richtigkeit geprüft:** Jeder neue oder überarbeitete Guide wird nach dem Schreiben kritisch gegengelesen. Pauschalregeln, Übertreibungen, veraltete Angaben und verbreitete Touristen-Mythen werden gezielt recherchiert und dann korrigiert, gestrichen oder vorsichtiger formuliert. Das passiert automatisch, damit in einem Guide möglichst nichts Falsches steht.
- **⚠ bei Unklarem:** Bleibt eine Aussage unklar, etwa weil sich die Quellen widersprechen, steht dahinter ein kleines Warnsymbol. Tippst du darauf, erscheint der Grund.
- **Nachträglich prüfen:** Im Dreipunkte-Menü der Guide-Übersicht gibt es „Alle prüfen“ und „Alle gründlich prüfen“, im Menü eines Guides „Prüfen“ und „Gründlich prüfen“. Der Chat kann das ebenfalls („Prüf mal den Onsen-Guide“). Die normale Prüfung recherchiert nur die zweifelhaften Aussagen, die gründliche jede einzelne.
- **Korrekturübersicht:** Wie beim Reel-Tipp-Import siehst du die neue Fassung, die alte, die Begründung und die Quellen. Mit „Zurücknehmen“ kannst du eine einzelne Änderung rückgängig machen. Du erreichst die Übersicht über „Letzte Prüfung“ in der Guide-Übersicht, das Dreipunkte-Menü und „Geprüft: …“ am Ende eines Guides.
- **Weniger Recherchekosten:** Eine Recherche prüft bis zu acht Aussagen auf einmal.

## 0.84.0

- **Eine Fotosammlung pro Ort und Unterkunft:** Eigene Fotos, Bilder aus der Online-Suche, Wanderlog-Bilder und Google-Fotos stehen jetzt in einem gemeinsamen Raster. Ein kleines Abzeichen zeigt bei Wanderlog- und Google-Fotos, woher sie kommen. „Mehr von Google“ ist die letzte Kachel im Raster und lädt weiterhin erst auf Tippen.
- **Gleich bei Ort und Unterkunft:** In der Übersicht zeigt ein Foto-Streifen die ersten Bilder, mit „Alle“ geht es zum Fotos-Tab. Ein Tippen auf das Titelbild öffnet die Fotos im Vollbild.
- **Ein Vollbild-Viewer für alle Fotos** mit diesen Aktionen:
  - **Als Titelbild:** für jedes Foto.
  - **Behalten:** übernimmt ein Google-Foto als eigenes Foto. Es wird dann synchronisiert, ist offline verfügbar und trägt den Urheber im Namen.
  - **Zimmerfoto:** nur bei Unterkünften.
  - **Löschen.**
  
  Ein übernommenes Google-Foto erscheint nicht doppelt.
- **Titelbild aus der Sammlung:** „Titelbild ändern“ öffnet keine eigene Auswahl mehr. Stattdessen tippst du das neue Titelbild direkt in den Fotos an, „Standardbild“ setzt es zurück. Wählst du ein Google-Foto, wird es dabei automatisch übernommen.
- Ein Ort ohne Wanderlog-Bild zeigt im Kopf jetzt sein erstes eigenes Foto.

## 0.83.0

- **Update-Hinweis beim Öffnen:** Die App schaut jetzt jedes Mal nach einer neuen Version, wenn du sie öffnest – auch wenn sie nur aus dem Hintergrund zurückkommt (höchstens alle 15 Minuten). Bisher geschah das nur beim Kaltstart und dann 6 Stunden lang nicht mehr, sodass neue Versionen oft erst über „Nach Updates suchen“ auftauchten. Eine übersprungene Version meldet sie weiterhin nicht.

## 0.82.0

- **Vollbild-Karte eines Orts:** Die Liste der markierten Punkte startet eingeklappt – die Karte hat den ganzen Platz, die Leiste „n Punkte“ klappt die Liste bei Bedarf auf.

## 0.81.0

- **Stationsnamen in Romaji:** Bahnhöfe, Haltestellen und Zwischenhalte, die bisher nur auf Japanisch dastanden, bekommen eine lateinische Umschrift – „Kyōto-Ekimae (京都駅前)“, „Shin-Yokohama (新横浜)“, „Narita-Kūkō (成田空港)“. Die Umschrift macht der Server selbst mit einem Japanisch-Wörterbuch (keine KI-Kosten); Namen vom Fahrplandienst oder aus OpenStreetMap bleiben, eine Korrekturliste kennt besondere Lesungen (z. B. Nagiso, Tsumago, Magome, Kiyomizu-Gojō). Was das Wörterbuch nicht lesen kann, bleibt wie bisher nur Japanisch.
- **Server neu bauen** (`docker compose up -d --build`), damit die Umschrift aktiv wird.

## 0.80.0

- **Favoriten in der Verbindungssuche (für euch beide):** ☆ an „Von“ oder „Nach“ merkt nur diesen Ort als Ziel, ☆ an der Routenzeile nur die Route „A → B“ – getrennt voneinander. Favoriten stehen in der Suche oben: eine Route füllt beide Felder, ein Ziel füllt „Nach“.
- **Zuletzt gesucht (pro Handy):** Die letzten 10 Routen stehen unter „Start und Ziel“ (antippen füllt beide Felder, ☆ merkt die Route); ihre Orte erscheinen auch als Vorschläge beim Tippen.
- **„Schnell hin“ auf Heute:** Favoriten in der Region des Tages (Tagesausflüge zählen mit). Ein Ziel antippen sucht sofort von deinem Standort aus, eine Route sofort so wie gespeichert – jeweils ab jetzt.
- **Wichtig:** Favoriten sind ein neuer gemeinsamer Datentyp – erst den Server neu bauen (`docker compose up -d --build`), dann die App auf beiden Handys aktualisieren.

## 0.79.0

- **ÖPNV-Suche einfach so:** In der Logistik (Fahrten) öffnet „Verbindung suchen“ die Verbindungssuche ohne Bezug zu einem Ort – Von und Nach frei, Datum und Uhrzeit von jetzt. Nachschauen speichert nichts.
- **📍 Aktuelle Position:** Neben „Von“ setzt ein Tipp deinen Standort als Start und schlägt die Bahnhöfe in der Nähe vor (fragt einmal nach der Standort-Freigabe).
- **Wohin speichern?** „Übernehmen“ fragt, ob die Verbindung **in die Logistik** kommt (als Fahrt; mit Umstiegen als Reise mit Teilstrecken – danach öffnet sich die neue Fahrt für Buchung und Tickets) oder **als Weg in einen Tag** (Tag wählen, dann den Programmpunkt bzw. die Unterkunft, zu der der Weg führt).

## 0.78.0

- **Fahrt- und Flugzeit:** Jede Teilstrecke zeigt, wie lange sie dauert – „11:15 – 06:15 +1 · 12 Std. · NH 204“ in der Logistik, auf „Heute“ und in der Reise-Ansicht, im Detail als „Flugzeit“/„Fahrzeit“. Gerechnet wird über Tageswechsel und Zeitzonen hinweg, inklusive Sommerzeit in Deutschland (Japan hat keine).
- **Zeitzone je Abfahrt und Ankunft:** Im Bearbeiten gibt es das Feld „Zeitzone“. Es ist automatisch gefüllt, wenn der Flughafencode sie verrät oder der Ort in Japan liegt („Japan (automatisch)“); sonst wählst du sie aus der Liste (Deutschland, Finnland, Katar …). Ohne bekannte Zone steht keine Dauer da statt einer falschen.
- **„gesamt“ einer Reise stimmt jetzt auch mit Flug:** Frankfurt → Japan wurde bisher in Ortszeiten gerechnet und war um die Zeitverschiebung zu lang.

## 0.77.0

- **Aufenthaltsdauer im Tagesplan:** Jede Programmkarte zeigt dezent, wie lange der Aufenthalt geplant ist („Sehenswürdigkeiten · 1 Std 30 Min“) – die eigene Dauer aus „Zeit & Dauer“ oder die typische des Orts.
- **Karte beim Bewerten:** Unter dem Text steht die Karte mit dem Ort und den Punkten aus der Recherche; Antippen öffnet die Vollbild-Karte wie in der Ortsansicht.
- **Vollbild-Karte:** Die Liste der markierten Punkte lässt sich über die Leiste „n Punkte“ einklappen – dann bekommt die Karte den ganzen Platz.

## 0.76.0

- **Geschätzte Uhrzeiten im Tagesplan:** Die Zeiten in der Zeitleiste hängen nicht mehr am Ort, sondern werden aus Reihenfolge, Wegen und Aufenthaltsdauer geschätzt („~13:00“) – beim Umsortieren rechnen sie sofort neu. Bekannte Wegzeiten (eingeblendete Wege, gewählte Verbindungen) zählen, sonst die Luftlinie.
- **Feste Zeiten:** Über ⋮ → „Zeit & Dauer“ bekommt ein Ort eine feste Uhrzeit (Reservierung, Führung) – sie bleibt beim Ort (📌), die Schätzung plant drumherum. Dort lässt sich auch die Aufenthaltsdauer anpassen (±15 Min).
- **Tagesbeginn:** Antippen der Unterkunft am Tagesanfang stellt ein, wann der Tag losgeht (sonst 09:00).
- **Warnungen:** „~15 Min zu spät“ für eine feste Zeit, „bei Ankunft geschlossen“ und „Zug knapp“ / „Flug knapp“ direkt am Ort.
- Die bisherigen Zeiten aus dem Wanderlog-Import gelten jetzt als Schätzung; Heute, Widgets, Guides und Karte nutzen die geschätzten Zeiten.
- **Chat:** Planvorschläge setzen nur noch feste Termine als Uhrzeit, der Chat sieht die geschätzten Zeiten („~“) und festen („fest“). Dafür muss der Server neu gebaut werden.

## 0.75.0

- **Orte bewerten:** „Bewerten (n)“ im Orte-Tab führt nacheinander durch alle Orte, die du noch nicht bewertet hast – Region für Region in Reise-Reihenfolge. Pro Ort eine kompakte Karte mit Fotos, Bewertungen, Kurzbeschreibung, KI-Einschätzung und den Stimmen der anderen; unten 👎 / Neutral / 👍 / 👍👍, danach kommt sofort der nächste. „Überspringen“ lässt einen Ort für später offen, „Mehr“ öffnet die ganze Seite.
- **Auf „Heute“ vor der Reise:** Bis einen Monat vor dem Start steht dort groß „Orte bewerten“ – wie viele Orte noch offen sind, ein Fortschrittsbalken, die offenen Orte je Region und „Jetzt bewerten“.
- **Entfernung zur Unterkunft:** Auf der Karte steht, wie weit (Luftlinie) der Ort von der Unterkunft entfernt ist – bei Tagesausflügen wie Kyoto oder Nara von der Unterkunft in der Ausgangsregion, dazu die Entfernung vom Zentrum des Ausflugsziels.
- **Neutral:** Neue Stimme für „weder noch“ – zählt als bewertet, ändert aber weder Punkte noch Status. Gibt es auch auf der Seite jedes Orts; eine zurückgenommene Stimme gilt jetzt als neutral.

## 0.74.0

- **Widgets für den Startbildschirm:** sieben neue Widgets – „Als Nächstes“, „Nächste Fahrt“, „Heute kompakt“, „Unterkunft heute“, „Yen & Budget“, „Wetter“ und „Reise-Chat“. Jedes lässt sich frei in der Größe ziehen (von 1×1 bis 4×4) und zeigt je nach Platz mehr oder weniger: klein nur Uhrzeit oder Kurs, groß ganze Listen. Sie laufen offline mit den Daten auf dem Handy und aktualisieren sich bei Änderungen, alle 15 Minuten und genau dann, wenn der nächste Programmpunkt beginnt.
- **Antippen öffnet die passende Stelle:** den Tag, die Fahrt (Tickets direkt aus dem Widget), eine neue Ausgabe in Yen, den Chat – und „Adresse zeigen“ zeigt Name und Adresse der Unterkunft groß zum Vorzeigen.
- **„Was jetzt?“ im Reise-Chat-Widget:** „Sehen“ und „Essen“ fragen den Chat, was gerade gut passt – nach Uhrzeit, Wetter, Öffnungszeiten, Entfernung und der freien Zeit bis zum nächsten Programmpunkt (als Richtwert). Ab mittlerer Größe erscheint die beste Empfehlung mit Entfernung (und Bild) direkt auf dem Widget, groß dazu weitere Vorschläge; kleiner öffnet sich der Chat mit der Frage. „Chat“ öffnet das Gespräch, aus dem die Empfehlung kam.

## 0.73.0

- **Chat neben der App (aufgeklappt):** Auf dem aufgeklappten Fold (oder Tablet/quer) öffnet der Chat rechts als eigene Spalte, links läuft die App normal weiter – zum Beispiel, um Hinweise aus dem Chat gleich beim Ort einzutragen. Orte, Tage und Guides aus dem Chat öffnen sich links, der Chat bleibt stehen. Ein Chat-Button auf einem anderen Screen setzt nur den Bezug des Chats dorthin. „×“ schließt die Spalte; die Zurück-Geste wirkt zuerst auf die App.
- Zuklappen macht aus der Spalte wieder den Vollbild-Chat, Aufklappen umgekehrt – das Gespräch bleibt offen.

## 0.72.1

- **Bild-Posts und Galerien mit Instagram-Anmeldung:** Auf dem Server reicht jetzt die Session-ID (`WLP_INSTAGRAM_SESSIONID` in `.env`); daraus wird die Cookies-Datei für die Downloader erzeugt. Eine falsch gesetzte `WLP_INSTAGRAM_COOKIES` blockiert Reels nicht mehr, sondern wird mit Warnung ignoriert.
- **Warum ein Beitrag nicht lädt:** Scheitert das Laden, steht der Grund der Downloader im „Ablauf“. Verlangt Instagram eine Anmeldung, sagt die App das ausdrücklich und nennt die Abhilfe.

## 0.72.0

- **Reel-Infos zum Ort statt eigener Guide:** Was ein Reel über einen oder zwei bestimmte Orte sagt (Ruhetag, bestes Gericht, Wartezeit), schlägt die Auswertung jetzt als „In Recherche: <Ort>“ vor statt als neuen Guide. Neue Guides gibt es nur noch für allgemeine Themen.
- **Bereits gespeicherte Orte:** Zeigt ein Reel einen Ort, den ihr schon habt, stehen seine Aussagen unter „Neu aus dem Reel“; mit „Zum Ort hinzufügen“ landen sie knapp in der Recherche des Orts – je ein Satz, ohne die Geschichte drumherum, ohne Doppeltes. Eine spätere Neu-Recherche behält sie.
- **Kürzere Guide-Titel:** Titel benennen das Thema, ohne Orte, Strecken oder „in Japan“ („Shinkansen & Suica“ statt „Shinkansen & Suica: Tokyo – Nagoya – …“).
- **Guides zum Nachschlagen:** Oben „Auf einen Blick“ mit den wichtigsten Punkten; Abschnitte sind eingeklappt und zeigen ihren Kernsatz, aufgeklappt Do's und Don'ts und „Mehr dazu“ für die Hintergründe. Die Sätze zum Zeigen sind eingeklappt. Aus Reels kommt nur noch die Aussage selbst in den Guide.
- **Guides straffen:** In der Guide-Übersicht baut „Guides straffen“ alle Guides ins neue Format um, im Menü eines Guides „Straffen“ nur diesen – ohne dass Inhalt verloren geht.

## 0.71.0

- **Logistik mit „Bearbeiten“:** wie beim Tagesprogramm. In der Liste ersetzt „Bearbeiten“ den schwebenden „Hinzufügen“-Knopf; im Bearbeiten-Modus steht „＋ Fahrt hinzufügen“ bzw. „＋ Unterkunft hinzufügen“ ganz oben und ganz unten. In einer Reise erscheinen „＋ Teilstrecke“, die Pfeile, „Aus Reise entfernen“, „Vorhandene Fahrt hinzufügen“ und „Reise auflösen“ nur noch im Bearbeiten-Modus – sonst nur Fahrten und Umstiege.
- **Karte im Vollbild:** Ein Tipp auf die Routenkarte einer Reise oder einer Teilstrecke öffnet sie bildschirmfüllend zum Verschieben, Zoomen und Drehen, gezeichnet wie das Vorschaubild und so, dass die ganze Strecke zu sehen ist. Offline bleibt es beim Vorschaubild.

## 0.70.0

- **Texte auf Deutsch:** Recherchen schreiben Beschreibungen jetzt immer auf Deutsch und ersetzen dabei importierte englische oder japanische Beschreibungen (eigene deutsche Texte bleiben). Unter Mehr → KI-Aufträge übersetzt „Texte auf Deutsch übersetzen“ einmalig alle vorhandenen nicht-deutschen Beschreibungen und die japanischen Angaben der Tabelog-Karten.
- **Tabelog auf Deutsch:** Neue Tabelog-Einträge bekommen Genre, Reservierung, Öffnungszeiten und Bahnhof gleich auf Deutsch – im selben KI-Aufruf wie die Zusammenfassung.
- **Yen in Euro:** Wo ein Preis in Yen steht (¥1,200, ￥1,000～￥1,999, 1500円, 3.000 Yen, 2万円), steht der Euro-Betrag dahinter („≈ 7 €“, bei Spannen „≈ 6–12 €“) – in der Tabelog-Karte, Beschreibungen, Einschätzung, Guides, Notizen, Zimmerinfos und im Chat. Der Kurs wird einmal am Tag geholt und auf dem Gerät gemerkt, offline gilt der letzte.

## 0.69.0

- **Mehr-Menü in drei Gruppen:** Reise (Guides, Notizen), KI (Reels auswerten, KI-Aufträge, KI-Kriterien), Verwaltung (Import, Konflikte, Guthaben & Limits, Einstellungen).
- **Regionsliste:** Liste/Karte als ein Symbol oben im Titelbild statt einer eigenen Zeile; kürzere Filter („Sehenswert“, „Nachtleben“); „Idee“ steht nicht mehr an jeder Karte – der Punkt reicht, andere Status bleiben beschriftet.
- **Orte weit außerhalb ihrer Region:** In der Regionsliste weist ein Hinweis auf Orte hin, die mehr als 50 km von der Mitte der Region liegen (z. B. Kōyasan in „Osaka“), mit Vorschlag für die passendere Region und „Verschieben“ pro Ort. Nichts wird automatisch verschoben.
- **Öffnungszeiten:** Gleiche Zeiten an allen Tagen als eine Zeile („Täglich 09:30–18:00“), ganz unbekannte als „Öffnungszeiten unbekannt“.
- **Titelbild von Unterkünften:** Ohne eigenes Titelbild zeigt eine Unterkunft ein markiertes Zimmerfoto (statt des ersten Google-Fotos).
- **Tabelog-Karte:** hängt nie mehr bei „wird geladen“ fest – „In Tabelog suchen“ ist immer da; Restaurants ohne Position sagen, warum es keinen Abgleich gibt, und bieten „Tabelog-Link setzen“.

## 0.68.0

- **„Heute“ ohne Doppelungen:** Was die Jetzt-Karte zeigt (aktueller und nächster Programmpunkt), steht nicht mehr noch einmal in der Liste darunter. Notizen im Programm erscheinen leise (klein, kursiv) als Anmerkung.
- **„Jetzt geöffnet“ mit Bezug:** nur geöffnete Orte im Umkreis von 5 km um den aktuellen bzw. nächsten Programmpunkt (sonst die Unterkunft) – oder Orte, die „Geplant“ oder „Vorgemerkt“ sind. Markierte zuerst, dann nach Entfernung, höchstens 5; statt der Kategorie „1,2 km · offen bis 18:00“. Ohne passende Orte entfällt die Karte.
- **Unterkunft, Übersicht:** Name nur noch im Titelbild, der Google-Eintrag als eine Zeile mit Adresse, Check-in und Check-out als zwei Kacheln nebeneinander. Die Stornofrist steht auf Deutsch („Kostenlos stornierbar bis Fr, 07.05., 23:59“ bzw. „Stornofrist abgelaufen“). Bestätigungsnummer, Reisende und Stornobedingungen sind unter „Buchung“ eingeklappt (Nummer markier- und kopierbar).
- Flüge und Fahrten: Der Titel steht ebenfalls nur noch im Titelbild (bis zu zwei Zeilen).

## 0.67.0

- **Ortsseite aufgeräumt:** Der Name steht nur noch im Titelbild (dort bis zu zwei Zeilen). Statt fünf Status-Knöpfen ein einzelner Chip („● Idee ▾“) mit Auswahlmenü, daneben Kategorie und Bewertungszeile. Tabelog, Karte, Guides, Kosten und der Google-Eintrag (jetzt eine schlanke Zeile) stehen im Reiter „Info“ – die Reiter rücken in die obere Bildhälfte.
- **Tagesprogramm kompakter:** Programmpunkte als kompakte Karten mit Bewertungszeile, an der Zeitleiste steht die Uhrzeit statt einer Nummer. Die ＋-Knöpfe erscheinen nur noch im Modus „Bearbeiten“ (auch ganz am Anfang und am Ende, bei einem leeren Tag ebenfalls); der „Hinzufügen“-Knopf unten entfällt.
- **Reiter ohne Umbruch:** „Programm · Vorschläge 73 · Notizen · Fotos“ beim Tag, „Übersicht · Zimmer · Fotos“ bei Unterkünften – einzeilig, bei Platzmangel seitlich scrollbar.

## 0.66.0

- **Zimmerfotos wählen:** Im Fotos-Reiter einer Unterkunft öffnet ein Tipp das Foto jetzt direkt groß (kein Rückfrage-Fenster mehr). Ein unauffälliger Knopf „Zimmerfotos wählen“ schaltet in einen Auswahlmodus: alle Fotos eures Zimmers antippen, „Fertig“ – sie erscheinen in der Zimmer-Karte und lassen sich dort antippen.
- **Google-Fotos der Unterkunft:** Der Fotos-Reiter zeigt wie bei Orten die Google-Fotos der Unterkunft.
- **Online-Fotosuche ergiebiger:** Der beste Treffer (meist die gesuchte Unterkunft oder der Ort selbst) liefert jetzt alle seine Google-Fotos – bis zu 10, mehr gibt Google nicht heraus – statt 4.

## 0.65.1

- **„In Tabelog öffnen“ öffnet jetzt das Restaurant** in der mehrsprachigen Tabelog-App statt nur deren Startseite. Die App versteht keine Webadressen, sondern ihren eigenen Link (`tabelog-tourists://rstdtl/<id>/top/`, wie ihn Tabelogs englische Seiten im App-Knopf verwenden). Ohne App öffnet sich wie bisher die englische Seite im Browser.

## 0.65.0

- **Bewertungszeile:** Unter jedem Ort in der Regionsliste und in den Tagesvorschlägen steht jetzt eine schmale Zeile mit kleinen grauen Symbolen – Stern für die Google-Bewertung (mit Anzahl), Besteck für den Tabelog-Score, Funkeln für die KI-Einschätzung (Muss, Lohnt, Wenn Zeit, Auslassen). Es erscheint nur, was bekannt ist. Das bisherige Tabelog-Badge „★ 3,7“ entfällt, der Stern steht jetzt nur noch für Google.

## 0.64.0

- **Guthaben & Limits** (Mehr): zeigt, was die bezahlten Dienste noch hergeben – OpenRouter (Guthaben, verbraucht, übrig, Verbrauch heute/Woche/Monat), Apify (Monatsbudget des Plans und wann es neu beginnt), AirLabs (Abfragen im Monat und wann der Key abläuft). Parallel und Google haben dafür keine Abfrage: Parallel verlinkt aufs Dashboard, für Google zählt der Server seine eigenen Aufrufe pro Monat (Details, Textsuche, Umgebungssuche, Fotos, Routen) und verlinkt die Cloud Console. Markiert wird eine Karte ab 80 % Verbrauch (OpenRouter: unter 5 $ übrig, weil es Gesamtsummen meldet) oder 14 Tage vor Ablauf.

## 0.63.0

- **Tabelog für Restaurants und Bars:** Der Server holt für jeden gespeicherten Ort der Kategorie Essen oder Nachtleben die Tabelog-Daten – einmal für alle, danach automatisch für neue (höchstens 20 je Viertelstunde, über Apify, etwa 1,5–2 Cent pro Restaurant). Ein Eintrag zählt nur, wenn er höchstens 300 m entfernt liegt und der Name passt.
- **Tabelog-Karte am Ort:** Score und Anzahl Bewertungen, Budget mittags/abends, Genre, Reservierung, Öffnungszeiten und eine deutsche Zusammenfassung der neuesten Bewertungen. „In Tabelog öffnen“ versucht zuerst die mehrsprachige Tabelog-App, sonst die englische Seite. „Aktualisieren“ und „Tabelog-Link setzen“ (für falsche oder fehlende Treffer) im Menü.
- **Score in der Regionsliste:** Restaurants mit Tabelog-Eintrag tragen einen Chip „★ 3,7“ (ab 3,5 hervorgehoben – bei Tabelog ist das schon sehr gut).
- Der Tabelog-Link unter den Ortslinks führt jetzt direkt zum Eintrag statt zur Suche.
- Server: neue Einstellung `WLP_APIFY_TABELOG_ACTOR`; nutzt `WLP_APIFY_TOKEN` und für japanische Namen `WLP_GOOGLE_PLACES_KEY`.

## 0.62.1

- **Weniger Links:** Die Apps & Links eines Guides stehen nur noch im Guide selbst, nicht mehr an Orten, Unterkünften, Fahrten, Tagen und in „Für heute“ – dort waren es zu viele, die mit dem Ort nichts zu tun hatten.

## 0.62.0

- **Bild-Posts und Galerien:** Der Reel-Import versteht jetzt auch geteilte Instagram-Posts mit einem Bild oder einer Bildergalerie (auch gemischt mit Videos). Text auf den Bildern wird mitgelesen.
- **Tipps aus Beiträgen:** Allgemeine Reisetipps im Reel oder Post werden erkannt und mit deinen Guides abgeglichen. Neue Tipps prüft der Server auf Wahrheit – stimmt, übertrieben (mit korrigierter Fassung), falsch oder nicht belegt, jeweils mit Begründung und Quellen. In der Auswertung wählst du sie aus und bestimmst den Guide; sie werden in einen bestehenden Guide eingearbeitet (ohne dass vorhandener Inhalt verloren geht) oder als neuer Guide geschrieben.
- **Apps & Links in Guides:** Erwähnte Apps und Webseiten stehen als Chips im Guide und überall, wo der Guide auftaucht (Ort, Unterkunft, Fahrt, Flug, Tag, „Für heute“). Eine installierte App öffnet sich direkt, sonst der Play Store; Webseiten im Browser. Jeder Link ist vom Server geprüft. „Links ergänzen“ im Menü der Guide-Übersicht trägt sie für bestehende Guides nach.
- Server neu bauen: Das Image enthält jetzt gallery-dl.

## 0.61.0

- **„Trotzdem importieren“:** Ein im Reel als „bereits gespeichert“ erkannter Ort hat jetzt diesen Knopf – für den Fall, dass es doch ein anderer Ort ist. Er wird dann als eigener Ort übernommen und anschließend recherchiert (der Server wartet kurz, bis der Ort per Sync angekommen ist).

## 0.60.0

- **Reel-Import erkennt gespeicherte Orte:** Ist ein im Reel gefundener Ort schon in deinen Orten (gleicher Google-Eintrag oder ähnlicher Name in höchstens 300 m), überspringt der Server die Recherche. In der Auswertung steht er als „bereits gespeichert“ und wird nicht noch einmal übernommen.

## 0.59.0

- **Durch die Orte wischen:** Auf der Detailseite eines Orts das Titelbild nach links oder rechts wischen, um zum nächsten bzw. vorigen Ort derselben Region zu springen (Reihenfolge wie in der Regionsliste).

## 0.58.0

- **Keine falsche Stadt mehr (Server):** Bahnhofsnamen gehen jetzt immer mit Präfektur an die Fahrplanauskunft (z. B. „日本橋(大阪府)“) – vorher machte Yahoo aus dem Bahnhof Nippombashi in Osaka den Nihonbashi in Tokio und führte über Nagoya. Gespeicherte Bahnhöfe ohne Präfektur werden einmal neu geholt.
- **Route auf der Karte:** Jede gefundene Verbindung hat „Karte“. Auch Zug-Detailseite, Reise-Ansicht, Vorschaukarten der Logistik und Wege im Tagesprogramm zeigen Verbindungen jetzt so: jede Teilstrecke in eigener Farbe durch alle Zwischenhalte (kleine Punkte), Ein-, Um- und Ausstiege als große Punkte, Fußwege zum Hotel bzw. Ziel grau gestrichelt. Die Positionen der Halte sucht der Server einmal und merkt sie sich; ältere Verbindungen zeigen gerade Linien zwischen den Umstiegen.
- **Zwischenhalte mit Zeiten:** Die Zug-Detailseite listet unter „Zwischenhalte (n)“ alle Halte jeder Fahrt mit Uhrzeit auf.
- **Frühere und spätere Verbindungen:** Unter den Ergebnissen „‹ Frühere“ und „Spätere ›“.
- Straßenbahnlinien in Hiroshima heißen „Hiroden Linie 6“ statt „Hiroden 6 線“.

## 0.57.0

- **Smarte ÖPNV-Suche über mehrere Bahnhöfe:** Ist Start oder Ziel ein Ort (z. B. das Hotel in Akasaka) statt eines Bahnhofs, vergleicht die Suche bis zu 4 Bahnhöfe in Gehweite am Start und 2 am Ziel (höchstens 1,5 km, bis zu 6 Abfragen ≈ 4 Cent, alle gleichzeitig). Der Fußweg zum Bahnhof wird eingerechnet (gesucht wird ab Losgehzeit + Fußweg). Sortiert wird nach der besten Balance: Tür-zu-Tür-Zeit + 5 Min. je Umstieg + halbe Gehzeit; die beste trägt „Beste Balance“. Jede Verbindung zeigt ihren eigenen Start- und Zielbahnhof mit Fußweg und die Tür-zu-Tür-Zeit. Abschaltbar mit „Mehrere Bahnhöfe vergleichen“; ein angetippter Bahnhof gilt wie bisher allein.
- Bei einem Ort wird kein Bahnhof mehr vorausgefüllt; die Bahnhöfe in der Nähe stehen weiter als Auswahl darunter.

## 0.56.1

- **Straßenbahn Hiroshima (Server):** Die Bahnhofssuche findet jetzt auch Straßenbahn-Haltestellen (z. B. 原爆ドーム前) – bei Google als ÖPNV-Haltestelle ohne Bushaltestellen, bei OpenStreetMap über `tram_stop`; Zusätze wie 停留場/電停 fallen weg. Linien heißen lesbar „Hiroden …“ bzw. „Straßenbahn“.
- **Keine gleichnamigen Stationen anderswo (Server):** Der Server merkt sich die Präfektur jedes Bahnhofs. Wählt die Fahrplanauskunft eine gleichnamige Station in einer anderen Präfektur (z. B. 府中 in Tokio statt in Hiroshima), fragt er sofort noch einmal mit dem eindeutigen Namen „府中(広島県)“; die Warnung „Die Fahrplanauskunft hat … gewählt“ erkennt solche Verwechslungen jetzt zuverlässig.

## 0.56.0

- **Ganze Reise ändern:** Eine Reise aus Zügen hat „Verbindung ändern“. Die ÖPNV-Suche startet vom Start der ersten Teilstrecke (bzw. vom Hotel davor) zum Ziel der letzten (bzw. dem Ryokan danach), zur ersten Abfahrt. Die gewählte Verbindung ersetzt alle Teilstrecken: die erste behält Buchung, Notiz und Sitzplätze (mit Hinweis, falls sie nicht mehr passen), überzählige alte Teilstrecken werden entfernt, zusätzliche Fahrten kommen dazu. Reisen mit einem Flug bieten das nicht an.

## 0.55.0

- **Start und Ziel vor und nach den Bahnhöfen:** Ein Zug kennt jetzt den Ort vor dem ersten Bahnhof (z. B. das Hotel in Tokio) und nach dem letzten (z. B. das Ryokan in Kiso). Wählst du in der ÖPNV-Suche einen Ort statt eines Bahnhofs, wird er beim Übernehmen eingetragen – bei einer Reise an der ersten bzw. letzten Teilstrecke. Im Zug-Formular lassen sich „Start (vor dem Bahnhof)“ und „Ziel (nach dem Bahnhof)“ suchen und entfernen.
- **Anzeige mit Fußweg:** Detailseite und Reise-Ansicht zeigen „Hotel · ca. 12 Min. zu Fuß zu Shinjuku“ vor dem ersten und „Nakatsugawa · ca. 25 Min. zu Fuß zu Ryokan“ nach dem letzten Bahnhof (Fußweg von Google, sonst geschätzt; weiter weg nur die Entfernung). „Andere Fahrt suchen“ startet dann vom Hotel bzw. sucht bis zum Ryokan.

## 0.54.2

- **Erste ÖPNV-Suche bricht nicht mehr ab:** Reißt die Verbindung bei einer langen Suche ab (z. B. neue Ziele, Fahrplanauskunft startet kalt), fragt die App nach 5 bzw. 10 Sekunden selbst noch einmal („Verbindung unterbrochen, frage erneut …“) statt sofort „Server nicht erreichbar“ zu melden.
- **Keine doppelten Kosten (Server):** Dieselbe Suche läuft nur einmal gleichzeitig; eine Wiederholung wartet auf das laufende Ergebnis. „Aktuelle Daten“ nimmt eine Antwort der letzten 10 Minuten aus dem Speicher statt erneut zu bezahlen.

## 0.54.1

- **Bahnhöfe in der Nähe zuverlässig (Server):** Die ÖPNV-Suche findet die Bahnhöfe um einen Ort jetzt über Google Places (Bahn, U-Bahn, Stadtbahn; japanischer Name für die Fahrplanauskunft, lateinischer für die Anzeige), im Umkreis von 3, dann 10, dann 30 km; ein von Hand eingetragener Bahnhof wird ebenso gefunden. Ergebnisse speichert der Server dauerhaft, jeder Ort kostet also höchstens einmal. Ohne Google-Key oder ohne Treffer hilft weiter OpenStreetMap – dort lieferte die Suche bisher oft nur Bahnsteige und Eingänge statt Bahnhöfen; das ist behoben.

## 0.54.0

- **Zug verpasst? Andere Fahrt suchen.** An jedem Zug (Detailseite und Reise-Ansicht) gibt es „Andere Fahrt suchen“, auf der Heute-Seite bei der nächsten bzw. laufenden Zugfahrt „Verpasst? Spätere Fahrt“. Die ÖPNV-Suche startet vorbelegt mit derselben Strecke ab der geplanten Abfahrt + 1 Minute (oder jetzt, wenn das später ist); alles bleibt änderbar. Die gewählte Fahrt ersetzt Linie, Zeiten, Gleise und Haltestellen; Buchungsnummer, Notiz und Sitzplätze bleiben. Hat die neue Verbindung mehrere Fahrten, werden daraus Teilstrecken direkt danach. Der Rest der Reise bleibt; knappe Umstiege zeigt die Reise-Ansicht wie gewohnt.
- **Sitzplätze der alten Fahrt:** Nach dem Umstellen zeigt die Fahrt „Sitzplätze galten für die alte Fahrt (09:55)“ mit „Passen noch“; neu eingetragene Sitzplätze gelten wieder.

## 0.53.0

- **Verbindungen aus der Logistik werden Reisen:** Eine gefundene ÖPNV-Verbindung mit Umstiegen wird beim Speichern eine Reise – jede Fahrt (z. B. Shinkansen, dann Limited Express) eine eigene Teilstrecke mit Linie, Zeiten, Gleisen und Haltestellen; Fußwege und Umstiege zeigt die Reise-Ansicht dazwischen. Das Formular sagt vorher „Wird als Reise mit n Teilstrecken gespeichert“. Beim Bearbeiten eines Zugs bleibt er die erste Teilstrecke (Buchungsnummer, Notiz, Sitzplätze bleiben dort); bei „＋ Teilstrecke“ einer Reise kommen alle Fahrten an diese Stelle. Gesucht im Tagesprogramm, bleibt die Verbindung wie bisher am Weg.
- **„ÖPNV-Verbindung suchen“** im „Hinzufügen“-Menü der Logistik öffnet direkt die Verbindungssuche.

## 0.52.0

- **ÖPNV-Suche: Orte und Hotels als Start und Ziel.** In „Von“ und „Nach“ erscheinen beim Tippen Vorschläge: zuerst Orte, Unterkünfte und Programmpunkte der Reise, dann Treffer der Ortssuche (Google). Ein gewählter Ort steht als Chip über dem Feld (✕ entfernt ihn); darunter die Bahnhöfe in der Nähe. Ohne weitere Wahl sucht der Server den nächsten Bahnhof und rechnet den Fußweg ein; ein Bahnhof lässt sich antippen oder weiter von Hand eintragen.
- **Datum und Uhrzeit per Auswahl:** Ein Tipp öffnet einen Kalender bzw. eine 24-Stunden-Uhrzeitauswahl. Behebt, dass sich bei der Uhrzeit kein Doppelpunkt eingeben ließ.

## 0.51.1

- **Mehrere Regionen recherchieren: richtige Anzeige.** Die Aufträge gingen gleichzeitig an den Server und kamen dort in zufälliger Reihenfolge an; die App folgte dann einem Auftrag, der noch wartete („Ablauf“ zeigte nur „Wartet auf die laufende Recherche …“). Jetzt schickt die App die Aufträge nacheinander in der gewählten Reihenfolge, Statuszeile und „Ablauf“ zeigen die tatsächlich laufende Region.

## 0.51.0

- **Regionen recherchieren aus der Orte-Übersicht:** „Einschätzen (KI)“ heißt jetzt „Recherchieren (KI)“ und macht eine volle Recherche statt nur einer Einschätzung. Ein Tipp öffnet die Auswahl der Regionen („Kyoto · 12 Orte, 5 neu“, „Alle auswählen“); danach „Nur unrecherchierte“ oder „Alle“, jeweils mit Anzahl und Kosten. Jede gewählte Region wird als eigene Recherche nacheinander abgearbeitet, der Fortschritt steht unter den Knöpfen („Ablauf“ öffnet die laufende). Verworfene Orte werden nicht recherchiert.

## 0.50.0

- **Recherchen nacheinander:** Startet man mehrere Recherchen (z. B. zwei Regionen), laufen sie jetzt nacheinander statt gleichzeitig. Die Statuszeile zeigt nur die laufende, z. B. „Kyoto: Recherche: 3 von 12 Orten … · danach: Osaka“, statt zwischen beiden hin- und herzuspringen; „Ablauf“ öffnet immer die gerade laufende. Orte, die schon in einer wartenden Recherche stecken, werden nicht doppelt eingereiht.
- **Schneller recherchieren (Server):** Eine Recherche bearbeitet bis zu 10 Orte gleichzeitig statt 4 (einstellbar mit `WLP_RESEARCH_PARALLELISM`, 1–20). Drosselt OpenRouter oder Parallel (429 bzw. „in-flight budget“), wartet der Server kurz und versucht es bis zu 3-mal erneut, statt den Ort als fehlgeschlagen zu markieren.

## 0.49.0

- **Fotos online suchen:** Überall, wo man Fotos hinzufügt (Ort, Unterkunft, Tag), fragt die App jetzt „Aus Galerie“ oder „Online suchen“. Die Suche ist mit Ortsname und Region (Unterkunft: Name und Region, Tag: Region des Tages) vorbefüllt und zeigt Fotos von Google (die passenden Orte) und Wikimedia Commons in einem Raster; mehrere auswählen, „Übernehmen“ – sie werden wie eigene Fotos gespeichert. Die Quelle steht im Dateinamen, z. B. „Kinkaku-ji (Foto: Wikimedia · Autor, CC BY-SA 4.0)“.
- **Titelbild aus dem Netz:** „Titelbild ändern“ hat „Online suchen“: das gewählte Foto wird eigenes Foto und gleich Titelbild.

## 0.48.0

- **Google-Eintrag nachträglich verknüpfen:** Orts- und Unterkunftsseite zeigen die Zeile „Google-Eintrag“: verknüpft mit Name und Adresse (Tipp öffnet Google Maps) und „Ändern“, sonst „Kein Google-Eintrag“ mit „Suchen“. Die Suche ist mit Name und Region vorbefüllt, zeigt Adresse und Entfernung zum bisherigen Punkt; „Lage übernehmen“ setzt die Position auf den Google-Eintrag, „Verknüpfung lösen“ entfernt ihn. Öffnungszeiten, Bewertung und Google-Fotos kommen danach von selbst.
- **Fehlende Verknüpfung sichtbar:** In der Ortsliste einer Region markiert ein kleines Symbol Orte ohne Google-Eintrag.

## 0.47.0

- **„Ort suchen“ über Google:** Die Ortssuche (Orte, Region, Tag, Reel-Lage, Unterkunft und Bahnhöfe/Flughäfen beim Bearbeiten) fragt jetzt Google Places über den eigenen Server. Gefundene Orte bekommen gleich ihre Google-Verknüpfung, also kommen Öffnungszeiten, Bewertung und Google-Fotos von selbst dazu.
- **Ohne Google weiter nutzbar:** Hat der Server keinen Google-Key oder ist er nicht erreichbar, sucht die App wie bisher über OpenStreetMap und zeigt „Suche ohne Google (OpenStreetMap)“.
- **Sparsam:** Beim Bearbeiten sucht die App erst ab 3 Zeichen und nach einer kurzen Tipppause; gleiche Suchen beantwortet der Server 24 Stunden aus dem Zwischenspeicher.

## 0.46.3

- **Ausstattung: lange Texte lesbar.** Nichts wird mehr abgeschnitten: Texte umbrechen vollständig, lange Kacheln nehmen die ganze Breite ein.
- **„Auf einen Blick“ wie die Ausstattung:** Lange Angaben werden in Titel und kleinen Untertext geteilt (an „;“ oder einer Klammer), z. B. „Für 2 Erwachsene gebucht“ mit „Bettart laut Buchungsbestätigung nicht angegeben“ darunter.

## 0.46.2

- **Abstimmen abgesichert:** Der Server zählt pro Zugang und Ort genau eine Stimme (Stimmen unter fremden oder zusätzlichen Kennungen werden verworfen); Zugangsnamen mit „|“ funktionieren.
- **Chat kennt „Vorgemerkt“:** In der Ortsliste des Chats sind vorgemerkte Orte markiert.
- **Ortsrecherche robuster:** Das Antwortschema an Parallel nutzt nur einfache Typen, damit die neuen Reservierungsangaben die Recherche nicht scheitern lassen.

## 0.46.1

- **Ausstattung der Unterkunft übersichtlich:** „Auf einen Blick“ zeigt Zimmertyp, Größe, Betten, Bad, Aussicht, Personen und Verpflegung als Kacheln mit Symbol. Die Ausstattung steht getrennt nach „Im Zimmer“ und „In der Unterkunft“ in festen Gruppen (Bad & Onsen, Schlafen & Zimmer, Technik & Internet, Essen & Trinken, Service, Sonstiges), jeder Punkt mit passendem Symbol im Raster (2 Spalten, auf breiten Bildschirmen 3); Hinweise wie „privat“ stehen klein darunter. Lange Gruppen zeigen erst 6 Punkte („+ n weitere“). Nichts steht mehr doppelt.

## 0.46.0

- **Abstimmen über Orte:** Am Ort gibt jeder Zugang 👍 (+1), 👍👍 (+2, „will ich unbedingt“) oder 👎 (−2); nochmal tippen nimmt die Stimme zurück. Wer wie gestimmt hat, steht mit Namen darunter; in der Ortsliste steht die Punktzahl.
- **Automatisch „Vorgemerkt“:** Ab 2 Punkten wird aus einer Idee „Vorgemerkt“, fällt die Punktzahl unter 2, wird sie wieder zur Idee. Der Server prüft das nach jeder Stimme nach und nimmt nur die eigene Stimme eines Zugangs an.
- **Hinweis bei geplanten Orten:** Fällt ein geplanter Ort unter 2 Punkte, erscheint „Kaum noch Zustimmung“ auf der Heute-Seite und in der Tagesansicht des geplanten Tags (nur, wenn jemand abgestimmt hat).

## 0.45.0

- **Neuer Zustand „Vorgemerkt“** zwischen „Idee“ und „Geplant“: für Orte, die ihr eher machen wollt. Vorgemerkte Orte erscheinen wie Ideen in den Tagesvorschlägen und im Chat und werden beim Einplanen zu „Geplant“.
- **Fristen von Orten nur bei „Vorgemerkt“ und „Geplant“:** Ideen stehen nicht mehr einzeln in den Fristen. Damit nichts verloren geht, zeigt eine eingeklappte Zeile „n Ideen mit Fristen“ die Ideen, deren Frist in den nächsten 14 Tagen liegt (oder die gerade reservierbar sind). Erinnerungen gibt es für Ideen nicht.
- Ein Ort, der an einem Tag eingeplant ist, zählt dabei immer als geplant.

## 0.44.0

- **Reservierungsfristen für Züge, Flüge und Unterkünfte:** Im Bearbeiten-Formular gibt es „Reservierbar ab“, „Reservieren bis“ und „Reservierung erledigt“; die Detailseite zeigt die Frist.
- **Fristen für Orte aus der Recherche:** Die Ortsrecherche sagt jetzt ausdrücklich, ob eine Reservierung nötig, empfohlen oder nicht nötig ist und ab/bis wann (z. B. „30 Tage vorher“, „am 10. des Vormonats“). Daraus rechnet die App mit dem geplanten Tag die Daten aus – ohne geplanten Tag mit dem ersten Reisetag in der Region („geschätzt“). Von Hand lassen sich die Daten am Ort ändern („Fristen ändern“); die Recherche überschreibt sie dann nicht mehr.
- **Behoben: „Reservierung nötig“, obwohl der Text „nicht nötig“ sagt.** Verneinungen wie „Eine Reservierung ist nicht nötig“ werden erkannt; neue Recherchen entscheiden ausdrücklich.
- **Heute-Seite: nur Fristen, die jetzt zählen.** Fristen der nächsten 30 Tage, dazu „Jetzt reservierbar“ und überfällige Fristen (rot, oben). Höchstens 4 Zeilen, der Rest hinter „Alle Fristen (n)“. Ein Tipp öffnet Ort, Unterkunft, Zug oder Flug.
- **Erinnerungen** auch für Reservierungsfristen: „Jetzt reservierbar“ und vor „reservieren bis“ (30/14/7/2 Tage), mit „Erledigt“-Knopf in der Benachrichtigung.

## 0.43.1

- **Keine Lücke mehr über der Tastatur:** Textfelder (Chat, Bearbeiten-Seiten, Suche) sitzen jetzt direkt über der Tastatur. Bisher schob Android das Fenster zusätzlich zur App noch einmal um die Tastaturhöhe nach oben.

## 0.43.0

- **@-Kürzel im Chat:** Tippst du `@`, erscheint über der Tastatur eine Vorauswahl, die mit jedem Buchstaben filtert (Groß-/Kleinschreibung und Akzente egal): Orte, Tage („Tag 3“, „19.5.“), Unterkünfte, Züge, Flüge, Guides und Regionen. Das Gewählte steht farbig im Text und geht als genaue Referenz mit – der Chat weiß so eindeutig, was gemeint ist, und bekommt die Details gleich mit.
- **Referenzen im Verlauf:** Unter deinen Nachrichten stehen die erwähnten Objekte als Chips; ein Tipp öffnet Ort, Tag, Unterkunft, Fahrt, Guide oder Region.

## 0.42.0

- **Guide-Aufträge sichtbar, auch aus dem Chat:** Die Guide-Übersicht holt laufende Aufträge vom Server und zeigt sie mit Fortschritt – egal ob in der App oder vom Chat gestartet. Fehlgeschlagene Aufträge stehen einen Tag lang dort.
- **Hinweis am Guide:** Wird ein Guide gerade überarbeitet, steht oben „Wird gerade überarbeitet …“ mit dem aktuellen Schritt; schlägt es fehl, ein kurzer Hinweis (der alte Text bleibt). Ist der Auftrag fertig, synchronisiert die App sofort.
- **„Zuletzt recherchiert“:** Jeder Guide zeigt unten, wann der Server ihn zuletzt geschrieben hat.
- **Chat-Karte für Guides:** Startet der Chat einen Guide-Auftrag, erscheint unter der Antwort eine Karte mit dem Stand („läuft“, „fertig“, „fehlgeschlagen“); ein Tipp öffnet den Guide.

## 0.41.1

- **Unterkunftsseite mit Reitern:** „Übersicht“, „Zimmer & Ausstattung“ (mit „Auf einen Blick“ als Stichpunktliste, Quellen eingeklappt) und „Fotos“. Auf der Übersicht steht ein Fotostreifen direkt unter dem Kopfbild (Zimmerfotos zuerst); ein Tipp aufs Kopfbild öffnet die Fotos groß.
- **Check-in und Check-out mit Uhrzeit:** „Do, 14.05. ab 15:00“, „Sa, 16.05. bis 10:00“ – die gepflegten Zeiten fehlten bisher auf der Detailseite.

## 0.41.0

- **Sitzplätze und Klasse:** Züge und Flüge bekommen Klasse und Sitzplätze (Wagen, Platz, Person). Sie stehen in den Details, auf der Karte „Nächste Fahrt“ und im Chat („2. Klasse · Wagen 12, 111 + 114“).
- **Sitzplan:** Für ICE 4 sowie die A350-900 und A321neo von China Airlines und die A321neo und 787-9 von ANA zeichnet die App den Sitzplan selbst und hebt eure Plätze hervor – mit Fenster, Mitte oder Gang und ob ihr nebeneinander sitzt. Zugeordnet wird über die Flug- bzw. Zugnummer, im Bearbeiten lässt sich der Plan auch von Hand wählen.
- **Zimmer und Ausstattung:** Unterkünfte haben jetzt „Zimmer“ (Typ, Betten, Bad, Aussicht, Größe, Ausstattung) und „Unterkunft“ (Beschreibung, Verpflegung, Hausregeln, Ausstattung in Gruppen).
- **Recherchieren:** „Zimmer & Ausstattung recherchieren“ liest die Buchungsbestätigungen unter den Anhängen, die angegebenen Links und eine Websuche. Namen und Buchungsnummern werden nie übernommen. Fotos des Zimmertyps von den Seiten kommen, wo möglich, als „Zimmer“-Fotos in die Galerie.
- **Von Hand korrigieren:** Unter „Unterkunft bearbeiten“ lassen sich alle Angaben ändern; was du änderst, bleibt bei einer neuen Recherche erhalten („Alles neu recherchieren“ ersetzt auch das). Fotos der Unterkunft lassen sich per Tippen als Zimmerfoto markieren.
- **Chat:** kennt Zimmer, Verpflegung und Ausstattung eurer Unterkünfte.
- Benötigt das Server-Update.

## 0.40.0

- **Guides:** Allgemeine Reise-Guides wie Onsen-Knigge, Im Restaurant bestellen (mit Omakase, Izakaya, Ramen), Shinkansen, Tempel & Schreine oder Japanisch für unterwegs. Jeder Guide hat das Wichtigste vorn, Tun/Lassen-Listen und Sätze zum Zeigen auf Japanisch mit Lautschrift, zum Vorlesen und groß zum Hinhalten. Alles liegt offline auf dem Gerät.
- **Vorschläge aus der Reise:** Unter Mehr → Guides schlägt die App die Themen vor, die eure Orte, Unterkünfte und Fahrten berühren. Abhaken, „Ausgewählte erstellen“, fertig. Kommt später etwas Neues dazu, erscheint der passende Vorschlag. Abgelehnte Themen kommen nicht wieder.
- **Am richtigen Ort:** Orte, Unterkünfte, Fahrten und Tage zeigen ihre Guides als Chips (lange drücken: hier ausblenden, Plus: anheften). Auf der Heute-Seite steht „Für heute“ mit den Guides in der Reihenfolge des Tages und einer kurzen Vorschau.
- **Guides im Chat:** Der Chat kann Guides recherchieren, überarbeiten und zuordnen („häng den Omakase-Guide an das Sushi-Restaurant“, „zeig den Onsen-Guide bei allen Ryokans“).
- **Bessere Ortsrecherche:** Parallel sammelt jetzt nur Fakten mit Quellen, Claude Sonnet bewertet sie mit dem Reisekontext.
- **Reels finden den richtigen Ort:** Die KI unterscheidet den Ort, um den es geht, von Bahnhöfen, Vierteln und Kulisse, die nur zur Orientierung vorkommen. Diese stehen eingeklappt unter „Nur erwähnt“ und sind nicht vorausgewählt.
- **Richtige Position:** Reel-Orte werden über Google Places gefunden (auch kleine Lokale), mit Stadtteil. Ein Namensvetter weit weg (z. B. in Tansania) wird nie mehr genommen, lieber gibt es keine Position.
- **Filialen:** Hat ein Lokal mehrere Filialen, geht es um die aus dem Reel, die anderen stehen als „Weitere Filiale“ bei den Punkten vor Ort.
- **Chat-Funde übernehmen:** Orte, die der Chat im Web findet, sucht er jetzt über Google Places. So bekommen auch kleine Lokale eine Lage und den Knopf „Zu Orten“.
- **Google-Daten für übernommene Orte:** Orte aus Reels und dem Chat behalten ihre Google-ID. Der Server ergänzt danach Öffnungszeiten, Bewertung, Preisniveau, Website und Telefon (nur leere Felder, einmal pro Ort), und Google-Fotos funktionieren wie bei Wanderlog-Orten.
- **Recherche mit Google-Fakten:** Für jeden Ort mit Google-ID gehen Öffnungszeiten, Bewertung und Preis von Google als gesicherte Angaben in die Recherche.
- **Deutsch statt Japanisch:** Kommt eine Recherche oder ein Guide überwiegend auf Japanisch zurück, fragt der Server noch einmal auf Deutsch nach.
- Benötigt das Server-Update.

## 0.39.0

- **Stärkeres Modell für Chat und Einschätzungen:** Chat und „Orte einschätzen“ laufen jetzt auf Claude Sonnet 5.5 (`WLP_TEXT_MODEL`), Reels und Videos weiter auf Gemini Flash (`WLP_AI_MODEL`).
- **Chat kennt die ganze Reise:** Neben dem Reiseplan stehen jetzt alle hinterlegten Orte (mit Region, Einschätzung, reserviert, eingeplant am …) und alle Fahrten mit Nummern, Zeiten, Teilstrecken und gewählter Verbindung im Kontext. Details holt er weiter per Werkzeug.
- **Günstiger durch Prompt-Cache:** Der feste Teil des Kontexts ändert sich nur mit der Reise und wird zwischengespeichert; Datum, Wetter und der offene Bildschirm stehen dahinter.
- Benötigt das Server-Update.

## 0.38.0

- **Tagesablauf von Unterkunft zu Unterkunft:** Der Tag beginnt bei der Unterkunft der letzten Nacht und endet bei der Unterkunft der Nacht. Mit „Wege“ gibt es einen einstellbaren Weg zum ersten Programmpunkt und vom letzten zurück, mit Verkehrsmittel und „Verbindung abfragen“.
- **Fahrten an ihrer Uhrzeit:** Züge und Flüge stehen im Ablauf zwischen den Programmpunkten, mit Weg zum Abfahrtsbahnhof und vom Zielbahnhof weiter. Was zur Region der alten Unterkunft gehört, steht vor der Fahrt, was zur neuen gehört, danach; ohne Region entscheiden Uhrzeit und Lage.
- **Check-in und Check-out:** Unterkünfte haben „Check-in ab“ und „Check-out bis“. Der Abreisetag beginnt mit „Check-out bis 10:00“. Am Anreisetag steht „Check-in ab 15:00“ an der Unterkunft im Programm, sonst vor der Nacht, und „erst ab“, wenn sie früher geplant ist. Der Check-out steht auch unter „Fristen“ auf der Heute-Seite.
- **Warnung:** Reicht ein Weg zum Bahnhof nicht bis zur Abfahrt, sagt die Wege-Zeile das.

## 0.37.0

- **Chat-Umplanung räumt auf:** Ein neuer Tagesplan aus dem Chat ersetzt den ganzen Tag. Orte, die er weglässt, stehen auf der Plan-Karte als „Entfällt“ (abwählbar), statt still stehen zu bleiben. Notizen bleiben.
- **Keine doppelten Orte mehr:** Bevor der Chat einen Ort neu anlegt, prüft er Programm, Sammlung und Unterkünfte nach Name und Lage („Magome“ = „Magome-juku“). Ein schon geplanter Ort wird verschoben statt kopiert, eine Unterkunft nie als neuer Ort angelegt. Die App prüft das beim Übernehmen noch einmal.
- **Ort löschen:** Im ✎ eines Orts gibt es „Ort löschen“ (mit Rückfrage). Der Ort verschwindet aus der Sammlung und aus dem Programm aller Tage; ein Wanderlog-Import holt ihn nicht zurück.
- Benötigt das Server-Update.

## 0.36.1

- **Videozugriff nach dem Update:** Wenn die Fotos-Erlaubnis schon da war, fragt „Upload starten“ jetzt den Videozugriff an – sonst blieben Videos unsichtbar.
- **Pause gilt auch für Fotos:** „Uploads pausieren“ stoppt die Warteschlange vor dem nächsten Bild, nicht nur zwischen Video-Teilen.
- **Statuszeile:** „n ausstehend“ sinkt mit den Uploads, statt an der Zahl vom Scan-Start hängen zu bleiben.
- Benötigt das Server-Update.

## 0.36.0

- **Bilder-Upload für Videos:** Videos erscheinen als Vorschaubild; das volle Video lädt nur, wenn man es auf der Webseite anfordert. Der Upload geht in 8-MB-Stücken und lässt sich fortsetzen, ohne Größenlimit.
- **Web-Übersicht:** Tabs Fotos/Videos, Sortierung, Mehrfachlöschung, Wiedergabe, Geräte-Status und Pause/Fortsetzen.
- **Alle Fotos:** Der Upload nimmt jedes Bild mit, nicht nur vom alten Filter ausgewählte.
- Benötigt das Server-Update.

## 0.35.0

- **ÖPNV-Suche auch in Deutschland:** Liegen Start und Ziel nicht in Japan, sucht die Verbindungssuche über Transitous (offene Fahrplandaten) – Deutsche Bahn, üstra und der übrige Nah- und Fernverkehr in einer Auskunft, mit Gleis/Bahnsteig und Umstiegen, ohne Umschalten. Bahnhöfe gibt man mit ihrem Namen ein (z. B. „Hannover Kröpcke“). Fahrpläne gibt es dort meist erst einige Wochen im Voraus; vorher sagt die Suche das.
- **Routenvorschau im Reise-Detail:** unter dem Kopf die durchgehende Route aller Teilstrecken.
- Benötigt das Server-Update.

## 0.34.0

- **Teilstrecken sortieren:** Im Reise-Detail verschieben Pfeile eine Teilstrecke nach oben oder unten; die Reihenfolge wird gespeichert (ohne sie gilt die Abfahrtszeit). Eine über „＋ Teilstrecke“ eingefügte Strecke landet genau an der gewählten Stelle.
- **Routenvorschau für Reisen:** Die Reise-Karte in der Logistik zeigt wieder die Karte – als durchgehende Route über alle Teilstrecken.

## 0.33.0

- **Reisen aus Teilstrecken:** Zusammenführen löscht nichts mehr – Züge, Flüge und ÖPNV-Fahrten werden zu einer Reise gruppiert und behalten ihre eigenen Nummern, Zeiten, Gleise, Tickets und ihr eigenes Live-Tracking.
  - **Liste:** eine Karte pro Reise mit Gesamtstrecke und den Teilstrecken, dazwischen „Umstieg 45 Min.“ (rot, wenn knapp).
  - **Reise-Detail:** kompakte Timeline – pro Teilstrecke Nummer, Zeiten, Gleis/Terminal/Gate und Live-Status; dazwischen Umstiegszeit, „Gleis 8 → Gleis 9“ bzw. Terminal/Gate, „gleicher Bahnhof/Flughafen“ oder der Fußweg zwischen zwei Orten, Warnung bei knappen oder überschneidenden Umstiegen.
  - **„＋ Teilstrecke“** vor, zwischen und nach den Strecken: Zug/ÖPNV (Formular und Verbindungssuche vorausgefüllt – vor einem Flug mit „Ankunft bis 90 Min. vor Abflug“), Flug oder eine vorhandene Fahrt. Teilstrecken lassen sich aus der Reise entfernen, die Reise auflösen.
  - **„Zu Reise zusammenführen“** in jeder Fahrt: beliebige Fahrten und Flüge per Häkchen auswählen (zeitlich nächste zuerst).
  - Früher zusammengeführte Einträge: **„In Teilstrecken aufteilen“**.
  - „Nächste Fahrt“ auf der Heute-Seite nennt die folgende Teilstrecke und den Umstieg.

## 0.32.0

- **Eigene Titelbilder:** Bei Orten und Unterkünften öffnet das Bild-Symbol im Kopf „Titelbild“ – Wanderlog-Fotos, eigene Fotos oder Google-Fotos wählen, ein Foto hochladen oder zurück zum Standardbild. Das Bild erscheint im Kopf, in den Ortslisten, in der Logistik und als Tagesbild; es wird synchronisiert und vom Wanderlog-Import nicht überschrieben. Unterkünfte haben dafür jetzt auch einen Fotos-Bereich.
- **Eigene Links:** Orte, Unterkünfte, Züge, Flüge und Tage können Links bekommen (Name und URL, z. B. Tickets, Buchung, Infos). Sie stehen als Buttons neben Navigation, Website & Co.; „Link“ in der Reihe fügt sie hinzu oder ändert sie. Ohne „https://“ wird es ergänzt.

## 0.31.0

- **Live-Status für Shinkansen:** Für Züge mit Shinkansen-Nummer (z. B. „Nozomi 21“, auch „Nozomi 21 / Shinano 7“) zeigen Detailansicht und „Nächste Fahrt“, wo der Zug gerade ist und ob er pünktlich ist („Running between KYOTO and SHIN-OSAKA · Delayed 5 min“), dazu den Status der Linie. Abgefragt nur ab 1 Stunde vor Abfahrt bis kurz nach der Ankunft. Quelle: JR Cyberstation über den inoffiziellen Dienst shinkansen-live.vercel.app – kann sich ändern oder wegfallen. Andere Züge (Limited Express, Nahverkehr) haben keinen Live-Status.

## 0.30.0

- **Live-Status für Flüge** (AirLabs): In der Flug-Detailansicht und in „Nächste Fahrt“ stehen Status (planmäßig, in der Luft, gelandet, annulliert), Verspätung, geplante und erwartete Zeiten, Terminal, Gate und Gepäckband. Abgefragt wird erst ab etwa 24 Stunden vor Abflug, dann stündlich, ab 3 Stunden vorher alle 10 Minuten, in der Luft alle 20 Minuten; nach der Landung nicht mehr. Der Server speichert alles zwischen, damit das Monatskontingent reicht.
- Benötigt das Server-Update und `WLP_AIRLABS_KEY`.

## 0.29.0

- **Logistik verwalten:** „Hinzufügen“ in der Logistik legt einen Zug, einen Flug oder eine Unterkunft neu an.
- **Unterkünfte** lassen sich jetzt anlegen, bearbeiten und löschen: Ort über die Suche (mit Adresse und Position für Karte, Wege und Wetter), Region automatisch aus der Lage oder gewählt, Check-in/-out, Stornofrist und -bedingungen, Buchungsnummer, Erwachsene, Zimmer und Notiz.
- **Züge und Flüge:** Zugnummer (z. B. „Nozomi 21“) bzw. Flugnummer, Buchungsnummer und Notiz sind bearbeitbar.
- **ÖPNV-Suche in der Fahrt:** „Verbindung suchen“ im Zug öffnet die Fahrplanauskunft mit Start, Ziel und Zeit; „Übernehmen“ setzt Bahnhöfe, Zeiten, Umstiege, Linie und Zugnummer. Die Verbindung bleibt an der Fahrt gespeichert – Detailansicht, „Nächste Fahrt“ und die Jetzt-Karte zeigen damit das **Gleis**.

## 0.28.0

- **Fotos vom Ort:** Im Fotos-Tab eines Ortes steht über den eigenen Fotos eine Zeile mit Fotos des Ortes – sofort die Bilder aus Wanderlog, mit „Mehr von Google“ bis zu 10 weitere von Google Places (mit Nennung der Fotografen). Antippen öffnet die Fotos im Vollbild zum Durchwischen. Einmal geladene Google-Fotos bleiben auf dem Gerät und auf dem Server gespeichert.
- Benötigt das Server-Update; der Server nutzt den Google-Schlüssel der Routen (oder `WLP_GOOGLE_PLACES_KEY`), die Places API muss dafür freigegeben sein.

## 0.27.0

- **Heute als Dashboard:** Die Heute-Seite besteht jetzt aus kompakten Widgets, die nur erscheinen, wenn sie etwas zu zeigen haben.
  - **Tagesablauf:** eine große Karte für das, was gerade dran ist (oder als Nächstes kommt) – mit „bis ca.“, Öffnungsstatus („offen bis 18:00“, „schließt in 25 Min.“, „geschlossen – öffnet 10:00“), Weg, Tickets, „Reservierung offen“ und Route-Button, darunter „Danach: … · los in 20 Min.“. Darunter der ganze Tag in einzeiligen Zeilen (✓ erledigt, ~ geschätzte Zeiten, Wege, Öffnungszeiten), Züge und Flüge mittendrin, am Ende die Unterkunft mit Entfernung.
  - **Nächste Fahrt:** der nächste Zug oder Flug in den nächsten 36 Stunden mit Countdown und Tickets (steht die Fahrt gerade an, zeigt sie die große Karte).
  - **Wetter | Unterkunft** als Kacheln nebeneinander (Wetter antippen: Stunden), Regen-Hinweis darunter.
  - **Fristen:** offene Reservierungen und Stornofristen.
  - **Jetzt geöffnet:** klein ganz unten.
- Vor der Reise: Countdown, die erste Fahrt, sobald sie näher rückt, das Wetter zum Start und die Fristen.

## 0.26.2

- **Teilweise Rückzahlung:** Unter jedem Ausgleichsvorschlag gibt es „Teilbetrag“ (Formular mit dem noch offenen Betrag als Hinweis) und „Komplett bezahlt“ (trägt den vollen Betrag sofort ein). „Zahlung eintragen“ im Abschnitt Ausgleich geht auch ohne Vorschlag.

## 0.26.1

- Behoben: Der Budget-Tab zeigte nur einen leeren Platzhalter statt der Übersicht.

## 0.26.0

- **Budget (neuer Tab):** Alle Kosten der Reise mit Gesamtsumme, Summen nach Kategorie, was beim Anbieter noch offen ist, und pro Person „bezahlt / Anteil / Saldo“. „Ausgleich“ schlägt vor, wer wem wie viel zahlt; „Als bezahlt eintragen“ hält die Zahlung fest. Liste aller Kosten mit Filter nach Kategorie und Person.
- **Kosten eintragen:** Betrag und Währung (mit Kurs zu Euro), Kategorie, Datum, wozu sie gehören, wer bezahlt hat und die Aufteilung – gleich, nach Prozent oder nach Beträgen – mit dem, was jede Person schon zurückgezahlt hat, und dem Status beim Anbieter (offen, angezahlt, bezahlt). Die Aufteilung wird geprüft (100 % bzw. voller Betrag).
- **Kosten an Unterkunft, Flug, Zug und Ort:** Jede Detailseite zeigt ihre Kosten mit Summe; „Kosten hinzufügen“ füllt Bezug, Kategorie und Datum vor.
- **Kurse:** Für Fremdwährungen schlägt die App den EZB-Kurs vor; wechselt eine Kosten auf „bezahlt“, wird der Kurs dieses Tages einmal übernommen. Ein von Hand eingetragener Kurs bleibt.
- **Personen:** Die Mitreisenden lassen sich im Budget verwalten (hinzufügen, umbenennen; wer an Kosten beteiligt ist, bleibt).
- **Aus Wanderlog übernommen:** Mitreisende, wer bezahlt hat, die Aufteilung, die Ausgleichszahlungen und „nicht bezahlt“ aus der Beschreibung als Status. Neue Kosten in Wanderlog kommen weiter dazu, Änderungen in der App haben Vorrang.
- Benötigt das Server-Update (Import und Kurse).

## 0.25.0

- **Wetter:** Für jeden Reisetag das Wetter an der Unterkunft – die Vorhersage des japanischen Wetterdienstes (JMA, 5-km-Modell für die nächsten Tage) über Open-Meteo, weiter voraus andere Modelle als Tendenz und ohne Vorhersage das Mittel der letzten 10 Jahre („Typisches Wetter“). Zu sehen im Tag (antippen für die Stunden), auf der Heute-Seite (heute und morgen, vor der Reise der erste Tag) und als Symbol mit Temperatur in der Tagesliste.
- **Regen-Hinweis:** Regnet es an einem Tag mit Wanderung, Garten, Aussichtspunkt & Co., warnt der Tag und „Umplanen“ öffnet den Chat. Der Chat kennt das Wetter aller Tage, schlägt bei Regen Orte für drinnen oder einen Tagestausch vor, und der Plan-Check meldet Regen bei Outdoor-Programm.
- **Reservierungen:** Eingeplante Orte, die laut Recherche („Buchbarkeit“, Hinweise), Tag oder Notiz eine Reservierung oder Tickets im Voraus brauchen, zeigen „Reservierung nötig“ mit einem Schalter „Reserviert“. Solange er aus ist, erinnert die App 30, 14, 7 und 2 Tage vor dem Tag – direkt in der Benachrichtigung lässt sich „Reserviert“ tippen. Offene Reservierungen stehen auch auf der Heute-Seite.
- Benötigt das Server-Update.

## 0.24.0

- **Verbindungen im Chat:** „Wann fährt der letzte Zug zurück?“, „Wie lange laufe ich vom Onsen zur Unterkunft?“ – der Chat fragt die Fahrplanauskunft (Abfahrt, Umstiege, Gleis, Preis) und Fuß-/Autorouten ab, statt Zeiten zu raten.
- **Plan-Check:** „Passt mein Programm morgen?“ – der Chat rechnet den Tag durch (Wege, Aufenthaltsdauer, Öffnungszeiten und Ruhetage, Zug- und Flugzeiten) und nennt Probleme mit Lösungsvorschlag.
- **Tag nach Wünschen planen:** „Plan mir den Kiso-Tag: Wanderung, danach Onsen, abends gut essen“ oder „Füll die Lücke 12–15 Uhr“ – der Chat zeigt eine Plan-Karte mit dem ganzen Ablauf. Jede Änderung hat ein Häkchen; neue Punkte sind als „Neu“ markiert, wegfallende rot, durchgestrichen und mit „Entfällt“. „Plan übernehmen“ schreibt die angehakten Änderungen, „Zurücksetzen“ macht es rückgängig.
- **Verlauf eines Tages:** Vor jedem übernommenen Plan (und jedem Wiederherstellen) speichert der Tag sein Programm. Unter „Verlauf“ im Programm lässt sich jede Version wiederherstellen (die letzten 10, auf allen Geräten).
- **Standort mitsenden:** Ein Schalter im Chat schickt deinen Standort mit („Was ist hier in der Nähe offen?“, „Wie komme ich von hier zurück?“). Die Berechtigung wird erst beim Einschalten abgefragt; der Standort wird nur für die jeweilige Antwort genutzt und nicht im Chat gespeichert.
- Benötigt das Server-Update.

## 0.23.0

- **Aus dem Chat einplanen:** Unter den Karten im Reise-Chat gibt es jetzt „Einplanen“. Ein Dialog fragt Tag und Stelle im Programm (am Anfang, nach einem Programmpunkt, am Ende); hat der Chat einen Tag oder eine Stelle vorgeschlagen, ist das vorausgewählt.
- **Webfunde zu Orten hinzufügen:** Findet der Chat im Web einen konkreten Ort, schlägt der Server dessen Lage nach; die Karte bekommt dann „Zu Orten“ (in die Region der nächsten Unterkunft, mit dem Link als Notiz) und „Einplanen“. Ist der Ort schon hinterlegt, steht dort „Hinterlegt“ statt eines Duplikats.
- Der Chat selbst ändert weiterhin nichts: geschrieben wird erst, wenn du tippst – offline möglich und synchronisiert wie jede andere Änderung. Benötigt das Server-Update.

## 0.22.1

- **Reise-Chat kennt mehr Kontext:** alle Unterkünfte mit Adresse, den ganzen Reiseplan (Übernachtung, Programm, Fahrten je Tag) und Entfernungen. Auf einem Tag sieht er Unterkunft, Programm und offene Vorschläge samt Entfernung zur Unterkunft; „in der Nähe“ sucht er im Umkreis statt in der ganzen Region (Server-Update nötig).
- Im Querformat mit zwei Spalten öffnet der Chat mit dem Tag bzw. Ort, der gerade rechts angezeigt wird, und es gibt nur noch ein Chat-Symbol.

## 0.21.0

- **Reise-Chat** mit KI: über das Chat-Symbol oben (im Bildkopf von Heute, Tag, Region, Ort und Buchung, auf den Tab-Startseiten in einer schmalen Leiste) öffnet sich der Chat. Frag nach Vorschlägen oder nenne Wünsche („Regentag“, „gutes Essen, nicht touristisch“): Er sucht in euren hinterlegten Orten, beachtet Region und Öffnungstage des Tages und zeigt seine Empfehlungen als Karten, die die Ortsdetails öffnen.
- Auf Wunsch sucht er im Web (Parallel) nach neuen Orten oder beantwortet allgemeine Fragen; Webfunde erscheinen als Karten mit Link und dem Hinweis „nicht hinterlegt“.
- Der Bildschirm, von dem aus du den Chat öffnest, geht als Kontext mit (z. B. „Kontext: Tag Fr 02.04. · Kyoto“); antippen entfernt ihn.
- Chats liegen auf dem Server: mehrere Chats, auf allen Geräten und für alle Mitreisenden sichtbar, mit Liste, „Neuer Chat“ und Löschen. Eine Antwort läuft auch weiter, wenn die App geschlossen wird. Benötigt `WLP_OPENROUTER_KEY` auf dem Server, für die Websuche zusätzlich `WLP_PARALLEL_KEY`.

## 0.19.0

- **Fotogalerie** für jeden Ort und jeden Tag: neuer Tab „Fotos“ mit Vorschaubildern, „Fotos hinzufügen“ wählt mehrere Bilder auf einmal aus der Galerie. Ein Tipp öffnet die Vollbildansicht zum Durchwischen, dort lässt sich ein Foto auch löschen.
- Fotos werden vor dem Hochladen auf höchstens 2560 Pixel verkleinert und aufrecht gedreht; Metadaten wie der Aufnahmeort werden dabei entfernt. Sie synchronisieren wie Anhänge und sind danach auf allen Geräten da, auch offline.
- Fotos und Anhänge (Tickets, PDFs) bleiben getrennt.

## 0.18.1

- Ein Tag, der aus „Heute“ geöffnet wurde (Kopf oder Ziel antippen), gehört jetzt zum Reise-Tab: Der Tab „Heute“ führt wieder zurück.
- In der Tagesansicht öffnet ein Tipp auf einen Ort dessen Details; zurück geht es zum Tag. Orte, die nur im Programm stehen, werden dabei als „geplant“ in der nächsten Region gespeichert.

## 0.18.0

- **Zugänge verwalten** (Einstellungen → Server → „Zugänge verwalten (Admin)“): Mit dem Admin-Token des Servers (`WLP_ADMIN_TOKEN`) siehst du alle Zugänge, legst neue an und widerrufst sie. Jeder Zugang hat einen QR-Code, mit dem sich ein weiteres Gerät direkt einrichtet. Den Admin-Token gibst du einmal ein oder scannst ihn; er bleibt auf dem Gerät und wird nie zum Synchronisieren benutzt.

## 0.17.0

- **Heute simulieren** (nur im Debug-Modus, Einstellungen → Entwicklung): ein Datum und auf Wunsch eine Uhrzeit, die der Heute-Screen vorgibt, um ihn vor der Abreise zu testen. Eine Leiste über „Heute“ zeigt den simulierten Tag, schaltet einen Tag vor oder zurück oder die Simulation aus.
- **QR-Code anzeigen** (Einstellungen → Server, in jedem Profil): der Einrichtungs-Code mit Adresse und Token der aktuellen Verbindung, um ein weiteres Gerät einzurichten.

## 0.16.0

- **Debug-Modus** (Einstellungen → Entwicklung): ein eigenes Profil mit eigenen Verbindungsdaten und eigenen lokalen Daten (Reise, Sync-Stand, Anhänge, Wege, Erinnerungen). Die normale Verbindung zum Heimserver bleibt unberührt; beim Zurückschalten ist alles wie vorher. Umschalten startet die App neu, im Debug-Modus zeigt ein rotes „DEBUG“ oben, mit welchem Server die App gerade spricht.

## 0.15.0

- **ÖPNV-Verbindungen für ganz Japan:** Wege mit „ÖPNV“ in der Tagesansicht zeigen jetzt echte Verbindungen aus dem japanischen Fahrplan (JR, Shinkansen, Privatbahnen, U-Bahn, Busse): Abfahrt und Ankunft, Dauer, Umstiege und den **Preis** mit Aufschlüsselung (Fahrpreis und Zuschläge). Aufgeklappt stehen jede Teilstrecke mit Linie, Richtung und Gleisen sowie die Fußwege zum und vom Bahnhof; die Karte führt über die Umstiegsbahnhöfe.
- **„Verbindung abfragen“:** ein eigener Screen, erreichbar über den Lupen-Button am ÖPNV-Weg in der Tagesansicht und über „Abfragen“ in der Tageskarte. Bahnhöfe (nahe Bahnhöfe zur Auswahl oder japanisch eingetippt), Datum, Uhrzeit, Abfahrt/Ankunft, Sortierung (schnellste, günstigste, wenig Umstiege) und Verkehrsmittel lassen sich anpassen. Die Suche nutzt aktuelle Daten. Eine Verbindung lässt sich für den Weg übernehmen und gilt dann auf allen Geräten.

## 0.14.0

- **Updates in der App:** Die App sucht selbst nach neuen Versionen. Gibt es eine, zeigt sie diese Liste an und bietet das Update an. Nach dem Bestätigen lädt sie es herunter und startet die Installation.
- Unter Einstellungen stehen die installierte Version und „Nach Updates suchen“.
- Neue Versionen werden automatisch auf GitHub gebaut und veröffentlicht.

## 0.13.4

- Sync-Button funktioniert wieder direkt nach einem fehlgeschlagenen Sync.

## 0.13.3

- Ortssuche findet wieder Orte, auch wenn die Karte weit herausgezoomt ist oder der Ortsdienst kurz hakt.

## 0.13.2

- Orte aus Reels verlieren seltener ihre Kartenposition; fehlt sie, lässt sie sich über „Position suchen“ setzen.

## 0.13.1

- Recherche- und Einschätzungsergebnisse schreibt der Server direkt in die Orte; die App synchronisiert nur noch.

## 0.13.0

- „Ablauf“ zeigt Reel-Auswertungen, Recherchen und Einschätzungen live, dazu die Liste „KI-Aufträge“.
