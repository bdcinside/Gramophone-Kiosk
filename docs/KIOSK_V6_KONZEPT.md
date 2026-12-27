# Gramophone-Kiosk v6 – feste Bedienleiste und vereinfachter Player

**Stand:** 27. Dezember 2026  
**Projekt:** [bdcinside/Gramophone-Kiosk](https://github.com/bdcinside/Gramophone-Kiosk)  
**Entwicklungszweig:** `feature/kiosk-topbar-no-speed-20261227`  
**Status:** Implementierung in der Entwicklungsbranch; vollständiger Android-Build und Praxistest auf dem Xiaomi Mi Max 3 stehen noch aus.

## 1. Ausgangssituation und Zielgruppe

Gramophone-Kiosk ist eine für die eigenständige Musikwiedergabe durch ein kleines Kind vereinfachte Variante des Android-Musikplayers Gramophone. Das Gerät (Xiaomi Mi Max 3, Android 10/MIUI) wird mit einem gesonderten Kiosk Launcher betrieben. Die Benutzeroberfläche soll durch große, klare Schaltflächen auch ohne umfangreiche Lesefähigkeiten verständlich sein.

**Leitgedanke:** Das Kind soll Alben auswählen und Musik hören können, ohne sich durch technische Einstellungsmenüs, wechselnde Navigationsansichten oder unklare Verbindungszustände arbeiten zu müssen.

Der Kiosk Launcher reduziert die Wege zu anderen Apps; das ist **keine vollständige System-Isolation**. Die Änderungen an Gramophone sind zusätzliche Maßnahmen zur Vereinfachung der Bedienung, kein eigenständiger Sicherheitsmechanismus.

## 2. Ziel und Nutzen der Anpassung v6

Die neue Version verfolgt vier konkrete Ziele:

1. **Weniger Ablenkung:** Nicht benötigte Einstellungen zur Wiedergabegeschwindigkeit aus dem Player entfernen.
2. **Überall dieselben Grundfunktionen:** Home und Play/Pause unabhängig von der aktuell geöffneten Musikansicht bereitstellen.
3. **Bluetooth-Verbindung sofort erkennbar machen:** Verbindungsstatus ohne Android-Schnelleinstellungen oder Untermenüs anzeigen.
4. **Orientierung erleichtern:** Ein Tastendruck führt zur obersten Albumübersicht zurück, ohne laufende Musik abzubrechen.

## 3. Neue dauerhaft sichtbare obere Leiste

Schematische Reihenfolge von links nach rechts:

`[ Home ]                    [ Play / Pause ]                    [ Bluetooth ]`

Die Leiste ist als eigene Komponente im Hauptlayout über den anderen Inhalten vorgesehen. Sie soll auch dann zugänglich bleiben, wenn die große Playeransicht geöffnet ist.

### Home

- Symbol: Haus.
- Aktion: Geöffnete Zusatzansichten schließen bzw. zur Hauptnavigation zurückkehren, Reiter **Alben** auswählen und dessen Ausgangsansicht ansteuern.
- Bestehende Wiedergabe: **nicht anhalten oder neu starten**.
- Nutzen: Ein sicherer, wiedererkennbarer Rückweg, auch nach mehreren Navigationsschritten.

### Play/Pause

- Symbol: Dreieck bei angehaltener Wiedergabe, Pause-Striche bei laufender Wiedergabe.
- Aktion: Aktuellen Titel pausieren oder wieder fortsetzen.
- Ohne bereits ausgewählte Wiedergabeliste: Schaltfläche deaktiviert; ein neuer zufälliger Titel wird nicht automatisch gewählt.
- **Pause bedeutet nicht Stoppen/Löschen der Warteschlange:** Position und aktueller Titel sollen erhalten bleiben.
- Nutzen: Wichtigste Bedienfunktion bleibt unabhängig von der aktuellen Ansicht zugänglich.

### Bluetooth-Status

- Symbol: Bluetooth.
- **Grün:** Android meldet ein verbundenes Bluetooth-Audiogerät.
- **Dunkelgrau:** Android meldet kein verbundenes Bluetooth-Audiogerät.
- Aktualisierung: beim Öffnen der App sowie bei Hinzufügen/Entfernen eines Audio-Ausgabegeräts über Androids `AudioManager` und `AudioDeviceCallback`.
- **Bewusste Abgrenzung:** Grün zeigt ein verbundenes Bluetooth-**Audiogerät** an, nicht zwingend, dass der gerade laufende Ton tatsächlich dorthin geroutet wird. Die bloße Aktivierung von Bluetooth ohne verbundenes Audiogerät reicht nicht aus.
- Das Symbol dient der Anzeige, nicht dem Öffnen von Android-Einstellungen oder dem Pairing.
- Nutzen: Das Kind beziehungsweise die Eltern sehen ohne Wechsel in die Systemoberfläche, ob Kopfhörer oder Lautsprecher erkannt werden.

## 4. Wiedergabegeschwindigkeit: immer normal

- Die Geschwindigkeitssteuerung wird in der vollständigen Playeransicht ausgeblendet.
- Beim Wiederherstellen der letzten Wiedergabe werden **Tempo und Tonhöhe auf 1,0 / 100 %** festgelegt.
- Meldet der Player eine abweichende Wiedergabegeschwindigkeit oder Tonhöhe, versucht der Wiedergabedienst, beide wieder auf 1,0 zu setzen.
- Kein gesonderter Konfigurationsschalter vorgesehen; die Funktion ist bewusst nicht Teil des Kinder-Bedienkonzepts.
- Zweck: Kein versehentlich verlangsamtes, beschleunigtes oder in der Tonhöhe verändertes Kinderlied.

**Hinweis:** Diese Änderung bezieht sich auf die Geschwindigkeit und Tonhöhe der Musikwiedergabe; sie ist unabhängig von der Lautstärkeeinstellung.

## 5. Bezug zu bereits vorhandenen Kiosk-Funktionen

v6 baut auf dem bisherigen Funktionsumfang auf. Folgende Funktionen sollen unverändert erhalten bleiben:

- Versteckter, PIN-geschützter Administrationszugang (fünffaches Tippen auf „Gramophone“).
- Kindgerechte Album-Bedienung und vergrößerte Wiedergabeschaltflächen.
- Optionale Offline-Emoji-Ersetzung für Lied- und Albumnamen.
- Konfigurierbare Lautstärkebegrenzungen für **Gerätelautsprecher und Bluetooth** (v5) sowie optionale ReplayGain-Angleichung bei passenden Metadaten.
- Wiederverwendung des bestehenden Paketnamens und GitHub-Actions-Builds.

**Abgrenzung:** v6 verändert die Lautstärkelimits nicht. Ein grünes Bluetooth-Symbol ist **keine Zusicherung einer sicheren Kopfhörerlautstärke**.

## 6. Technisches Änderungsbild

| Komponente | Zweck |
| --- | --- |
| `ui/MainActivity.kt` | Leiste initialisieren, Media3-Wiedergabestatus auswerten, Play/Pause/Home verknüpfen, Bluetooth-Audioausgänge beobachten. |
| `res/layout/activity_main.xml` | Überlagernde, dauerhaft sichtbare obere Bedienleiste mit drei Symbolen. |
| `ui/fragments/ViewPagerFragment.kt` | Programmgesteuertes Zurückspringen zur Album-Hauptansicht. |
| `res/drawable/ic_kiosk_home.xml` | Home-Symbol. |
| `res/drawable/ic_kiosk_bluetooth.xml` | Bluetooth-Symbol. |
| `res/values/kiosk_top_bar_strings.xml` | Textbeschreibungen der Buttons und Statuszustände für Accessibility. |
| `res/layout/full_player.xml` | Geschwindigkeits-Bedienelement ausblenden. |
| `logic/utils/LastPlayedManager.kt` | Gespeichertes Tempo/Tonhöhe beim Wiederherstellen nicht übernehmen. |
| `logic/GramophonePlaybackService.kt` | Abweichendes Tempo/Tonhöhe auf 1,0 korrigieren. |

Die bestehende `beta`-Branch bleibt bis zum erfolgreichen Build und Gerätetest unverändert. Alle v6-Codeänderungen befinden sich vorerst in der separaten Entwicklungsbranch.

## 7. Abnahmekriterien für den Praxistest

- [ ] GitHub Actions: `assembleKiosk` erfolgreich, APK kann installiert werden.
- [ ] Leiste erscheint auf dem Mi Max 3 in der Albumübersicht.
- [ ] Leiste bleibt beim Öffnen eines Albums, beim Navigieren und im Vollbildplayer sichtbar.
- [ ] Leiste überlagert keine wichtigen Android- oder Gramophone-Bedienelemente.
- [ ] Play startet/pausiert die bestehende Wiedergabe korrekt; das Symbol wechselt passend.
- [ ] Ohne aktuelle Wiedergabeliste bleibt Play sinnvoll deaktiviert.
- [ ] Home führt aus Unteransichten zum Reiter **Alben** zurück; der Titel spielt unverändert weiter.
- [ ] Bluetooth aus oder nicht verbunden → dunkelgrau.
- [ ] Bluetooth-Audiogerät verbinden → grün, ohne Neustart der App.
- [ ] Bluetooth-Audiogerät trennen → dunkelgrau, ohne Neustart.
- [ ] Keine Einstellung für Wiedergabegeschwindigkeit mehr im betreffenden Player-Menü.
- [ ] Wiederhergestellte Musik spielt mit normaler Geschwindigkeit und Tonhöhe (100 %).
- [ ] Bestehende PIN-Verwaltung, Emoji-Titel und Lautsprecher-/Bluetooth-Lautstärkebegrenzungen funktionieren weiterhin.
- [ ] Wechsel zwischen Quer-/Hochformat und App im Vorder-/Hintergrund führt nicht zu unerwünschten Layoutproblemen oder Abstürzen.

## 8. Bekannte Grenzen und offene Prüfungen

- **Noch nicht abgenommen:** Der Code wurde über GitHub eingebracht, aber noch nicht erfolgreich in einer vollständigen APK kompiliert und auf dem Mi Max 3 getestet.
- **Bluetooth-Erkennung:** Die Anzeige bezieht sich auf verbundene Bluetooth-Audioendpunkte; die tatsächliche Audio-Routingentscheidung kann abweichen.
- **Home-Navigation:** Das exakte Zurückspringen bis auf die oberste Albumebene muss in unterschiedlichen Navigationskonstellationen getestet werden.
- **Platzbedarf:** Die zusätzliche Leiste reduziert die verfügbare Bildschirmhöhe etwas; besonders der expandierte Player muss visuell geprüft werden.
- **100-%-Regel:** Weitere bisher unentdeckte Wege zur Änderung der Wiedergabegeschwindigkeit sollten im Praxistest geprüft werden.
- **Lautstärkesicherheit:** Unverändert gelten die Grenzen normaler Android-App-Steuerung bei Bluetooth-Geräten mit eigener Verstärkung.

## 9. Freigabeverfahren

1. Entwicklungsbranch über GitHub Actions bauen.
2. APK auf dem Mi Max 3 testen.
3. Beobachtete Fehler auf der Entwicklungsbranch korrigieren.
4. Erst nach erfolgreichem Test Pull Request #1 in `beta` übernehmen.
5. Die Produktivversion auf dem Kindergerät anschließend aktualisieren.

Dieses Dokument beschreibt **Ziel, beabsichtigtes Verhalten, aktuellen Implementierungsstand und Prüfkriterien**. Es ist keine Bestätigung, dass alle Abnahmekriterien bereits erfüllt sind.
