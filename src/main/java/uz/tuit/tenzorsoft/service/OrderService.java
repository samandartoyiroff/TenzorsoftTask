package uz.tuit.tenzorsoft.service;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import uz.tuit.tenzorsoft.dto.request.OrderCreateDto;
import uz.tuit.tenzorsoft.model.OrderStatus;

public interface OrderService {
    ResponseEntity<?> createOrder(@Valid OrderCreateDto orderCreateDto);

    ResponseEntity<?> findAllOrders();

    ResponseEntity<?> findById(Long id);

    ResponseEntity<?> cancelOrder(Long id);

    ResponseEntity<?> changeStatus(Long id, OrderStatus status);

    ResponseEntity<?> getUserOrders(String email);


}
