
Q1: 1. Das Repo ist heute ein einziges Maven-Projekt im Root (`pom.xml`, `mvnw`), es gibt noch keine Service-Module. Soll die Pipeline einfach `./mvnw verify` im Root laufen lassen, damit spaeter automatisch alle Module mitlaufen? Oder wollt ihr eine Matrix, die jeden Service einzeln baut?
A1: Einfach ./mvnw verify im Root. Das Parent-POM hat <modules>, also laufen automatisch alle Services mit, sobald sie hinzugefügt werden. Eine Matrix wäre Overkill und müsste bei jedem neuen Service manuell erweitert werden

Q2: 2. Ein Workflow mit beiden Triggern (`pull_request` und `push` auf `main`) oder zwei getrennte Dateien? Wie soll der Check heissen (z.B. `build`)? Den Namen braucht ihr fuer die Branch Protection Rule.
A2: Ein Workflow mit beide Trigger. Beide in einem File (Filename = build)

Q3: 3. In der Beschreibung steht "bei jedem Push", in den Akzeptanzkriterien nur PR und `main`. Soll der Workflow auch bei Pushes auf `feature/**`-Branches laufen?
A3: Nur bei PR's und push auf main

Q4: 4. Die Branch Protection Rule wird in den GitHub-Einstellungen gesetzt, nicht im Code. Richtet ihr sie selbst ein, und soll der Plan dafuer nur eine Anleitung enthalten, z.B. in `docs/`?
A4: Ich richte es selbst ein und keine Anleitung nötig

Q5: 5. Gehoert das React-Frontend (npm build/test) schon in diese Pipeline oder kommt es in ein eigenes Issue? Gleich gefragt: Ist JDK Temurin 21 mit Maven-Cache okay?
A5: JDK Temurin 21 mit Maven Cache ist okay. React kommt später in die Pipeline

