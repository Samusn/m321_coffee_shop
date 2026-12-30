package ch.bbw.ss.cartservice.web;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.bbw.ss.cartservice.domain.Cart;
import ch.bbw.ss.cartservice.domain.CartItem;
import ch.bbw.ss.cartservice.service.CartService;
import ch.bbw.ss.cartservice.service.InvalidCartItemException;
import ch.bbw.ss.cartservice.service.ProductNotFoundException;
import ch.bbw.ss.cartservice.service.ProductUnavailableException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CartController.class)
class CartControllerTest {

    private static final String CUSTOMER_ID = "customer-1";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CartService cartService;

    @Test
    void shouldReturnCartWhenGetIsCalled() throws Exception {
        // Given
        Cart cart = cartWithItem(1L, 2, "3.50");
        when(cartService.getCart(CUSTOMER_ID)).thenReturn(cart);

        // When / Then
        mockMvc.perform(get("/api/carts/{customerId}", CUSTOMER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(CUSTOMER_ID))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].productId").value(1))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].unitPrice").value(3.5))
                .andExpect(jsonPath("$.items[0].lineTotal").value(7.0))
                .andExpect(jsonPath("$.total").value(7.0));
    }

    @Test
    void shouldReturnUpdatedCartWhenItemIsAdded() throws Exception {
        // Given
        Cart updatedCart = cartWithItem(1L, 2, "3.50");
        when(cartService.addItem(eq(CUSTOMER_ID), eq(1L), eq(2)))
                .thenReturn(updatedCart);
        String body = """
                {"productId": 1, "quantity": 2}
                """;

        // When / Then
        mockMvc.perform(post("/api/carts/{customerId}/items", CUSTOMER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(CUSTOMER_ID))
                .andExpect(jsonPath("$.items[0].productId").value(1))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.total").value(7.0));
    }

    @Test
    void shouldReturnNoContentWhenProductNotInCart() throws Exception {
        // Given
        Long unknownProductId = 99L;

        // When / Then
        mockMvc.perform(delete("/api/carts/{customerId}/items/{productId}", CUSTOMER_ID, unknownProductId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void shouldReturnBadRequestWhenQuantityIsInvalid() throws Exception {
        // Given
        String message = "Quantity must be greater than zero";
        when(cartService.addItem(eq(CUSTOMER_ID), eq(1L), eq(0)))
                .thenThrow(new InvalidCartItemException(message));
        String body = """
                {"productId": 1, "quantity": 0}
                """;

        // When / Then
        mockMvc.perform(post("/api/carts/{customerId}/items", CUSTOMER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(message));
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        // Given
        String message = "Product 99 not found";
        when(cartService.addItem(CUSTOMER_ID, 99L, 1)).thenThrow(new ProductNotFoundException(message, null));
        String body = """
                {"productId": 99, "quantity": 1}
                """;

        // When / Then
        mockMvc.perform(post("/api/carts/{customerId}/items", CUSTOMER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(message));
    }

    @Test
    void shouldReturnServiceUnavailableWhenProductServiceIsDown() throws Exception {
        // Given
        String message = "Product service is unavailable";
        when(cartService.addItem(CUSTOMER_ID, 1L, 1)).thenThrow(new ProductUnavailableException(message, null));
        String body = """
                {"productId": 1, "quantity": 1}
                """;

        // When / Then
        mockMvc.perform(post("/api/carts/{customerId}/items", CUSTOMER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").value(message));
    }

    private Cart cartWithItem(Long productId, int quantity, String unitPrice) {
        Cart cart = new Cart(CUSTOMER_ID);
        cart.getItems().add(new CartItem(productId, quantity, new BigDecimal(unitPrice)));
        return cart;
    }
}
