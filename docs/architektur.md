# Architektur

## Projektidee

Der Coffee-Shop ist ein kleiner Online-Shop für Kaffee, Getränke und Snacks. Kundinnen und Kunden stöbern im Produktkatalog, legen Produkte in ihren Warenkorb und lösen daraus eine Bestellung aus. Das Personal verwaltet die Produkte und setzt den Status der Bestellungen, zum Beispiel von «in Zubereitung» auf «abgeschlossen».

Das System besteht aus vier fachlichen Microservices: Produktkatalog, Warenkorb, Bestellung und Kundenverwaltung. Dazu kommen ein API-Gateway, ein Eureka-Server zur Service-Discovery, Kafka für asynchrone Events, Keycloak für die Authentisierung und ein React-Frontend.

## Bestelldurchlauf

1. Die Kundin meldet sich im React-Frontend über Keycloak an und erhält ein JWT. Alle weiteren Aufrufe laufen mit diesem Token über das Gateway.
2. Sie lädt die Produktliste (`GET /api/products`) und legt Produkte in den Warenkorb (`POST /api/carts/{customerId}/items`).
3. Mit `POST /api/orders` löst sie die Bestellung aus. Der Bestell-Service holt den Warenkorbinhalt synchron per REST beim Warenkorb-Service. Die Adresse findet er über Eureka, und ein Circuit Breaker schützt den Aufruf. Danach speichert er die Bestellung mit Status `NEU` und publiziert das Event `order-created`.
4. Der Produktkatalog-Service konsumiert `order-created` und prüft den Lagerbestand. Reicht er aus, wird der Bestand reduziert und `stock-reserved` publiziert, sonst `stock-rejected`.
5. Der Bestell-Service setzt die Bestellung auf `BESTAETIGT` oder `ABGELEHNT`. Bei `stock-reserved` leert der Warenkorb-Service den Warenkorb.
6. Das Personal setzt den weiteren Status per `PUT /api/orders/{id}/status`, zum Beispiel auf `IN_ZUBEREITUNG` und dann auf `ABGESCHLOSSEN`.

## Services und Aufgaben

| Service | Aufgabe | Endpunkte (über Gateway) | Datenbank | Kafka |
|---|---|---|---|---|
| **product-service** (Produktkatalog) | Verwaltet Produkte mit Name, Beschreibung, Preis und Lagerbestand. Reserviert Lagerbestand für Bestellungen. | `GET /api/products`, `GET /api/products/{id}`, `POST /api/products`, `PUT /api/products/{id}`, `DELETE /api/products/{id}` | PostgreSQL (`product-db`) | konsumiert `order-created`; produziert `stock-reserved`, `stock-rejected` |
| **cart-service** (Warenkorb) | Hält den Warenkorb pro Kunde: Produkte hinzufügen, entfernen und anzeigen. Speichert pro Position Produkt-ID, Menge und den Preis beim Hinzufügen. Den Preis holt er selbst synchron beim product-service, damit ihn der Client nicht manipulieren kann. | `POST /api/carts/{customerId}/items`, `DELETE /api/carts/{customerId}/items/{productId}`, `GET /api/carts/{customerId}` | Redis (`cart-db`) | konsumiert `stock-reserved` (Warenkorb leeren) |
| **order-service** (Bestellung) | Legt Bestellungen aus dem Warenkorb an, speichert Positionen und Details und verwaltet den Bestellstatus. | `POST /api/orders`, `GET /api/orders/{id}`, `PUT /api/orders/{id}/status` | PostgreSQL (`order-db`) | produziert `order-created`; konsumiert `stock-reserved`, `stock-rejected` |
| **customer-service** (Kundenverwaltung) | Verwaltet Kundendaten wie Name, Adresse und Kontakt. Das Konto verweist über die Keycloak-User-ID auf den Login. Passwörter liegen nur in Keycloak. | `GET /api/customers/{id}`, `POST /api/customers`, `PUT /api/customers/{id}` | PostgreSQL (`customer-db`) | – |

Infrastruktur-Komponenten:

| Komponente | Aufgabe |
|---|---|
| **eureka-server** | Service-Registry. Alle Services und das Gateway registrieren sich hier und finden einander über den Servicenamen statt über feste Adressen. |
| **gateway** | Einziger Einstiegspunkt von aussen. Leitet `/api/products/**`, `/api/carts/**`, `/api/orders/**` und `/api/customers/**` über Eureka (`lb://…`) an die Services weiter und prüft das JWT. |
| **Keycloak** | Identity Provider (OAuth2 / OpenID Connect). Stellt die JWTs aus und kennt die Rollen `customer` und `staff`. |
| **Kafka** | Message-Broker für die asynchronen Events im Bestelldurchlauf. |
| **frontend** | React-Single-Page-App. Alle Aufrufe gehen über das Gateway. |
| **Prometheus / Grafana** | Sammeln und visualisieren die Metriken der Services (`/actuator/prometheus`). |

### Kafka-Topics

| Topic | Producer | Consumer | Inhalt |
|---|---|---|---|
| `order-created` | order-service | product-service | Bestell-ID, Kunden-ID, Positionen (Produkt-ID, Menge) |
| `stock-reserved` | product-service | order-service, cart-service | Bestell-ID, Kunden-ID |
| `stock-rejected` | product-service | order-service | Bestell-ID, Grund (z. B. zu wenig Lagerbestand) |

### Zugriffsschutz

Das Gateway ist als OAuth2 Resource Server konfiguriert und prüft jedes eingehende JWT über die JWKS-Signatur von Keycloak (`issuer-uri`), ohne bei jedem Request Keycloak kontaktieren zu müssen. Die Realm-Rollen (`realm_access.roles`) werden durch einen `KeycloakRealmRoleConverter` auf Spring-Security-Authorities (`ROLE_customer`, `ROLE_staff`) gemappt.

- `GET /api/products/**` ist ohne Anmeldung erreichbar, damit der Katalog öffentlich sichtbar ist.
- Warenkorb, Bestellungen und Kundendaten verlangen ein gültiges JWT mit Rolle `customer` oder `staff`.
- Produkte anlegen, ändern und löschen (`POST`/`PUT`/`DELETE /api/products/**`) sowie den Bestellstatus setzen (`PUT /api/orders/{id}/status`) darf nur die Rolle `staff`.
- Anfragen ohne oder mit ungültigem Token erhalten `401 Unauthorized`, fehlende Rolle ergibt `403 Forbidden`.
- Zahlungen werden nicht abgewickelt. Ein Bezahl-Service gehört nicht zum Projektumfang.

## Architekturskizze

```mermaid
flowchart LR
    user([Kunde / Personal])
    fe[React-Frontend]
    kc[Keycloak]
    gw[API-Gateway]
    eu[(Eureka-Server)]

    subgraph services [Microservices]
        ps[product-service]
        cs[cart-service]
        os[order-service]
        cus[customer-service]
    end

    pdb[(PostgreSQL<br/>product-db)]
    cdb[(Redis<br/>cart-db)]
    odb[(PostgreSQL<br/>order-db)]
    cudb[(PostgreSQL<br/>customer-db)]

    subgraph kafka [Kafka]
        t1{{order-created}}
        t2{{stock-reserved}}
        t3{{stock-rejected}}
    end

    mon[Prometheus / Grafana]

    user --> fe
    fe -- Login --> kc
    fe -- REST + JWT --> gw
    gw -. JWT prüfen .-> kc
    gw --> ps & cs & os & cus

    gw -. registriert / sucht .-> eu
    services -. registrieren sich .-> eu

    os -- REST via Eureka<br/>Circuit Breaker --> cs
    cs -- REST via Eureka<br/>Preis --> ps

    ps --- pdb
    cs --- cdb
    os --- odb
    cus --- cudb

    os -- produziert --> t1
    t1 -- konsumiert --> ps
    ps -- produziert --> t2
    ps -- produziert --> t3
    t2 -- konsumiert --> os
    t2 -- konsumiert --> cs
    t3 -- konsumiert --> os

    mon -. scrapt Metriken .-> services
```

## Datenbanken

Jeder Service besitzt seine eigene Datenbank (*Database per Service*). Kein Service greift auf die Datenbank eines anderen zu. Daten anderer Services erhält er nur über deren REST-API oder über Kafka-Events. So bleiben die Services unabhängig deploybar, und ein Schemawechsel betrifft nur einen Service. In `docker-compose.yml` läuft jede Datenbank als eigener Container.

| Service | Datenbank | Begründung |
|---|---|---|
| product-service | PostgreSQL | Produkte sind klar strukturiert (Name, Preis, Bestand). Das Reduzieren des Lagerbestands muss transaktional und konsistent sein, damit nicht mehr verkauft wird als vorhanden ist. Das leistet eine relationale Datenbank mit ACID-Transaktionen. |
| cart-service | Redis | Ein Warenkorb ist kurzlebig, wird oft gelesen und geschrieben und pro Kunde immer als Ganzes geladen. Ein Key-Value-Store im Arbeitsspeicher passt dazu: schnelle Zugriffe, einfaches Datenmodell (Key = Kunden-ID) und optional ein Ablaufdatum (TTL) für verlassene Warenkörbe. |
| order-service | PostgreSQL | Bestellungen und ihre Positionen bilden eine klassische 1:n-Beziehung. Sie dürfen nicht verloren gehen und müssen nachvollziehbar sein. Darum braucht es eine relationale Datenbank mit Transaktionen. |
| customer-service | PostgreSQL | Kundendaten (Name, Adresse, Kontakt) sind fest strukturiert und brauchen Constraints wie eine eindeutige E-Mail. Eine relationale Datenbank eignet sich dafür. |

PostgreSQL wird für drei Services eingesetzt, damit das Team nur eine relationale Datenbank kennen und betreiben muss. Redis wird gezielt dort verwendet, wo die Daten kurzlebig sind und Geschwindigkeit wichtiger ist als komplexe Abfragen.

## Technologie-Entscheide

| Entscheid | Begründung |
|---|---|
| **Java 21 und Spring Boot** | Im Modul vorgegebener Stack, den das Team kennt. Spring Boot bringt Web, Datenzugriff, Kafka und Security als Starter mit. Java 21 ist eine LTS-Version. |
| **Maven-Multi-Modul-Projekt** | Ein Parent-POM verwaltet Versionen und Plugins zentral. Jeder Service ist ein eigenes Modul und bleibt trotzdem im selben Repository. |
| **Spring Cloud Netflix Eureka** | Services finden einander über ihren Namen statt über feste Hosts und Ports. Das Gateway und der Bestell-Service nutzen das für Load-Balancing (`lb://…`). |
| **Spring Cloud Gateway** | Ein zentraler Einstiegspunkt für Frontend und Clients. Routing, Authentisierung und CORS werden an einer Stelle gelöst statt in jedem Service. |
| **Keycloak mit OAuth2 / OpenID Connect und JWT** | Ein bewährter, standardisierter Identity Provider. Passwörter und Login müssen nicht selbst implementiert werden. Das Gateway prüft das JWT als Resource Server ohne Rückfrage bei Keycloak (Signatur über JWKS), und die Rollen im Token steuern die Berechtigungen. |
| **Kafka für Events** | Entkoppelt die Bestellung vom Lager. Der Bestell-Service muss nicht warten, bis der Bestand geprüft ist, und Events gehen nicht verloren, wenn der Produkt-Service kurz nicht läuft. Kafka speichert sie und liefert sie nach. |
| **REST für synchrone Abfragen** | Den Warenkorbinhalt braucht der Bestell-Service sofort, um die Bestellung anzulegen. Dafür ist ein synchroner REST-Aufruf (OpenFeign oder RestClient) einfacher als ein Event. |
| **Resilience4j Circuit Breaker** | Schützt den REST-Aufruf vom Bestell-Service zum Warenkorb-Service. Fällt der Warenkorb aus, greift ein Fallback mit einer verständlichen Fehlermeldung, statt dass Threads hängen bleiben und der Fehler sich ausbreitet. |
| **PostgreSQL und Redis** | Siehe [Datenbanken](#datenbanken). |
| **springdoc-openapi** | Erzeugt aus dem Code automatisch eine OpenAPI-Dokumentation mit Swagger-UI. Das erleichtert Tests und die Zusammenarbeit mit dem Frontend. |
| **React-Frontend** | Verbreitetes Framework mit grossem Ökosystem. Für eine Single-Page-App mit Katalog, Warenkorb und Bestellübersicht reicht es gut aus. Alle Aufrufe gehen über das Gateway, damit Authentisierung und Routing nur dort liegen. |
| **Spring Boot Actuator, Prometheus und Grafana** | Actuator stellt Health- und Metrik-Endpunkte bereit, Prometheus sammelt die Metriken, und Grafana zeigt sie in Dashboards. So sieht man, ob alle Services laufen und wie sie belastet sind. |
| **Docker Compose** | Startet Kafka, die Datenbanken, Keycloak und das Monitoring mit einem Befehl (`docker compose up`). Alle im Team haben damit dieselbe Umgebung, ohne lokale Installationen. |
