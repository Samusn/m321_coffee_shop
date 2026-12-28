
Q1: 1. Der Zusatz-Prompt erlaubt nur Dateien unter `customer-service/src/main` und `src/test`. Das Modul braucht aber auch eine `customer-service/pom.xml` und den Eintrag `<module>customer-service</module>` im Root-`pom.xml`. Sind diese zwei Ausnahmen in Ordnung?
A1: Ja, beide Ausnahmen sind in Ordnung.

Q2: 2. Welche Felder hat ein Kunde genau, und welche sind Pflicht? Vorschlag: `id` (Long, generiert), `keycloakUserId` (eindeutig), `firstName`, `lastName`, `email` (eindeutig), `street`, `zipCode`, `city` als Pflichtfelder, `phone` optional.
A2: Ja, so übernehmen, keycloakUserId als String, weil Keycloak eine UUID liefert

Q3: 3. JWT kommt erst mit #15: Soll `keycloakUserId` bis dahin im Body von `POST /api/customers` mitgegeben werden und bei `PUT` unveraenderbar sein? Und passen als Fehlercodes 400 (ungueltige Eingabe), 404 (Kunde nicht gefunden) und 409 (E-Mail oder `keycloakUserId` schon vergeben)?
A3: Ja das passt

Q4: 4. Sind diese neuen Abhaengigkeiten erlaubt: Spring Data JPA, PostgreSQL-Treiber, Validation und Testcontainers (Tests brauchen dann Docker, lokal und in der CI)? Und soll das Schema ueber Flyway (weitere Abhaengigkeit) oder ueber Hibernate `ddl-auto` entstehen?
A4: Ja, alle vier erlaubt. Schema über Hibernate ddl-auto, kein Flyway.

Q5: 5. Welchen festen Port bekommt der Service (Vorschlag: `8084`), und wie erhaelt er lokal die DB-Zugangsdaten? Vorschlag: `application.yml` liest `CUSTOMER_DB_NAME`, `CUSTOMER_DB_USER` und `CUSTOMER_DB_PASSWORD` ohne Default-Passwort und importiert dafuer die `.env` im Root.
A5: Ja 8084 passt, Passwort aus der .env, aber der Service soll auch ohne .env starten.

