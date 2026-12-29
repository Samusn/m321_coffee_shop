
Q1: 1. Für den Resource Server braucht es die neuen Abhängigkeiten `spring-boot-starter-oauth2-resource-server` und `spring-security-test` (test): Dürfen sie ins `gateway/pom.xml`?
A1: Ja beide

Q2: 2. Keycloak fehlt in `docker-compose.yml`: Gehören der Container und ein Realm-Import (Realm-Name, Client, Rollen `customer`/`staff`) zu diesem Issue oder zu einem eigenen?
A2: Gehört zu diesem Issue... keycloak container in docker compose + realm import mit realm name, client und rollen

Q3: 3. Das Issue nennt Zahlungsdaten, laut `docs/architektur.md` gibt es aber keine Zahlungen: Darf man das Kriterium auf Warenkorb, Bestellungen und Kundendaten beschränken?
A3: Ja, auf Warenkorb, Bestellungen und Kundendaten beschränken und es gibt keinen Payment-Service

Q4: 4. Gehört der Rollenschutz für `staff` (`POST/PUT/DELETE /api/products/**`, `PUT /api/orders/{id}/status`) zu diesem Issue, oder geht es nur um die Authentisierung?
A4: Gehört zum Issue. Also: staff-Rolle für POST/PUT/DELETE /api/products/** und PUT /api/orders/{id}/status, customer für den Rest der geschützten Endpoints

Q5: 5. Wird `issuer-uri` oder `jwk-set-uri` in `application.yml` gesetzt, und mit welcher URL (z.B. `http://localhost:8180/realms/coffee-shop`)?
A5: issuer-uri in application.yml. URL: http://localhost:8180/realms/coffee-shop (Port 8180, damit es nicht mit den Services kollidiert)

