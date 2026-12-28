
Q1: 1. Im Root-Verzeichnis liegen heute `src/` mit `M321CoffeeShopApplication` und dem dazugehoerigen Test. Soll beides geloescht werden, damit der Root nur noch Parent-POM mit `<packaging>pom</packaging>` ist, oder soll der Code in ein Modul wandern?
A1: Was würdest du empfehlen ich hätte jetzt Ja gesagt das du die beiden löschts

Q2: 2. Fuer Eureka brauchen wir Spring Cloud (`spring-cloud-dependencies` als BOM und `spring-cloud-starter-netflix-eureka-server`). Das sind neue Abhaengigkeiten. Darf ich sie aufnehmen, und welche Version (Release Train) passt zu Spring Boot 4.2.0, oder soll ich das zuerst pruefen und vorschlagen?
A2: Prüfe es zuerst und mache einen Vorschlag

Q3: 3. Was passiert mit den Abhaengigkeiten, die heute im Root-POM stehen (`web`, `springdoc` 3.2.1, `lombok`, `starter-test`)? Sollen sie nur noch in `dependencyManagement`/`pluginManagement` des Parents stehen, oder bleiben einzelne als gemeinsame `dependencies` fuer alle Module?
A3: Was empfehlst du?

Q4: 4. Port und Konfiguration des Eureka-Servers: Standard-Port 8761 mit `application.yml`, `register-with-eureka: false` und `fetch-registry: false`? Und sollen GroupId und ArtifactId des Parents gleich bleiben (`ch.bbw.ss` / `m321_coffee_shop`), oder heisst der Parent neu z.B. `coffee-shop-parent`?
A4: Was empfehlst du

Q5: 5. Welcher Test soll das Akzeptanzkriterium "Dashboard erreichbar" abdecken? Mein Vorschlag ist ein `@SpringBootTest` mit zufaelligem Port, der `GET /` auf Status 200 prueft, zusaetzlich zu `contextLoads`. Und wie gehoeren der Docker-Compose-Eintrag und ein Dockerfile dazu, sind sie Teil dieses Issues oder kommen sie spaeter?
A5: Passt!

