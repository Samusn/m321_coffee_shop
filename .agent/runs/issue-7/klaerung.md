
Q1: 1. Welches Kafka-Setup wollt ihr: Kafka im KRaft-Modus ohne Zookeeper (z.B. `apache/kafka`) oder Kafka mit Zookeeper (z.B. `confluentinc/cp-kafka`)? Sollen die Topics `order-created`, `stock-reserved` und `stock-rejected` direkt in Compose angelegt werden (Init-Container), oder legen die Services sie selbst an bzw. Kafka automatisch beim ersten Zugriff (auto-create)?
A1: KRaft Modus ohne Zookeper und topics per auto-create anlegen

Q2: 2. Datenbanken: Laut `docs/architektur.md` laufen vier eigene Container, nämlich `product-db`, `order-db` und `customer-db` mit PostgreSQL sowie `cart-db` mit Redis. Gilt das so, und welche Image-Versionen sollen wir festlegen (z.B. `postgres:17`, `redis:7`)?
A2: 3 Postgres:17 und 1 Redis:7

Q3: 3. Zugangsdaten (DB-Name, User, Passwort): Sollen sie aus einer `.env`-Datei kommen, die nicht ins Git kommt, plus einer eingecheckten `.env.example`? Oder reichen feste Entwicklungswerte direkt in `docker-compose.yml`? AGENTS.md verbietet Passwörter in Dateien.
A3: Ja aus einem .env file

Q4: 4. Ports und Daten: Welche Host-Ports sollen die DBs bekommen? Bei drei PostgreSQL-Containern braucht es verschiedene Ports, z.B. 5432, 5433 und 5434. Sollen die Daten in benannten Volumes erhalten bleiben?
A4: produc-db: 5432 / order-db: 5433 / customer-db: 5434 / cart-db: 6379 / kafka: 9092 - ja bennantes volumen damit daten einer docker compose down überleben (ohne --volumes)

Q5: 5. Sollen Healthchecks (`pg_isready`, `redis-cli ping`, Kafka-Broker-Check) und ein gemeinsames Netzwerk schon jetzt dazukommen, damit #21 die Services mit `depends_on: condition: service_healthy` anhängen kann? Oder bleibt das bewusst für #21?
A5: Ja

