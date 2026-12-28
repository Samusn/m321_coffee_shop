
Q1: 1. Gehört die Kafka-Logik (`order-created` konsumieren, `stock-reserved`/`stock-rejected` senden) zu #9 oder kommt sie in ein eigenes Issue?
A1: Kafka-Teil kommt in ein eigenes Issue, nur REST und DB

Q2: 2. Gehört der Zugriffsschutz (GET öffentlich, POST/PUT/DELETE nur für `staff`) zu #9 oder kommt er in ein eigenes Keycloak-Issue?
A2: Security kommt später mit Keycloak

Q3: 3. Wie soll das Schema angelegt werden: mit Flyway (neue Abhängigkeit) oder mit `spring.jpa.hibernate.ddl-auto`?
A3: Hibernate gleich wie bei customer-service

Q4: 4. Darf ich Testcontainers (PostgreSQL) als neue Test-Abhängigkeit für den Integrationstest aufnehmen?
A4: Ja, wie beim customer-service

Q5: 5. Welche Validierungsregeln gelten für Produkte (zum Beispiel Name nicht leer, Preis > 0, Bestand >= 0), und welcher Port ist für product-service vorgesehen?
A5: Name nicht leer, Preis > 0, Bestand >= 0. Port 8081

