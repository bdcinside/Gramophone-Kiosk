# Gramophone-Kiosk v9 – untere Steuerleiste und spulbarer Mini-Player

**Stand:** 27. Dezember 2026  
**Basis:** v7/v8-Entwicklungszweig `feature/kiosk-v7-v8-controls-folders-20261227`  
**Feature-Branch:** `feature/kiosk-v9-bottom-mini-seek-20261227`

## Ziel

Die bisherige feste Bedienleiste oben verschwindet nach unten. Direkt über ihr zeigt Gramophone bei einem geladenen Titel einen kompakten Mini-Player mit Cover, Titel, Interpret und **bedienbarem Fortschrittsbalken**. Das Kind kann aus jeder Ansicht direkt die Musikwiedergabe steuern; eine bewusste Berührung der Titel-/Cover-Fläche öffnet den gewohnten großen Player.

## Gewünschte und implementierte Interaktion

### Untere Hauptleiste

**Home · Play/Pause · Wiederholen · Bluetooth**

- Home führt zur obersten Albumübersicht; ein laufender Titel läuft weiter.
- Play/Pause bleibt **rot**, wenn nicht gespielt wird, und **grün**, wenn Musik läuft.
- Bluetooth bleibt **rot** bei keinem verbundenen Bluetooth-Audiogerät und **grün** bei Verbindung.
- Wiederholmodus schaltet Aus → Alle → Ein Titel → Aus. Die beiden Wiederholicons sind die vorhandenen Gramophone-Ressourcen `ic_repeat` und `ic_repeat_one`.
- **Sortieren / Reihenfolge** liegt statt in der unteren Leiste im PIN-geschützten Administrationsmenü (fünf Tipps auf „Gramophone“). Dort wird die vorhandene Sortierauswahl für die aktive Bibliotheks-Registerkarte angeboten. Die Sortierfunktion selbst bleibt erhalten.
- Die Leiste berücksichtigt den unteren Android-Navigationsbereich.

### Kompakter Mini-Player

- Er erscheint oberhalb der Hauptleiste, sobald der bestehende Gramophone-Wiedergabedienst einen aktuellen Titel hat.
- Links: kleines Albumcover.
- Rechts: Titel und Interpret.
- Darunter: ein direkter, über den Finger bedienbarer **SeekBar-Fortschrittsbalken**.
- Der Balken zeigt die aktuelle Position an und aktualisiert sich etwa alle 500 ms, solange die Komponente auf dem Bildschirm hängt.
- **Ziehen**: Der Balken folgt dem Finger. **Loslassen**: Die Wiedergabe springt zur gewählten Position.
- Der Balken ist deaktiviert, wenn die aktuelle Audiodatei nicht spulbar ist bzw. die Laufzeit unbekannt ist.
- **Tippen auf Cover oder Titelbereich:** Öffnet die große Playeransicht.
- **Ziehen am Fortschrittsbalken:** Führt **nicht** zum Öffnen der großen Ansicht.

### Große Playeransicht

- Der bereits vorhandene Full-Player mit größerem Cover bleibt erhalten.
- Wenn ein Song in einem Album bewusst angetippt wird, wird die große Playeransicht nach Beginn der Titelwiedergabe geöffnet.
- Die untere Hauptleiste bleibt dabei weiterhin im App-Fenster.
- Die reguläre Geschwindigkeit von 100 % sowie bestehende Lautstärkelimits bleiben unverändert.

### Bereinigung doppelter Buttons

- Die kleine Play/Shuffle/Sort-Reihe in der Album-**Übersicht** (unter dem Albenzähler) wird ausgeblendet.
- Die bereits in v7 entfernte zusätzliche Leiste in den Album-**Details** bleibt entfernt.
- Titelzähler und Albumkacheln bleiben erhalten.
- Es wird nur eine dauerhafte globale Steuerleiste gezeigt.

## Technische Änderungen

| Datei | Aufgabe |
| --- | --- |
| `ui/MainActivity.kt` | Untere Positionierung, Reservierung der Leistenhöhe und Bereitstellung der Sortieraktion für das Administrationsmenü. |
| `res/layout/activity_main.xml` | Dauerhafte Leiste am unteren statt oberen Rand. |
| `res/layout/preview_player.xml` | Mini-Player-Layout mit Cover, Titel, Interpret und SeekBar. |
| `ui/components/PreviewBottomSheet.kt` | Aktuelle Position lesen, zeitgesteuert aktualisieren, per Finger spulen, große Ansicht öffnen. |
| `ui/adapters/SongAdapter.kt` | Antippen eines Titels in der Albumansicht öffnet wieder den Full-Player. |
| `ui/adapters/BaseDecorAdapter.kt` | Doppelte Album-Bedienicons ausblenden. |
| `ui/fragments/AdapterFragment.kt` | Vorhandene Sortiermenüs für die globale Bedienleiste erreichbar machen. |
| `ui/fragments/ViewPagerFragment.kt` | Sortiermenü der aktiven Bibliotheks-Registerkarte öffnen. |

## Hinweise zur Implementation

- Der Mini-Player verwendet Gramophones bestehende Preview-/Full-BottomSheet-Architektur; kein zweiter Playback-Service und keine zweite Musikwarteschlange.
- Die Spulfunktion nutzt den bestehenden Media3-Player (`currentPosition`, `duration`, `seekTo`).
- Position und Laufzeit werden nicht künstlich hochgerechnet.
- Die Dauerleiste ist dem CoordinatorLayout übergeordnet und soll nicht verschwinden, wenn der Full-Player geöffnet wird.

## Abnahme auf dem Xiaomi Mi Max 3

- [ ] `:app:assembleKiosk` in GitHub Actions erfolgreich.
- [ ] Bedienelemente stehen unten, oberhalb der Android-Gestenleiste.
- [ ] Bei laufender Musik ist der Mini-Player **direkt darüber** zu sehen.
- [ ] Der Fortschritt wird laufend aktualisiert.
- [ ] Vor- und Rückspulen auf 25 %, 50 % und 75 % des Songs funktioniert.
- [ ] Beim Ziehen des Balkens öffnet sich die große Playeransicht **nicht**.
- [ ] Tippen auf Mini-Cover / Titel öffnet den großen Player.
- [ ] Ein Song-Tipp in einem geöffneten Album zeigt die große Playeransicht mit großem Cover.
- [ ] Die zusätzliche Buttonreihe in der Albumübersicht und den Albumdetails ist entfernt.
- [ ] Sortierung in Albumübersicht und einzelnen Alben ist bedienbar.
- [ ] Home/Play/Pause/Repeat/Bluetooth und Lautstärkegrenzen funktionieren weiterhin.
- [ ] Portrait/Querformat, Start mit leerer Wiedergabeliste und App-Wiederaufnahme sind stabil.

**Status:** Implementierung in der Feature-Branch gespeichert; kein vollständiger Android-Build und kein Gerätetest durch diesen Schritt bestätigt. Vor einer Übernahme in `beta` alle Testpunkte abnehmen.

## Nachträgliche Vereinfachung

Auf Nutzerwunsch wurde das Sortiersymbol aus der unteren Leiste entfernt und als Eintrag „↕ Sortierung / Reihenfolge …“ in das PIN-geschützte Administrationsmenü verlagert. So bleiben unten nur Home, Play/Pause, Repeat, Bluetooth sowie das kleine anklickbare Cover des laufenden Titels. Diese Änderung betrifft die Oberfläche, nicht die gespeicherte Reihenfolge oder die Musikdateien.

## Finale Reihenfolge der unteren Leiste

**Home → Cover des aktuellen Titels → Play/Pause → Bluetooth.** Es gibt nur diese vier Elemente, keine Repeat- oder Sortier-Schaltfläche am unteren Bildschirmrand. Das Cover öffnet bei Antippen den großen Player; es wird bei leerer Wiedergabeliste ausgeblendet. Sortieren und Wiederholen bleiben im PIN-geschützten Administrationsmenü verfügbar. Die Farblogik für Play und Bluetooth bleibt rot/grün.
