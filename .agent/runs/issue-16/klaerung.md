
Q1: 1. Zählen `gateway` und `eureka-server` auch zu «alle Services», oder nur die vier Fach-Services?
A1: Ja Gateway uns Eureka auch

Q2: 2. Soll Prometheus die Services fest über `host.docker.internal:<port>` abfragen (die Services laufen ausserhalb von Docker) oder sie per `eureka_sd_configs` über Eureka finden?
A2: Overkill... Prometheus soll die services über host.docker.internal:<port> abfragen

Q3: 3. Soll Grafana die Prometheus-Datenquelle und ein Dashboard als JSON im Repo automatisch laden, oder richtet ihr das von Hand ein?
A3: Automatisch via provisionierung (JSON im Repo)

Q4: 4. Ist die neue Abhängigkeit `micrometer-registry-prometheus` freigegeben, und welche Image-Versionen sollen Prometheus und Grafana bekommen?
A4: micrometer-registry-prometheus ist Standard bei spring boot + actuator, passt soweit und für Prometheus und Grafana bitte latest

Q5: 5. Welche Actuator-Endpunkte sollen öffentlich sein (z.B. `health`, `info`, `prometheus`), und ist `/actuator/**` im Gateway ohne JWT erreichbar?
A5: health, info und prometheus reichen. Im Gateway ohne JWT erreichbar, sonst kann Prometheus die Metriken nicht scrapen.

