
Q1: 1. Kafka ist in keinem Service umgesetzt (kein `order-created`, `stock-reserved`, `stock-rejected`): Endet der Bestelldurchlauf für dieses Issue bei Status `NEU`, oder wartet #14 auf die Kafka-Umsetzung?
A1: Kafka ist inzwischen durchgesetzt. Der Durchlauf endet bei BESTAETIGT oder ABGELEHNT. Das[D[D[D[A[D[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[C[D[D[D[3~[3~[3~$

Q2: 2. Soll das Frontend auch die Personal-Funktionen (Bestellstatus setzen, Produkte verwalten) enthalten, oder nur Login, Katalog, Warenkorb und Bestellung mit Statusanzeige?
A2: Nur Login, Katalog, Warenkorb und Bestellung mit Statusanzeige. Personal-Funktionen gehören nicht zu diesem Issue

Q3: 3. Ist die `customerId` für Warenkorb und Bestellung die Keycloak-User-ID (`sub` aus dem JWT), und bleibt der customer-service im Frontend aussen vor?
A3: Ja

Q4: 4. Sind Vite, TypeScript und `keycloak-js` als neue Abhängigkeiten in Ordnung, und welche Testwerkzeuge gelten (Vitest mit React Testing Library, Playwright hier oder in einem eigenen Issue)?
A4: Ja Vite,, Typescript und keycloak-js sind ok, getestet widrd mit Vitest und React Testing Library und Playwright später in Issue #22

Q5: 5. Läuft das Frontend nur als Dev-Server auf Port 3000 (wie in Keycloak eingetragen) mit CORS im Gateway, oder gehören auch ein Container in `docker-compose.yml` und der npm-Build in `build.yml` zu diesem Issue?
A5: Frontend läuft lokal auf Port 3000 und erreicht das Gateway dann über Vite-Proxy. Docker kommt dann in einem späteren Issue. GitHub soll das Frontend dann auch in build.yml auch bauen und testen

