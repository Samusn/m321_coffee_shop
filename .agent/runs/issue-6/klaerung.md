
Q1: 1. Welche Variante von Spring Cloud Gateway sollen wir nehmen: `spring-cloud-starter-gateway-server-webflux` (reaktiv) oder `spring-cloud-starter-gateway-server-webmvc` (Servlet)? Das wirkt sich darauf aus, ob springdoc und Security später reaktiv laufen.
A1: WebMVC (spring-cloud-starter-gateway-server-webmvc), Version aus dem Spring-Cloud-BOM 2026.0.1 im Parent. Wie in Aufgabe 10 (API-Gateway) im Unterricht, und passend zu den WebMVC-Services.

Q2: 2. Welchen Port bekommt das Gateway (z.B. `8080`)? Sollen die Routen für `/api/products/**`, `/api/carts/**`, `/api/orders/**` und `/api/customers/**` schon jetzt fest in `application.yml` stehen, obwohl noch keiner dieser Services existiert? Die Alternative wäre, dass das Gateway Routen automatisch aus Eureka erzeugt (Discovery Locator).
A2: Port 8080. Ja die vier Routen fest wie in doc/archtitektur.md, über Eureka, kein Discovery Locator

Q3: 3. Bleibt der Pfad beim Weiterleiten gleich? Bekommt der Service also `/api/products/...` oder `/products/...` ohne `/api`, und welchen Pfad sollen die Controller der Services später erwarten?
A3: Pfad bleibt gleich

Q4: 4. Die JWT-Prüfung über Keycloak und CORS lasse ich in diesem Issue weg und mache dafür ein eigenes Issue. Stimmt das so?
A4: Ja. JWT kommt in Issue #15, Cors mit dem Frontend in Issue#14 also kein neues Issue

Q5: 5. Wie sollen wir das dritte Akzeptanzkriterium testen, solange es noch keinen fachlichen Service gibt? Ein Vorschlag: ein `@SpringBootTest` mit WireMock als Ziel-Service und einer festen Service-Instanz statt Eureka. Dafür bräuchte es eine neue Test-Abhängigkeit. Und sollen das Gateway und der Eureka-Server in diesem Issue schon in `docker-compose.yml` aufgenommen werden?
A5: Ohne Abhängigkeiten
