package uz.tuit.tenzorsoft.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.tuit.tenzorsoft.domain.Order;
import uz.tuit.tenzorsoft.domain.OrderItem;
import uz.tuit.tenzorsoft.domain.Product;
import uz.tuit.tenzorsoft.dto.request.OrderCreateDto;
import uz.tuit.tenzorsoft.dto.request.OrderItemCreateDto;
import uz.tuit.tenzorsoft.exception.DuplicateProductInOrderException;
import uz.tuit.tenzorsoft.exception.InsufficientStockException;
import uz.tuit.tenzorsoft.exception.OrderNotFoundException;
import uz.tuit.tenzorsoft.exception.QuantityConflictException;
import uz.tuit.tenzorsoft.mapper.OrderMapper;
import uz.tuit.tenzorsoft.model.OrderStatus;
import uz.tuit.tenzorsoft.repository.OrderRepository;
import uz.tuit.tenzorsoft.repository.ProductRepository;
import uz.tuit.tenzorsoft.service.OrderService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    public ResponseEntity<?> createOrder(OrderCreateDto orderCreateDto) {
        log.info("CreateOrder API called with customerEmail: {}", orderCreateDto.getCustomerEmail());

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
            return ResponseEntity.ok().body(orderMapper.toDto(order));
        } catch (Exception e) {
            log.error("Error in createOrder API: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public ResponseEntity<?> findAllOrders() {
        log.info("findAllOrders API called");
        List<Order> orders = orderRepository.findAll();
        log.info("Returning {} orders", orders.size());
        return ResponseEntity.ok().body(orderMapper.toListDto(orders));
    }

    @Override
    public ResponseEntity<?> findById(Long id) {
        log.info("findById API called with id: {}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
        log.info("Order found with id: {}", id);
        return ResponseEntity.ok().body(orderMapper.toDto(order));
    }

    @Override
    @Transactional
    public ResponseEntity<?> cancelOrder(Long id) {
        log.info("cancelOrder API called with id: {}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Order cancelled successfully with id: {}", id);
        return ResponseEntity.ok().body(orderMapper.toDto(order));
    }

    @Override
    @Transactional
    public ResponseEntity<?> changeStatus(Long id, OrderStatus status) {
        log.info("changeStatus API called with id: {} and status: {}", id, status);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
        if (!order.getStatus().equals(OrderStatus.PENDING)) {
            log.warn("Cannot change status, order not PENDING: {}", id);
            throw new RuntimeException("Order status not PENDING");
        }
        order.setStatus(status);
        orderRepository.save(order);
        log.info("Order status changed successfully for id: {} to status: {}", id, status);
        return ResponseEntity.ok().body(orderMapper.toDto(order));
    }

    @Override
    public ResponseEntity<?> getUserOrders(String email) {
        log.info("getUserOrders API called with email: {}", email);
        List<Order> orders = orderRepository.findByCustomerEmail(email);
        log.info("Returning {} orders for user: {}", orders.size(), email);
        return ResponseEntity.ok().body(orderMapper.toListDto(orders));
    }
}
