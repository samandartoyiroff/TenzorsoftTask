package uz.tuit.tenzorsoft.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
import uz.tuit.tenzorsoft.service.OrderService;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public OrderResponseDto createOrder(OrderCreateDto orderCreateDto) {

        try {
            List<OrderItemCreateDto> listOrderItem = orderCreateDto.getListOrderItem();

            Set<Long> duplicates = listOrderItem.stream()
                    .collect(Collectors.groupingBy(OrderItemCreateDto::getProductId, Collectors.counting()))
                    .entrySet()
                    .stream()
                    .filter(e -> e.getValue() > 1)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet());

            if (!duplicates.isEmpty()) {
                log.warn("Duplicate product detected in order: {}", duplicates);
                throw new DuplicateProductInOrderException("Bir xil mahsulotdan bir nechta kiritilgan!");
            }

            Order order = new Order();
            order.setCustomerEmail(orderCreateDto.getCustomerEmail());
            order.setCustomerName(orderCreateDto.getCustomerName());

            BigDecimal totalAmount = BigDecimal.ZERO;
            List<OrderItem> orderItems = new ArrayList<>();

            for (OrderItemCreateDto item : orderCreateDto.getListOrderItem()) {

                if (item.getQuantity() == 0) {
                    log.warn("Quantity conflict for productId: {}", item.getProductId());
                    throw new QuantityConflictException("Quantity conflict! Quantity must be greater than 0.");
                }

                Product product = productRepository.findByIdAndIsActiveTrue(item.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found"));

                if (product.getStock() - item.getQuantity() < 0) {
                    log.warn("Insufficient stock for product: {}", product.getName());
                    throw new InsufficientStockException("Product: %s not enough stock".formatted(product.getName()));
                }

                OrderItem orderItem = new OrderItem();
                orderItem.setProduct(product);
                orderItem.setQuantity(item.getQuantity());
                orderItem.setOrder(order);
                orderItem.setUnitPrice(item.getUnitPrice());

                BigDecimal totalPrice = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                orderItem.setTotalPrice(totalPrice);

                orderItems.add(orderItem);
                totalAmount = totalAmount.add(totalPrice);

                product.setStock(product.getStock() - item.getQuantity());
                productRepository.save(product);
            }

            order.setTotalAmount(totalAmount);
            order.setOrderItems(orderItems);
            orderRepository.save(order);

            log.info("Order created successfully with id: {}", order.getId());
            return orderMapper.toDto(order);
        } catch (Exception e) {
            log.error("Error in createOrder API: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public List<OrderResponseDto> findAllOrders() {

        List<Order> orders = orderRepository.findAll();
        log.info("Bu yerda barcha orderlar retrn qilinyapti");
        return orderMapper.toListDto(orders);

    }

    @Override
    public OrderResponseDto findById(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
        log.info("Order id boyicha topilyapti");
        return orderMapper.toDto(order);

    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public OrderResponseDto cancelOrder(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
        if (order.getStatus().equals(OrderStatus.CANCELLED)) {
            throw new OrderAlreadyCancelledException("Order already cancelled!");
        }

        for (OrderItem orderItem : order.getOrderItems()) {

            if(orderItem.getProduct()!=null){
                Optional<Product> optionalProduct = productRepository.findByIdAndIsActiveTrue(orderItem.getProduct().getId());
                if (optionalProduct.isPresent()) {
                    Product product = optionalProduct.get();
                    product.setStock(product.getStock() + orderItem.getQuantity());
                    productRepository.save(product);
                }
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Order bekor qilindi va orderdagi amountlar productga qo'shildi");
        return orderMapper.toDto(order);

    }

    @Override
    @Transactional
    public OrderResponseDto changeStatus(Long id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
        OrderStatus oldStatus = order.getStatus();
        if (!order.getStatus().equals(OrderStatus.PENDING)) {
            log.warn("Orderning statusi PENDING emasligi uchun o'zgartirishda xatolik sodir bo'ldi");
            throw new RuntimeException("Order status not PENDING");
        }
        order.setStatus(status);
        orderRepository.save(order);
        log.info("Orderning status {} dan {} ga  o'zgardi", oldStatus, order.getStatus());
        return orderMapper.toDto(order);

    }

    @Override
    public List<OrderResponseDto> getUserOrders(String email) {

        List<Order> orders = orderRepository.findByCustomerEmail(email);
        log.info("Email {} bo'lgan userni barcha orderlari return qilindi", email);
        return orderMapper.toListDto(orders);

    }
}
