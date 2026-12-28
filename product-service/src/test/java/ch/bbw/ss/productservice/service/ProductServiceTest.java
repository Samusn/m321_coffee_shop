package ch.bbw.ss.productservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.bbw.ss.productservice.domain.Product;
import ch.bbw.ss.productservice.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Tests for issue #9, acceptance criterion 2: business logic of the product catalog.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    private static final Long PRODUCT_ID = 1L;
    private static final Long UNKNOWN_ID = 99L;

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    void shouldReturnAllProductsWhenFindAllIsCalled() {
        // Given
        Product espresso = product(1L, "Espresso", "3.50", 10);
        Product latte = product(2L, "Latte", "4.80", 5);
        when(productRepository.findAll()).thenReturn(List.of(espresso, latte));

        // When
        List<Product> products = productService.findAll();

        // Then
        assertThat(products)
                .extracting(Product::getName)
                .containsExactly("Espresso", "Latte");
    }

    @Test
    void shouldReturnProductWhenIdExists() {
        // Given
        Product espresso = product(PRODUCT_ID, "Espresso", "3.50", 10);
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(espresso));

        // When
        Product product = productService.findById(PRODUCT_ID);

        // Then
        assertThat(product.getId()).isEqualTo(PRODUCT_ID);
        assertThat(product.getName()).isEqualTo("Espresso");
    }

    @Test
    void shouldThrowWhenProductIdIsUnknown() {
        // Given
        when(productRepository.findById(UNKNOWN_ID)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> productService.findById(UNKNOWN_ID))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining(String.valueOf(UNKNOWN_ID));
    }

    @Test
    void shouldSaveProductWhenCreateIsCalled() {
        // Given
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<Product> savedProduct = ArgumentCaptor.forClass(Product.class);

        // When
        Product product = productService.create("Espresso", "Strong coffee", new BigDecimal("3.50"), 10);

        // Then
        verify(productRepository).save(savedProduct.capture());
        assertThat(savedProduct.getValue().getName()).isEqualTo("Espresso");
        assertThat(savedProduct.getValue().getDescription()).isEqualTo("Strong coffee");
        assertThat(savedProduct.getValue().getPrice()).isEqualByComparingTo("3.50");
        assertThat(savedProduct.getValue().getStock()).isEqualTo(10);
        assertThat(product).isSameAs(savedProduct.getValue());
    }

    @Test
    void shouldOverwriteFieldsWhenProductIsUpdated() {
        // Given
        Product stored = product(PRODUCT_ID, "Espresso", "3.50", 10);
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(stored));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<Product> savedProduct = ArgumentCaptor.forClass(Product.class);

        // When
        Product product = productService.update(PRODUCT_ID, "Doppio", "Double espresso", new BigDecimal("4.20"), 7);

        // Then
        verify(productRepository).save(savedProduct.capture());
        assertThat(savedProduct.getValue().getId()).isEqualTo(PRODUCT_ID);
        assertThat(savedProduct.getValue().getName()).isEqualTo("Doppio");
        assertThat(savedProduct.getValue().getDescription()).isEqualTo("Double espresso");
        assertThat(savedProduct.getValue().getPrice()).isEqualByComparingTo("4.20");
        assertThat(savedProduct.getValue().getStock()).isEqualTo(7);
        assertThat(product).isSameAs(savedProduct.getValue());
    }

    @Test
    void shouldThrowWhenUpdatingUnknownProduct() {
        // Given
        when(productRepository.findById(UNKNOWN_ID)).thenReturn(Optional.empty());
        BigDecimal price = new BigDecimal("4.20");

        // When / Then
        assertThatThrownBy(() -> productService.update(UNKNOWN_ID, "Doppio", "Double espresso", price, 7))
                .isInstanceOf(ProductNotFoundException.class);
        verify(productRepository, never()).save(any());
    }

    private Product product(Long id, String name, String price, int stock) {
        Product product = new Product(name, "Description of " + name, new BigDecimal(price), stock);
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }
}
