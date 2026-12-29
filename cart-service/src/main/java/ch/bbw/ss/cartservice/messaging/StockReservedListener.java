package ch.bbw.ss.cartservice.messaging;

import ch.bbw.ss.cartservice.event.StockReservedEvent;
import ch.bbw.ss.cartservice.service.CartService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Clears the cart of a customer once the order stock was reserved.
 */
@Component
public class StockReservedListener {

    private final CartService cartService;

    public StockReservedListener(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * Clears the cart of the customer of the event.
     *
     * @param event the received event
     */
    @KafkaListener(topics = "${kafka.topics.stock-reserved}",
            containerFactory = "stockReservedListenerContainerFactory")
    public void onStockReserved(StockReservedEvent event) {
        cartService.clearCart(event.customerId());
    }
}
