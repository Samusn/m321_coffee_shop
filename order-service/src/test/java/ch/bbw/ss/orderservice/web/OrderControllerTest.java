package ch.bbw.ss.orderservice.web;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.bbw.ss.orderservice.client.CartClient;
import ch.bbw.ss.orderservice.domain.InvalidStatusTransitionException;
import ch.bbw.ss.orderservice.domain.Order;
import ch.bbw.ss.orderservice.domain.OrderItem;
import ch.bbw.ss.orderservice.domain.OrderStatus;
import ch.bbw.ss.orderservice.service.EmptyCartException;
import ch.bbw.ss.orderservice.service.OrderNotFoundException;
import ch.bbw.ss.orderservice.service.OrderService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    private static final String CUSTOMER_ID = "customer-1";
    private static final Long ORDER_ID = 1L;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private CartClient cartClient;

    @Test
    void shouldReturnCreatedWhenOrderIsPlaced() throws Exception {
        // Given
        Order order = orderWithItem(OrderStatus.NEU);
        when(orderService.createOrder(CUSTOMER_ID)).thenReturn(order);
        String body = """
                {"customerId": "customer-1"}
                """;

        // When / Then
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/orders/" + ORDER_ID)))
                .andExpect(jsonPath("$.id").value(ORDER_ID))
                .andExpect(jsonPath("$.customerId").value(CUSTOMER_ID))
                .andExpect(jsonPath("$.status").value("NEU"))
                .andExpect(jsonPath("$.items[0].productId").value(1))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.total").value(7.0));
    }

    @Test
    void shouldReturnBadRequestWhenCustomerIdIsBlank() throws Exception {
        // Given
        String body = """
                {"customerId": " "}
                """;

        // When / Then
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
        verify(orderService, never()).createOrder(any());
    }

    @Test
    void shouldReturnBadRequestWhenCartIsEmpty() throws Exception {
        // Given
        String message = "Cart is empty";
        when(orderService.createOrder(CUSTOMER_ID)).thenThrow(new EmptyCartException(message));
        String body = """
                {"customerId": "customer-1"}
                """;

        // When / Then
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(message));
    }

    @Test
    void shouldReturnOrderWhenGetIsCalled() throws Exception {
        // Given
        Order order = orderWithItem(OrderStatus.NEU);
        when(orderService.getOrder(ORDER_ID)).thenReturn(order);

        // When / Then
        mockMvc.perform(get("/api/orders/{id}", ORDER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ORDER_ID))
                .andExpect(jsonPath("$.customerId").value(CUSTOMER_ID))
                .andExpect(jsonPath("$.status").value("NEU"))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].productId").value(1))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].unitPrice").value(3.5))
                .andExpect(jsonPath("$.items[0].lineTotal").value(7.0))
                .andExpect(jsonPath("$.total").value(7.0));
    }

    @Test
    void shouldReturnNotFoundWhenOrderDoesNotExist() throws Exception {
        // Given
        String message = "Order 99 not found";
        when(orderService.getOrder(99L)).thenThrow(new OrderNotFoundException(message));

        // When / Then
        mockMvc.perform(get("/api/orders/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value(message));
    }

    @Test
    void shouldReturnOkWhenStatusTransitionIsValid() throws Exception {
        // Given
        Order confirmedOrder = orderWithItem(OrderStatus.BESTAETIGT);
        when(orderService.updateStatus(ORDER_ID, OrderStatus.BESTAETIGT)).thenReturn(confirmedOrder);
        String body = """
                {"status": "BESTAETIGT"}
                """;

        // When / Then
        mockMvc.perform(put("/api/orders/{id}/status", ORDER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ORDER_ID))
                .andExpect(jsonPath("$.status").value("BESTAETIGT"));
    }

    @Test
    void shouldReturnConflictWhenStatusTransitionIsInvalid() throws Exception {
        // Given
        String message = "Transition from NEU to ABGESCHLOSSEN is not allowed";
        when(orderService.updateStatus(ORDER_ID, OrderStatus.ABGESCHLOSSEN))
                .thenThrow(new InvalidStatusTransitionException(message));
        String body = """
                {"status": "ABGESCHLOSSEN"}
                """;

        // When / Then
        mockMvc.perform(put("/api/orders/{id}/status", ORDER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value(message));
    }

    @Test
    void shouldReturnBadRequestWhenStatusIsMissing() throws Exception {
        // Given
        String body = """
                {}
                """;

        // When / Then
        mockMvc.perform(put("/api/orders/{id}/status", ORDER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
        verify(orderService, never()).updateStatus(anyLong(), any());
    }

    private Order orderWithItem(OrderStatus status) {
        Order order = new Order(CUSTOMER_ID);
        order.getItems().add(new OrderItem(1L, 2, new BigDecimal("3.50")));
        ReflectionTestUtils.setField(order, "id", ORDER_ID);
        ReflectionTestUtils.setField(order, "status", status);
        return order;
    }
}
