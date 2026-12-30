# Arbeitsweise

## Aufgabenverteilung

Die Arbeit ist in GitHub Issues organisiert. Jedes Issue beschreibt eine
abgeschlossene Einheit mit Akzeptanzkriterien und Voraussetzungen. Samuel
und Sebastian haben die Issues gemeinsam geplant und nach Interesse und
Fähigkeit aufgeteilt. Es gab keine feste Aufteilung wie Backend oder
Frontend. Wir haben versucht, die Issues so zuzuteilen, dass wir
unabhängig voneinander arbeiten können. Das hat nicht immer geklappt.

## Git-Workflow

Jedes Issue wird auf einem eigenen Branch bearbeitet. Der Branch-Name
beginnt mit einem Präfix:

- `feature/` für neue Funktionen
- `fix/` für Fehlerbehebungen
- `docs/` für Dokumentation

Commits folgen dem Format `<type>(<scope>): <text> #<issue>` mit englischem
Text. Auf `main` landet Code nur über Pull Requests. Force-Pushes und
direkte Commits auf `main` sind gesperrt. Samuel und Sebastian reviewen
sich gegenseitig. Jeder PR braucht mindestens ein Review der anderen Person.

## Agent-Workflow

Der KI-Agent arbeitet nach den Regeln in `AGENTS.md`. Der Ablauf pro Issue:

1. **Klärung:** Der Agent stellt offene Fragen. Die Antworten stehen in
   `.agent/runs/issue-<nr>/klaerung.md`.
2. **Plan:** Der Agent erstellt einen Umsetzungsplan mit Dateien, Methoden
   und Testzuordnung.
3. **Implementierung:** Der Agent setzt den Plan um. Für Fachlogik gilt
   Test-First. Der Test wird zuerst geschrieben und muss rot sein.
4. **Verify:** Alle Tests müssen grün sein (`./mvnw verify`).

Der Agent committet, pusht und merged nicht selbst. Das macht die
zuständige Person nach dem Review.

## Qualitätssicherung

Bevor Agent-Code auf `main` kommt:

- Der PR wird auf Korrektheit und Sicherheit geprüft.
- Jede Assertion in Agent-Tests wird von Hand gelesen.
- Ändert der Agent einen bestehenden Test, steht die Begründung im Commit.
- Pro Feature gibt es eine Gegenprobe. Ein absichtlicher Fehler muss einen
  Test rot machen.
- `./mvnw verify` und `npm test` müssen grün sein.
- Es dürfen keine Geheimnisse im Code oder in Logs stehen.

## Definition of Done

Ein Issue ist erledigt, wenn:

1. Alle Akzeptanzkriterien sind erfüllt.
2. Alle Tests sind grün.
3. Der Code ist als Pull Request offen.
4. Die andere Person hat den PR reviewed.
5. Es gibt keine Sicherheitsprobleme oder hartcodierte Geheimnisse.
6. Die Klärungsdatei ist im Commit enthalten.
