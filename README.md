# Coffee-Shop

## Idee

Der Coffee-Shop ist ein kleiner Online-Shop für Kaffee, Getränke und Snacks.
Kundinnen und Kunden stöbern im Produktkatalog, legen Produkte in den
Warenkorb und lösen daraus eine Bestellung aus. Das Personal verwaltet die
Produkte und den Status der Bestellungen.

Umgesetzt ist der Shop als Microservice-System (Modul 321, BBW). Services,
Bestelldurchlauf und Technologie-Entscheide sind in der
[Architektur](docs/architektur.md) beschrieben.

## Autoren

- Samuel Soun
- Sebastian Meier

## Startanleitung

### Infrastruktur starten (Kafka, Datenbanken und Keycloak)

Voraussetzung: Docker mit Docker Compose.

1. Vorlage kopieren und in `.env` die leeren Werte setzen
   (Passwörter und Keycloak-Admin):
   ```bash
   cp .env.example .env
   ```

2. Container starten:
   ```bash
   docker compose up -d
   ```

3. Prüfen, ob alle Container `healthy` sind:
   ```bash
   docker compose ps
   ```

| Container   | Zweck         | Port auf dem Host |
|-------------|---------------|-------------------|
| `kafka`       | Kafka (KRaft) | 9092              |
| `product-db`  | PostgreSQL 17 | 5432              |
| `order-db`    | PostgreSQL 17 | 5433              |
| `customer-db` | PostgreSQL 17 | 5434              |
| `cart-db`     | Redis 7       | 6379              |
| `keycloak`    | Keycloak 26   | 8180              |

Kafka ist von Containern im Compose-Netz unter `kafka:29092` erreichbar,
lokal unter `localhost:9092`. Topics werden beim ersten Zugriff automatisch
angelegt.

Stoppen: `docker compose down`. Die Daten bleiben in den Volumes erhalten.
Alles löschen: `docker compose down -v`.

> **Hinweis:** Läuft lokal bereits PostgreSQL auf 5432 oder Redis auf 6379,
> schlägt der Start mit `port is already allocated` fehl. Dann den lokalen
> Dienst stoppen.

## Tests

Voraussetzung: JDK 21 und ein laufendes Docker (für Testcontainers).

### Alle Tests

```bash
./mvnw verify
```

Nur ein Service, zum Beispiel der `cart-service`:

```bash
./mvnw -pl cart-service verify
```

### End-to-End-Test

_Platzhalter: Der Befehl folgt, sobald der End-to-End-Test vorhanden ist._
