package uz.tuit.tenzorsoft.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.tuit.tenzorsoft.dto.request.ProductCreateDto;
import uz.tuit.tenzorsoft.dto.request.ProductUpdateDto;
import uz.tuit.tenzorsoft.service.ProductService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/product")
@Tag(name = "Product Controller", description = "This endpoint is used to manage products")
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "Add a new product", description = "Creates a new product using the provided details.")
    @PostMapping
    public ResponseEntity<?> addProduct(@RequestBody @Valid ProductCreateDto productCreateDto) {
        return productService.saveProduct(productCreateDto);
    }

    @Operation(summary = "Update a product", description = "Updates product information by ID.")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @RequestBody @Valid ProductUpdateDto productUpdateDto,
            @PathVariable(name = "id") Long id
    ) {
        return productService.updateProduct(id, productUpdateDto);
    }

    @Operation(summary = "Get all products", description = "Fetches a paginated list of products.")
    @GetMapping
    public ResponseEntity<?> getProduct(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        return productService.findAll(page, size);
    }

    @Operation(summary = "Get product by ID", description = "Fetches details of a product by its ID.")
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(
            @PathVariable(name = "id") Long id
    ) {
        return productService.findById(id);
    }

    @Operation(summary = "Delete a product", description = "Deletes a product by its ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable(name = "id") Long id
    ) {
        return productService.delete(id);
    }

    @Operation(summary = "Search products", description = "Searches products by name and category.")
    @GetMapping("/search")
    public ResponseEntity<?> searchProduct(
            @RequestParam(name = "name") String name,
            @RequestParam(name = "category") String category
    ) {
        return productService.search(name, category);
    }



}
