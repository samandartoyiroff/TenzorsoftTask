package uz.tuit.tenzorsoft.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import uz.tuit.tenzorsoft.domain.Product;
import uz.tuit.tenzorsoft.dto.request.ProductCreateDto;
import uz.tuit.tenzorsoft.dto.request.ProductUpdateDto;
import uz.tuit.tenzorsoft.dto.response.ProductResponseDto;
import uz.tuit.tenzorsoft.exception.ProductAlreadyExistException;
import uz.tuit.tenzorsoft.exception.ProductNotFoundException;
import uz.tuit.tenzorsoft.mapper.ProductMapper;
import uz.tuit.tenzorsoft.repository.ProductRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceImplTest {

    private ProductRepository productRepository;
    private ProductMapper productMapper;
    private ProductServiceImpl productService;

    private Product product;
    private ProductResponseDto productResponseDto;

    @BeforeEach
    void setUp() {
        productRepository = Mockito.mock(ProductRepository.class);
        productMapper = Mockito.mock(ProductMapper.class);
        productService = new ProductServiceImpl(productRepository, productMapper);

        product = new Product();
        product.setId(1L);
        product.setName("Phone");
        product.setPrice(BigDecimal.valueOf(1000));
        product.setCategory("Electronics");
        product.setStock(10);

        productResponseDto = new ProductResponseDto();
        productResponseDto.setId(1L);
        productResponseDto.setName("Phone");
        productResponseDto.setPrice(BigDecimal.valueOf(1000));
        productResponseDto.setCategory("Electronics");
        productResponseDto.setStock(10);
    }

    // Save Product

    @Test
    @DisplayName("saveProduct: mahsulot  saqlanishi")
    void saveProductSuccess() {
        ProductCreateDto createDto = new ProductCreateDto();
        createDto.setName("Phone");
        createDto.setPrice(BigDecimal.valueOf(1000));
        createDto.setCategory("Electronics");
        createDto.setStock(10);

        when(productRepository.findByName("Phone")).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(productMapper.toDto(product)).thenReturn(productResponseDto);

        ProductResponseDto result = productService.saveProduct(createDto);

        assertNotNull(result);
        assertEquals("Phone", result.getName());
    }

    @Test
    @DisplayName("saveProduct: mahsulot mavjud bo‘lsa Exception tashlanadi")
    void saveProductAlreadyExistsThrowsException() {
        ProductCreateDto createDto = new ProductCreateDto();
        createDto.setName("Phone");
        createDto.setPrice(BigDecimal.valueOf(1000));
        createDto.setCategory("Electronics");
        createDto.setStock(10);

        when(productRepository.findByName("Phone")).thenReturn(Optional.of(product));

        assertThrows(ProductAlreadyExistException.class, () -> productService.saveProduct(createDto));
    }

    // Update Product

    @Test
    @DisplayName("updateProduct: mahsulot  yangilanadi")
    void updateProductSuccessfullyTest() {
        ProductUpdateDto updateDto = new ProductUpdateDto();
        updateDto.setName("Updated Phone");
        updateDto.setPrice(BigDecimal.valueOf(1200));
        updateDto.setCategory("Electronics");
        updateDto.setStock(15);

        when(productRepository.findByIdAndIsActiveTrue(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        ProductResponseDto updatedDto = new ProductResponseDto();
        updatedDto.setId(1L);
        updatedDto.setName("Updated Phone");
        updatedDto.setPrice(BigDecimal.valueOf(1200));
        updatedDto.setCategory("Electronics");
        updatedDto.setStock(15);

        when(productMapper.toDto(product)).thenReturn(updatedDto);

        ProductResponseDto result = productService.updateProduct(1L, updateDto);

        assertNotNull(result);
        assertEquals("Updated Phone", result.getName());
        assertEquals(BigDecimal.valueOf(1200), result.getPrice());
        assertEquals(15, result.getStock());
    }

    @Test
    @DisplayName("updateProduct: mahsulot topilmasa istisno tashlanadi")
    void updateProductNotFoundThrowsException() {
        ProductUpdateDto updateDto = new ProductUpdateDto();
        updateDto.setName("Updated Phone");
        updateDto.setPrice(BigDecimal.valueOf(1200));
        updateDto.setCategory("Electronics");
        updateDto.setStock(15);

        when(productRepository.findByIdAndIsActiveTrue(1L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.updateProduct(1L, updateDto));
    }

    @Test
    @DisplayName("updateProduct: mahsulot allaqachon kiritilgan name da mavjudligini exception qiluvchi test")
    void productAlreadyExistWithThisNameOnUpdateThrowsException() {
        Long id = 1L;

        Product existingProduct = new Product();
        existingProduct.setId(2L);
        existingProduct.setName("Phone");

        Product productToUpdate = new Product();
        productToUpdate.setId(id);
        productToUpdate.setName("OldName");

        ProductUpdateDto updateDto = new ProductUpdateDto();
        updateDto.setName("Phone");

        when(productRepository.findByName(updateDto.getName()))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.findByIdAndIsActiveTrue(id))
                .thenReturn(Optional.of(productToUpdate));

        assertThrows(ProductAlreadyExistException.class,
                () -> productService.updateProduct(id, updateDto));
    }




    // Find All

    @Test
    @DisplayName("findAll: mavjud mahsulotlar ro‘yxatini qaytaradi")
    void findAllReturnsMappedProductsWhenProductsExist() {
        Product product1 = new Product(1L, "Phone", BigDecimal.valueOf(1000), 10,
                "Electronics", true, LocalDateTime.now());
        Product product2 = new Product(2L, "Laptop", BigDecimal.valueOf(2000), 5,
                "Electronics", true, LocalDateTime.now());

        ProductResponseDto dto1 = new ProductResponseDto(1L, "Phone", BigDecimal.valueOf(1000), 10,
                "Electronics", true, LocalDateTime.now());
        ProductResponseDto dto2 = new ProductResponseDto(2L, "Laptop", BigDecimal.valueOf(2000), 5,
                "Electronics", true, LocalDateTime.now());

        PageRequest pageRequest = PageRequest.of(0, 10);
        Page<Product> productPage = new org.springframework.data.domain.PageImpl<>(List.of(product1, product2), pageRequest, 2);
        Page<ProductResponseDto> dtoPage = new org.springframework.data.domain.PageImpl<>(List.of(dto1, dto2), pageRequest, 2);

        when(productRepository.findAllAndIsActiveTrue(pageRequest)).thenReturn(productPage);
        when(productMapper.toDto(product1)).thenReturn(dto1);
        when(productMapper.toDto(product2)).thenReturn(dto2);

        Page<ProductResponseDto> result = productService.findAll(0, 10);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals("Phone", result.getContent().get(0).getName());
        assertEquals("Laptop", result.getContent().get(1).getName());
        assertTrue(result.getContent().get(0).getIsActive());
        assertNotNull(result.getContent().get(0).getCreatedAt());
    }

    @Test
    @DisplayName("findAll: mahsulotlar mavjud bo‘lmasa bo‘sh Page qaytaradi")
    void findAllReturnsEmptyPageWhenNoProductsExist() {
        PageRequest pageRequest = PageRequest.of(0, 10);
        Page<Product> emptyPage = Page.empty(pageRequest);

        when(productRepository.findAllAndIsActiveTrue(pageRequest)).thenReturn(emptyPage);

        Page<ProductResponseDto> result = productService.findAll(0, 10);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("findAll: page va size parametrlari e’tiborga olinadi")
    void findAllRespectsPageAndSizeParams() {
        Product product = new Product(1L, "Tablet", BigDecimal.valueOf(500), 23,
                "Electronics", true, LocalDateTime.now());

        ProductResponseDto dto = new ProductResponseDto(1L, "Tablet", BigDecimal.valueOf(500), 23,
                "Electronics", true, LocalDateTime.now());

        PageRequest pageRequest = PageRequest.of(2, 5);
        Page<Product> productPage = new org.springframework.data.domain.PageImpl<>(List.of(product), pageRequest, 1);

        when(productRepository.findAllAndIsActiveTrue(pageRequest)).thenReturn(productPage);
        when(productMapper.toDto(product)).thenReturn(dto);

        Page<ProductResponseDto> result = productService.findAll(2, 5);

        assertEquals(1, result.getContent().size());
        assertEquals("Tablet", result.getContent().get(0).getName());
    }

    // Find By Id

    @Test
    @DisplayName("findById: mahsulot mavjud bo‘lsa ProductResponseDto qaytaradi")
    void findByIdReturnsProductResponseDtoWhenProductExists() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Phone");
        product.setPrice(BigDecimal.valueOf(1000));
        product.setCategory("Electronics");
        product.setStock(10);
        product.setIsActive(true);

        ProductResponseDto responseDto = new ProductResponseDto();
        responseDto.setId(1L);
        responseDto.setName("Phone");
        responseDto.setPrice(BigDecimal.valueOf(1000));
        responseDto.setCategory("Electronics");
        responseDto.setStock(10);
        responseDto.setIsActive(true);
        responseDto.setCreatedAt(LocalDateTime.now());

        when(productRepository.findByIdAndIsActiveTrue(1L)).thenReturn(Optional.of(product));
        when(productMapper.toDto(product)).thenReturn(responseDto);

        ProductResponseDto result = productService.findById(1L);

        assertNotNull(result);
        assertEquals("Phone", result.getName());
        assertEquals(BigDecimal.valueOf(1000), result.getPrice());
        assertTrue(result.getIsActive());
    }

    @Test
    @DisplayName("findById: mahsulot topilmasa Exception tashaydi")
    void findByIdThrowsExceptionWhenProductNotFound() {
        when(productRepository.findByIdAndIsActiveTrue(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.findById(99L));

        verify(productRepository).findByIdAndIsActiveTrue(99L);
        verifyNoInteractions(productMapper);
    }

    // Delete

    @Test
    @DisplayName("delete: mahsulot mavjud bo‘lsa o‘chiriladi")
    void deleteProductSuccessfullyWhenProductExists() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Phone");
        product.setIsActive(true);

        ProductResponseDto responseDto = new ProductResponseDto();
        responseDto.setId(1L);
        responseDto.setName("Phone");
        responseDto.setIsActive(false);

        when(productRepository.findByIdAndIsActiveTrue(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toDto(product)).thenReturn(responseDto);

        ProductResponseDto result = productService.delete(1L);

        assertNotNull(result);
        assertFalse(product.getIsActive());
        assertEquals(1L, result.getId());
        assertFalse(result.getIsActive());
    }

    @Test
    @DisplayName("delete: mahsulot topilmasa Exception tashaydi")
    void deleteProductThrowsExceptionWhenProductNotFound() {
        when(productRepository.findByIdAndIsActiveTrue(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.delete(99L));
    }

    // Search

    @Test
    @DisplayName("search: mavjud mahsulotlar ro‘listini qaytaradi")
    void searchReturnsProductListWhenProductsExist() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Phone");
        product.setCategory("Electronics");
        product.setPrice(BigDecimal.valueOf(1000));
        product.setStock(10);

        List<Product> products = List.of(product);

        ProductResponseDto responseDto = new ProductResponseDto();
        responseDto.setId(1L);
        responseDto.setName("Phone");
        responseDto.setCategory("Electronics");
        responseDto.setPrice(BigDecimal.valueOf(1000));
        responseDto.setStock(10);

        when(productRepository.searchProduct("Electronics", "Phone")).thenReturn(products);
        when(productMapper.toDtoList(products)).thenReturn(List.of(responseDto));

        List<ProductResponseDto> result = productService.search("Phone", "Electronics");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Phone", result.get(0).getName());
        assertEquals("Electronics", result.get(0).getCategory());
    }

    @Test
    @DisplayName("search: mahsulotlar mavjud bo‘lmasa bo‘sh list qaytad")
    void searchReturnsEmptyListWhenNoProductsExist() {
        when(productRepository.searchProduct("Nonexistent", "Unknown")).thenReturn(List.of());
        when(productMapper.toDtoList(List.of())).thenReturn(List.of());

        List<ProductResponseDto> result = productService.search("Unknown", "Nonexistent");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
