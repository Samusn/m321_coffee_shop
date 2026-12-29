# Coffee-Shop

## Idee

## Autoren

## Startanleitung

### Infrastruktur starten (Kafka und Datenbanken)

Voraussetzung: Docker mit Docker Compose.

1. Vorlage kopieren und in `.env` die Passwoerter setzen:
   ```bash
   cp .env.example .env
   ```

2. Container starten:
   ```bash
   docker compose up -d
   ```

3. Pruefen, ob alle Container `healthy` sind:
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

Kafka ist von Containern im Compose-Netz unter `kafka:29092` erreichbar,
lokal unter `localhost:9092`. Topics werden beim ersten Zugriff automatisch
angelegt.

Stoppen: `docker compose down`. Die Daten bleiben in den Volumes erhalten.
Alles loeschen: `docker compose down -v`.

> **Hinweis:** Laeuft lokal bereits PostgreSQL auf 5432 oder Redis auf 6379,
> schlaegt der Start mit `port is already allocated` fehl. Dann den lokalen
> Dienst stoppen.

### Frontend starten

Voraussetzung: Node.js ab 22.13. Fuer den Bestelldurchlauf muessen die
Infrastruktur, der Eureka-Server, alle Services und das Gateway laufen.

1. Abhaengigkeiten installieren:
   ```bash
   npm --prefix frontend ci
   ```

2. Dev-Server starten:
   ```bash
   npm --prefix frontend run dev
   ```

3. `http://localhost:3000` im Browser oeffnen und mit dem Testbenutzer `kunde`
   anmelden. Die Testbenutzer stehen in `keycloak/realm-coffee-shop.json`.

Der Dev-Server leitet alle Aufrufe unter `/api` an das Gateway auf
`http://localhost:8080` weiter. Port 3000 ist fest, weil Keycloak nur diese
Adresse erlaubt.

> **Hinweis:** Der Katalog ist am Anfang leer. Produkte legt der Testbenutzer
> `barista` (Rolle `staff`) ueber `POST /api/products` an.

## Tests

### Alle Tests

### Frontend-Tests

```bash
npm --prefix frontend test
```

### End-to-End-Test
