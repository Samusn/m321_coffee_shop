package ch.bbw.ss.orderservice.messaging;

import ch.bbw.ss.orderservice.event.StockRejectedEvent;
import ch.bbw.ss.orderservice.event.StockReservedEvent;
import ch.bbw.ss.orderservice.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes the result of the stock reservation and updates the order status.
 */
@Component
public class StockEventListener {

    private final OrderService orderService;

    public StockEventListener(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Confirms the order after the stock was reserved.
     *
     * @param event the received event
     */
    @KafkaListener(topics = "${kafka.topics.stock-reserved}",
            containerFactory = "stockReservedListenerContainerFactory")
    public void onStockReserved(StockReservedEvent event) {
        orderService.confirmOrder(event.orderId());
    }

    /**
     * Rejects the order after the stock reservation failed.
     *
     * @param event the received event
     */
    @KafkaListener(topics = "${kafka.topics.stock-rejected}",
            containerFactory = "stockRejectedListenerContainerFactory")
    public void onStockRejected(StockRejectedEvent event) {
        orderService.rejectOrder(event.orderId());
    }
}
