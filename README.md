<img src="docs/logo.png" alt="FramePilot-Logo" width="128">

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

<details>
<summary>Schnelltest der extremen Farm in allen Versionen</summary>

Diese Werte stammen aus dem Funktionstest mit nur 1 s je Phase, während der PC nebenbei benutzt wurde. Sie zeigen, dass die Mod in jeder Version wirkt. Für Vergleiche zwischen den Versionen sind sie zu ungenau.

| Minecraft | Ohne Sodium (ohne → mit FramePilot) | Mit Sodium (ohne → mit FramePilot) |
|---|---:|---:|
| 1.21 | 35 → 110 FPS | 27 → 76 FPS |
| 1.21.1 | 22 → 78 FPS | 31 → 87 FPS |
| 1.21.2 | 48 → 157 FPS | 43 → 123 FPS |
| 1.21.3 | 13 → 53 FPS | 16 → 59 FPS |
| 1.21.4 | 17 → 71 FPS | 34 → 100 FPS |
| 1.21.5 | 8 → 44 FPS | 13 → 50 FPS |
| 1.21.6 | 27 → 75 FPS | 18 → 52 FPS |
| 1.21.7 | 23 → 66 FPS | 24 → 70 FPS |
| 1.21.8 | 22 → 68 FPS | 25 → 66 FPS |
| 1.21.9 | 26 → 106 FPS | 36 → 127 FPS |
| 1.21.10 | 40 → 128 FPS | 52 → 132 FPS |
| 1.21.11 | 11 → 60 FPS | 27 → 67 FPS |
| 26.1 | 44 → 128 FPS | 92 → 230 FPS |
| 26.1.1 | 39 → 103 FPS | 48 → 124 FPS |
| 26.1.2 | 28 → 78 FPS | 58 → 140 FPS |
| 26.2 | 32 → 86 FPS | 46 → 118 FPS |
| 26.3 | 27 → 88 FPS | 66 → 189 FPS |
| 26.4 | 33 → 86 FPS | 95 → 286 FPS |
| 26.4.1 | 70 → 208 FPS | 72 → 191 FPS |

</details>

| Ohne FramePilot | Mit FramePilot |
|---|---|
| ![Farm ohne FramePilot](docs/farm-ohne-framepilot.png) | ![Farm mit FramePilot](docs/farm-mit-framepilot.png) |

Das rechte Bild zeigt die stärkste Stufe der Automatik.

## Installation

1. [Fabric Loader](https://fabricmc.net/use/installer/) installieren: mindestens 0.18.4 für Minecraft 1.21.x, mindestens 0.20.1 ab 26.1.
2. Die passende FramePilot-Jar aus den [Releases](https://github.com/xelnae-r/framepilot/releases) und [Fabric API](https://modrinth.com/mod/fabric-api) in den Ordner `mods` legen. Sodium ist empfohlen, aber nicht nötig.

### Unterstützte Versionen

| Minecraft | Jar |
|---|---|
| 1.21, 1.21.1 | `framepilot-0.2.0-mc1.21-1.21.1.jar` |
| 1.21.2, 1.21.3 | `framepilot-0.2.0-mc1.21.2-1.21.3.jar` |
| 1.21.4, 1.21.5 | `framepilot-0.2.0-mc1.21.4-1.21.5.jar` |
| 1.21.6, 1.21.7, 1.21.8 | `framepilot-0.2.0-mc1.21.6-1.21.8.jar` |
| 1.21.9, 1.21.10 | `framepilot-0.2.0-mc1.21.9-1.21.10.jar` |
| 1.21.11 | `framepilot-0.2.0-mc1.21.11.jar` |
| 26.1, 26.1.1, 26.1.2 | `framepilot-0.2.0-mc26.1-26.1.2.jar` |
| 26.2 | `framepilot-0.2.0-mc26.2.jar` |
| 26.3 | `framepilot-0.2.0-mc26.3.jar` |
| 26.4, 26.4.1 | `framepilot-0.2.0-mc26.4-26.4.1.jar` |

Jede dieser Versionen hat den Selbsttest im echten Spiel bestanden, einmal ohne und einmal mit Sodium.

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

Benötigt JDK 25. Alle Minecraft-Versionen entstehen aus demselben Quellcode, die Liste steht in `versions.txt`.

```
./gradlew build collectJar                     # alle Versionen, Jars in build/release
./gradlew build collectJar -Pmc=26.4.1         # nur eine Version
./gradlew :mc26.4.1:runSelftest -Pmc=26.4.1    # Test und Benchmark im echten Spiel, unsichtbares Fenster
./test-versions.sh                             # Schnelltest aller Versionen, mit und ohne Sodium
python check-ranges.py                         # prüft, dass sich Versionen eine Jar teilen dürfen
```

Mit `-Psodium` läuft der Selbsttest zusammen mit Sodium.

Der Quellcode ist für die neueste Version geschrieben. Abweichungen älterer Versionen stehen auskommentiert daneben und werden beim Bauen eingesetzt:

```java
//#if >=1.21.9
method = "tryExtractRenderState",
//#else
//$$ method = "render",
//#endif
```

## Lizenz

[MIT](LICENSE)
