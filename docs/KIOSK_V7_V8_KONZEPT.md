# Gramophone-Kiosk v7 + v8: Bedienleiste und Musikordner

**Datum:** 27.12.2026  
**Gerät:** Xiaomi Mi Max 3 (Android 10 / MIUI)  
**Basis:** v6-Entwicklungsbranch `feature/kiosk-topbar-no-speed-20261227`  
**Feature-Branch:** `feature/kiosk-v7-v8-controls-folders-20261227`  
**Status:** Quellcode implementiert, **APK-Build und Gerätetest noch offen**.

## Ziel

Kindgerechte Bedienung durch wenige, überall verfügbare Schaltflächen und eine von Eltern ausgewählte Musiksammlung. Einstellungen sollen nicht zufällig vom Kind verändert werden; für die Musikbibliothek wird die vorhandene PIN-geschützte Administration verwendet.

## v7: Obere Steuerleiste statt zweiter Album-Bedienzeile

Die bestehende v6-Leiste wird erweitert. Reihenfolge von links nach rechts:

**[Home] – [Play/Pause] – [Wiederholen] – [Sortieren] – [Bluetooth]**

Der bisherige separate Bereich mit Abspielen / Zufallswiedergabe / Sortieren im Album wird entfernt. Der Titelzähler (z. B. „30 Titel“) bleibt sichtbar, der zusätzliche Platz wird zurückgewonnen.

### Home

Führt zur obersten Albumübersicht zurück, **ohne die Musik anzuhalten**.

### Play/Pause (rote bzw. grüne Rückmeldung)

- **Rot:** gerade keine Wiedergabe (Play-Symbol).
- **Grün:** Musik läuft (Pause-Symbol).
- Während einer Pause lässt sich mit einem Tipp fortsetzen.
- Bei leerer Wiedergabeliste und geöffnetem Album beginnt Play mit dem ersten Titel dieses Albums.
- Bei leerer Wiedergabeliste und ohne geöffnetes Album geschieht nichts; die App startet nicht ungefragt zufällige Musik.

### Wiederholung (eigener Button)

Ein Tipp schaltet zyklisch durch:

1. **Aus:** Nach Ende der Liste nicht von vorn beginnen.
2. **Alle:** Gesamte aktuelle Wiedergabeliste wiederholen.
3. **Ein Titel:** Aktuellen Titel wiederholen.

Ein wiederholtes Symbol mit der Ziffer 1 kennzeichnet Einzeltitel-Wiederholung. Inaktiv ist der Button grau, aktive Modi sind blau markiert. Der Zustand wird vom Media3-Player bezogen.

**Wichtig:** Wiederholen ist nicht dasselbe wie zufällige Wiedergabe. Die bisherige „Shuffle all“-Aktion der doppelten Albumleiste entfällt; der neue Schalter bezieht sich tatsächlich auf den Repeat-Modus.

### Sortieren

- Öffnet im **geöffneten Album** das bereits von Gramophone verwendete Sortiermenü.
- Verwendet dieselben Sortiervarianten und gespeicherten Einstellungen wie die bisherige Sortier-Schaltfläche.
- Ohne geöffnetes Album erscheint eine kurze Aufforderung, zuerst ein Album zu öffnen.
- Das Menü ändert die Darstellungsreihenfolge der Albumtitel. Bereits laufende Musik wird dabei nicht unterbrochen.

### Bluetooth

- **Grün:** Android meldet ein verbundenes Bluetooth-Audiogerät.
- **Rot:** kein Bluetooth-Audiogerät verbunden.
- Der Status aktualisiert sich bei Änderungen der Android-Audioausgänge.
- Anzeige bedeutet **verbunden**, nicht zwingend „der Ton läuft bereits über dieses Gerät“.
- Die Anzeige ersetzt weder das Android-Bluetooth-Pairing noch die separat konfigurierten Lautstärkelimits.

### Leiste und Platzbedarf

Mit fünf Symbolen bleiben die Schaltflächen ausreichend groß; auf sehr schmalen Displays und im Querformat ist die Darstellung im Gerätetest zu prüfen. Die Leiste soll auch beim vollständig geöffneten Player sichtbar bleiben.

## v8: Mehrere Musikordner auswählen

**Die nötige Filterfunktion existierte bereits in Gramophone.** Für v8 wurde sie über den vorhandenen Administrationszugang zugänglich gemacht.

### Einstieg

1. Auf der Hauptseite **5× auf „Gramophone“** tippen.
2. **Admin-PIN** eingeben.
3. **„📁 Musikordner auswählen …“** auswählen.
4. Die App öffnet die existierende Ordnerverwaltung direkt auf dem Tab **Whitelist**.

### Auswahlverfahren

- Es erscheint eine Liste der auf dem Gerät durch den Android-Medienscanner **bereits gefundenen Audioordner**.
- Die Eltern setzen Häkchen bei **einem oder mehreren Ordnern**.
- Die Whitelist wird über Gramophones bisherige Preference `folderAllow` gespeichert.
- Der Medienleser berücksichtigt ausschließlich Titel aus ausgewählten Ordnern **einschließlich der Unterordner**. Andere Ordner werden in der Bibliothek ausgefiltert.
- **Leere Whitelist:** Kein Filter, alle sonst zulässigen Audiodateien werden angezeigt.
- Die Änderungen fließen über den vorhandenen `FlowReader` in die Bibliothek ein; bei Bedarf Medienbibliothek aktualisieren bzw. Hauptseite neu öffnen.

### Grenzen und Hinweise

- Dies ist keine Dateiauswahl-App mit freier Navigation zu beliebigen Android-Dateien. Angeboten werden die vom Medienscanner erkannten Musikordner.
- Dateien, die Android nicht als Audio erkennt, können nicht darüber hinzugefügt werden.
- Ein Ordner mit weiteren Unterordnern schließt sie mit ein.
- Die Ansicht enthält weiterhin auch den ursprünglichen Blacklist-Tab. Das ist eine weitere Ausschlussfunktion; für den gewünschten Kinderbetrieb nach Möglichkeit nur die Whitelist nutzen.
- Die Auswahl schützt nicht vor Dateizugriffen anderer Apps; sie beschränkt lediglich die von Gramophone eingelesene Musikbibliothek.

## Bestehende Funktionen, die erhalten bleiben sollen

- PIN-geschützte Administration.
- Emoji-Ersetzung für Lied- und Albumnamen.
- Kindgerechtes Antippen von Alben und große Player-Elemente.
- Lautstärkelimits für internen Lautsprecher und Bluetooth.
- Bluetooth-Verbindungsanzeige.
- Normale Wiedergabegeschwindigkeit (100 %) aus v6.
- GitHub-Actions-APK-Build und automatische Versionierung.

## Abnahme auf dem Mi Max 3

- [ ] `assembleKiosk` läuft vollständig durch.
- [ ] Oben fünf Symbole, darunter auf der Albumseite keine zweite Play/Shuffle/Sort-Leiste mehr.
- [ ] Albumtitelzähler sichtbar; Liste nutzt den frei gewordenen Platz.
- [ ] Play ist rot bei Pause/Stopp, Pause ist grün bei laufender Wiedergabe.
- [ ] Bluetooth rot ohne Audiogerät und grün nach Verbindung; Rückwechsel nach Trennung.
- [ ] Neuer Wiederhol-Button durchläuft Aus → Alle → Ein Titel → Aus.
- [ ] Wiederholung überlebt den Wechsel zwischen Player-/Albumansichten.
- [ ] Sortierung öffnet sich im Album und ändert die Titelreihenfolge.
- [ ] Home kehrt zur obersten Albumseite zurück; Wiedergabe läuft weiter.
- [ ] Admin-PIN → „Musikordner auswählen …“ öffnet direkt die Whitelist.
- [ ] Mehrfachauswahl zweier Ordner zeigt Musik aus beiden und ihren Unterordnern.
- [ ] Musik aus nicht gewählten Ordnern wird nicht angezeigt.
- [ ] Leeren der gesamten Whitelist hebt die Einschränkung wieder auf.
- [ ] Bereits vorhandene Lautstärkebegrenzungen bleiben wirksam.
- [ ] Auf dem Mi Max 3 treten keine Abstürze, fehlerhaften Insets oder verdeckten Bedienelemente auf.

## GitHub-Actions-Hinweis für später

Die bereits gemeldeten Warnungen zur Node.js-20-Abkündigung und zu `actions/setup-java@v4` werden **absichtlich nicht** in v7/v8 geändert. Die Workflow-Modernisierung ist ein getrennter nächster Entwicklungsschritt.

## Freigabe

Dieser Entwicklungsschritt baut auf v6 auf. Erst nach erfolgreichem Build und Mi-Max-3-Test die Änderungen in die Basis übernehmen. Kein automatischer Merge in `beta`.
