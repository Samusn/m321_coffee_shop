package ch.bbw.ss.productservice.messaging;

import ch.bbw.ss.productservice.event.OrderCreatedEvent;
import ch.bbw.ss.productservice.service.StockReservationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes new orders and starts the stock reservation.
 */
@Component
public class OrderCreatedListener {

    private final StockReservationService stockReservationService;

    public OrderCreatedListener(StockReservationService stockReservationService) {
        this.stockReservationService = stockReservationService;
    }

    /**
     * Reserves the stock for a new order.
     *
     * @param event the received event
     */
    @KafkaListener(topics = "${kafka.topics.order-created}",
            containerFactory = "orderCreatedListenerContainerFactory")
    public void onOrderCreated(OrderCreatedEvent event) {
        stockReservationService.reserve(event);
    }
}
