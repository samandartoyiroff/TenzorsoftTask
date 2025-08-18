package uz.tuit.tenzorsoft.repository;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    @Order(1)
    void save() {
        uz.tuit.tenzorsoft.domain.Order order = new uz.tuit.tenzorsoft.domain.Order();
        order.setCustomerName("Sam");
        order.setCustomerEmail("sam@mail.com");
        order.setTotalAmount(BigDecimal.valueOf(500));
        order.setStatus(uz.tuit.tenzorsoft.model.OrderStatus.PENDING);

        uz.tuit.tenzorsoft.domain.Order savedOrder = orderRepository.save(order);

        assertNotNull(savedOrder.getId());
        assertEquals("Sam", savedOrder.getCustomerName());
        assertEquals("sam@mail.com", savedOrder.getCustomerEmail());
        assertEquals(BigDecimal.valueOf(500), savedOrder.getTotalAmount());
    }

    @Test
    @Order(2)
    void findByCustomerEmail() {

        uz.tuit.tenzorsoft.domain.Order order = new uz.tuit.tenzorsoft.domain.Order();
        order.setCustomerName("Sam");
        order.setCustomerEmail("sam@mail.com");
        order.setTotalAmount(BigDecimal.valueOf(500));
        order.setStatus(uz.tuit.tenzorsoft.model.OrderStatus.PENDING);

        orderRepository.save(order);

        List<uz.tuit.tenzorsoft.domain.Order> orders = orderRepository.findByCustomerEmail("sam@mail.com");

        assertFalse(orders.isEmpty());
        assertEquals("Sam", orders.get(0).getCustomerName());
        assertEquals("sam@mail.com", orders.get(0).getCustomerEmail());
    }
}
