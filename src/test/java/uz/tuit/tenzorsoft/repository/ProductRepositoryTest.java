package uz.tuit.tenzorsoft.repository;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import uz.tuit.tenzorsoft.domain.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    @Order(1)
    void saveProductTest() {
        Product product = new Product();
        product.setName("Laptop");
        product.setPrice(BigDecimal.valueOf(2000));
        product.setCategory("Electronics");
        product.setStock(10);
        product.setIsActive(true);

        Product savedProduct = productRepository.save(product);

        assertNotNull(savedProduct.getId());
        assertEquals("Laptop", savedProduct.getName());
        assertEquals(BigDecimal.valueOf(2000), savedProduct.getPrice());
    }

    @Test
    @Order(2)
    void findByIdAndIsActiveTrueTest() {
        Product product = new Product();
        product.setName("Phone");
        product.setPrice(BigDecimal.valueOf(1000));
        product.setCategory("Electronics");
        product.setStock(5);
        product.setIsActive(true);
        Product savedProduct = productRepository.save(product);

        Optional<Product> found = productRepository.findByIdAndIsActiveTrue(savedProduct.getId());

        assertTrue(found.isPresent());
        assertEquals("Phone", found.get().getName());
    }

    @Test
    @Order(3)
    void findAllAndIsActiveTrueTest() {
        Product product1 = new Product(null, "Tablet", BigDecimal.valueOf(500), 7, "Electronics", true, null);
        Product product2 = new Product(null, "Monitor", BigDecimal.valueOf(300), 5, "Electronics", true, null);
        productRepository.save(product1);
        productRepository.save(product2);

        List<Product> products = productRepository.findAllAndIsActiveTrue();

        assertFalse(products.isEmpty());
        assertTrue(products.stream().allMatch(Product::getIsActive));
    }

    @Test
    @Order(4)
    void searchProductTest() {
        Product product = new Product();
        product.setName("Smartphone");
        product.setPrice(BigDecimal.valueOf(1200));
        product.setCategory("Electronics");
        product.setStock(8);
        product.setIsActive(true);
        productRepository.save(product);

        List<Product> found = productRepository.searchProduct("Electronics", "Smart");

        assertFalse(found.isEmpty());
        assertEquals("Smartphone", found.get(0).getName());
    }

    @Test
    @Order(5)
    void findByNameTest() {
        Product product = new Product();
        product.setName("Keyboard");
        product.setPrice(BigDecimal.valueOf(50));
        product.setCategory("Accessories");
        product.setStock(20);
        product.setIsActive(true);
        productRepository.save(product);

        Optional<Product> found = productRepository.findByName("Keyboard");

        assertTrue(found.isPresent());
        assertEquals("Keyboard", found.get().getName());
    }
}
