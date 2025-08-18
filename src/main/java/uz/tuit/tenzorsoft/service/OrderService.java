package uz.tuit.tenzorsoft.service;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import uz.tuit.tenzorsoft.dto.request.OrderCreateDto;
import uz.tuit.tenzorsoft.dto.response.OrderResponseDto;
import uz.tuit.tenzorsoft.model.OrderStatus;

import java.util.List;

public interface OrderService {
    OrderResponseDto createOrder(@Valid OrderCreateDto orderCreateDto);

    List<OrderResponseDto> findAllOrders();

    OrderResponseDto findById(Long id);

    OrderResponseDto cancelOrder(Long id);

    OrderResponseDto changeStatus(Long id, OrderStatus status);

    List<OrderResponseDto> getUserOrders(String email);


}
