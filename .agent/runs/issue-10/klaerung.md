
Q1: 1. Gehören Kafka (`order-created` produzieren, `stock-reserved`/`stock-rejected` konsumieren) zu diesem Issue oder kommt das in ein eigenes Issue?
A1: Kafka kommt in ein eigenes Issue, wie beim product-service. Hier nur REST und DB

Q2: 2. Gehört der Resilience4j Circuit Breaker mit Fallback für den Feign-Aufruf an den cart-service zu diesem Issue oder kommt er später?
A2: Eigenes Issue. Hier nur den Feign-Aufruf an den cart-service ohne Circuit Breaker

Q3: 3. Woher kommt die `customerId` bei `POST /api/orders`: aus dem Request-Body, aus dem Pfad oder aus dem JWT?
A3: Request-body... JWT kommt später

Q4: 4. Welche Statuswechsel sind erlaubt (z.B. nur `NEU→BESTAETIGT/ABGELEHNT→IN_ZUBEREITUNG→ABGESCHLOSSEN`), und was passiert bei einem ungültigen Wechsel oder einem leeren Warenkorb (HTTP-Code)?
A4: NEU → BESTAETIGT oder ABGELEHNT → IN_ZUBEREITUNG → ABGESCHLOSSEN. Ungültiger Wechsel → 409 Conflict. Leerer Warenkorb → 400 Bad Request

Q5: 5. Gehört die Rollenprüfung (`staff` für `PUT /api/orders/{id}/status`) zu diesem Issue, oder bleibt Security vorerst nur im Gateway bzw. in einem späteren Issue?
A5: Security kommt später, hier keine Rollenprüfung

