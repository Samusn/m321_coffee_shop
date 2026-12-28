# Agent-Regeln

## Projekt

Coffee-Shop-Microservice-Projekt (Modul 321, BBW).
Architektur und Services siehe `docs/architektur.md`.

## Quellenrangfolge

1. Aufgabenstellung (`.agent/aufgabe.md`)
2. GitHub Issue
3. `docs/architektur.md`
4. Zusatz-Prompt

Bei Widerspruch: anhalten und nachfragen.

## Sprache und Schreibweise

- Code, Bezeichner, Javadoc und TODOs einheitlich auf Englisch.
- Deutsche Texte (Meldungen, Issue-Kommentare, Dokumentation) in Schweizer
  Schreibweise: immer **ss** statt **ß** (z.B. "muss" statt "muß",
  "Strasse" statt "Straße", "ausfuehren" statt "ausführen").

## Clean Code und Best Practices

- Sprechende Namen, kleine Methoden mit einer Aufgabe.
- DRY, KISS, YAGNI. Kein toter Code, keine auskommentierten Bloecke.
- Spring: Constructor Injection statt Feld-Injection, DTOs statt Entities in
  REST-APIs, Konfiguration und URLs in `application.yml` statt hart codiert.
- Bei unklarer API (Spring Boot 4, Spring Cloud): nachfragen statt raten.
- Keine sensiblen Daten in Logs.
- Javadoc nur wo der Code nicht fuer sich spricht. Maximal: ein Satz was die
  Methode/Klasse tut, `@param` und `@return`. Keine Verweise auf
  Akzeptanzkriterien, Issue-Nummern oder Testnamen im fertigen Code.

## Test-Regeln (aus Aufgabenstellung Teil 3)

1. **Test-First:** Fuer die Fachlogik schreiben Sie das erwartete Verhalten
   zuerst als Test. Erst dann schreibt die KI die Implementierung. Der Test
   muss vorher rot sein.
2. **Assertion-Validierung:** Wenn die KI Tests schreibt, lesen Sie jede
   Assertion selbst. Ein Test ohne sinnvolle Assertion oder einer, der nur
   Mocks prueft, zaehlt nicht.
3. **Begruendungspflicht:** Aendert die KI einen bestehenden Test, damit er
   gruen wird, begruenden Sie das in der Commit-Nachricht. Ohne Begruendung
   wird die Aenderung zurueckgenommen.
4. **Gegenprobe:** Bauen Sie zur Gegenprobe absichtlich einen Fehler ein, etwa
   eine falsche Summe. Mindestens ein Test muss rot werden.
5. **Merge-Gate:** Auf `main` landet nur Code, bei dem alle Tests gruen sind.
   Ein Befehl startet alle Tests eines Services, etwa `./mvnw verify`.

## Test-Konventionen

- Ein Verhalten pro Test.
- Namen: `should<Result>When<Condition>` (z.B. `shouldThrowWhenItemIsNull`).
- Aufbau: Given-When-Then.
- Kein `Thread.sleep` in Tests.

## TODO-Regeln

- TODO beschreibt das Verhalten in einem Satz.
- Darf bestehende Namen (Felder, Variablen, Repositories, Clients, Methoden)
  nennen.
- Kein Java-Code, keine Methodenaufrufe mit Parametern, keine Stream- oder
  Schleifen-Syntax.
- Javadoc im Template darf Akzeptanzkriterium und Tests nennen; nach der
  Implementierung werden diese Verweise entfernt.
- Grenzfaelle bekommen einen eigenen TODO.
- Genannte Namen muessen im Template existieren.

## Scope

- Nur aendern, was das Issue verlangt; keine Refactorings nebenbei.
- Keine neuen Abhaengigkeiten oder Versions-Updates ohne Rueckfrage.
- Keine Aenderungen an anderen Services als dem des Issues.

## Verbote

- Tests nie aendern, um sie gruen zu machen (ohne Begruendung in der
  Commit-Nachricht).
- Nie committen, pushen oder Branches anlegen – das machen wir selbst.
- Nie als Autor oder Co-Autor eintragen.
- Keine Geheimnisse (Tokens, Schluessel, Passwoerter) in Dateien oder Logs.

## Hilfe-Modus

Zuerst erklaeren und Hinweise geben. Keine ganzen Methoden schreiben, ausser
der Benutzer verlangt es ausdruecklich. Testdateien nicht aendern.
Maximal einen Schritt auf einmal zeigen.

## Commit-Konvention

- Format: `<type>(<scope>): <text> #<issue>`
- Typen: `feat`, `fix`, `test`, `chore`, `docs`, `refactor`
- Text auf Englisch, ein Satz, kurz und konkret.
- Testaenderungen begruenden.
