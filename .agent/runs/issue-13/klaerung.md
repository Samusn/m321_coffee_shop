
Q1: 1. Soll wie in `docs/architektur.md` der Aufruf `CartClient.getCart` (order-service → cart-service) abgesichert werden?
A1: Ja genau, mit @CircuitBreaker und fallbackMethod direkt auf CartClient.getCart

Q2: 2. Soll der Fallback eine eigene Exception werfen, die `POST /api/orders` als 503 mit verständlicher Meldung beantwortet, ohne eine Bestellung zu speichern (ein leerer Warenkorb als Fallback ergäbe fälschlich 400 «Cart is empty»)?
A2: Ja genau, Fehlermeldung mit 503, wo die Bestellung nicht gespeichert wird

Q3: 3. Dürfen im order-service `spring-cloud-starter-circuitbreaker-resilience4j` (Version aus dem BOM) und eine Test-Abhängigkeit neu dazukommen, und soll es WireMock oder MockWebServer sein?
A3: Ja

Q4: 4. Welche Werte sollen für Timeout, Fehlerrate, Fenstergrösse und Wartezeit im offenen Zustand in `application.yml` stehen (Vorschlag: 2 s, 50 %, 10 Aufrufe, 10 s)?
A4: Timeout 1s, Fehlerrate 50%, Fenstergrösse 3 Aufrufe (Bewertung ab 3 Aufrufen) und 20s Wartezeit

Q5: 5. Soll der Fehlerfall-Test neben dem Ausfall (HTTP 5xx) auch eine langsame Antwort und den offenen Circuit Breaker (kein weiterer Aufruf an den cart-service) prüfen?
A5: Gerne alle drei Fälle testen

