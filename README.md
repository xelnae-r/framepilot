# FramePilot

Eine Fabric-Mod, die Minecraft in vollen Szenen schneller macht: Mob-Farmen, Item-Haufen, große Lager und viele Partikel. Sie ergänzt [Sodium](https://modrinth.com/mod/sodium), das sich um die Landschaft kümmert.

FramePilot läuft nur auf dem Client und ändert nur, was gezeichnet wird. Mobs, Items und Truhen bleiben im Spiel vorhanden.

## Was die Mod macht

- **Gestapelte Mobs und Items:** Pro Block werden höchstens 12 Mobs und 6 Items gezeichnet.
- **Entities und Blockobjekte:** Nur die nächsten 400 Entities und 300 Blockobjekte (zum Beispiel Truhen) werden gezeichnet.
- **Partikel:** höchstens 3000 gleichzeitig.
- **Automatik:** Läuft das Spiel langsamer als die Ziel-FPS, sinken diese Grenzen auf bis zu 35 %. Bei genug Reserve steigen sie wieder.
- **Benchmark:** `/framepilot bench` misst, ob die Mod in deiner Welt etwas bringt.

Spieler, Bosse, leuchtende Entities und Mobs mit Namensschild werden nie ausgeblendet.

## Benchmark

Gemessen am 24.12.2026 mit FramePilot 0.1.0 und Minecraft 26.4.1.

| Szene | Ohne FramePilot | Mit FramePilot | Unterschied |
|---|---:|---:|---:|
| Extreme Farm, mit Sodium 0.9.4 | 84 FPS | 274 FPS | +225 % |
| Extreme Farm, ohne Sodium | 85 FPS | 277 FPS | +226 % |
| Leere Welt, mit Sodium 0.9.4 | 1869 FPS | 1739 FPS | −7 %, Messschwankung |
| Leere Welt, ohne Sodium | 1656 FPS | 1677 FPS | +1 %, Messschwankung |

Durchschnitt der langsamsten 1 % der Frames in der Farm:

| Szene | Ohne FramePilot | Mit FramePilot |
|---|---:|---:|
| Mit Sodium 0.9.4 | 40 FPS | 98 FPS |
| Ohne Sodium | 37 FPS | 86 FPS |

**So wurde gemessen:** Intel Core i7-13620H, GeForce RTX 4060 Laptop, 16 GB RAM, Vulkan, Fenster mit 854 × 480, Sichtweite 8. Nach 10 s Aufwärmen wechseln sich 8 Phasen zu je 3 s mit und ohne Mod ab. Als Messschwankung gilt, wenn sich die Ergebnisse der Phasen überlappen.

**Zur Einordnung:** Die Farm ist ein absichtlich extremer Test mit 300 Kühen auf 9 Blöcken, 600 Items, 410 Truhen und Dauerpartikeln. In echten Farmen fällt der Gewinn kleiner aus, in normaler Landschaft gibt es praktisch keinen.

| Ohne FramePilot | Mit FramePilot |
|---|---|
| ![Farm ohne FramePilot](docs/farm-ohne-framepilot.png) | ![Farm mit FramePilot](docs/farm-mit-framepilot.png) |

Das rechte Bild zeigt die stärkste Stufe der Automatik.

## Installation

1. [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 oder neuer für Minecraft 26.4.1 installieren.
2. Die FramePilot-Jar und [Fabric API](https://modrinth.com/mod/fabric-api) in den Ordner `mods` legen. Sodium ist empfohlen, aber nicht nötig.

Versionen für Minecraft 1.21 bis 26.4 sind in Arbeit.

## Bedienung

| Eingabe | Wirkung |
|---|---|
| `F9` | Mod an- oder ausschalten |
| `/framepilot` | Status anzeigen |
| `/framepilot on`, `/framepilot off` | Mod an- oder ausschalten |
| `/framepilot target <fps>` | Ziel-FPS setzen (10 bis 1000) |
| `/framepilot bench` | Etwa eine Minute mit und ohne Mod vergleichen |
| `/framepilot reload` | Einstellungen neu laden |

Alle Grenzwerte stehen in `config/framepilot.json`.

## Bekannte Grenzen

- In dichten Mob-Gruppen können auch gefährliche Mobs wie Creeper ausgeblendet sein.
- Shader (Iris), Multiplayer und normal bebaute Welten sind noch nicht getestet.

## Selbst bauen

Benötigt JDK 25.

```
./gradlew build                  # Jar in build/libs
./gradlew runSelftest            # Test im echten Spiel, unsichtbares Fenster
./gradlew runSelftest -Psodium   # derselbe Test zusammen mit Sodium
```

Beim allerersten Selbsttest öffnet Minecraft den Dialog für Barrierefreiheit. Lege dafür vorher `run-selftest/options.txt` (mit Sodium: `run-selftest-sodium/options.txt`) mit der Zeile `onboardAccessibility:false` an.

## Lizenz

[MIT](LICENSE)
