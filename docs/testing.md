# Testing

## Teststrategie

## Bestelldurchlauf als Testfall

Der Testfall beschreibt eine erfolgreiche Bestellung vom leeren Warenkorb bis zum Status `BESTAETIGT`. Er ist die Grundlage für den End-to-End-Test. Der Ablauf zwischen den Services ist in [architektur.md](architektur.md#bestelldurchlauf) beschrieben. Alle Aufrufe laufen über das Gateway (`http://localhost:8080`), nie direkt auf einen Service.

### Eingabe

**Ausgangslage**

- Alle Services, Datenbanken, Kafka und Keycloak laufen.
- Die Benutzer `kunde` (Rolle `customer`) und `barista` (Rolle `staff`) sind in Keycloak vorhanden und haben ein gültiges JWT.
- Der Warenkorb von `kunde` ist leer. Als `customerId` dient die Keycloak-User-ID von `kunde`.

**Testdaten**

| Angabe | Wert |
|---|---|
| Produkt | Cappuccino |
| Preis | 4.90 |
| Lagerbestand vor der Bestellung | 10 |
| Bestellte Menge | 3 |
| Erwartetes Total | 14.70 (3 × 4.90) |

**Ablauf**

| Schritt | Benutzer | Aufruf | Eingabe | Erwartete Antwort |
|---|---|---|---|---|
| 1 | `barista` | `POST /api/products` | `name`: Cappuccino, `description`: Espresso mit Milchschaum, `price`: 4.90, `stock`: 10 | `201 Created` mit der `id` des Produkts |
| 2 | `kunde` | `POST /api/carts/{customerId}/items` | `productId`: `id` aus Schritt 1, `quantity`: 3, `unitPrice`: 4.90 | `200 OK`, der Warenkorb enthält eine Position mit Total 14.70 |
| 3 | `kunde` | `POST /api/orders` | `customerId` | `201 Created` mit der `id` der Bestellung, Status `NEU` und Total 14.70 |

Der Testfall legt das Produkt selbst an. So ist der Lagerbestand vor der Bestellung bekannt, und der Test hängt nicht von vorhandenen Daten ab.

### Erwarteter Endzustand pro Service

Nach Schritt 3 läuft die Verarbeitung asynchron über Kafka weiter. Der Endzustand ist darum nicht sofort sichtbar. Der Test muss bei jeder Abfrage warten, bis der erwartete Wert erscheint, denn der Bestell-Service und der Warenkorb-Service verarbeiten `stock-reserved` unabhängig voneinander.

| Service | Gespeicherter Endzustand | Prüfung über das Gateway |
|---|---|---|
| **product-service** | Der Lagerbestand des Produkts ist von 10 auf 7 reduziert. Name, Beschreibung und Preis sind unverändert. | `GET /api/products/{id}` liefert `stock`: 7 |
| **order-service** | Die Bestellung ist mit Status `BESTAETIGT` gespeichert. Sie gehört zu `customerId` und enthält genau eine Position mit der Produkt-ID, Menge 3 und Einzelpreis 4.90. | `GET /api/orders/{id}` liefert `status`: `BESTAETIGT` und `total`: 14.70 |
| **cart-service** | Der Warenkorb des Kunden ist aus Redis gelöscht. | `GET /api/carts/{customerId}` liefert `200 OK` mit leerer Liste `items` und `total`: 0 |
| **customer-service** | Keine Änderung. Der Service ist am Bestelldurchlauf nicht beteiligt. | – |

## Tests ausführen

## Mit KI erstellte Teile

## Testabdeckung (JaCoCo)
