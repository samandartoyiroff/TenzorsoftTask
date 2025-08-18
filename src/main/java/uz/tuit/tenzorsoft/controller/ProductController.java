package uz.tuit.tenzorsoft.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.tuit.tenzorsoft.dto.request.ProductCreateDto;
import uz.tuit.tenzorsoft.dto.request.ProductUpdateDto;
import uz.tuit.tenzorsoft.dto.response.ProductResponseDto;
import uz.tuit.tenzorsoft.service.ProductService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/product")
@Tag(name = "Product Controller", description = "This endpoint is used to manage products")
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "Add a new product", description = "Creates a new product using the provided details.")
    @PostMapping
    public ResponseEntity<?> addProduct(@RequestBody @Valid ProductCreateDto productCreateDto) {
        ProductResponseDto productResponseDto = productService.saveProduct(productCreateDto);
        return ResponseEntity.ok(productResponseDto);
    }

    @Operation(summary = "Update a product", description = "Updates product information by ID.")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @RequestBody @Valid ProductUpdateDto productUpdateDto,
            @PathVariable(name = "id") Long id
    ) {
        ProductResponseDto productResponseDto = productService.updateProduct(id, productUpdateDto);
        return ResponseEntity.ok(productResponseDto);
    }

    @Operation(summary = "Get all products", description = "Fetches a paginated list of products.")
    @GetMapping
    public ResponseEntity<?> getProduct(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        List<ProductResponseDto> all = productService.findAll(page, size);
        return ResponseEntity.ok(all);
    }

    @Operation(summary = "Get product by ID", description = "Fetches details of a product by its ID.")
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(
            @PathVariable(name = "id") Long id
    ) {
        ProductResponseDto byId = productService.findById(id);
        return ResponseEntity.ok(byId);
    }

    @Operation(summary = "Delete a product", description = "Deletes a product by its ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable(name = "id") Long id
    ) {
        ProductResponseDto delete = productService.delete(id);
        return ResponseEntity.ok(delete);
    }

    @Operation(summary = "Search products", description = "Searches products by name and category.")
    @GetMapping("/search")
    public ResponseEntity<?> searchProduct(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "category", required = false) String category
    ) {
        List<ProductResponseDto> search = productService.search(name, category);
        return ResponseEntity.ok(search);
    }



}
