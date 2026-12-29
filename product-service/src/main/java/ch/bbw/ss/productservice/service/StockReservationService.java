package ch.bbw.ss.productservice.service;

import ch.bbw.ss.productservice.domain.Product;
import ch.bbw.ss.productservice.event.OrderCreatedEvent;
import ch.bbw.ss.productservice.event.OrderItemEvent;
import ch.bbw.ss.productservice.messaging.StockEventPublisher;
import ch.bbw.ss.productservice.repository.ProductRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reserves the stock for an order: all or nothing, no partial reservation.
 */
@Service
public class StockReservationService {

    private final ProductRepository productRepository;
    private final StockEventPublisher stockEventPublisher;

    public StockReservationService(ProductRepository productRepository,
                                   StockEventPublisher stockEventPublisher) {
        this.productRepository = productRepository;
        this.stockEventPublisher = stockEventPublisher;
    }

    /**
     * Reserves the stock for all positions of the order or rejects the whole order.
     *
     * @param event the received order
     */
    @Transactional
    public void reserve(OrderCreatedEvent event) {
        List<OrderItemEvent> items = event.items();
        if (items == null || items.isEmpty()) {
            stockEventPublisher.publishRejected(event.orderId(), "Order has no items");
            return;
        }

        for (OrderItemEvent item : items) {
            if (item.quantity() <= 0) {
                stockEventPublisher.publishRejected(event.orderId(),
                        "Invalid quantity " + item.quantity() + " for product " + item.productId());
                return;
            }
        }

        List<Long> productIds = items.stream().map(OrderItemEvent::productId).toList();
        Map<Long, Product> products = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        for (OrderItemEvent item : items) {
            Product product = products.get(item.productId());
            if (product == null) {
                stockEventPublisher.publishRejected(event.orderId(),
                        "Product " + item.productId() + " not found");
                return;
            }
            if (!product.hasStock(item.quantity())) {
                stockEventPublisher.publishRejected(event.orderId(),
                        "Insufficient stock for product " + item.productId());
                return;
            }
        }

        for (OrderItemEvent item : items) {
            products.get(item.productId()).reduceStock(item.quantity());
        }

        stockEventPublisher.publishReserved(event.orderId(), event.customerId());
    }
}
