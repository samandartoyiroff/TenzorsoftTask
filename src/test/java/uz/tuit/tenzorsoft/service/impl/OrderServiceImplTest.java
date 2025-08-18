package uz.tuit.tenzorsoft.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import uz.tuit.tenzorsoft.domain.Order;
import uz.tuit.tenzorsoft.domain.OrderItem;
import uz.tuit.tenzorsoft.domain.Product;
import uz.tuit.tenzorsoft.dto.request.OrderCreateDto;
import uz.tuit.tenzorsoft.dto.request.OrderItemCreateDto;
import uz.tuit.tenzorsoft.dto.response.OrderResponseDto;
import uz.tuit.tenzorsoft.exception.*;
import uz.tuit.tenzorsoft.mapper.OrderMapper;
import uz.tuit.tenzorsoft.model.OrderStatus;
import uz.tuit.tenzorsoft.repository.OrderRepository;
import uz.tuit.tenzorsoft.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class OrderServiceImplTest {

    private OrderServiceImpl orderService;
    private ProductRepository productRepository;
    private OrderRepository orderRepository;
    private OrderMapper orderMapper;

    @BeforeEach
    void setup() {
        productRepository = Mockito.mock(ProductRepository.class);
        orderRepository = Mockito.mock(OrderRepository.class);
        orderMapper = Mockito.mock(OrderMapper.class);

        orderService = new OrderServiceImpl(orderRepository, productRepository, orderMapper);
    }

    // Create Order

    @Test
    @DisplayName("Buyurtma yaratish: muvaffaqiyatli")
    void createOrderSuccess() {
        OrderCreateDto dto = new OrderCreateDto();
        dto.setCustomerEmail("test@mail.com");
        dto.setCustomerName("Sam");
        dto.setListOrderItem(List.of(new OrderItemCreateDto(1L, 2, BigDecimal.valueOf(100))));

        Product product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setStock(5);
        product.setIsActive(true);

        Order order = new Order();
        order.setId(1L);

        when(productRepository.findByIdAndIsActiveTrue(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(Mockito.any(Order.class))).thenReturn(order);
        when(orderMapper.toDto(Mockito.any(Order.class))).thenReturn(new OrderResponseDto(
                order.getId().toString()
        ));

        OrderResponseDto orderResponseDto = orderService.createOrder(dto);


        assertEquals(orderResponseDto.getId(), order.getId().toString());
        Mockito.verify(productRepository).save(Mockito.any(Product.class));
        Mockito.verify(orderRepository).save(Mockito.any(Order.class));
    }

    @Test
    @DisplayName("Buyurtma yaratish: bir xil mahsulot ikkita bo‘lsa xato")
    void createOrderDuplicateProduct() {
        OrderItemCreateDto item1 = new OrderItemCreateDto(1L, 2, BigDecimal.valueOf(100));
        OrderItemCreateDto item2 = new OrderItemCreateDto(1L, 3, BigDecimal.valueOf(100));

        OrderCreateDto dto = new OrderCreateDto("Sam", "sam@mail.com", List.of(item1, item2));

        assertThrows(DuplicateProductInOrderException.class, () -> orderService.createOrder(dto));
    }

    @Test
    @DisplayName("Buyurtma yaratish: quantity 0 bo‘lsa xato")
    void createOrderQuantityZero() {
        OrderItemCreateDto item = new OrderItemCreateDto(1L, 0, BigDecimal.valueOf(100));
        OrderCreateDto dto = new OrderCreateDto("Sam", "sam@mail.com", List.of(item));

        assertThrows(QuantityConflictException.class, () -> orderService.createOrder(dto));
    }

    @Test
    @DisplayName("Buyurtma yaratish: stok yetarli bo‘lmasa xato")
    void createOrderInsufficientStock() {
        OrderItemCreateDto item = new OrderItemCreateDto(1L, 10, BigDecimal.valueOf(100));
        OrderCreateDto dto = new OrderCreateDto("Sam", "sam@mail.com", List.of(item));

        Product product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setStock(5);
        product.setIsActive(true);

        when(productRepository.findByIdAndIsActiveTrue(1L)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class, () -> orderService.createOrder(dto));
    }

    @Test
    @DisplayName("Buyurtma yaratish: mahsulot topilmasa xato")
    void createOrderProductNotFound() {
        OrderItemCreateDto item = new OrderItemCreateDto(99L, 1, BigDecimal.valueOf(100));
        OrderCreateDto dto = new OrderCreateDto("Sam", "sam@mail.com", List.of(item));

        when(productRepository.findByIdAndIsActiveTrue(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> orderService.createOrder(dto));
    }

    // Find All Orders

    @Test
    @DisplayName("Buyurtmalarni ko‘rsatish: mavjud bo‘lsa")
    void findAllOrdersExist() {
        Order order1 = new Order();
        order1.setId(1L);
        order1.setCustomerName("Sam");
        order1.setCustomerEmail("sam@mail.com");

        Order order2 = new Order();
        order2.setId(2L);
        order2.setCustomerName("Ali");
        order2.setCustomerEmail("ali@mail.com");

        List<Order> orders = List.of(order1, order2);

        when(orderRepository.findAll()).thenReturn(orders);
        when(orderMapper.toListDto(orders)).thenReturn(List.of(
                new OrderResponseDto("1", "Sam", "sam@mail.com", null, null, BigDecimal.TEN, List.of()),
                new OrderResponseDto("2", "Ali", "ali@mail.com", null, null, BigDecimal.ONE, List.of())
        ));

        List<OrderResponseDto> allOrders = orderService.findAllOrders();


        assertEquals(2, allOrders.size());
    }

    @Test
    @DisplayName("Buyurtmalarni ko‘rsatish: mavjud bo‘lmasa")
    void findAllOrdersEmpty() {
        when(orderRepository.findAll()).thenReturn(List.of());
        when(orderMapper.toListDto(List.of())).thenReturn(List.of());

        List<OrderResponseDto> allOrders = orderService.findAllOrders();
        assertTrue(allOrders.isEmpty());
    }

    // Find By Id

    @Test
    @DisplayName("Buyurtmani id bo‘yicha olish: mavjud bo‘lsa")
    void findOrderByIdExist() {
        Long id = 1L;
        Order order = new Order();
        order.setId(id);
        order.setCustomerName("Sam");
        order.setCustomerEmail("sam@mail.com");

        OrderResponseDto dto = new OrderResponseDto("1", "Sam", "sam@mail.com", null, null, BigDecimal.TEN, List.of());

        when(orderRepository.findById(id)).thenReturn(Optional.of(order));
        when(orderMapper.toDto(order)).thenReturn(dto);

        OrderResponseDto orderResponseDto = orderService.findById(id);


        assertEquals(orderResponseDto.getId(), order.getId().toString());
    }

    @Test
    @DisplayName("Buyurtmani id bo‘yicha olish: mavjud bo‘lmasa")
    void findOrderByIdNotExist() {
        Long id = 99L;
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        OrderNotFoundException ex = assertThrows(OrderNotFoundException.class, () -> orderService.findById(id));
        assertEquals("Order not found with id: " + id, ex.getMessage());
    }

    // Cancel Order

    @Test
    @DisplayName("Buyurtmani bekor qilish: mavjud bo‘lsa")
    void cancelOrderExist() {
        Long id = 1L;
        Order order = new Order();
        order.setId(id);
        order.setStatus(OrderStatus.PENDING);
        order.setOrderItems(List.of(
                new OrderItem()
        ));


        OrderResponseDto dto = new OrderResponseDto("1", "Sam", "sam@mail.com", null, OrderStatus.CANCELLED, BigDecimal.TEN, List.of());

        when(orderRepository.findById(id)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);
        when(orderMapper.toDto(order)).thenReturn(dto);

        OrderResponseDto orderResponseDto = orderService.cancelOrder(id);


        assertEquals(OrderStatus.CANCELLED, orderResponseDto.getOrderStatus());
    }

    @Test
    @DisplayName("Cancel Order: product stock qaytarilishi kerak")
    void cancelOrderRestoresProductStock() {
        Long orderId = 1L;

        Product product = new Product();
        product.setId(10L);
        product.setName("Phone");
        product.setStock(5);
        product.setIsActive(true);

        OrderItem orderItem = new OrderItem();
        orderItem.setId(100L);
        orderItem.setProduct(product);
        orderItem.setQuantity(3);

        Order order = new Order();
        order.setId(orderId);
        order.setStatus(OrderStatus.PENDING);
        order.setOrderItems(List.of(orderItem));

        OrderResponseDto dto = new OrderResponseDto(
                orderId.toString(), "Sam", "sam@mail.com", null, OrderStatus.CANCELLED, BigDecimal.TEN, List.of()
        );

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(productRepository.findByIdAndIsActiveTrue(product.getId())).thenReturn(Optional.of(product));
        when(orderRepository.save(order)).thenReturn(order);
        when(orderMapper.toDto(order)).thenReturn(dto);


        OrderResponseDto response = orderService.cancelOrder(orderId);

        assertEquals(OrderStatus.CANCELLED, response.getOrderStatus());
        assertEquals(8, product.getStock());

        Mockito.verify(productRepository).save(product);
        Mockito.verify(orderRepository).save(order);
    }

    @Test
    @DisplayName("Buyurtma allaqachon CANCELLLED hoatiga test")
    void orderAlreadyCancelled() {
        Long orderId = 1L;

        Product product = new Product();
        product.setId(10L);
        product.setName("Phone");
        product.setStock(5);
        product.setIsActive(true);

        OrderItem orderItem = new OrderItem();
        orderItem.setId(100L);
        orderItem.setProduct(product);
        orderItem.setQuantity(3);

        Order order = new Order();
        order.setId(orderId);
        order.setStatus(OrderStatus.CANCELLED);
        order.setOrderItems(List.of(orderItem));

        Mockito.when(orderRepository.save(order)).thenReturn(order);

        Order savedOrder = orderRepository.save(order);

        Mockito.when(orderRepository.findById(orderId)).thenReturn(Optional.of(savedOrder));

        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        assertTrue(optionalOrder.isPresent());
        assertThrows(OrderAlreadyCancelledException.class, () -> orderService.cancelOrder(orderId));
    }



    @Test
    @DisplayName("Buyurtmani bekor qilish: mavjud bo‘lmasa")
    void cancelOrderNotExist() {
        Long id = 99L;
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        OrderNotFoundException ex = assertThrows(OrderNotFoundException.class, () -> orderService.cancelOrder(id));
        assertEquals("Order not found with id: " + id, ex.getMessage());
    }

    // Change Status

    @Test
    @DisplayName("Buyurtma statusini o‘zgartirish: mavjud va PENDING bo‘lsa")
    void changeStatusPending() {
        Long id = 1L;
        Order order = new Order();
        order.setId(id);
        order.setStatus(OrderStatus.PENDING);

        OrderResponseDto dto = new OrderResponseDto("1", "Sam", "sam@mail.com", null, OrderStatus.CONFIRMED, BigDecimal.TEN, List.of());

        when(orderRepository.findById(id)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);
        when(orderMapper.toDto(order)).thenReturn(dto);

        OrderResponseDto orderResponseDto = orderService.changeStatus(id, OrderStatus.CONFIRMED);


        assertEquals(OrderStatus.CONFIRMED, orderResponseDto.getOrderStatus());
    }

    @Test
    @DisplayName("Buyurtma statusini o‘zgartirish: mavjud bo‘lmasa")
    void changeStatusNotExist() {
        Long id = 99L;
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        OrderNotFoundException ex = assertThrows(OrderNotFoundException.class, () -> orderService.changeStatus(id, OrderStatus.CONFIRMED));
        assertEquals("Order not found with id: " + id, ex.getMessage());
    }

    @Test
    @DisplayName("Buyurtma statusini o‘zgartirish: PENDING bo‘lmasa")
    void changeStatusNotPending() {
        Long id = 2L;
        Order order = new Order();
        order.setId(id);
        order.setStatus(OrderStatus.CONFIRMED);

        when(orderRepository.findById(id)).thenReturn(Optional.of(order));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.changeStatus(id, OrderStatus.CANCELLED));
        assertEquals("Order status not PENDING", ex.getMessage());
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    // Get User Orders

    @Test
    @DisplayName("Foydalanuvchi buyurtmalari: mavjud bo‘lsa")
    void getUserOrdersExist() {
        String email = "sam@mail.com";

        Order order1 = new Order();
        order1.setId(1L);
        order1.setCustomerEmail(email);

        Order order2 = new Order();
        order2.setId(2L);
        order2.setCustomerEmail(email);

        List<Order> orders = List.of(order1, order2);

        List<OrderResponseDto> dtos = List.of(
                new OrderResponseDto("1", "Sam", email, null, OrderStatus.PENDING, BigDecimal.TEN, List.of()),
                new OrderResponseDto("2", "Sam", email, null, OrderStatus.CONFIRMED, BigDecimal.ONE, List.of())
        );

        when(orderRepository.findByCustomerEmail(email)).thenReturn(orders);
        when(orderMapper.toListDto(orders)).thenReturn(dtos);

        List<OrderResponseDto> userOrders = orderService.getUserOrders(email);



        assertEquals(2, userOrders.size());
    }

    @Test
    @DisplayName("Foydalanuvchi buyurtmalari: mavjud bo‘lmasa")
    void getUserOrdersEmpty() {
        String email = "noorders@mail.com";

        when(orderRepository.findByCustomerEmail(email)).thenReturn(List.of());
        when(orderMapper.toListDto(List.of())).thenReturn(List.of());

        List<OrderResponseDto> userOrders = orderService.getUserOrders(email);

        assertTrue(userOrders.isEmpty());
    }

}
