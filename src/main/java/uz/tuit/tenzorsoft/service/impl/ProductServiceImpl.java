package uz.tuit.tenzorsoft.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.tuit.tenzorsoft.domain.Product;
import uz.tuit.tenzorsoft.dto.request.ProductCreateDto;
import uz.tuit.tenzorsoft.dto.request.ProductUpdateDto;
import uz.tuit.tenzorsoft.exception.ProductNotFoundException;
import uz.tuit.tenzorsoft.mapper.ProductMapper;
import uz.tuit.tenzorsoft.repository.ProductRepository;
import uz.tuit.tenzorsoft.service.ProductService;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ResponseEntity<?> saveProduct(ProductCreateDto productCreateDto) {
        log.info("Creating new product: name={}, category={}", productCreateDto.getName(), productCreateDto.getCategory());

        Product product = new Product();
        product.setName(productCreateDto.getName());
        product.setPrice(productCreateDto.getPrice());
        product.setCategory(productCreateDto.getCategory());
        product.setStock(productCreateDto.getStock());

        Product save = productRepository.save(product);
        log.info("Product created successfully with id={}", save.getId());
        return ResponseEntity.ok().body(productMapper.toDto(save));
    }

    @Override
    @Transactional
    public ResponseEntity<?> updateProduct(Long id, ProductUpdateDto productUpdateDto) {
        log.info("Updating product with id={}", id);

        Product product = productRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> {
                    log.warn("Product not found with id={}", id);
                    return new ProductNotFoundException("Product not found with id: " + id);
                });

        product.setName(productUpdateDto.getName());
        product.setPrice(productUpdateDto.getPrice());
        product.setCategory(productUpdateDto.getCategory());
        product.setStock(productUpdateDto.getStock());

        Product save = productRepository.save(product);
        log.info("Product updated successfully with id={}", save.getId());
        return ResponseEntity.ok().body(productMapper.toDto(save));
    }

    @Override
    public ResponseEntity<?> findAll(int page, int size) {
        log.info("Fetching all active products");
        List<Product> all = productRepository.findAllAndIsActiveTrue();
        log.info("Total products fetched: {}", all.size());
        return ResponseEntity.ok().body(productMapper.toDto(all));
    }

    @Override
    public ResponseEntity<?> findById(Long id) {
        log.info("Fetching product with id={}", id);

        Product product = productRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> {
                    log.warn("Product not found with id={}", id);
                    return new ProductNotFoundException("Product not found with id: " + id);
                });

        log.info("Product found with id={}", id);
        return ResponseEntity.ok().body(productMapper.toDto(product));
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        log.info("Deleting product with id={}", id);

        Product product = productRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> {
                    log.warn("Product not found with id={}", id);
                    return new ProductNotFoundException("Product not found with id: " + id);
                });

        product.setIsActive(false);
        productRepository.save(product);
        log.info("Product soft-deleted with id={}", id);
        return ResponseEntity.ok().body(productMapper.toDto(product));
    }

    @Override
    public ResponseEntity<?> search(String name, String category) {
        log.info("Searching products with name={} and category={}", name, category);
        List<Product> products = productRepository.searchProductByCategoryIgnoreCaseAndNameIgnoreCase(category, name);
        log.info("Products found: {}", products.size());
        return ResponseEntity.ok().body(productMapper.toDto(products));
    }
}
