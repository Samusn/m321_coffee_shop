
Q1: 1. Woher kommt der Preis beim Hinzufügen? Der product-service existiert noch nicht. Soll der Preis vorerst im Request-Body mitkommen, oder sollen wir schon einen Feign-Client auf `product-service` vorbereiten und ihn in den Tests mocken?
A1: Vor erst über den Request-Body. Später dann refactoring.

Q2: 2. Was passiert, wenn dasselbe Produkt nochmals hinzugefügt wird: Wird die Menge addiert oder die Position ersetzt? Und was gibt `DELETE /api/carts/{customerId}/items/{productId}` zurück, wenn das Produkt nicht im Warenkorb ist: 404 oder 204?
A2: Die Menge addieren und bei delete wenn Produkt nicht im Warenkorb ist dann 204

Q3: 3. Gehört der Kafka-Consumer für `stock-reserved` (Warenkorb leeren) zu diesem Issue? Es gibt noch kein Kafka-Setup. Oder bauen wir jetzt nur die Methode `clearCart` in der Fachlogik und hängen den Consumer später an?
A3: Vor erst nur die clearCart Mehtode. Später sobald Kafka steht kommt der Consumer

Q4: 4. Dürfen wir diese neuen Abhängigkeiten im cart-service-Modul aufnehmen: `spring-boot-starter-data-redis`, `spring-cloud-starter-netflix-eureka-client`, springdoc, Testcontainers? Und soll eine `docker-compose.yml` mit nur dem Redis-Container (`cart-db`) angelegt werden? Es gibt noch keine.
A4: Ja alle vier Abhängigkeiten sind ok. Kein extra docker compose für den cart-service

Q5: 5. Soll der Warenkorb in Redis eine TTL bekommen? Wenn ja, wie lange, zum Beispiel 7 Tage, eingestellt in `application.yml`?
A5: TTL 7 Tage im application.yml

