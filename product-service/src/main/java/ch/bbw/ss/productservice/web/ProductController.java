package ch.bbw.ss.productservice.web;

import ch.bbw.ss.productservice.domain.Product;
import ch.bbw.ss.productservice.service.ProductService;
import ch.bbw.ss.productservice.web.dto.ProductRequest;
import ch.bbw.ss.productservice.web.dto.ProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * REST endpoints of the product catalog.
 */
@RestController
@RequestMapping("/api/products")
@Tag(name = "Product", description = "Manage the product catalog")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "List products", description = "Returns all products of the catalog")
    public ResponseEntity<List<ProductResponse>> getAll() {
        List<ProductResponse> products = productService.findAll().stream()
                .map(ProductResponse::from)
                .toList();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product", description = "Returns the product with the given ID, 404 if it does not exist")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ProductResponse.from(productService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Create product", description = "Creates a product and responds with 201 and a Location header")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        Product product = productService.create(
                request.name(), request.description(), request.price(), request.stock());
        ProductResponse response = ProductResponse.from(product);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product", description = "Overwrites the product with the given ID, 404 if it does not exist")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        Product product = productService.update(
                id, request.name(), request.description(), request.price(), request.stock());
        return ResponseEntity.ok(ProductResponse.from(product));
    }
}
