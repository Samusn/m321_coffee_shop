
Q1: 1. Sollen in diesem Issue alle drei Topics (`order-created`, `stock-reserved`, `stock-rejected`) mit Producer und Consumer in product-, order- und cart-service umgesetzt werden, oder nur der Mindestschritt `order-created` → product-service?
A1: JA alle drei Topics

Q2: 2. Duerfen `spring-kafka`, `spring-kafka-test` und Testcontainers-Kafka in die POMs von product-, order- und cart-service aufgenommen werden, und sollen die Integrationstests Testcontainers (laut Aufgabe) statt `@EmbeddedKafka` nutzen?
A2: Ja, spring-kafka und spring-kafka-test in alle drei POMs

Q3: 3. Soll jeder Service seine eigenen Event-Records haben (ohne gemeinsames Modul) und sollen sie als JSON ohne Typ-Header serialisiert werden (Spring Boot 4 mit Jackson 3)?
A3: Ja, eigene Event-Records pro Service(kein gemeinsames Modul). JSON mit Jackson, ohne Typ-Header. Spring Boot 4 mit Jackson 3 passt, einfach JsonSerializer/JsonDeserializer in der Kafka-Config

Q4: 4. Gilt die Lagerpruefung als Alles-oder-nichts, also `stock-rejected` ohne Bestandsabbau, sobald ein Produkt fehlt oder nicht genug Bestand hat?
A4: Ja, alles oder nichts. Kein Teilreservierung.

Q5: 5. In `docs/architektur.md` sind die Topics schon eingetragen: Ist das erste Akzeptanzkriterium damit erfuellt, oder fehlen dort noch Event-Felder, Message-Key (z.B. Bestell-ID) oder Consumer-Group-Namen?
A5: Ist bereits erledigt.

