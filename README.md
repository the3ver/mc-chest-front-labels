# Chest Front Labels

Kleine Fabric-Mod für Minecraft mit genau einer Funktion: Truhen lassen sich wie Schilder beschriften.

Anleitung: https://the3ver.github.io/mc-chest-front-labels/

## Unterstützte Versionen

| Minecraft | JAR | Java |
|---|---|---|
| 26.4, 26.4.1 | `chest-front-labels-<Version>+26.4.jar` | 25 |
| 26.3 | `chest-front-labels-<Version>+26.3.jar` | 25 |
| 1.21.11 | `chest-front-labels-<Version>+1.21.11.jar` | 21 |

## Benutzung

1. Truhe öffnen und oben rechts auf "Beschriften" klicken. Abkürzung: mit leeren Händen schleichen und die Truhe rechtsklicken.
2. Text eingeben wie auf einem Schild: bis zu zwei Zeilen, Enter beginnt die zweite. Mit "Fertig" bestätigen.
3. Der Text steht auf der Truhenfront unter dem Schloss. Lange Texte werden kleiner gezeichnet.

Leeren Text bestätigen entfernt die Beschriftung. Gilt für normale Truhen und Fallentruhen. Eine Doppeltruhe hat eine gemeinsame, breitere Beschriftung über beide Hälften.

Die Mod muss auf Server und Client installiert sein. Die Beschriftung wird mit der Truhe gespeichert und an alle Spieler synchronisiert.

## Entwicklung

Eine Codebasis für alle Versionen ([Stonecutter](https://codeberg.org/stonecutter/stonecutter)). `src/` steht im Stand von 26.3, Abweichungen stehen als `//?`-Kommentare im Code, reine Umbenennungen in `build.gradle`.

- JDK 25 (Java 21 für den Produktionstest von 1.21.11 lädt Gradle selbst), Fabric Loader >= 0.20.0, Fabric API
- Build und Tests aller Versionen: `./gradlew build`, JARs in `versions/<mc>/build/libs/`
- Formatieren: `./gradlew spotlessApply`
- Client starten: `./gradlew :26.3:runClient`
- Client-Gametest: `./gradlew :<mc>:runClientGameTest`
- Fertiges JAR im Produktions-Client testen: `./gradlew :26.4:productionGameTest26.4`
