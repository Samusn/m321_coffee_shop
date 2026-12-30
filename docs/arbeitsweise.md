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

So sieht man am Branch-Namen sofort, um welche Art Änderung es geht.

Commits folgen dem Format `<type>(<scope>): <text> #<issue>` mit englischem
Text. Auf `main` landet Code nur über Pull Requests. Force-Pushes und
direkte Commits auf `main` sind gesperrt. Samuel und Sebastian reviewen
sich gegenseitig. Jeder PR braucht mindestens ein Review der anderen Person.

## Agent-Workflow

Der KI-Agent wird über `agent.sh` gesteuert und arbeitet nach den Regeln
in `AGENTS.md`. Der Ablauf gilt für Issues, die mit dem Agent umgesetzt
werden:

1. **Klärung:** Der Agent stellt offene Fragen. Die Antworten stehen in
   `.agent/runs/issue-<nr>/klaerung.md`.
2. **Plan:** Der Agent erstellt einen Umsetzungsplan mit Dateien, Methoden
   und Testzuordnung.
3. **Template und Tests:** Der Agent erstellt ein Klassen-Template mit
   TODOs und schreibt die Tests dazu. Die Tests müssen rot sein.
4. **Review:** Wir prüfen Template und Assertions von Hand.
5. **Implementierung:** Wir setzen die TODOs selbst um. Bei Bedarf hilft
   der Agent über `./agent.sh --help`.
6. **Abschluss:** `./agent.sh --commit` führt die Gegenprobe durch und
   committet den Code. Alle Tests müssen grün sein.

Der Agent committet, pusht und merged nicht selbst. Das macht die
zuständige Person nach dem Review.

### Befehle der Agentic Pipeline

Die Pipeline wird über `agent.sh` bedient. Das Skript fragt beim Start
die Issue-Nummer und einen optionalen Zusatz-Prompt ab.

| Befehl | Beschreibung |
|---|---|
| `./agent.sh` | Startet die volle Pipeline: Klärung, Plan, Template mit TODOs, Tests schreiben, Review und Prüfung dass die Tests rot sind. |
| `./agent.sh --short` | Kurzvariante für Docs und Infra ohne Template und Tests. Nur Klärung, Plan und Implementierung. |
| `./agent.sh --help` | Öffnet eine interaktive KI-Sitzung zur Hilfe bei der Implementierung. Der Agent kann Code lesen, aber nicht ändern. |
| `./agent.sh --help --write` | Wie `--help`, aber der Agent darf auch Dateien unter `src/main/` bearbeiten. |
| `./agent.sh --commit` | Schliesst ein Issue ab: führt alle Tests aus, macht eine Gegenprobe mit absichtlichem Fehler und committet den fertigen Code. |
| `./agent.sh --status` | Setzt die Commit-Statuses auf GitHub (nach dem Push). Zeigt an, welche Prüfungen bestanden sind. |
| `./agent.sh init` | Prüft Voraussetzungen (CLI, Git, Java) und legt die nötigen Dateien an. |
| `--dry-run` | Kann mit jedem Befehl kombiniert werden. Simuliert den Ablauf ohne KI-Aufrufe, Commits oder GitHub-Zugriffe. |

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
3. Die andere Person hat den PR reviewed und approved.
4. Der PR ist in `main` gemerged.
5. Es gibt keine Sicherheitsprobleme oder hartcodierte Geheimnisse.
6. Bei Agent-Issues ist die Klärungsdatei im Commit enthalten.
