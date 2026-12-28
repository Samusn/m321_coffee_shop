package ch.bbw.ss.productservice.web;

import ch.bbw.ss.productservice.service.ProductService;
import ch.bbw.ss.productservice.web.dto.ProductRequest;
import ch.bbw.ss.productservice.web.dto.ProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints of the product catalog.
 *
 * <p>Acceptance criterion 2: business logic reachable via REST.
 * Acceptance criterion 5: interface documented with Swagger
 * ({@code ProductIntegrationTest#shouldExposeProductEndpointsWhenApiDocsIsRequested}).
 * Acceptance criterion 6: endpoints reachable via the gateway ({@code GatewayRoutingTests}).
 */
@RestController
@RequestMapping("/api/products")
@Tag(name = "Product", description = "Manage the product catalog")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Returns all products.
     *
     * <p>Acceptance criterion 2.
     * Tests: {@code ProductControllerTest#shouldReturnProductsWhenGetAllIsCalled}.
     */
    @GetMapping
    @Operation(summary = "List products", description = "Returns all products of the catalog")
    public ResponseEntity<List<ProductResponse>> getAll() {
        // TODO: Respond with 200 and all products from productService converted to ProductResponse.
        return null;
    }

    /**
     * Returns a single product.
     *
     * <p>Acceptance criterion 2.
     * Tests: {@code ProductControllerTest#shouldReturnProductWhenGetByIdIsCalled},
     * {@code ProductControllerTest#shouldReturnNotFoundWhenProductDoesNotExist},
     * {@code ProductIntegrationTest#shouldReturnStoredProductWhenGetByIdIsCalled}.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get product", description = "Returns the product with the given ID, 404 if it does not exist")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        // TODO: Respond with 200 and the product from productService converted to ProductResponse.
        // TODO: Leave the ProductNotFoundException to ProductExceptionHandler when the id is unknown.
        return null;
    }

    /**
     * Creates a new product.
     *
     * <p>Acceptance criteria 2 and 7.
     * Tests: {@code ProductControllerTest#shouldReturnCreatedWhenProductIsValid},
     * {@code ProductControllerTest#shouldReturnCreatedWhenStockIsZero},
     * {@code ProductControllerTest#shouldReturnBadRequestWhenNameIsBlank},
     * {@code ProductControllerTest#shouldReturnBadRequestWhenPriceIsNotPositive},
     * {@code ProductControllerTest#shouldReturnBadRequestWhenStockIsNegative},
     * {@code ProductIntegrationTest#shouldPersistProductWhenCreatedViaRest}.
     */
    @PostMapping
    @Operation(summary = "Create product", description = "Creates a product and responds with 201 and a Location header")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        // TODO: Create the product via productService from the fields of request.
        // TODO: Respond with 201, a Location header pointing to the new product id and the ProductResponse as body.
        return null;
    }

    /**
     * Updates an existing product.
     *
     * <p>Acceptance criteria 2 and 7.
     * Tests: {@code ProductControllerTest#shouldReturnOkWhenProductIsUpdated},
     * {@code ProductControllerTest#shouldReturnNotFoundWhenUpdatingUnknownProduct}.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update product", description = "Overwrites the product with the given ID, 404 if it does not exist")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        // TODO: Update the product via productService with id and the fields of request and respond with 200 and the ProductResponse.
        // TODO: Leave the ProductNotFoundException to ProductExceptionHandler when the id is unknown.
        return null;
    }
}
