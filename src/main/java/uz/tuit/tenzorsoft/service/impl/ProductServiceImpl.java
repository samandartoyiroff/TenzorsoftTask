package uz.tuit.tenzorsoft.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.tuit.tenzorsoft.domain.Product;
import uz.tuit.tenzorsoft.dto.request.ProductCreateDto;
import uz.tuit.tenzorsoft.dto.request.ProductUpdateDto;
import uz.tuit.tenzorsoft.dto.response.ProductResponseDto;
import uz.tuit.tenzorsoft.exception.ProductAlreadyExistException;
import uz.tuit.tenzorsoft.exception.ProductNotFoundException;
import uz.tuit.tenzorsoft.mapper.ProductMapper;
import uz.tuit.tenzorsoft.repository.ProductRepository;
import uz.tuit.tenzorsoft.service.ProductService;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponseDto saveProduct(ProductCreateDto productCreateDto) {

        Optional<Product> optionalProduct = productRepository.findByName(productCreateDto.getName());
        if (optionalProduct.isPresent()) throw new ProductAlreadyExistException("Product with name " + productCreateDto.getName() + " already exists");

        Product product = new Product();
        product.setName(productCreateDto.getName());
        product.setPrice(productCreateDto.getPrice());
        product.setCategory(productCreateDto.getCategory());
        product.setStock(productCreateDto.getStock());

        Product save = productRepository.save(product);
        log.info("Yangi {} nomli mahsulot qo'shildi", save.getName());
        return productMapper.toDto(save);

    }

    @Override
    @Transactional
    @CacheEvict(value = "products", key = "#id", allEntries = true)
    public ProductResponseDto updateProduct(Long id, ProductUpdateDto productUpdateDto) {

        Optional<Product> optionalProduct = productRepository.findByName(productUpdateDto.getName());
        if(optionalProduct.isPresent() && !optionalProduct.get().getId().equals(id)) {
            throw new ProductAlreadyExistException("Product with name " + productUpdateDto.getName() + " already exists");
        }

        Product product = productRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> {
                    log.warn("Id si {} bo'lgan product topilmadi", id);
                    return new ProductNotFoundException("Product not found with id: " + id);
                });

        product.setName(productUpdateDto.getName());
        product.setPrice(productUpdateDto.getPrice());
        product.setCategory(productUpdateDto.getCategory());
        product.setStock(productUpdateDto.getStock());

        Product save = productRepository.save(product);
        log.info("Id si {} bo'lgan {} nomli product o'zgartirildi", save.getId(), save.getName());
        return productMapper.toDto(save);
    }

    @Override
    @Cacheable(value = "products", key = "'page:' + #page + ':size:' + #size")
    public Page<ProductResponseDto> findAll(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<Product> products = productRepository.findAllAndIsActiveTrue(pageRequest);

        log.info("Barcha mahsulotlar return qilindi");

        return products.map(product -> new ProductResponseDto(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStock(),
                product.getCategory(),
                product.getIsActive(),
                product.getCreatedAt()
        ));
    }


    @Override
    public ProductResponseDto findById(Long id) {

        Product product = productRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> {
                    log.warn("Id si {} bo'lgan mahsulot topilmadi", id);
                    return new ProductNotFoundException("Product not found with id: " + id);
                });
        return productMapper.toDto(product);
    }

    @Override
    @CacheEvict(value = "products", key = "#id", allEntries = true)
    public ProductResponseDto delete(Long id) {

        Product product = productRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> {
                    log.warn("Id si {} bo'lgan mahsulot topilmadi", id);
                    return new ProductNotFoundException("Product not found with id: " + id);
                });

        product.setIsActive(false);
        productRepository.save(product);
        log.info("Mahsulot o'chirildi");
        return productMapper.toDto(product);
    }

    @Override
    public List<ProductResponseDto> search(String name, String category) {
        List<Product> products = productRepository.searchProduct(category, name);
        System.out.println(products);
        log.info("Mahsulotlar search orqali topildi");
        return productMapper.toDtoList(products);

    }
}
