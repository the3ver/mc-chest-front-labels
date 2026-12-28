# Chest Front Labels – Agent Guidelines

Fabric-Mod für Minecraft 26.4.x, 26.3 (Java 25) und 1.21.11 (Java 21). Einzige Funktion: Truhen wie Schilder beschriften. Klein halten, keine weiteren Features ohne Auftrag.

## Arbeitsregeln
- Kent Beck: erst die Änderung einfach machen (eigener `refactor:`-Commit, Tests grün), dann die einfache Änderung (`feat:`).
- Matt Pocock: Maximum Conciseness in Antworten an Frank. Kürzest mögliche Antwort, nur Ergebnis und offene Punkte.

## Aufbau
- `ChestLabelLogic`: reine Regeln (Text bereinigen, Schriftgröße), unit-getestet.
- `ChestLabels`: Attachment `chest-front-labels:label` am `ChestBlockEntity` (persistent, an alle Clients synchronisiert), Payloads, Schleichen-Rechtsklick.
- Client: `ChestLabelScreen` (Eingabe), `ChestScreenButton` (Knopf in der Truhenansicht), `mixin/ChestRendererMixin` zeichnet den Text. Klassen, die Mixins referenzieren (z. B. `ChestLabelHolder`), gehören nicht ins Mixin-Paket.

## Versionen (Stonecutter)
- Nodes `versions/<mc>/` (nur `gradle.properties`), Liste in `settings.gradle`, gemeinsames `build.gradle`. Node `26.4` deckt 26.4 und 26.4.1 ab (gebaut gegen 26.4.1).
- `src/` immer im Stand 26.3 committen (Test prüft das). Abweichung: `//? if >=26.4 {` ... `//?}`; reine Umbenennung: `stonecutter.replacements` in `build.gradle`.
- Neue MC-Version: Node in `settings.gradle`, `versions/<mc>/gradle.properties`, Tabelle in README.

## Git
- `main` ist per Ruleset geschützt (`.github/rulesets/main.json`): nur per Pull Request, Check `build` muss grün sein. Auf einem Branch arbeiten, PR öffnen.

## Commands
- Prüfen: `bash scripts/check.sh` (Format, Error Prone, NullAway, Tests; grün eine Zeile). Läuft als Stop-Hook.
- Commit-Hook aktivieren: `git config core.hooksPath .githooks` (Conventional Commits).
- Formatieren: `./gradlew spotlessApply`
- Client-Gametest je Version: `xvfb-run -a ./gradlew :26.3:runClientGameTest` (ca. 30 s). Screenshot: `versions/<mc>/build/run/clientGameTest/screenshots/`.
- Produktions-Client mit dem fertigen JAR: `xvfb-run -a ./gradlew :26.4:productionGameTest26.4` (auch `26.4.1`, `:26.3:…26.3`, `:1.21.11:…1.21.11`).
- Gametests verschiedener Versionen nacheinander starten: parallele Läufe stören sich im Loom-Cache.
- Client: `./gradlew :26.3:runClient`. Mixin-Fehler zeigen sich erst beim Start im Log.
- Version steht nur in `gradle.properties`. Nach dem Erhöhen: Tag `v<version>` auf den Commit, dann `uvx git-cliff -o CHANGELOG.md` (nur `feat`/`fix`).
