# Beacon Range

<img src="icons/beaconrange.png" width="100" alt="Beacon Range">

Client-Mod für Fabric 26.3 und 26.4 mit Java 25. Die Anzeige ist nach dem Beitritt ausgeschaltet.

- `/brange` schaltet die Anzeige ein und aus.
- `/brange alle` zeichnet die gemeinsame Grenze auf Spielerhöhe und zeigt die erkannten Effekte.
- `/brange fokus` zeigt den anvisierten oder nächsten Beacon.
- `/brange 85` setzt einen Ersatzwert. `/brange 85 X Y Z` überschreibt einen bestimmten Beacon. Mit `auto` anstelle der Zahl lässt sich die Vorgabe löschen.

Der Client nutzt geladene Beacons und den vom Server übertragenen Wert Paper.Range. Andere Plugins können abweichende Effekte anwenden.

## Build und Tests

PowerShell 7 unter Windows, JDK 25 über JAVA_HOME oder -Jdk, installierte Minecraft-Versionen und Fabric Loader im lokalen .minecraft-Ordner. Im Projektordner ausführen.

```powershell
./build.ps1 -GameVersion 26.3
./build.ps1 -GameVersion 26.4
```

Die JARs liegen unter dist. Die passende Datei in den mods-Ordner des Profils kopieren.

## Optionales Paper-Datenpaket

`python beacon_pack.py` erstellt die ZIP-Datei in dist. Die ZIP in world/datapacks ablegen. Stelle dich kurz direkt neben bestehende Beacons, damit das Pack sie erfasst. Vier vollständige Ebenen aus einem Material ergeben 50 Blöcke für Eisen, 85 für Gold, 120 für Smaragd, 185 für Diamant und 250 für Netherit. Gemischte oder kleinere Pyramiden verwenden Vanilla.
