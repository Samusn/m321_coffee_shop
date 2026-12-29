package ch.bbw.ss.productservice.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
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

import ch.bbw.ss.productservice.domain.Product;
import ch.bbw.ss.productservice.service.ProductNotFoundException;
import ch.bbw.ss.productservice.service.ProductService;
import java.math.BigDecimal;
import java.util.List;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests for issue #9, acceptance criterion 2 (REST interface) and 7 (validation).
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    private static final Long PRODUCT_ID = 1L;
    private static final Long UNKNOWN_ID = 99L;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void shouldReturnProductsWhenGetAllIsCalled() throws Exception {
        // Given
        when(productService.findAll()).thenReturn(List.of(
                product(1L, "Espresso", "3.50", 10),
                product(2L, "Latte", "4.80", 5)));

        // When / Then
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Espresso"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Latte"));
    }

    @Test
    void shouldReturnProductWhenGetByIdIsCalled() throws Exception {
        // Given
        when(productService.findById(PRODUCT_ID)).thenReturn(product(PRODUCT_ID, "Espresso", "3.50", 10));

        // When / Then
        mockMvc.perform(get("/api/products/{id}", PRODUCT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Espresso"))
                .andExpect(jsonPath("$.description").value("Description of Espresso"))
                .andExpect(jsonPath("$.price").value(3.5))
                .andExpect(jsonPath("$.stock").value(10));
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        // Given
        when(productService.findById(UNKNOWN_ID)).thenThrow(new ProductNotFoundException(UNKNOWN_ID));

        // When / Then
        mockMvc.perform(get("/api/products/{id}", UNKNOWN_ID))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Product not found: " + UNKNOWN_ID));
    }

    @Test
    void shouldReturnCreatedWhenProductIsValid() throws Exception {
        // Given
        when(productService.create(eq("Espresso"), eq("Strong coffee"), argThat(price -> price.compareTo(new BigDecimal("3.50")) == 0), eq(10)))
                .thenReturn(product(PRODUCT_ID, "Espresso", "3.50", 10));
        String body = """
                {"name": "Espresso", "description": "Strong coffee", "price": 3.50, "stock": 10}
                """;

        // When / Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", Matchers.endsWith("/api/products/" + PRODUCT_ID)))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Espresso"))
                .andExpect(jsonPath("$.stock").value(10));
    }

    @Test
    void shouldReturnOkWhenProductIsUpdated() throws Exception {
        // Given
        when(productService.update(eq(PRODUCT_ID), eq("Doppio"), eq("Double espresso"), argThat(price -> price.compareTo(new BigDecimal("4.20")) == 0), eq(7)))
                .thenReturn(product(PRODUCT_ID, "Doppio", "4.20", 7));
        String body = """
                {"name": "Doppio", "description": "Double espresso", "price": 4.20, "stock": 7}
                """;

        // When / Then
        mockMvc.perform(put("/api/products/{id}", PRODUCT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Doppio"))
                .andExpect(jsonPath("$.price").value(4.2))
                .andExpect(jsonPath("$.stock").value(7));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingUnknownProduct() throws Exception {
        // Given
        when(productService.update(eq(UNKNOWN_ID), anyString(), anyString(), any(BigDecimal.class), anyInt()))
                .thenThrow(new ProductNotFoundException(UNKNOWN_ID));
        String body = """
                {"name": "Doppio", "description": "Double espresso", "price": 4.20, "stock": 7}
                """;

        // When / Then
        mockMvc.perform(put("/api/products/{id}", UNKNOWN_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldReturnBadRequestWhenNameIsBlank() throws Exception {
        // Given
        String body = """
                {"name": " ", "description": "Strong coffee", "price": 3.50, "stock": 10}
                """;

        // When / Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("name")));
        verify(productService, never()).create(anyString(), anyString(), any(), anyInt());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    void shouldReturnBadRequestWhenPriceIsNotPositive(String price) throws Exception {
        // Given
        String body = """
                {"name": "Espresso", "description": "Strong coffee", "price": %s, "stock": 10}
                """.formatted(price);

        // When / Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("price")));
        verify(productService, never()).create(anyString(), anyString(), any(), anyInt());
    }

    @Test
    void shouldReturnBadRequestWhenStockIsNegative() throws Exception {
        // Given
        String body = """
                {"name": "Espresso", "description": "Strong coffee", "price": 3.50, "stock": -1}
                """;

        // When / Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("stock")));
        verify(productService, never()).create(anyString(), anyString(), any(), anyInt());
    }

    @Test
    void shouldReturnCreatedWhenStockIsZero() throws Exception {
        // Given
        when(productService.create(eq("Espresso"), eq("Strong coffee"), any(BigDecimal.class), eq(0)))
                .thenReturn(product(PRODUCT_ID, "Espresso", "3.50", 0));
        String body = """
                {"name": "Espresso", "description": "Strong coffee", "price": 3.50, "stock": 0}
                """;

        // When / Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stock").value(0));
    }

    private Product product(Long id, String name, String price, int stock) {
        Product product = new Product(name, "Description of " + name, new BigDecimal(price), stock);
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }
}
